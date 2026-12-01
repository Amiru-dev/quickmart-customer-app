package com.sparkflow.quickmart.customer.ui.tracking;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.sparkflow.quickmart.customer.R;
import com.sparkflow.quickmart.customer.data.api.ApiClient;
import com.sparkflow.quickmart.customer.data.api.DirectionsApiClient;
import com.sparkflow.quickmart.customer.data.model.*;
import com.sparkflow.quickmart.customer.util.Constants;
import com.sparkflow.quickmart.customer.util.PolylineDecoder;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TrackingActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private long orderId;
    private OrderResponse currentOrder;
    private DatabaseReference deliveryRef;
    private ValueEventListener locationListener;
    private Marker riderMarker;
    private Marker customerMarker;
    private Marker shopMarker;
    private Polyline currentPolyline;
    private TextView tvEta;
    private TextView tvDistance;
    private String googleMapsApiKey;

    private static final long DIRECTIONS_THROTTLE_MS = 30_000; // 30 seconds
    private static final float DISTANCE_THRESHOLD_METERS = 100f; // 100 meters

    private long lastDirectionsCallTime = 0;
    private LatLng lastDirectionsRiderPos = null;
    private boolean isDirectionsCallInProgress = false;

    // Pending request if throttled
    private LatLng pendingRiderPos = null;
    private final Handler throttleHandler = new Handler(Looper.getMainLooper());
    private Runnable pendingDirectionsRunnable = null;

    // Cache the initial shop-to-customer route
    private boolean initialRouteFetched = false;
    private String cachedShopToCustomerPolyline = null;
    private String cachedShopToCustomerEta = null;
    private String cachedShopToCustomerDistance = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tracking);

        orderId = getIntent().getLongExtra(Constants.EXTRA_ORDER_ID, -1);
        if (orderId == -1) {
            Toast.makeText(this, "Invalid order", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Get API key from manifest
        try {
            android.content.pm.ApplicationInfo appInfo = getPackageManager()
                    .getApplicationInfo(getPackageName(),
                            android.content.pm.PackageManager.GET_META_DATA);
            googleMapsApiKey = appInfo.metaData.getString("com.google.android.geo.API_KEY");
        } catch (Exception e) {
            e.printStackTrace();
        }

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        tvEta = findViewById(R.id.tvEta);
        tvDistance = findViewById(R.id.tvDistance);
        findViewById(R.id.ivBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnCallRider).setOnClickListener(v -> callRider());

        loadOrderDetails();
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setMyLocationButtonEnabled(false);

        LatLng shopLocation = new LatLng(Constants.SHOP_LAT, Constants.SHOP_LNG);
        shopMarker = mMap.addMarker(new MarkerOptions()
                .position(shopLocation)
                .title("QuickMart Shop")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)));
    }

    private void loadOrderDetails() {
        ApiClient.getApiService().getOrder(orderId)
                .enqueue(new Callback<ApiResponse<OrderResponse>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<OrderResponse>> call,
                                           Response<ApiResponse<OrderResponse>> response) {
                        if (response.isSuccessful() && response.body() != null
                                && response.body().isSuccess()
                                && response.body().getData() != null) {
                            currentOrder = response.body().getData();

                            if (mMap != null) {
                                showOrderOnMap();
                                drawInitialRoute(); // renamed for clarity
                            }

                            if (currentOrder.getRiderId() != null) {
                                startListeningToRiderLocation();
                            } else {
                                Toast.makeText(TrackingActivity.this,
                                        "Rider not assigned yet. Map will update when rider is on the way.",
                                        Toast.LENGTH_LONG).show();
                            }
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<OrderResponse>> call, Throwable t) {
                        Toast.makeText(TrackingActivity.this,
                                "Network error", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showOrderOnMap() {
        if (mMap == null || currentOrder == null) return;

        LatLng customerLocation = new LatLng(
                currentOrder.getDeliveryLatitude(),
                currentOrder.getDeliveryLongitude());
        LatLng shopLocation = new LatLng(Constants.SHOP_LAT, Constants.SHOP_LNG);

        if (customerMarker != null) customerMarker.remove();

        customerMarker = mMap.addMarker(new MarkerOptions()
                .position(customerLocation)
                .title("Delivery Location")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)));

        try {
            LatLngBounds bounds = new LatLngBounds.Builder()
                    .include(shopLocation)
                    .include(customerLocation)
                    .build();
            mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, 100));
        } catch (Exception e) {
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(customerLocation, 14));
        }
    }

    // ============ INITIAL ROUTE (shop → customer) ============
    // Called ONCE when order loads. Result is cached.
    private void drawInitialRoute() {
        if (currentOrder == null || googleMapsApiKey == null) return;

        // If already fetched (e.g., config change), use cache
        if (initialRouteFetched && cachedShopToCustomerPolyline != null) {
            drawCachedInitialRoute();
            return;
        }

        String origin = Constants.SHOP_LAT + "," + Constants.SHOP_LNG;
        String destination = currentOrder.getDeliveryLatitude()
                + "," + currentOrder.getDeliveryLongitude();

        DirectionsApiClient.getApi()
                .getDirections(origin, destination, "driving", googleMapsApiKey)
                .enqueue(new Callback<DirectionsResponse>() {
                    @Override
                    public void onResponse(Call<DirectionsResponse> call,
                                           Response<DirectionsResponse> response) {
                        if (response.isSuccessful() && response.body() != null
                                && "OK".equals(response.body().getStatus())
                                && response.body().getRoutes() != null
                                && !response.body().getRoutes().isEmpty()) {

                            DirectionsResponse.Route route = response.body().getRoutes().get(0);

                            // Cache the result
                            cachedShopToCustomerPolyline =
                                    route.getOverviewPolyline().getPoints();
                            if (route.getLegs() != null && !route.getLegs().isEmpty()) {
                                DirectionsResponse.Leg leg = route.getLegs().get(0);
                                if (leg.getDuration() != null)
                                    cachedShopToCustomerEta = leg.getDuration().getText();
                                if (leg.getDistance() != null)
                                    cachedShopToCustomerDistance = leg.getDistance().getText();
                            }
                            initialRouteFetched = true;

                            drawCachedInitialRoute();
                        }
                    }

                    @Override
                    public void onFailure(Call<DirectionsResponse> call, Throwable t) {
                        // Silently fail — draw straight line as fallback
                        drawStraightLineFallback(
                                new LatLng(Constants.SHOP_LAT, Constants.SHOP_LNG),
                                new LatLng(currentOrder.getDeliveryLatitude(),
                                        currentOrder.getDeliveryLongitude()),
                                Color.parseColor("#4CAF50"));
                    }
                });
    }

    private void drawCachedInitialRoute() {
        if (mMap == null || cachedShopToCustomerPolyline == null) return;

        List<LatLng> points = PolylineDecoder.decode(cachedShopToCustomerPolyline);

        if (currentPolyline != null) currentPolyline.remove();

        currentPolyline = mMap.addPolyline(new PolylineOptions()
                .addAll(points)
                .width(8)
                .color(Color.parseColor("#4CAF50"))
                .geodesic(true));

        if (tvEta != null && cachedShopToCustomerEta != null) {
            tvEta.setText("ETA: " + cachedShopToCustomerEta);
            tvEta.setVisibility(android.view.View.VISIBLE);
        }
        if (tvDistance != null && cachedShopToCustomerDistance != null) {
            tvDistance.setText("Distance: " + cachedShopToCustomerDistance);
            tvDistance.setVisibility(android.view.View.VISIBLE);
        }
    }

    // ============ RIDER ROUTE (rider → customer) — THROTTLED ============
    private void drawRouteFromRider(LatLng riderPos) {
        if (currentOrder == null || googleMapsApiKey == null || mMap == null) return;

        // SKIP if rider hasn't moved enough
        if (lastDirectionsRiderPos != null && !hasRiderMovedEnough(riderPos)) {
            // Just update ETA with straight-line estimate instead
            updateStraightLineEta(riderPos);
            return;
        }

        long now = System.currentTimeMillis();
        long timeSinceLastCall = now - lastDirectionsCallTime;

        // THROTTLE: if called too recently, schedule a delayed call
        if (timeSinceLastCall < DIRECTIONS_THROTTLE_MS) {
            pendingRiderPos = riderPos;
            schedulePendingDirectionsCall(DIRECTIONS_THROTTLE_MS - timeSinceLastCall);
            return;
        }

        // SKIP if a call is already in progress
        if (isDirectionsCallInProgress) {
            pendingRiderPos = riderPos;
            return;
        }

        executeDirectionsCall(riderPos);
    }

    private void executeDirectionsCall(LatLng riderPos) {
        isDirectionsCallInProgress = true;
        lastDirectionsCallTime = System.currentTimeMillis();
        lastDirectionsRiderPos = riderPos;
        pendingRiderPos = null;

        String origin = riderPos.latitude + "," + riderPos.longitude;
        String destination = currentOrder.getDeliveryLatitude()
                + "," + currentOrder.getDeliveryLongitude();

        DirectionsApiClient.getApi()
                .getDirections(origin, destination, "driving", googleMapsApiKey)
                .enqueue(new Callback<DirectionsResponse>() {
                    @Override
                    public void onResponse(Call<DirectionsResponse> call,
                                           Response<DirectionsResponse> response) {
                        isDirectionsCallInProgress = false;

                        if (response.isSuccessful() && response.body() != null
                                && "OK".equals(response.body().getStatus())
                                && response.body().getRoutes() != null
                                && !response.body().getRoutes().isEmpty()) {

                            DirectionsResponse.Route route = response.body().getRoutes().get(0);
                            String encodedPolyline = route.getOverviewPolyline().getPoints();
                            List<LatLng> points = PolylineDecoder.decode(encodedPolyline);

                            if (currentPolyline != null) currentPolyline.remove();

                            currentPolyline = mMap.addPolyline(new PolylineOptions()
                                    .addAll(points)
                                    .width(8)
                                    .color(Color.parseColor("#2196F3"))
                                    .geodesic(true));

                            if (route.getLegs() != null && !route.getLegs().isEmpty()) {
                                DirectionsResponse.Leg leg = route.getLegs().get(0);
                                if (tvEta != null && leg.getDuration() != null) {
                                    tvEta.setText("ETA: " + leg.getDuration().getText());
                                }
                                if (tvDistance != null && leg.getDistance() != null) {
                                    tvDistance.setText(leg.getDistance().getText() + " away");
                                }
                            }
                        }

                        // If a newer position came in while we were loading, process it
                        if (pendingRiderPos != null) {
                            LatLng pending = pendingRiderPos;
                            pendingRiderPos = null;
                            drawRouteFromRider(pending);
                        }
                    }

                    @Override
                    public void onFailure(Call<DirectionsResponse> call, Throwable t) {
                        isDirectionsCallInProgress = false;

                        // Fallback: draw straight line
                        drawStraightLineFallback(riderPos,
                                new LatLng(currentOrder.getDeliveryLatitude(),
                                        currentOrder.getDeliveryLongitude()),
                                Color.parseColor("#2196F3"));

                        if (pendingRiderPos != null) {
                            LatLng pending = pendingRiderPos;
                            pendingRiderPos = null;
                            drawRouteFromRider(pending);
                        }
                    }
                });
    }

    private boolean hasRiderMovedEnough(LatLng newPos) {
        if (lastDirectionsRiderPos == null) return true;

        float[] results = new float[1];
        android.location.Location.distanceBetween(
                lastDirectionsRiderPos.latitude, lastDirectionsRiderPos.longitude,
                newPos.latitude, newPos.longitude, results);

        return results[0] >= DISTANCE_THRESHOLD_METERS;
    }

    private void updateStraightLineEta(LatLng riderPos) {
        // Quick straight-line distance estimate (no API call)
        LatLng dest = new LatLng(
                currentOrder.getDeliveryLatitude(),
                currentOrder.getDeliveryLongitude());

        float[] results = new float[1];
        android.location.Location.distanceBetween(
                riderPos.latitude, riderPos.longitude,
                dest.latitude, dest.longitude, results);

        float distanceKm = results[0] / 1000f;
        // Rough estimate: average 25 km/h in city traffic
        int etaMinutes = Math.max(1, (int) (distanceKm / 25f * 60f));

        if (tvDistance != null) {
            if (distanceKm < 1) {
                tvDistance.setText((int) results[0] + " m away");
            } else {
                tvDistance.setText(String.format("%.1f km away", distanceKm));
            }
        }
        if (tvEta != null) {
            tvEta.setText("ETA: ~" + etaMinutes + " min");
        }
    }

    private void schedulePendingDirectionsCall(long delayMs) {
        // Cancel any previously scheduled call
        if (pendingDirectionsRunnable != null) {
            throttleHandler.removeCallbacks(pendingDirectionsRunnable);
        }

        pendingDirectionsRunnable = () -> {
            if (pendingRiderPos != null) {
                LatLng pos = pendingRiderPos;
                pendingRiderPos = null;
                // Reset throttle check since we waited
                lastDirectionsCallTime = 0;
                drawRouteFromRider(pos);
            }
        };

        throttleHandler.postDelayed(pendingDirectionsRunnable, delayMs);
    }

    private void drawStraightLineFallback(LatLng from, LatLng to, int color) {
        if (mMap == null) return;
        if (currentPolyline != null) currentPolyline.remove();

        currentPolyline = mMap.addPolyline(new PolylineOptions()
                .add(from, to)
                .width(6)
                .color(color)
                .geodesic(true));
    }

    // ============ FIREBASE LISTENER ============
    private void startListeningToRiderLocation() {
        try {
            deliveryRef = FirebaseDatabase.getInstance().getReference()
                    .child("deliveries")
                    .child(String.valueOf(orderId))
                    .child("riderLocation");

            locationListener = new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (!snapshot.exists() || mMap == null) return;

                    Double lat = snapshot.child("latitude").getValue(Double.class);
                    Double lng = snapshot.child("longitude").getValue(Double.class);

                    if (lat != null && lng != null && lat != 0 && lng != 0) {
                        LatLng riderPos = new LatLng(lat, lng);

                        // Update marker (cheap — no API call)
                        if (riderMarker != null) {
                            riderMarker.setPosition(riderPos);
                        } else {
                            riderMarker = mMap.addMarker(new MarkerOptions()
                                    .position(riderPos)
                                    .title("Delivery Rider")
                                    .icon(BitmapDescriptorFactory.defaultMarker(
                                            BitmapDescriptorFactory.HUE_BLUE)));
                        }

                        // Throttled + distance-gated route update
                        drawRouteFromRider(riderPos);

                        // Update camera bounds
                        try {
                            LatLngBounds.Builder boundsBuilder =
                                    new LatLngBounds.Builder().include(riderPos);
                            if (customerMarker != null)
                                boundsBuilder.include(customerMarker.getPosition());
                            if (shopMarker != null)
                                boundsBuilder.include(shopMarker.getPosition());
                            mMap.animateCamera(CameraUpdateFactory
                                    .newLatLngBounds(boundsBuilder.build(), 100));
                        } catch (Exception e) {
                            // Ignore
                        }
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                }
            };

            deliveryRef.addValueEventListener(locationListener);
        } catch (Exception e) {
            Toast.makeText(this, "Live tracking unavailable",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void callRider() {
        if (currentOrder != null && currentOrder.getRiderPhone() != null
                && !currentOrder.getRiderPhone().isEmpty()) {
            Intent callIntent = new Intent(Intent.ACTION_DIAL);
            callIntent.setData(Uri.parse("tel:" + currentOrder.getRiderPhone()));
            startActivity(callIntent);
        } else {
            Toast.makeText(this, "Rider not assigned yet",
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (deliveryRef != null && locationListener != null) {
            deliveryRef.removeEventListener(locationListener);
        }
        // Clean up pending throttle callbacks
        if (pendingDirectionsRunnable != null) {
            throttleHandler.removeCallbacks(pendingDirectionsRunnable);
        }
    }
}
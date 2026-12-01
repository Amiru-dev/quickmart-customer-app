package com.sparkflow.quickmart.customer.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.BounceInterpolator;
import android.view.animation.TranslateAnimation;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.gms.common.api.Status;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.widget.Autocomplete;
import com.google.android.libraries.places.widget.AutocompleteActivity;
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.sparkflow.quickmart.customer.R;
import com.sparkflow.quickmart.customer.data.api.ApiClient;
import com.sparkflow.quickmart.customer.data.model.*;
import com.sparkflow.quickmart.customer.data.preferences.PreferenceManager;
import com.sparkflow.quickmart.customer.databinding.ActivityAddressBinding;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddressActivity extends AppCompatActivity {

    private ActivityAddressBinding binding;
    private AddressAdapter adapter;
    private final List<AddressResponse> addresses = new ArrayList<>();
    private long userId;

    private String selectedAddressLine = "";
    private String selectedCity = "";
    private double selectedLat = 0;
    private double selectedLng = 0;

    private BottomSheetDialog currentDialog;
    private TextInputEditText dialogEtAddress;
    private TextInputEditText dialogEtCity;

    private final ActivityResultLauncher<Intent> placesLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Place place = Autocomplete.getPlaceFromIntent(result.getData());

                    selectedAddressLine = place.getAddress() != null ? place.getAddress() : "";
                    if (place.getLatLng() != null) {
                        selectedLat = place.getLatLng().latitude;
                        selectedLng = place.getLatLng().longitude;
                    }

                    if (place.getAddress() != null) {
                        String[] parts = place.getAddress().split(",");
                        if (parts.length >= 2) {
                            selectedCity = parts[parts.length - 2].trim();
                        }
                    }

                    if (dialogEtAddress != null) dialogEtAddress.setText(selectedAddressLine);
                    if (dialogEtCity != null) dialogEtCity.setText(selectedCity);

                } else if (result.getResultCode() == AutocompleteActivity.RESULT_ERROR && result.getData() != null) {
                    Status status = Autocomplete.getStatusFromIntent(result.getData());
                    Toast.makeText(this, "Error: " + status.getStatusMessage(), Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddressBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        userId = PreferenceManager.getInstance().getUserId();

        if (!Places.isInitialized()) {
            try {
                android.content.pm.ApplicationInfo appInfo = getPackageManager()
                        .getApplicationInfo(getPackageName(), android.content.pm.PackageManager.GET_META_DATA);
                String apiKey = appInfo.metaData.getString("com.google.android.geo.API_KEY");
                if (apiKey != null) {
                    Places.initialize(getApplicationContext(), apiKey);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        binding.ivBack.setOnClickListener(v -> onBackPressed());
        binding.ivAdd.setOnClickListener(v -> showAddAddressBottomSheet());

        // Empty state add button
        binding.btnAddFirst.setOnClickListener(v -> showAddAddressBottomSheet());

        adapter = new AddressAdapter(addresses, new AddressAdapter.AddressActionListener() {
            @Override
            public void onDeleteClick(AddressResponse address, int position) {
                confirmDelete(address, position);
            }

            @Override
            public void onAddressClick(AddressResponse address) {
            }
        });

        binding.rvAddresses.setLayoutManager(new LinearLayoutManager(this));
        binding.rvAddresses.setAdapter(adapter);

        loadAddresses();
    }

    private void loadAddresses() {
        if (userId == -1) return;

        binding.progressBar.setVisibility(View.VISIBLE);

        ApiClient.getApiService().getAddresses(userId).enqueue(new Callback<ApiResponse<List<AddressResponse>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<AddressResponse>>> call, Response<ApiResponse<List<AddressResponse>>> response) {
                binding.progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null
                        && response.body().isSuccess() && response.body().getData() != null) {
                    addresses.clear();
                    addresses.addAll(response.body().getData());
                    adapter.notifyDataSetChanged();
                    updateUI();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<AddressResponse>>> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                updateUI();
            }
        });
    }

    private void updateUI() {
        if (addresses.isEmpty()) {
            binding.rvAddresses.setVisibility(View.GONE);
            binding.emptyLayout.setVisibility(View.VISIBLE);
            binding.tvAddressCount.setVisibility(View.GONE);
            animateEmptyState();
        } else {
            binding.rvAddresses.setVisibility(View.VISIBLE);
            binding.emptyLayout.setVisibility(View.GONE);
            binding.tvAddressCount.setVisibility(View.VISIBLE);
            binding.tvAddressCount.setText(addresses.size() + " address" + (addresses.size() != 1 ? "es" : ""));
        }
    }

    private void animateEmptyState() {
        // Fade in
        Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        fadeIn.setDuration(800);
        binding.emptyLayout.startAnimation(fadeIn);

        // Float animation for map illustration
        TranslateAnimation floatAnim = new TranslateAnimation(
                TranslateAnimation.RELATIVE_TO_SELF, 0f,
                TranslateAnimation.RELATIVE_TO_SELF, 0f,
                TranslateAnimation.RELATIVE_TO_SELF, 0f,
                TranslateAnimation.RELATIVE_TO_SELF, -0.05f
        );
        floatAnim.setDuration(1500);
        floatAnim.setRepeatCount(Animation.INFINITE);
        floatAnim.setRepeatMode(Animation.REVERSE);
        floatAnim.setInterpolator(new BounceInterpolator());
        binding.ivEmptyAddress.startAnimation(floatAnim);

        // Scale animation for button
        Animation scaleUp = AnimationUtils.loadAnimation(this, R.anim.scale_up);
        scaleUp.setStartOffset(500);
        binding.btnAddFirst.startAnimation(scaleUp);
    }

    private void showAddAddressBottomSheet() {
        currentDialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_add_address_simple, null);
        currentDialog.setContentView(view);

        TextInputEditText etLabel = view.findViewById(R.id.etLabel);
        dialogEtAddress = view.findViewById(R.id.etAddress);
        dialogEtCity = view.findViewById(R.id.etCity);
        MaterialButton btnSearchPlace = view.findViewById(R.id.btnSearchPlace);
        MaterialButton btnSave = view.findViewById(R.id.btnSave);
        MaterialCheckBox cbDefault = view.findViewById(R.id.cbDefault);

        selectedAddressLine = "";
        selectedCity = "";
        selectedLat = 0;
        selectedLng = 0;

        btnSearchPlace.setOnClickListener(v -> {
            List<Place.Field> fields = Arrays.asList(
                    Place.Field.ID, Place.Field.NAME,
                    Place.Field.ADDRESS, Place.Field.LAT_LNG
            );

            Intent intent = new Autocomplete.IntentBuilder(AutocompleteActivityMode.OVERLAY, fields)
                    .setCountries(Arrays.asList("LK"))
                    .build(this);

            placesLauncher.launch(intent);
        });

        dialogEtAddress.setOnClickListener(v -> btnSearchPlace.performClick());
        dialogEtAddress.setFocusable(false);

        btnSave.setOnClickListener(v -> {
            String label = etLabel.getText() != null ? etLabel.getText().toString().trim() : "Home";
            String addressLine = dialogEtAddress.getText() != null ? dialogEtAddress.getText().toString().trim() : "";
            String city = dialogEtCity.getText() != null ? dialogEtCity.getText().toString().trim() : "";

            if (addressLine.isEmpty()) {
                Toast.makeText(this, "Please search and select an address", Toast.LENGTH_SHORT).show();
                return;
            }

            if (selectedLat == 0 && selectedLng == 0) {
                Toast.makeText(this, "Please search and select address from Google", Toast.LENGTH_SHORT).show();
                return;
            }

            if (label.isEmpty()) label = "Home";

            btnSave.setEnabled(false);
            btnSave.setText("Saving...");

            AddAddressRequest request = new AddAddressRequest(
                    label, addressLine, city, "", selectedLat, selectedLng, cbDefault.isChecked()
            );

            ApiClient.getApiService().addAddress(userId, request).enqueue(new Callback<ApiResponse<AddressResponse>>() {
                @Override
                public void onResponse(Call<ApiResponse<AddressResponse>> call, Response<ApiResponse<AddressResponse>> response) {
                    btnSave.setEnabled(true);
                    btnSave.setText("Save Address");

                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        currentDialog.dismiss();
                        Toast.makeText(AddressActivity.this, "Address added!", Toast.LENGTH_SHORT).show();
                        loadAddresses();
                    } else {
                        Toast.makeText(AddressActivity.this, "Failed to add address", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ApiResponse<AddressResponse>> call, Throwable t) {
                    btnSave.setEnabled(true);
                    btnSave.setText("Save Address");
                    Toast.makeText(AddressActivity.this, "Network error", Toast.LENGTH_SHORT).show();
                }
            });
        });

        currentDialog.show();
    }

    private void confirmDelete(AddressResponse address, int position) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete Address")
                .setMessage("Are you sure you want to delete \"" + address.getLabel() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    ApiClient.getApiService().deleteAddress(address.getId()).enqueue(new Callback<ApiResponse<Void>>() {
                        @Override
                        public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                            if (response.isSuccessful()) {
                                addresses.remove(position);
                                adapter.notifyItemRemoved(position);
                                adapter.notifyItemRangeChanged(position, addresses.size());
                                updateUI();
                                Toast.makeText(AddressActivity.this, "Address deleted", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
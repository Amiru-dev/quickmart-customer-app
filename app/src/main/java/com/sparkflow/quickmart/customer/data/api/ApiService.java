package com.sparkflow.quickmart.customer.data.api;

import com.sparkflow.quickmart.customer.data.model.*;

import java.util.List;
import java.util.Map;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {

    // ==================== AUTH ====================
    @POST("auth/register/customer")
    Call<ApiResponse<AuthResponse>> registerCustomer(@Body RegisterRequest request);

    @POST("auth/verify-otp")
    Call<ApiResponse<AuthResponse>> verifyOtp(@Body VerifyOtpRequest request);

    @GET("auth/check-phone")
    Call<ApiResponse<Map<String, Boolean>>> checkPhone(@Query("phone") String phone);

    // ==================== USER ====================
    @GET("users/{id}")
    Call<ApiResponse<UserResponse>> getUser(@Path("id") long id);

    @PUT("users/{id}")
    Call<ApiResponse<UserResponse>> updateProfile(@Path("id") long id, @Body UpdateProfileRequest request);

    @PUT("users/{userId}/device-token")
    Call<ApiResponse<Void>> updateDeviceToken(@Path("userId") long userId, @Body Map<String, String> body);

    @POST("fcm/update-token")
    Call<GenericResponse> updateFcmToken(@Body FcmTokenRequest request);

    @DELETE("fcm/remove-token/{userId}")
    Call<GenericResponse> removeFcmToken(@Path("userId") long userId);

    // ==================== ADDRESSES ====================
    @POST("users/{userId}/addresses")
    Call<ApiResponse<AddressResponse>> addAddress(@Path("userId") long userId, @Body AddAddressRequest request);

    @GET("users/{userId}/addresses")
    Call<ApiResponse<List<AddressResponse>>> getAddresses(@Path("userId") long userId);

    @PUT("users/addresses/{addressId}")
    Call<ApiResponse<AddressResponse>> updateAddress(@Path("addressId") long addressId, @Body AddAddressRequest request);

    @DELETE("users/addresses/{addressId}")
    Call<ApiResponse<Void>> deleteAddress(@Path("addressId") long addressId);

    // ==================== CATEGORIES ====================
    @GET("categories")
    Call<ApiResponse<List<CategoryResponse>>> getCategories();

    // ==================== PRODUCTS ====================
    @GET("products")
    Call<ApiResponse<List<ProductResponse>>> getAllProducts();

    @GET("products/category/{categoryId}")
    Call<ApiResponse<List<ProductResponse>>> getProductsByCategory(@Path("categoryId") long categoryId);

    @GET("products/featured")
    Call<ApiResponse<List<ProductResponse>>> getFeaturedProducts();

    @GET("products/{id}")
    Call<ApiResponse<ProductResponse>> getProduct(@Path("id") long id, @Query("userId") Long userId);

    @GET("products/search")
    Call<ApiResponse<List<ProductResponse>>> searchProducts(@Query("query") String query);

    @GET("products/barcode/{barcode}")
    Call<ApiResponse<ProductResponse>> getProductByBarcode(@Path("barcode") String barcode);

    // ==================== BANNERS ====================
    @GET("banners")
    Call<ApiResponse<List<BannerResponse>>> getBanners();

    // ==================== CART ====================
    @GET("cart/{userId}")
    Call<ApiResponse<CartResponse>> getCart(@Path("userId") long userId);

    @POST("cart/{userId}")
    Call<ApiResponse<CartResponse>> addToCart(@Path("userId") long userId, @Body AddCartItemRequest request);

    @PUT("cart/{userId}/product/{productId}")
    Call<ApiResponse<CartResponse>> updateCartQuantity(@Path("userId") long userId, @Path("productId") long productId, @Body Map<String, Integer> body);

    @DELETE("cart/{userId}/product/{productId}")
    Call<ApiResponse<CartResponse>> removeFromCart(@Path("userId") long userId, @Path("productId") long productId);

    @DELETE("cart/{userId}/clear")
    Call<ApiResponse<Void>> clearCart(@Path("userId") long userId);

    // ==================== WISHLIST ====================
    @GET("wishlist/{userId}")
    Call<ApiResponse<List<ProductResponse>>> getWishlist(@Path("userId") long userId);

    @POST("wishlist/{userId}/product/{productId}")
    Call<ApiResponse<Void>> addToWishlist(@Path("userId") long userId, @Path("productId") long productId);

    @DELETE("wishlist/{userId}/product/{productId}")
    Call<ApiResponse<Void>> removeFromWishlist(@Path("userId") long userId, @Path("productId") long productId);

    @GET("wishlist/{userId}/check/{productId}")
    Call<ApiResponse<Map<String, Boolean>>> checkWishlist(@Path("userId") long userId, @Path("productId") long productId);

    // ==================== ORDERS ====================
    @POST("orders")
    Call<ApiResponse<OrderResponse>> createOrder(@Body CreateOrderRequest request);

    @GET("orders/{id}")
    Call<ApiResponse<OrderResponse>> getOrder(@Path("id") long id);

    @GET("orders/customer/{customerId}")
    Call<ApiResponse<List<OrderResponse>>> getCustomerOrders(@Path("customerId") long customerId);

    @PUT("orders/{id}/status")
    Call<ApiResponse<OrderResponse>> updateOrderStatus(@Path("id") long id, @Body Map<String, String> body);

    // ==================== PAYMENTS ====================
    @GET("payments/payhere/hash/{orderId}")
    Call<ApiResponse<PayHereHashResponse>> getPayHereHash(@Path("orderId") long orderId);

    // ==================== DELIVERY ====================
    @GET("delivery/calculate")
    Call<ApiResponse<DeliveryChargeResponse>> calculateDeliveryCharge(@Query("latitude") double lat, @Query("longitude") double lng);

    // ==================== PROMO ====================
    @POST("promo/validate")
    Call<ApiResponse<PromoValidationResponse>> validatePromo(@Body ApplyPromoRequest request);

    // ==================== RATINGS ====================
    @POST("ratings/product/{productId}/user/{userId}")
    Call<ApiResponse<Void>> rateProduct(@Path("productId") long productId, @Path("userId") long userId, @Body AddRatingRequest request);

    @POST("ratings/rider/{riderId}/user/{userId}")
    Call<ApiResponse<Void>> rateRider(@Path("riderId") long riderId, @Path("userId") long userId, @Body AddRatingRequest request);

    @GET("ratings/product/{productId}")
    Call<ApiResponse<List<RatingResponse>>> getProductRatings(@Path("productId") long productId);

    // ==================== NOTIFICATIONS ====================
    @GET("notifications/{userId}")
    Call<ApiResponse<List<NotificationResponse>>> getNotifications(@Path("userId") long userId);

    @GET("notifications/{userId}/unread-count")
    Call<ApiResponse<Map<String, Long>>> getUnreadCount(@Path("userId") long userId);

    @PUT("notifications/read/{notificationId}")
    Call<ApiResponse<Void>> markNotificationRead(@Path("notificationId") long notificationId);

    @PUT("notifications/{userId}/read-all")
    Call<ApiResponse<Void>> markAllRead(@Path("userId") long userId);

    // ==================== SETTINGS ====================
    @GET("settings")
    Call<ApiResponse<Map<String, String>>> getSettings();

    // ==================== FILE UPLOAD ====================
    @Multipart
    @POST("upload/profile")
    Call<ApiResponse<Map<String, String>>> uploadProfileImage(@Part MultipartBody.Part file);

    // ==================== Google Directions API ================
    @GET("https://maps.googleapis.com/maps/api/directions/json")
    Call<DirectionsResponse> getDirections(
            @Query("origin") String origin,
            @Query("destination") String destination,
            @Query("key") String apiKey
    );
}
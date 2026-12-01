package com.sparkflow.quickmart.customer.data.api;

import com.sparkflow.quickmart.customer.data.model.DirectionsResponse;

import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.GET;
import retrofit2.http.Query;

public class DirectionsApiClient {

    private static final String BASE_URL = "https://maps.googleapis.com/";
    private static DirectionsApi api;

    public interface DirectionsApi {
        @GET("maps/api/directions/json")
        Call<DirectionsResponse> getDirections(
                @Query("origin") String origin,
                @Query("destination") String destination,
                @Query("mode") String mode,
                @Query("key") String apiKey
        );
    }

    public static DirectionsApi getApi() {
        if (api == null) {
            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
            api = retrofit.create(DirectionsApi.class);
        }
        return api;
    }
}
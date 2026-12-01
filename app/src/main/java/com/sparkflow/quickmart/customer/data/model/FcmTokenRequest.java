// com/sparkflow/quickmart/customer/data/model/FcmTokenRequest.java

package com.sparkflow.quickmart.customer.data.model;

import com.google.gson.annotations.SerializedName;

public class FcmTokenRequest {

    @SerializedName("userId")
    private long userId;

    @SerializedName("token")
    private String token;

    public FcmTokenRequest(long userId, String token) {
        this.userId = userId;
        this.token = token;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}
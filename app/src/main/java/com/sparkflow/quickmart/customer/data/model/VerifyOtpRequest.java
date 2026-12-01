package com.sparkflow.quickmart.customer.data.model;

import com.google.gson.annotations.SerializedName;

public class VerifyOtpRequest {

    private String phone;
    private String firebaseUid;
    private String fcmToken;

    public VerifyOtpRequest(String phone, String firebaseUid, String fcmToken) {
        this.phone = phone;
        this.firebaseUid = firebaseUid;
        this.fcmToken = fcmToken;
    }
}
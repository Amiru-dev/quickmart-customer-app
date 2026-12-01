package com.sparkflow.quickmart.customer.data.preferences;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferenceManager {

    private static final String PREF_NAME = "quickmart_customer_prefs";
    private static PreferenceManager instance;
    private final SharedPreferences prefs;

    public static void init(Context context) {
        if (instance == null) {
            instance = new PreferenceManager(context.getApplicationContext());
        }
    }

    public static PreferenceManager getInstance() {
        return instance;
    }

    private PreferenceManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void setLoggedIn(boolean loggedIn) {
        prefs.edit().putBoolean("is_logged_in", loggedIn).apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean("is_logged_in", false);
    }

    public void setAuthToken(String token) {
        prefs.edit().putString("auth_token", token).apply();
    }

    public String getAuthToken() {
        return prefs.getString("auth_token", null);
    }

    public void setUserId(long userId) {
        prefs.edit().putLong("user_id", userId).apply();
    }

    public long getUserId() {
        return prefs.getLong("user_id", -1);
    }

    public void setUserName(String first, String last) {
        prefs.edit().putString("first_name", first).putString("last_name", last).apply();
    }

    public String getFirstName() {
        return prefs.getString("first_name", "");
    }

    public String getLastName() {
        return prefs.getString("last_name", "");
    }

    public void setPhone(String phone) {
        prefs.edit().putString("phone", phone).apply();
    }

    public String getPhone() {
        return prefs.getString("phone", "");
    }

    public void setProfileImageUrl(String url) {
        prefs.edit().putString("profile_image_url", url).apply();
    }

    public String getProfileImageUrl() {
        return prefs.getString("profile_image_url", "");
    }

    public void setFirstLaunch(boolean first) {
        prefs.edit().putBoolean("first_launch", first).apply();
    }

    public boolean isFirstLaunch() {
        return prefs.getBoolean("first_launch", true);
    }

    public void setDarkMode(boolean dark) {
        prefs.edit().putBoolean("dark_mode", dark).apply();
    }

    public boolean isDarkMode() {
        return prefs.getBoolean("dark_mode", false);
    }

    public void setFcmToken(String token) {
        prefs.edit().putString("fcm_token", token).apply();
    }

    public String getFcmToken() {
        return prefs.getString("fcm_token", "");
    }

    public void setTermsAccepted(boolean accepted) {
        prefs.edit().putBoolean("terms_accepted", accepted).apply();
    }

    public boolean isTermsAccepted() {
        return prefs.getBoolean("terms_accepted", false);
    }

    public void setUserRole(String role) {
        prefs.edit().putString("user_role", role).apply();
    }

    public String getUserRole() {
        return prefs.getString("user_role", "CUSTOMER");
    }

    public void setUserStatus(String status) {
        prefs.edit().putString("user_status", status).apply();
    }

    public String getUserStatus() {
        return prefs.getString("user_status", "ACTIVE");
    }

    public void clear() {
        boolean isFirst = isFirstLaunch();
        boolean terms = isTermsAccepted();
        prefs.edit().clear().apply();
        setFirstLaunch(isFirst);
        setTermsAccepted(terms);
    }

    public void setTokenSentToServer(boolean sent) {
        prefs.edit().putBoolean("token_sent_to_server", sent);
        prefs.edit().apply();
    }

    public boolean isTokenSentToServer() {
        return prefs.getBoolean("token_sent_to_server", false);
    }
}
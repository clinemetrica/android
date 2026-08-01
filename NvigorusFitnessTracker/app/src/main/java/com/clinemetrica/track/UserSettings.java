package com.clinemetrica.track;

import android.annotation.SuppressLint;
import android.content.SharedPreferences;
import androidx.annotation.NonNull;
import android.util.Log;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;


class UserSettings {
    private static final String TAG = "UserSettings";
    private static final String PACKAGE_NAME = "com.clinemetrica.track";
    private final SharedPreferences sharedPreferences;
    final String ENGLISH = "en";
    final String FRENCH = "fr";
    private final String ANDROID = "ANDROID";

    UserSettings(@NonNull SharedPreferences uSharedPreferences) {
        sharedPreferences = uSharedPreferences;
    }

    @SuppressLint("ApplySharedPref")
    void saveDefaultDeviceId(final String deviceId) {
        Log.d(TAG, " saveDefaultDeviceId saveDeviceIdFromSetting " + deviceId);
        if ( deviceId.equals(ANDROID) && !getDefaultDeviceId().equals(ANDROID) ){
            LocalDate localDate = LocalDate.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            sharedPreferences.edit().putString("steps_last_update_date", localDate.format(formatter)).commit();
            Log.d(TAG, "saveDefaultDeviceId saveLastUpdateDate " + localDate.format(formatter));
        }

        sharedPreferences.edit().putString(PACKAGE_NAME +".default_device_id", deviceId).commit();
        Log.d(TAG, " saveDefaultDeviceId EXIT  " + getDefaultDeviceId());
    }

    @SuppressLint("ApplySharedPref")
    void saveLangFromSetting(final String lang) {
        Log.d(TAG, " saveLangFromSetting " + lang);
        sharedPreferences.edit().putString(PACKAGE_NAME +".i18n_language", lang).commit();
        Log.d(TAG, " saveLangFromSetting EXIT getLang " + getLang());
    }


    void setAndroidAsDefaultDeviceIFromSetting() {
        saveDefaultDeviceId(ANDROID);
    }



    String getDefaultDeviceId() {
        return sharedPreferences.getString(PACKAGE_NAME +".default_device_id", "");
    }

    String getDisplayEmail() {
        return sharedPreferences.getString(PACKAGE_NAME +".display_email", "");
    }

    String getDisplayName() {
        return sharedPreferences.getString(PACKAGE_NAME +".display_name", "");
    }


    String getLang() {
        return sharedPreferences.getString(PACKAGE_NAME +".i18n_language", "");
    }



    @SuppressLint("ApplySharedPref")
    void applyDefaultSettings(HashMap<String,String> settings){
        String lang = (settings.containsKey("lang") && valueToStringOrEmpty(settings,"lang").length() == 2) ? settings.get("lang") : "en";
        String device = (settings.containsKey("device") && valueToStringOrEmpty(settings,"device").length() > 1) ? settings.get("device") : "NONE";
        String displayName = (settings.containsKey("display_name") && valueToStringOrEmpty(settings,"display_name").length() > 1) ? settings.get("display_name") : "";
        String displayEmail = (settings.containsKey("display_email") && valueToStringOrEmpty(settings,"display_email").length() > 1) ? settings.get("display_email") : "";
        sharedPreferences.edit().putString(PACKAGE_NAME +".i18n_language", lang).apply();
        saveDefaultDeviceId(Objects.requireNonNull(device));
        sharedPreferences.edit().putString(PACKAGE_NAME +".display_name", displayName).apply();
        sharedPreferences.edit().putString(PACKAGE_NAME +".display_email", displayEmail).apply();
    }

    private String valueToStringOrEmpty(Map<String, ?> map, String key) {
        Object value = map.get(key);
        return value == null ? "" : value.toString();
    }

    @SuppressLint("ApplySharedPref")
    boolean getFirstTime(){
        boolean firstTime = sharedPreferences.getBoolean(PACKAGE_NAME +".first_time_health_connect", true);
        if(firstTime) {
            sharedPreferences.edit().putBoolean(PACKAGE_NAME +".first_time_health_connect", false).commit();
        }
        return firstTime;
    }

    @SuppressLint("ApplySharedPref")
    boolean canShowHealthConnect(){
        boolean showHealthConnect = false;
        int healthConnectSeenCount = sharedPreferences.getInt(PACKAGE_NAME +".health_connect_seen_count", 0);

        if(healthConnectSeenCount < 2) {
            showHealthConnect = true;
        }

        return showHealthConnect;
    }

    @SuppressLint("ApplySharedPref")
    void updateHealthConnectCount(){
        int healthConnectSeenCount = sharedPreferences.getInt(PACKAGE_NAME +".health_connect_seen_count", 0);
        ++healthConnectSeenCount;
        sharedPreferences.edit().putInt(PACKAGE_NAME + ".health_connect_seen_count", healthConnectSeenCount).commit();
    }



}

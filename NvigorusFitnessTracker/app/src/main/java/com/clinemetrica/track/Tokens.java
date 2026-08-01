package com.clinemetrica.track;


import androidx.annotation.NonNull;
import android.content.SharedPreferences;
import android.util.Log;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Date;


class Tokens {
    private final SharedPreferences sharedPreferences;
    public enum TokenConstants {
        authToken("AUTH-TOKEN"),
        authSessionToken("AUTH-SESSION-TOKEN");
        private final String value;
        public String getValue() { return this.value;    }
        TokenConstants(String value){ this.value = value; }
    }

    Tokens(@NonNull SharedPreferences preferences) {
        sharedPreferences = preferences;
    }

    void saveAuthToken(String value) {
        sharedPreferences.edit().putString(TokenConstants.authToken.getValue(), value).apply();
    }

    void saveAuthSessionToken(String value) {
        sharedPreferences.edit().putString(TokenConstants.authSessionToken.getValue(), value).apply();
    }


    private String getAuthToken() {
        return sharedPreferences.getString(TokenConstants.authToken.getValue(), "");
    }

    private String getAuthSessionToken() {
        return sharedPreferences.getString( TokenConstants.authSessionToken.getValue(), "");
    }

    boolean hasAuthToken() {
        return getAuthToken().length() > 0;
    }

    void deleteToken(String key) {
        sharedPreferences.edit().remove(key).apply();
    }


    String getTokenParameters() {
        String token;
        String authToken = getAuthToken();
        String authSessionToken = getAuthSessionToken();
        String hextime = Long.toHexString((new Date()).getTime() / 1000);
        String tokenString = authSessionToken + authToken + hextime;
        String shaHex = stringToHex(tokenString);
        token = authToken + "." + shaHex + "." + hextime;
        return token;
    }

    private static String stringToHex(String tokenString) {
        String hexAsString = "";
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(tokenString.getBytes(StandardCharsets.UTF_8));

            StringBuilder hexString = new StringBuilder();
            for (byte aHash : hash) {
                String hex = Integer.toHexString(0xff & aHash);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            hexAsString = hexString.toString();

        } catch (NoSuchAlgorithmException e1) {
            Log.d("TOKENS", "NoSuchAlgorithmException");
        }
        return hexAsString;
    }
}

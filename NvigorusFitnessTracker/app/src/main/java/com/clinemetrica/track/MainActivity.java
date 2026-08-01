package com.clinemetrica.track;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;


import org.json.JSONObject;
import java.util.Locale;


public class MainActivity extends BaseActivity {
    private static final String tag = "MainActivity";
    static final String ANDROID = "ANDROID";
    static final String NONE = "NONE";
    private Tokens tokens;
    private UserSettings userSettings;
    private Comm comm;
    private boolean hasConnection = true;
    private boolean defaultSettingsSuccess = false;
    private TextView noConnection;



    public enum UrlConstants {

        utoken("/pages/apps/gettokens.php"),
        usync("/pages/apps/sync.php"),
        uweb("/trackers/summary"),
        usettings("/users/settings"),
        uDeviceSettings("/users/devices"),
        uSubscribeDevice("/users/subscribeDevice"),
        uConsentPage("/docs/legal/privacy_policy_en.html");

        private final String value;
        public String getValue() {
            return BuildConfig.APP_URL + this.value;
        }

        UrlConstants(String value){ this.value = value; }


    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);
        SharedPreferences sharedPreferences = this.getApplicationContext().getSharedPreferences("com.clinemetrica.track", Context.MODE_PRIVATE);
        tokens = new Tokens(sharedPreferences);
        userSettings = new UserSettings(sharedPreferences);
        comm = new Comm(this, tokens);
        Button navigationRefreshButton = findViewById(R.id.navigationRefreshButton);
        noConnection = findViewById(R.id.noConnection);
        navigationRefreshButton.setOnClickListener(v -> routing());
        localize(userSettings.getLang());
        hasConnection=connected();
        Log.d(tag,"hasConnection " + hasConnection);
        Log.d(tag, "tokens.hasAuthToken " + tokens.hasAuthToken());
        Log.d(tag, "onCreate hasConnection " + hasConnection);

        if(hasConnection){
            if (tokens.hasAuthToken()) {
                Log.d(tag, "tokens.hasAuthToken");
                loginSuccess();
            } else {
                Log.d(tag, "NO tokens.hasAuthToken");
                doLogin();
            }
        }
    }

    private boolean connected(){
        ConnectivityManager connectivityManager=(ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        Network nw = connectivityManager.getActiveNetwork();
        if (nw == null) return false;
        NetworkCapabilities actNw = connectivityManager.getNetworkCapabilities(nw);
        return actNw != null && (actNw.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) || actNw.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) || actNw.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) );
    }

    private void loginSuccess(){
        Log.d(tag, "loginSuccess enter");
        applyDefaultSettings(success -> {
            if (success) {
                Log.d(tag, "applyDefaultSettings SUCCESS");
                Log.d(tag, "calling routing");
                defaultSettingsSuccess=true;
                routing();
            } else {
                // failed login
                deleteAuthTokens();
                doLogin();
            }
        });
    }


    private void localize(String lang){
        Context context = this.getApplicationContext();
        Configuration configuration = context.getResources().getConfiguration();
        configuration.setLocale(new Locale(lang));
        Resources newRes = context.createConfigurationContext(configuration).getResources();
        noConnection.setText(newRes.getString(R.string.NO_INTERNET_CONNECTION));
    }


    private void deleteAuthTokens(){
        Log.d(tag, "DELETE tokens.");
        tokens.deleteToken("AUTH-TOKEN");
        tokens.deleteToken("AUTH-SESSION-TOKEN");
    }


    private void doLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        loginActivityResultLauncher.launch(intent);
    }

    private void applyDefaultSettings(VolleySuccessCallback callback) {
        Log.d(tag, "applyDefaultSettings");
        comm.jsonGet(UrlConstants.usettings.getValue(), new JSONObject(), settings -> {
                    if (!settings.isEmpty()) {
                        Log.d(tag, "applyDefaultSettings:SUCCESS " + settings);
                        userSettings.applyDefaultSettings(settings);
                        callback.onSuccessResponse(true);
                    }
                    else{
                        Log.d(tag, "applyDefaultSettings ERROR: " );
                        callback.onSuccessResponse(false);
                    }
                }
        );
    }

    private void loadWebView(){
        Log.d(tag, "loadWebView ENTER");
        if(hasConnection) {
            Intent intent = new Intent(this, WebViewActivity.class);
            webviewActivityResultLauncher.launch(intent);
        }
    }


    private void routing(){
        Log.d(tag, "routing ENTER " + userSettings.getDefaultDeviceId());
        if(hasConnection) {
            Log.d(tag, "routing hasConnection");
            if (userSettings.getFirstTime()) {
                Log.d(tag, "routing first time");
                Intent intent = new Intent(this, PromptWelcomeActivity.class);
                intent.putExtra("lang", userSettings.getLang());
                welcomeActivityResultLauncher.launch(intent);
            } else {
                Log.d(tag, "routing load web view");
                loadWebView();
            }
            // temporarily remove the background update
            //scheduleSyncJobService(userSettings.getDefaultDeviceId().equals(ANDROID));
        }
    }


    @Override
    void onConnectionLost() {
        Log.d(tag,"onConnectionLost Enter: " + hasConnection);
        hasConnection = false;
        setNoConnectionVisibility(View.VISIBLE);
    }

    @Override
    void onConnectionFound() {
        Log.d(tag,"onConnectionFound Enter  hasConnection: " + hasConnection);
        if(!hasConnection) {
            hasConnection = true;
            setNoConnectionVisibility(View.INVISIBLE);

            if (!tokens.hasAuthToken()) {
                Log.d(tag, "onConnectionFound NO tokens.hasAuthToken");
                doLogin();
            } else {
                Log.d(tag, "onConnectionFound tokens.hasAuthToken");
                Log.d(tag, "onConnectionFound calling applyDefaultSettings");
                if (defaultSettingsSuccess) {
                    routing();
                } else {
                    loginSuccess();
                }
            }
        }
    }

    private void setNoConnectionVisibility(int state){
        noConnection.setVisibility(state);
    }

    private void scheduleSyncJobService(boolean scheduleTask){
        SyncWorkManagerUtility syncWorkManagerUtility = new SyncWorkManagerUtility(this);
        if ( scheduleTask  ) {
            syncWorkManagerUtility.scheduleJob();
        }
        else {
            syncWorkManagerUtility.cancelJob();
        }
    }




    // callbacks for ActivityResultLauncher

    ActivityResultLauncher<Intent> welcomeActivityResultLauncher  = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                Log.d(tag,"PROMPT_WELCOME_ACTIVITY_REQUEST_CODE RETURN FROM ACTIVITY" + result.getResultCode());
                if (result.getResultCode() == Activity.RESULT_OK) {
                    Intent data = result.getData();
                    if(data != null){
                        Log.d(tag, "PROMPT_WELCOME_ACTIVITY_REQUEST_CODE " + data.getIntExtra("BUTTON_VALUE", -1));
                        boolean skip = data.getIntExtra("BUTTON_VALUE", 0) == PromptWelcomeActivity.DEFAULT_DEVICE_NO;
                        String defaultDeviceId = userSettings.getDefaultDeviceId();
                        String newDeviceId = skip ? defaultDeviceId : ANDROID;
                        Log.d(tag,"PROMPT_WELCOME_ACTIVITY_REQUEST_CODE \nnewDeviceId " + newDeviceId + "\ndefaultDeviceId " + defaultDeviceId +"\nskip " + skip) ;
                        if (skip && defaultDeviceId.equals(ANDROID)) {
                            comm.post(UrlConstants.uSubscribeDevice.getValue() + "?device_id=" + NONE, null, success -> {
                                userSettings.saveDefaultDeviceId(NONE);
                                loadWebView();
                            });
                        } else if (newDeviceId.equals(defaultDeviceId)) {
                            if (newDeviceId.equals(ANDROID)) {
                                routing();
                            } else {
                                loadWebView();
                            }

                        } else {
                            comm.post(UrlConstants.uSubscribeDevice.getValue() + "?device_id=" + ANDROID, null, success -> {
                                userSettings.saveDefaultDeviceId(ANDROID);
                                routing();
                            });
                        }
                    }
                }
            });

    ActivityResultLauncher<Intent> webviewActivityResultLauncher  = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    Intent data = result.getData();
                    if(data != null) {
                        Log.d(tag, "SIGN_OUT " + data.getBooleanExtra("SIGN_OUT", false));
                        if (data.getBooleanExtra("SIGN_OUT", false)) {
                            Log.d(tag, "signOut");
                            deleteAuthTokens();
                            doLogin();
                        }
                    }
                }
            });

    ActivityResultLauncher<Intent> loginActivityResultLauncher  = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    // There are no request codes
                    //Intent data = result.getData();
                    routing();
                }
            });

}


// adb shell dumpsys activity activities
// adb shell dumpsys jobscheduler
// adb shell dumpsys jobscheduler | grep SyncWorkManagerService
// adb shell cmd jobscheduler run -f com.clinemetrica.track.SyncWorkManagerService 1
// adb shell dumpsys jobscheduler | grep -C 5 SyncWorkManagerService
// adb shell dumpsys jobscheduler | grep -B 10 "Pending queue"
// adb shell cmd jobscheduler run -f SyncWorkManagerService 500
// adb shell dumpsys jobscheduler | grep -C 5 adb shell cmd jobscheduler run -f com.clinemetrica.track.SyncWorkManagerService
// keytool -changealias -alias "current_alias" -destalias "new_alias" -keystore keystore_name
// keytool -exportcert -list -v \ -alias clinemetricaKey -keystore C:/Users/Emil/AndroidKeyStoreSafe/clinemetrica_keys.jks
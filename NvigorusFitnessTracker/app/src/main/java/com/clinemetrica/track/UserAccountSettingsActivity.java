package com.clinemetrica.track;



import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.health.connect.HealthConnectManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;


import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import java.util.Locale;

public class UserAccountSettingsActivity extends BaseActivity {
    private static final String TAG = "UserAccountSettingsActivity";
    private UserSettings userSettings;
    private Comm comm;

    private TextView done;
    private TextView activityTracker;
    private TextView languageEnglish;
    private TextView languageFrench;
    private TextView signOut;
    private TextView settingsLabel;
    private TextView activityTrackerLabel;
    private TextView displayName;
    private TextView displayEmail;
    private TextView settingsOpenHealthConnect;

    private boolean refreshFlag = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.d(TAG,"onCreate");
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_account_settings);


        SharedPreferences sharedPreferences = this.getApplicationContext().getSharedPreferences("com.clinemetrica.track", Context.MODE_PRIVATE);
        userSettings = new UserSettings(sharedPreferences);

        comm = new Comm(this, new Tokens(sharedPreferences));

        settingsLabel =  findViewById(R.id.settingsLabel);
        activityTrackerLabel =  findViewById(R.id.settingsActivityTrackerLabel);
        done = findViewById(R.id.settingsDone);
        activityTracker = findViewById(R.id.settingsActivityTracker);
        languageEnglish = findViewById(R.id.settingsLanguageEnglish);
        languageFrench =  findViewById(R.id.settingsLanguageFrench);
        signOut =  findViewById(R.id.settingsSignOut);
        displayName =  findViewById(R.id.settingsDisplayName);
        displayEmail =  findViewById(R.id.settingsDisplayEmail);
        settingsOpenHealthConnect =  findViewById(R.id.settingsOpenHealthConnect);
        done.setOnClickListener(v -> {
            Log.d(TAG," done.setOnClickListener");
            Intent intent = new Intent();
            setResult(RESULT_OK, intent);
            intent.putExtra("REFRESH",refreshFlag);
            finish();
            overridePendingTransition(0, 0);
        });

        activityTracker.setOnClickListener(v -> {
            Log.d(TAG," activityTracker.setOnClickListener");
            loadDeviceSettings(v);
        });

        languageEnglish.setOnClickListener(v -> {
            Log.d(TAG," languageEnglish.setOnClickListener");
            saveLanguage(userSettings.ENGLISH);
        });

        languageFrench.setOnClickListener(v -> {
            Log.d(TAG," languageFrench.setOnClickListener");
            saveLanguage(userSettings.FRENCH);
        });

        signOut.setOnClickListener(v -> {
            Log.d(TAG," signOut.setOnClickListener");
            Intent intent = new Intent();
            setResult(RESULT_OK, intent);
            intent.putExtra("SIGN_OUT",true);
            finish();
            overridePendingTransition(0, 0);
        });

        settingsOpenHealthConnect.setOnClickListener(v -> {
            Log.d(TAG," settingsOpenHealthConnect.setOnClickListener");
            HealthConnectActions healthConnectActions = new HealthConnectActions(this);
            healthConnectActions.openSettings();
        });

        
        
        localize();
    }


    private void localize() {
        Log.d(TAG," localize");
        String lang = userSettings.getLang();
        Context context = this.getApplicationContext();
        Configuration configuration = context.getResources().getConfiguration();
        configuration.setLocale(new Locale(lang));
        Resources newRes = context.createConfigurationContext(configuration).getResources();


        languageEnglish.setText(newRes.getString(R.string.SETTINGS_SIGN_ENGLISH));
        languageFrench.setText(newRes.getString(R.string.SETTINGS_SIGN_FRENCH));
        settingsLabel.setText(newRes.getString(R.string.SETTINGS_TITLE));
        done.setText(newRes.getString(R.string.SETTINGS_DONE));
        activityTrackerLabel.setText(newRes.getString(R.string.SETTINGS_TRACKER));
        signOut.setText(newRes.getString(R.string.SETTINGS_SIGN_OUT));
        settingsOpenHealthConnect.setText(newRes.getString(R.string.HEALTH_CONNECT_SETTINGS_OPEN));


        Log.d(TAG,"lang " + lang);

        languageEnglish.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0,  0);
        languageFrench.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0,  0);
        if(lang.equals(userSettings.ENGLISH)){
            Log.d(TAG,"ENGLISH DRAWABLE ");
            languageEnglish.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_checkmark_green,  0);
        }
        else if(lang.equals(userSettings.FRENCH)){
            Log.d(TAG,"FRENCH DRAWABLE ");
            languageFrench.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_checkmark_green,  0);
        }

        displayName.setText( userSettings.getDisplayName() );
        displayEmail.setText( userSettings.getDisplayEmail() );
        activityTracker.setText( userSettings.getDefaultDeviceId() );
    }


    private void saveLanguage(String lang){
        comm.post(MainActivity.UrlConstants.usettings.getValue() + "?"+ "action=save&language=" + lang, null, success ->{
            refreshFlag=true;
            userSettings.saveLangFromSetting(lang);
            localize();
        });
    }


    private void loadDeviceSettings (@SuppressWarnings("UnusedParameters")View ignored ){
        Intent intent = new Intent(this, DeviceSettingsActivity.class);
        deviceSettingsActivityResultLauncher.launch(intent);
    }


    ActivityResultLauncher<Intent> deviceSettingsActivityResultLauncher  = registerForActivityResult(
        new ActivityResultContracts.StartActivityForResult(),
        result -> {
            if (result.getResultCode() == Activity.RESULT_OK) {
                activityTracker.setText( userSettings.getDefaultDeviceId() );
            }
        });
}



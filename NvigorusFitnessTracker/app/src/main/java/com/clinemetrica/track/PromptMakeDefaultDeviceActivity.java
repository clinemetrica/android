package com.clinemetrica.track;

import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.util.Log;

import java.util.Locale;

public class PromptMakeDefaultDeviceActivity extends BaseActivity {
    private static final String TAG = "PromptMakeDefaultDeviceActivity";
    private Button yesButton;
    private Button noButton;
    private TextView heading;
    private TextView prompt;
    private TextView footer;
    private static final int DEFAULT_DEVICE_NO = 0;
    static final int DEFAULT_DEVICE_YES = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_prompt_make_default_device);


        heading=findViewById(R.id.activity_tracker_authorize_title);
        yesButton=findViewById(R.id.health_access_allow_button);
        noButton=findViewById(R.id.health_access_dont_allow_button);
        prompt=findViewById(R.id.activity_tracker_authorize_prompt);
        footer=findViewById(R.id.activity_tracker_authorize_text);

        yesButton.setOnClickListener(v -> didTapDefaultDeviceYes());
        noButton.setOnClickListener(v -> didTapDefaultDeviceNo());

        Bundle extras = getIntent().getExtras();
        String lang = (extras != null)? extras.getString("lang", "en") : "en";
        localize(lang);
    }

    private void localize(String lang){
        Context context = this.getApplicationContext();
        Configuration configuration = context.getResources().getConfiguration();
        configuration.setLocale(new Locale(lang));
        Resources newRes = context.createConfigurationContext(configuration).getResources();

        heading.setText(newRes.getString(R.string.ACTIVITY_TRACKER_AUTHORIZE_TITLE));
        prompt.setText(newRes.getString(R.string.ACTIVITY_TRACKER_AUTHORIZE_PROMPT));
        footer.setText(newRes.getString(R.string.ACTIVITY_TRACKER_AUTHORIZE_NOTE));
        yesButton.setText(newRes.getString(R.string.ACTIVITY_TRACKER_AUTHORIZE_YES));
        noButton.setText(newRes.getString(R.string.ACTIVITY_TRACKER_AUTHORIZE_NO));
    }


    private void didTapDefaultDeviceYes(){
        Log.d(TAG,"didTapDefaultDeviceYes");
        close(DEFAULT_DEVICE_YES);
    }

    private void didTapDefaultDeviceNo(){
        Log.d(TAG,"didTapDefaultDeviceNo");
        close(DEFAULT_DEVICE_NO);
    }

    private void close(int buttonValue){
        Intent intent = new Intent();
        setResult(RESULT_OK, intent);
        intent.putExtra("BUTTON_VALUE", buttonValue);
        finish();
        overridePendingTransition(0, 0);
    }

}

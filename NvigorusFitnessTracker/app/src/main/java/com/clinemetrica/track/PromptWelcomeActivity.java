package com.clinemetrica.track;

import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.util.Log;

import java.util.Locale;

public class PromptWelcomeActivity extends BaseActivity {
    private static final String TAG = "PromptWelcomeActivity";
    private Button yesButton;
    private Button noButton;
    private TextView heading;
    private TextView prompt;
    private TextView footer;
    private TextView info1;
    private TextView info2;

    static final int DEFAULT_DEVICE_NO = 0;
    static final int DEFAULT_DEVICE_YES = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_prompt_welcome);

        yesButton=findViewById(R.id.welcome_yes);
        noButton=findViewById(R.id.welcome_no);
        heading=findViewById(R.id.welcome_title);
        prompt=findViewById(R.id.welcome_prompt);
        footer=findViewById(R.id.welcome_note);
        info1=findViewById(R.id.welcome_info1);
        info2=findViewById(R.id.welcome_info2);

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

        yesButton.setText(newRes.getString(R.string.SPLASH_YES));
        noButton.setText(newRes.getString(R.string.SPLASH_NO));
        heading.setText(newRes.getString(R.string.SPLASH_HEADING));
        info1.setText(newRes.getString(R.string.SPLASH_INFO1));
        info2.setText(newRes.getString(R.string.SPLASH_INFO2));
        prompt.setText(newRes.getString(R.string.SPLASH_PROMPT));
        footer.setText(newRes.getString(R.string.SPLASH_NOTE));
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

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0);
        } else {
            overridePendingTransition(0, 0);
        }

    }

}

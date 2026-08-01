package com.clinemetrica.track;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.os.Bundle;
import android.util.Base64;
import android.util.DisplayMetrics;
import android.view.KeyEvent;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.TextView;
import android.util.Log;
import androidx.activity.OnBackPressedCallback;
import java.util.HashMap;

public class DeviceSettingsActivity extends BaseActivity {
    private static final String tag = "DeviceSettingsActivity";
    private WebView webView;
    private UserSettings userSettings;
    private Tokens tokens;


    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.d(tag,"onCreate");
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_device_settings);

        SharedPreferences sharedPreferences = this.getApplicationContext().getSharedPreferences("com.clinemetrica.track", Context.MODE_PRIVATE);
        tokens = new Tokens(sharedPreferences);
        userSettings = new UserSettings(sharedPreferences);

        webView = findViewById(R.id.deviceSettingsView);
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setCacheMode(WebSettings.LOAD_NO_CACHE);
        webSettings.setSupportZoom(true);
        webSettings.setBuiltInZoomControls(true);
        webSettings.setDisplayZoomControls(false);

        webView.addJavascriptInterface(new WebAppInterface(this), "android");
        webView.setWebViewClient(new WebViewClient(){
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);

                Log.d(tag,String.valueOf(webView.getProgress()));
                if (webView.getProgress() == 100) {
                    Log.d(tag,"getProgress == 100");
                }
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                Log.d(tag,"onReceivedError " + error.toString());
            }
        });
        webView.setWebChromeClient(new WebChromeClient());

        TextView settingsBack =  findViewById(R.id.settingsBack);
        settingsBack.setOnClickListener(v -> {
            Log.d(tag," done.setOnClickListener");
            Intent intent = new Intent();
            setResult(RESULT_OK, intent);
            finish();
            overridePendingTransition(0, 0);
        });

        OnBackPressedCallback onBackPressedCallback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if(webView.canGoBack()) {
                    webView.goBack();
                }
                else{
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        };
        getOnBackPressedDispatcher().addCallback(this,onBackPressedCallback);


        loadWebPage();
    }


    private void loadWebPage(){
        String token = tokens.getTokenParameters();
        if (token.isEmpty()){
            Log.d(tag,"There was an error in WebViewController with token");
            finish();
            return;
        }

        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        int width_px = Resources.getSystem().getDisplayMetrics().widthPixels;
        int height_px =Resources.getSystem().getDisplayMetrics().heightPixels;
        int pixeldpi = Resources.getSystem().getDisplayMetrics().densityDpi;
        int width = (width_px/pixeldpi)*160;
        int height = (height_px/pixeldpi)*160;

        //webView.clearCache(true);
        HashMap<String, String> headers = new HashMap<>();
        headers.put("X-TOKEN-DEVICE-ID", "android");
        headers.put("AWT", Base64.encodeToString(token.getBytes(), Base64.NO_WRAP));
        webView.loadUrl(MainActivity.UrlConstants.uDeviceSettings.getValue() + "?app=android&viewport_w=" + width + "&viewport_h=" + height, headers);
    }


    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if ((keyCode == KeyEvent.KEYCODE_BACK) && this.webView.canGoBack()) {
            webView.goBack();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }



    class WebAppInterface {
        final Context mContext;

        /** Instantiate the interface and set the context */
        WebAppInterface(Context c) {
            mContext = c;
        }


        @JavascriptInterface
        public void postMessage(String deviceId) {
            Log.d(tag,"WebAppInterface Javascript interface " + deviceId);
            userSettings.saveDefaultDeviceId( deviceId );
        }
    }


}




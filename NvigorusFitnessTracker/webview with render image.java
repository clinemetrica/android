package com.clinemetrica.track;

import static androidx.core.content.ContentProviderCompat.requireContext;

import android.Manifest;
import android.annotation.SuppressLint;


import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.annotation.NonNull;
import android.app.Activity;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;


import com.google.android.material.bottomnavigation.BottomNavigationView;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;

import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;


public class WebViewActivity extends BaseActivity {
    private static final String TAG = "WebViewActivity";
    private WebView webView;
    private Tokens tokens;
    private SharedPreferences sharedPreferences;
    private UserSettings userSettings;
    private static final String ANDROID = "ANDROID";

    private boolean isVisible = false;

    private String mCM;
    private ValueCallback<Uri[]> mUMA;
    private final static int REQUEST_CODE_FILE_UPLOAD = 10;


    private HealthConnectActions healthConnectActions;

    boolean callSyncOnCreate = true;
    HealthConnectHelper healthConnectHelper;

Uri FilePathUri;
int Image_Request_Code = 7;
private ActivityResultLauncher<String> imagePickerLauncher;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.d(TAG, "onCreate");
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_web_view);
        sharedPreferences = this.getApplicationContext().getSharedPreferences("com.clinemetrica.track", Context.MODE_PRIVATE);
        userSettings = new UserSettings(sharedPreferences);
        healthConnectActions = new HealthConnectActions(this);
        healthConnectHelper = new HealthConnectHelper(this.getApplicationContext());

        tokens = new Tokens(sharedPreferences);
        webView = findViewById(R.id.webView);
        webView.setVerticalScrollBarEnabled(true);
        webView.setScrollBarStyle(WebView.SCROLLBARS_OUTSIDE_OVERLAY);
        webView.setScrollbarFadingEnabled(false);
        webView.setLayerType(View.LAYER_TYPE_HARDWARE, null);

        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setCacheMode(WebSettings.LOAD_NO_CACHE);
        webSettings.setSupportZoom(true);
        webSettings.setBuiltInZoomControls(true);
        webSettings.setDisplayZoomControls(false);
        webSettings.setMixedContentMode(0);

        if (0 != (getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE)) {
            WebView.setWebContentsDebuggingEnabled(true);
        }


        webView.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                //Log.d(TAG,request.getUrl().toString());
                return super.shouldInterceptRequest(view, request);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                Log.d(TAG, "onPageFinished " + url);
                super.onPageFinished(view, url);

                Log.d(TAG, String.valueOf(webView.getProgress()));
                if (webView.getProgress() == 100) {
                    Log.d(TAG, "getProgress == 100");
                    Log.d(TAG, url);
                    if (!url.contains(MainActivity.UrlConstants.uweb.getValue())) {
                        Log.d(TAG, url);
                        Log.d(TAG, MainActivity.UrlConstants.uweb.getValue());
                        Log.d(TAG, "URL DOES NOT MATCH");
                    }
                }
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                final Uri url = request.getUrl();
                Log.d(TAG, "shouldOverrideUrlLoading " + url);
                return false;
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                Log.d(TAG, "onReceivedError " + error.toString());
            }
        });

        BottomNavigationView bottomNavigationView = findViewById(R.id.navigation);
        setCheckable(bottomNavigationView);
        bottomNavigationView.setItemIconTintList(null);
        bottomNavigationView.setOnItemSelectedListener
                (item -> {
                    int id = item.getItemId();
                    if (id == R.id.action_home) {
                        didTapHomeButton();
                    } else if (id == R.id.action_sync) {
                        didTapSyncNowButton();
                    } else if (id == R.id.action_settings) {
                        didTapSettingsButton();
                    }

                    return true;
                });


        OnBackPressedCallback onBackPressedCallback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack();
                } else {
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        };
        getOnBackPressedDispatcher().addCallback(this, onBackPressedCallback);

        // Registers a photo picker activity launcher in single-select mode.
        // https://android-developers.googleblog.com/2023/08/choosing-right-storage-experience.html
        // https://stackoverflow.com/questions/76285895/android-webview-handling-input-type-file-file-explorer-and-camera-separate

        ActivityResultLauncher<PickVisualMediaRequest> pickMedia =
                registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                    // Callback is invoked after the user selects a media item or closes the photo picker.
                    // Uri: content://media/picker/0/com.android.providers.media.photopicker/media/1000000029
                    // newUri: /sdcard/.transforms/synthetic/picker/0/com.android.providers.media.photopicker/media/1000000030.jpg
                    String newUri = getPathFromURI(uri);
                    Uri fileUrI = Uri.parse(newUri);
                    Bitmap bitmap = null;
                    String imageBase64 = "";
                    final String encoded;

                    try {
                        ImageDecoder.Source source = ImageDecoder
                                .createSource(getContentResolver(),uri);
                        bitmap = ImageDecoder.decodeBitmap(source);

                        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream);
                        byte[] byteArray = byteArrayOutputStream.toByteArray();
                        //imageBase64 = "data:image/jpeg;base64," + Base64.encodeToString(byteArray, Base64.DEFAULT);
                        imageBase64 = Base64.encodeToString(byteArray, Base64.DEFAULT);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }



                    try {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            encoded = URLEncoder.encode(imageBase64, StandardCharsets.UTF_8) ;

Log.d("", "imageBase64");
Log.d("", imageBase64.substring(0, 50));
Log.d("", imageBase64.substring(imageBase64.length() - 50));


/*
android shows
/9j/4AAQSkZJRgABAQAAAQABAAD/4gHYSUNDX1BST0ZJTEUAAQ
AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA/9k=

webview gets
old
%2f9j%2f4AA... zj
/9j/4aa... aaq
/9k=


%2F9
F9k%3D
*/

                       // runOnUiThread(new Runnable() {
                         //   public void run() {
                           //     webView.evaluateJavascript("mytest('" + encoded + "');", null);
                            //}
                        //});

                        webView.evaluateJavascript("mytest(\"" + encoded + "\");", null);


                        //webView.evaluateJavascript("document.querySelector('.picture').src = '" + encoded + "';", null);
                        //webView.evaluateJavascript("mytest('" + encoded + "');", null);
                        //webView.evaluateJavascript("document.getElementById('msg_33449').innerHTML = '" + encoded + "';", null);
                        //webView.evaluateJavascript("alert(document.getElementById('msg_33449').innerHTML);", null);
                        //webView.evaluateJavascript("document.getElementById('msg_33449').innerHTML = '" + encoded +"';", null);

                        //webView.evaluateJavascript("document.querySelector('.picture').src = '" + encoded + "';", null);
                        //webView.evaluateJavascript("document.querySelector('.picture').src = ${encoded};", null);
                        //webView.evaluateJavascript("document.getElementById('challenge_wall').style.backgroundImage = '" + encoded + "';", null);

                        //mUMA.onReceiveValue(encoded);
                        //mUMA = null;
                        }
                    } catch(Exception ex) {
                        Log.d("PhotoPicker", String.valueOf(ex));
                    }

                    // String bitmapPath = Save("myimage",bitmap);
                    //Uri[] results = new Uri[]{Uri.parse(bitmapPath)};
                    //String newUri = getPathFromURI(uri);
                    //String newUri = getRealPathFromURI(uri);

                    //Log.i(TAG, "uri: " + uri);
                   // Log.i(TAG, "newUri: " + newUri);
                    //Log.i(TAG, "bitmapPath: " + bitmapPath);
                   // Uri[] results = new Uri[]{Uri.parse(newUri)};
                    //mUMA.onReceiveValue(results);
                    //mUMA = null;


                    /*
                    if (uri != null) {
                        Log.d("PhotoPicker", "Selected URI: " + uri);


                        String dataString = uri.toString();
                        Uri[] results = new Uri[]{Uri.parse(dataString)};
Log.d("PhotoPicker", "dataString: " + dataString);
Log.d("PhotoPicker", "results: " + Arrays.toString(results));
                        mUMA.onReceiveValue(results);
                        mUMA = null;

                    } else {
                        Log.d("PhotoPicker", "No media selected");
                    }
                     */
                });


        webView.setWebChromeClient(new WebChromeClient() {
            public boolean onShowFileChooser(WebView webView, ValueCallback<Uri[]> filePathCallback, FileChooserParams fileChooserParams) {
                Log.d("PhotoPicker", "onShowFileChooser");



                // Launch the photo picker and let the user choose only images.
                pickMedia.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build());

                return true;
            }
        });



/*
        webView.setWebChromeClient(new WebChromeClient(){
            @SuppressLint("InlinedApi")
            public boolean onShowFileChooser(WebView webView, ValueCallback<Uri[]> filePathCallback, FileChooserParams fileChooserParams) {
                if (file_permission()) {
                    String[] perms = {Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.CAMERA};

                    //checking for storage permission to write images for upload
                    if (ContextCompat.checkSelfPermission(WebViewActivity.this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED && ContextCompat.checkSelfPermission(WebViewActivity.this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                        ActivityCompat.requestPermissions(WebViewActivity.this, perms, REQUEST_CODE_FILE_UPLOAD);

                        //checking for WRITE_EXTERNAL_STORAGE permission
                    } else if (ContextCompat.checkSelfPermission(WebViewActivity.this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                        ActivityCompat.requestPermissions(WebViewActivity.this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE}, REQUEST_CODE_FILE_UPLOAD);

                        //checking for CAMERA permissions
                    } else if (ContextCompat.checkSelfPermission(WebViewActivity.this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                        ActivityCompat.requestPermissions(WebViewActivity.this, new String[]{Manifest.permission.CAMERA}, REQUEST_CODE_FILE_UPLOAD);
                    }
                    if (mUMA != null) {
                        mUMA.onReceiveValue(null);
                    }
                    mUMA = filePathCallback;
                    Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                    if (takePictureIntent.resolveActivity(WebViewActivity.this.getPackageManager()) != null) {
                        File photoFile = null;
                        try {
                            photoFile = createImageFile();
                            takePictureIntent.putExtra("PhotoPath", mCM);
                        } catch (IOException ex) {
                            Log.d(TAG, "Image file creation failed", ex);
                        }
                        if (photoFile != null) {
                            mCM = "file:" + photoFile.getAbsolutePath();
                            takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, Uri.fromFile(photoFile));
                        } else {
                            takePictureIntent = null;
                        }
                    }

                    Intent contentSelectionIntent = new Intent(Intent.ACTION_GET_CONTENT);
                    contentSelectionIntent.addCategory(Intent.CATEGORY_OPENABLE);
                    contentSelectionIntent.setType("image/*");

                    Intent[] intentArray;
                    if (takePictureIntent != null) {
                        intentArray = new Intent[]{takePictureIntent};
                    } else {
                        intentArray = new Intent[0];
                    }


                    Intent chooserIntent = new Intent(Intent.ACTION_CHOOSER);
                    chooserIntent.putExtra(Intent.EXTRA_INTENT, contentSelectionIntent);
                    chooserIntent.putExtra(Intent.EXTRA_TITLE, "Photos");
                    chooserIntent.putExtra(Intent.EXTRA_INITIAL_INTENTS, intentArray);
                    chooserIntentActivityResultLauncher.launch(chooserIntent);

                    return true;
                }else{
                    return false;
                }
            }
        });
*/

        if (userSettings.getDefaultDeviceId().equals(ANDROID)) {
            didTapSyncNowButton();
            callSyncOnCreate = false;
        }

        loadWebPage();
    }

    private static void setCheckable(BottomNavigationView view) {
        final Menu menu = view.getMenu();
        for (int i = 0; i < menu.size(); i++) {
            menu.getItem(i).setCheckable(false);
        }
    }

    private void loadWebPage() {
        String token = tokens.getTokenParameters();
        if (token.isEmpty()) {
            Log.d(TAG, "There was an error in WebViewController with token");
            finish();
            return;
        }

        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        int width_px = Resources.getSystem().getDisplayMetrics().widthPixels;
        int height_px = Resources.getSystem().getDisplayMetrics().heightPixels;
        int pixeldpi = Resources.getSystem().getDisplayMetrics().densityDpi;
        int width = (width_px / pixeldpi) * 160;
        int height = (height_px / pixeldpi) * 160;

        HashMap<String, String> headers = new HashMap<>();
        headers.put("X-TOKEN-DEVICE-ID", "android");
        headers.put("AWT", Base64.encodeToString(token.getBytes(), Base64.NO_WRAP));
        webView.loadUrl(MainActivity.UrlConstants.uweb.getValue() + "?app=android&viewport_w=" + width + "&viewport_h=" + height, headers);
    }


    void didTapSyncNowButton() {
        Log.d(TAG, "didTapSyncNowButton isVisible " + isVisible);


        if (!callSyncOnCreate && !userSettings.getDefaultDeviceId().equals(ANDROID)) {
            Intent intent = new Intent(this, PromptMakeDefaultDeviceActivity.class);
            intent.putExtra("lang", userSettings.getLang());
            promptMakeDefaultActivityResultLauncher.launch(intent);
            return;
        }

        // check for health connect client
        HealthConnectActions.HealthConnectAvailability hcAvailability = healthConnectActions.hcAvailability();
        if (hcAvailability != HealthConnectActions.HealthConnectAvailability.INSTALLED) {
            if (hcAvailability == HealthConnectActions.HealthConnectAvailability.NOT_SUPPORTED) {
                Log.d(TAG, "didTapSyncNowButton health connect client NOT_SUPPORTED");
// alert device does not support health connect
                return;
            } else if (hcAvailability == HealthConnectActions.HealthConnectAvailability.NOT_INSTALLED) {
                Log.d(TAG, "didTapSyncNowButton health connect client NOT_INSTALLED");
                healthConnectActions.downloadHealthConnect();
                return;
            }
        }

        // check for health connect permissions and prompt
        boolean hasPermissions = healthConnectActions.hasPermissions();
        if (!hasPermissions) {
            if (userSettings.canShowHealthConnect()) {
                // show max 2 times  then show launch direct button
                // if health connect is installed and no permissions, prompt for health connect permission
                Log.d(TAG, "didTapSyncNowButton launch HealthConnectPrompt");
                Intent intent = new Intent(this, HealthConnectPromptActivity.class);
                intent.putExtra("lang", userSettings.getLang());
                healthConnectPromptLauncher.launch(intent);
            } else if (!callSyncOnCreate) {
                // present a screen which prompts to open health connect settings
                // only launch for a direct click on the sync button
                Log.d(TAG, "didTapSyncNowButton launch HealthConnect Settings");
                Intent intent = new Intent(this, HealthConnectOpenSettingsActivity.class);
                intent.putExtra("lang", userSettings.getLang());
                healthConnectSettingsLauncher.launch(intent);
            }

            Log.d(TAG, "didTapSyncNowButton health connect permissions not granted");
            return;
        }


        // android is the default tracking device, health connect is installed, permissions are granted
        // need to add READ_HEALTH_DATA_IN_BACKGROUND
        if (isVisible) {
            healthConnectHelper.syncData(synced -> {
                if (synced == 1) {
                    Log.d(TAG, "didTapSyncNowButton return from healthConnectHelper");
                    syncSuccess();
                    loadWebPage();
                }
            });
        }
    }


    private void didTapHomeButton() {
        Log.d(TAG, "didTapHomeButton");
        loadWebPage();
    }


    private void didTapSettingsButton() {
        Log.d(TAG, "didTapSettingsButton");
        Intent intent = new Intent(this, UserAccountSettingsActivity.class);
        userAccountSettingsActivityResultLauncher.launch(intent);

    }


    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if ((keyCode == KeyEvent.KEYCODE_BACK) && this.webView.canGoBack()) {
            webView.goBack();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }


    private void signOut() {
        Log.d(TAG, "signOut");
        Intent intent = new Intent();
        setResult(RESULT_OK, intent);
        intent.putExtra("SIGN_OUT", true);
        finish();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0);
        } else {
            overridePendingTransition(0, 0);
        }
    }


    @Override
    public void onPause() {
        super.onPause();
        isVisible = false;
        Log.d(TAG, "ON PAUSE CALLED");
    }

    @Override
    public void onResume() {
        super.onResume();
        isVisible = true;
        Log.d(TAG, "ON RESUME CALLED");
    }

    private void syncSuccess() {
        Log.d(TAG, "syncSuccess");
        LayoutInflater inflater = this.getLayoutInflater();
        View view = inflater.inflate(R.layout.synced_layout, this.findViewById(R.id.syncedLayout));
        Toast toast = new Toast(this);
        toast.setView(view);
        toast.setGravity(Gravity.CENTER, 0, 0);
        toast.setDuration(Toast.LENGTH_SHORT);
        toast.show();
    }


    private boolean file_permission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.CAMERA}, 1);
            return false;
        } else {
            return true;
        }
    }

    //creating new image file here
    private File createImageFile() throws IOException {
        @SuppressLint("SimpleDateFormat") String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String imageFileName = "img_" + timeStamp + "_";
        File storageDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES);
        return File.createTempFile(imageFileName, ".jpg", storageDir);
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
    }

    private void scheduleSyncJobService(boolean scheduleTask) {
        SyncWorkManagerUtility syncWorkManagerUtility = new SyncWorkManagerUtility(this);
        if (scheduleTask) {
            syncWorkManagerUtility.scheduleJob();
        } else {
            syncWorkManagerUtility.cancelJob();
        }
    }

    ActivityResultLauncher<Intent> chooserIntentActivityResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    Intent data = result.getData();
                    Uri[] results = null;
                    if (null == mUMA) {
                        return;
                    }

                    if (data == null || data.getData() == null) {
                        // If there is not data, then we may have taken a photo
                        if (mCM != null) {
                            results = new Uri[]{Uri.parse(mCM)};
                        }
                    } else {
                        String dataString = data.getDataString();
                        if (dataString != null) {
                            results = new Uri[]{Uri.parse(dataString)};
                        }
                    }
                    Log.i(TAG, "Uri: " + mUMA.toString());
                    mUMA.onReceiveValue(results);
                    mUMA = null;
                }
            });


    ActivityResultLauncher<Intent> promptMakeDefaultActivityResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    Intent data = result.getData();
                    Log.d(TAG, "PROMPT_MAKE_DEFAULT_DEVICE_ACTIVITY_REQUEST_CODE");
                    if (data != null) {
                        if (data.getIntExtra("BUTTON_VALUE", 0) == PromptMakeDefaultDeviceActivity.DEFAULT_DEVICE_YES) {
                            tokens = new Tokens(sharedPreferences);
                            Comm comm = new Comm(this, tokens);
                            comm.post(MainActivity.UrlConstants.uSubscribeDevice.getValue() + "?device_id=" + ANDROID, null, success -> {
                                userSettings.setAndroidAsDefaultDeviceIFromSetting();
                                didTapSyncNowButton();
                                //scheduleSyncJobService(true);
                            });
                        }
                    }
                }
            });

    ActivityResultLauncher<Intent> userAccountSettingsActivityResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    Intent data = result.getData();
                    if (data != null) {
                        if (data.getBooleanExtra("REFRESH", false)) {
                            //scheduleSyncJobService(userSettings.getDefaultDeviceId().equals(ANDROID));
                            loadWebPage();
                        } else if (data.getBooleanExtra("SIGN_OUT", false)) {
                            signOut();
                        }
                    }
                }
            });


    ActivityResultLauncher<Intent> healthConnectPermissionsActivityResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                Log.d(TAG, "healthConnectPermissionsActivityResultLauncher result");
                if (result.getResultCode() == Activity.RESULT_OK) {
                    Log.d(TAG, "healthConnectPermissionsActivityResultLauncher call loadWebView");
                    boolean hasPermissions = healthConnectActions.hasPermissions();
                    if (hasPermissions) {
                        didTapSyncNowButton();
                    }
                }
            });


    ActivityResultLauncher<Intent> healthConnectPromptLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                Log.d(TAG, "healthConnectPromptLauncher returned");
                System.out.println(result.getResultCode());
                if (result.getResultCode() == Activity.RESULT_OK) {
                    Log.d(TAG, "healthConnectPromptLauncher returned with okay");
                    Intent data = result.getData();

                    boolean launchPermissions = false;
                    if (data != null) {
                        launchPermissions = data.getIntExtra("BUTTON_VALUE", 0) == HealthConnectPromptActivity.YES;
                    }
                    Log.d(TAG, "healthConnectPromptLauncher launchPermissions " + launchPermissions);
                    if (launchPermissions) {
                        Log.d(TAG, "healthConnectPromptLauncher launching HealthConnect intent");
                        userSettings.updateHealthConnectCount();
                        Intent intent = new Intent(this, HealthConnectPermissionsActivity.class);
                        healthConnectPermissionsActivityResultLauncher.launch(intent);
                    } else {
                        Log.d(TAG, "healthConnectPromptLauncher returned no");
                    }
                }
            });


    ActivityResultLauncher<Intent> healthConnectSettingsLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                Log.d(TAG, "healthConnectSettingsLauncher returned");
                System.out.println(result.getResultCode());
                if (result.getResultCode() == Activity.RESULT_OK) {
                    Log.d(TAG, "healthConnectSettingsLauncher returned with okay");
                    Intent data = result.getData();

                    boolean launchSettings = false;
                    if (data != null) {
                        launchSettings = data.getIntExtra("BUTTON_VALUE", 0) == HealthConnectOpenSettingsActivity.YES;
                    }
                    Log.d(TAG, "healthConnectSettingsLauncher launchPermissions " + launchSettings);
                    if (launchSettings) {
                        Log.d(TAG, "healthConnectSettingsLauncher launching HealthConnect intent");
                        healthConnectActions.openSettings();
                    } else {
                        Log.d(TAG, "healthConnectSettingsLauncher returned no");
                    }
                }
            });

    public String getPathFromURI(Uri contentUri) {
        String res = null;
        String[] proj = {MediaStore.Images.Media.DATA};
        ContentResolver contentResolver = this.getContentResolver();

        Cursor cursor = contentResolver.query(contentUri, proj, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            int column_index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
            res = cursor.getString(column_index);
        }
        if (cursor != null) {
            cursor.close();
        }
        return res;
    }


    ActivityResultLauncher<PickVisualMediaRequest> pickMedia =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    // Convert Uri to absolute path
                    String absolutePath = getRealPathFromURI(uri);
                    // Use the absolutePath (you can then use it to load the image, etc.)
                }
            });

    private String getRealPathFromURI(Uri uri) {
        String[] projection = {MediaStore.Images.Media.DATA};
        try (Cursor cursor = getContentResolver().query(uri, projection, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int columnIndex = cursor.getColumnIndex(projection[0]);
                return cursor.getString(columnIndex);  // Return the absolute path
            }
        } catch (Exception e) {

        }
        return null; // Return null if unable to get the path
    }


    public String Save(String name, Bitmap bitmapImage) {
        // https://dpw-developer.medium.com/simple-steps-to-saving-loading-and-deleting-bitmaps-in-android-storage-using-java-a974b9d97c4a
        String uniqueNamePath = generateUniqueName(name, true);
        File path = new File(uniqueNamePath);

        try {

            FileOutputStream fileOutputStream = new FileOutputStream(path);
            bitmapImage.compress(Bitmap.CompressFormat.JPEG, 100, fileOutputStream);
            fileOutputStream.close();

        } catch (Exception e)
        {
            return "";
        }

        return path.toString();
    }


    public String generateUniqueName(String imageName, Boolean returnFullPath) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddsshhmmss", Locale.getDefault());
        String date = sdf.format(new Date());

        String filename = String.format("%s_%s.jpg", imageName, date);

        if (returnFullPath) {
            File directory = this.getDir("zest", Context.MODE_PRIVATE);
            return String.format("%s/%s", directory, filename);
        } else {
            return filename;
        }
    }

}


                        /*
                        final int COMPRESS_QUALITY = 0;
                        ImageDecoder.Source source = ImageDecoder
                                .createSource(getContentResolver(),uri);
                        bitmap = ImageDecoder.decodeBitmap(source);

                        int newWidth = 200;
                        int newHeight = 200;


                        Bitmap mutableBitmapImage = Bitmap.createScaledBitmap(bitmap,newWidth, newHeight, false);
                        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                        mutableBitmapImage.compress(Bitmap.CompressFormat.PNG, 0 , byteArrayOutputStream);
                        byte[] byteArray = byteArrayOutputStream.toByteArray();
                        imageBase64 = Base64.encodeToString(byteArray, Base64.DEFAULT);

                        if (mutableBitmapImage != bitmap) {
                            mutableBitmapImage.recycle();
                        } // else they are the same, just recycle once
                        
                        
                        
                        
                        
                        */





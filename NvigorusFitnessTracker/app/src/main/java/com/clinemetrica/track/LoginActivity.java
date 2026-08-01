package com.clinemetrica.track;



import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Bundle;


import com.google.android.material.textfield.TextInputLayout;
import android.util.Log;
import android.content.Intent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;


import androidx.activity.OnBackPressedCallback;

import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.toolbox.StringRequest;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;


public class LoginActivity extends BaseActivity {
    private static final String tag = "LoginActivity";
    private EditText _username;
    private EditText _passwordText;
    private Button _loginButton;
    private TextView _errorMessage;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        initControls();
        localize();
        OnBackPressedCallback onBackPressedCallback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // Disable going back to the MainActivity
                moveTaskToBack(true);
            }
        };
        getOnBackPressedDispatcher().addCallback(this,onBackPressedCallback);
    }


    private void initControls() {
        _username = findViewById(R.id.input_username);
        _passwordText = findViewById(R.id.input_password);
        _loginButton = findViewById(R.id.btn_login);
        _errorMessage  = findViewById(R.id.text_error_message);


        _loginButton.setOnClickListener(v -> login());
        _username.requestFocus();
        _username.setOnFocusChangeListener(this::onFocusChangeListener);
        _passwordText.setOnFocusChangeListener(this::onFocusChangeListener);

    }


    private void localize(){
            SharedPreferences sharedPreferences = this.getApplicationContext().getSharedPreferences("com.clinemetrica.track", Context.MODE_PRIVATE);
            String lang = new UserSettings(sharedPreferences).getLang();

            Context context = this.getApplicationContext();
            Configuration configuration = context.getResources().getConfiguration();
            configuration.setLocale(new Locale(lang));
            Resources newRes = context.createConfigurationContext(configuration).getResources();

            _loginButton.setText(newRes.getString(R.string.LOGIN_BUTTON));
            _errorMessage.setText(newRes.getString(R.string.LOGIN_ERROR));
            TextInputLayout usernameTextInputLayout = findViewById(R.id.input_username_layout);
            usernameTextInputLayout.setHint(newRes.getString(R.string.LOGIN_USER_NAME_OR_PASSWORD));
            TextInputLayout passwordTextInputLayout = findViewById(R.id.input_password_layout);
            passwordTextInputLayout.setHint(newRes.getString(R.string.LOGIN_PASSWORD));
    }


    private void login() {
        Log.d(tag, "Login");

        final String username = _username.getText().toString().trim();
        final String password = _passwordText.getText().toString().trim();

        _loginButton.requestFocus();
        _loginButton.setEnabled(false);

        String url = MainActivity.UrlConstants.utoken.getValue();
        final Tokens tokens = new Tokens(this.getApplicationContext().getSharedPreferences("com.clinemetrica.track", Context.MODE_PRIVATE));

        // our server only returns success and 200 or error and 403
        StringRequest strRequest = new StringRequest(Request.Method.POST, url,
                responseString -> {
                    Log.d(tag, responseString);

                    JSONObject response;
                    JSONObject authTokens;
                    try {
                        response = new JSONObject(responseString);
                        String status = response.getString("status");
                        authTokens = new JSONObject(response.getString("tokens"));
                        String authTokenKey = Tokens.TokenConstants.authToken.getValue().toLowerCase();
                        String authSessionTokenKey = Tokens.TokenConstants.authSessionToken.getValue().toLowerCase();

                        if (status.equals("success") && authTokens.has(authTokenKey) && authTokens.has(authSessionTokenKey)) {
                            tokens.saveAuthToken(authTokens.getString(authTokenKey));
                            tokens.saveAuthSessionToken(authTokens.getString(authSessionTokenKey));

                            resetFields();
                            Intent intent = new Intent();
                            setResult(RESULT_OK, intent);
                            finish();
                            overridePendingTransition(0, 0);
                        }

                    } catch (JSONException e) {
                        Log.d(tag,"JSONException");
                    }
                },

                error -> {
                    /* show error message, enable submit */
                    //Log.d(tag, "Error Response code: " + error.networkResponse.statusCode);
                    _errorMessage.setVisibility(View.VISIBLE);
                    _loginButton.setEnabled(true);
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("username", username);
                params.put("password", password);
                params.put("domain", BuildConfig.APP_DOMAIN);
                return params;
            }

            @Override
            public Map<String, String> getHeaders(){
                Log.d(tag,"getHeaders");
                HashMap<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
                headers.put("X-TOKEN-DEVICE-ID", "android");
                Log.d(tag,"getHeaders " + headers);
                return headers;
            }

            @Override
            protected Response<String> parseNetworkResponse(NetworkResponse response) {
                return super.parseNetworkResponse(response);
            }
        };
        VolleyRequestQueue.getInstance(this.getApplicationContext()).addToRequestQueue(strRequest);
    }




    private void onFocusChangeListener(View v, boolean hasFocus) {
            if(v != null && hasFocus) {
                if (_errorMessage.getVisibility() == View.VISIBLE) {
                   _errorMessage.setVisibility(View.INVISIBLE);
               }
           }
    }

    private void resetFields(){
        _loginButton.setEnabled(true);
        _username.setText("");
        _passwordText.setText("");

        if (_errorMessage.getVisibility() == View.VISIBLE) {
         _errorMessage.setVisibility(View.INVISIBLE);
        }

    }

    @Override
    public void onStop(){
        super.onStop();
        resetFields();
    }

  /*
    public void showPrivacy(){
        Log.d(tag,"showPrivacy ");
        String url = MainActivity.UrlConstants.uConsentPage.getValue();
        Uri webpage = Uri.parse(url);
        Intent intent = new Intent(Intent.ACTION_VIEW, webpage);
        Intent chooser = Intent.createChooser(intent, "");
        startActivity(chooser);
    }
 */

 }




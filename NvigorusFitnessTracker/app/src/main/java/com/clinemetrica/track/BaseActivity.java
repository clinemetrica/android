package com.clinemetrica.track;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.Log;


public class BaseActivity extends AppCompatActivity {
    private final String tag = this.getClass().getSimpleName();
    private BroadcastReceiver networkReceiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    protected  void onStart(){
        Log.d(tag, "ON START CALLED");
        super.onStart();
        networkReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                Log.d(tag,"networkReceiver onReceive");
                if (intent == null || intent.getExtras() == null)
                    return;

                boolean isWifiConn = false;
                boolean isMobileConn = false;

                ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
                Network nw = cm.getActiveNetwork();
                if (nw != null) {
                    NetworkCapabilities actNw = cm.getNetworkCapabilities(nw);
                    if(actNw != null){
                        isWifiConn =  actNw.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
                        isMobileConn = actNw.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR);
                    }
                }

                Log.d(tag, "Wifi connected: " + isWifiConn);
                Log.d(tag, "Mobile connected: " + isMobileConn);


                if ( isWifiConn || isMobileConn) {
                    onConnectionFound();
                }
                else {
                    onConnectionLost();
                }
            }
        };

        // this will still work if the app is in the foreground
        // CONNECTIVITY_ACTION is deprecated for the background only
        @SuppressWarnings({"deprecation", "RedundantSuppression"})
        IntentFilter filter = new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);
        registerReceiver(networkReceiver, filter);

    }

    void onConnectionLost(){
        Log.d(tag, "onConnectionLost");
        Intent intentFinish = new Intent();
        setResult(RESULT_OK, intentFinish);
        intentFinish.putExtra("NO_CONNECTION", true);
        finish();
        overridePendingTransition(0, 0);
    }


    void onConnectionFound() {
        Log.d(tag,"onConnectionFound");
    }


    @Override
    protected  void onStop(){
        Log.d(tag, "ON STOP CALLED");
        super.onStop();
        unregisterReceiver(networkReceiver);
    }


    @Override
    public void onResume (){
        super.onResume();
        Log.d(tag,"ON RESUME CALLED");
    }

}

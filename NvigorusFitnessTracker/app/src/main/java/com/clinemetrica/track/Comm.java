package com.clinemetrica.track;

import android.content.Context;
import androidx.annotation.NonNull;
import android.util.Base64;
import android.util.Log;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import org.json.JSONObject;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;


class Comm {
    private final Context mContext;
    private final Tokens tokens;
    private static final String tag = "Comm";


    Comm(@NonNull Context context, Tokens utokens) {
        mContext = context.getApplicationContext();
        tokens = utokens;
    }


    void post(String url, final String stringBody, final VolleySuccessCallback callback) {
        Log.d(tag,"post");
        Log.d(tag,url);
        if(stringBody != null)
            Log.d(tag,stringBody);


        StringRequest strRequest = new StringRequest(Request.Method.POST, url,
                response -> {
                    Log.d(tag, "post response");
                    callback.onSuccessResponse(true);
                },
                error -> Log.d(tag,"post error " + error.toString())
        )

        {
            @Override
            public String getBodyContentType() {
                return "application/json; charset=utf-8";
            }

            @Override
            public Map<String, String> getHeaders() {
                Log.d(tag,"getHeaders");
                HashMap<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json; charset=utf-8");
                headers.put("X-TOKEN-DEVICE-ID", "android");
                headers.put("AWT", Base64.encodeToString(tokens.getTokenParameters().getBytes(), Base64.NO_WRAP));
                return headers;
            }

            @Override
            public byte[] getBody()  {
                Log.d(tag,"getBody");
                return stringBody == null ? null : stringBody.getBytes(StandardCharsets.UTF_8);
            }
        };
        strRequest.setShouldCache(false);
        VolleyRequestQueue.getInstance(mContext).addToRequestQueue(strRequest);
    }



    void jsonGet(String url, JSONObject jsonBody, final VolleyJsonCallback callback){
        JsonObjectRequest jsonOblect = new JsonObjectRequest(Request.Method.GET, url, jsonBody, jsonObject -> {
            Log.d(tag,"jsonGet callback");
            callback.onSuccessResponse(jsonToMap(jsonObject));
        },

        error ->{
                Log.d(tag,"jsonGet error " + error.toString());
                HashMap<String, String> errorMap = new HashMap<>();
                callback.onSuccessResponse(errorMap);
                }
        )


        {

            @Override
            public Map<String, String> getHeaders(){
                final Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json; charset=utf-8");
                headers.put("X-TOKEN-DEVICE-ID", "android");
                headers.put("AWT", Base64.encodeToString(tokens.getTokenParameters().getBytes(), Base64.NO_WRAP));
                return headers;
            }
        };
        jsonOblect.setShouldCache(false);
        VolleyRequestQueue.getInstance(mContext).addToRequestQueue(jsonOblect);
    }



    private HashMap<String, String> jsonToMap(JSONObject jsonObject){
        HashMap <String,String> responseAsMap = new HashMap<> ();

        try {
            Iterator<String> keys = jsonObject.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                responseAsMap.put(key, jsonObject.getString(key));
            }
        }
        catch (Exception e) {
            Log.d(tag,"Exception");
        }
        return responseAsMap;
   }

}
package com.clinemetrica.track;
import java.util.HashMap;

@FunctionalInterface
interface VolleyJsonCallback {
    void onSuccessResponse(HashMap <String,String> result);
}

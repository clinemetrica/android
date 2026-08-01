package com.clinemetrica.track;

//VolleySuccessCallback callback = success -> mainActivity.deviceDataReady(success);
//VolleySuccessCallback callback = mainActivity::deviceDataReady;

@FunctionalInterface
interface VolleySuccessCallback {
    void onSuccessResponse(boolean success);
}

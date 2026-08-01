package com.clinemetrica.track;

@FunctionalInterface
interface HealthConnectSuccessCallback {
    void onSuccess(long millis);
}

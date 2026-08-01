package com.clinemetrica.track;


@FunctionalInterface
interface HealthConnectSyncSuccessCallback {
    void onSuccess(int resultCode);
}

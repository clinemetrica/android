package com.clinemetrica.track;


@FunctionalInterface
interface HealthConnectFailureCallback {
    void onFailure(Integer errorCode);
}

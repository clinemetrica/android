package com.clinemetrica.track;


import android.content.Context;
import androidx.annotation.NonNull;
import android.util.Log;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

public class SyncWorkManagerService extends Worker {
    private static final String TAG = SyncWorkManagerService.class.getSimpleName();

    public SyncWorkManagerService(
            @NonNull Context context,
            @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        try{
            Log.d(TAG, "Calling testBackgroundTask");

            HealthConnectHelper healthConnectHelper = new HealthConnectHelper(getApplicationContext());
            healthConnectHelper.syncData(synced -> {
                if (synced == 1) {
                    Log.d(TAG, "Job finished!");
                } else {
                    Log.d(TAG, "syncDeviceData undefined error");
                }
            });

            // Indicate whether the task finished successfully with the Result
            return Result.success();
        } catch (Throwable e) {
            Log.d(TAG, "Error executing work: " + e);
            return Result.failure();
        }
    }
}



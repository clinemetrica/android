package com.clinemetrica.track;

import android.content.Context;
import android.util.Log;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkInfo;
import androidx.work.WorkManager;
import com.google.common.util.concurrent.ListenableFuture;

class SyncWorkManagerUtility {
    private static final String TAG = SyncWorkManagerUtility.class.getSimpleName();
    private static final String SYNC_WORK_JOB1 = "SYNC_WORK_JOB1";
    private final Context mContext;

    SyncWorkManagerUtility(Context context){
        this.mContext=context.getApplicationContext();
    }

    void scheduleJob() {
       if( !isWorkScheduled() ) {
            Constraints constraints = new Constraints.Builder()
                    .setRequiresDeviceIdle(true)
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build();

            PeriodicWorkRequest syncRequest =
                    new PeriodicWorkRequest.Builder(SyncWorkManagerService.class, 12, TimeUnit.HOURS, 1,
                            TimeUnit.HOURS )
                            .addTag(SYNC_WORK_JOB1)
                            .setConstraints(constraints)
                            .build();

            Log.d(TAG, "Scheduling Job " + SYNC_WORK_JOB1);
            WorkManager.getInstance(mContext).enqueueUniquePeriodicWork(SYNC_WORK_JOB1, ExistingPeriodicWorkPolicy.REPLACE, syncRequest);
       }
    }


    void cancelJob(){
        WorkManager.getInstance(mContext).cancelAllWorkByTag(SYNC_WORK_JOB1);
        WorkManager.getInstance(mContext).cancelAllWork();
        Log.d(TAG, "Job cancelled!");
    }

    private boolean isWorkScheduled() {
        WorkManager instance = WorkManager.getInstance(mContext);
        ListenableFuture<List<WorkInfo>> statuses = instance.getWorkInfosByTag(SYNC_WORK_JOB1);
        try {
            boolean running = false;
            List<WorkInfo> workInfoList = statuses.get();
            for (WorkInfo workInfo : workInfoList) {
                WorkInfo.State state = workInfo.getState();
                running = state == WorkInfo.State.RUNNING | state == WorkInfo.State.ENQUEUED;
            }
            return running;
        } catch (ExecutionException e) {
            Log.d(TAG, "ExecutionException");
            return false;
        } catch (InterruptedException ie) {
            Log.d(TAG, "InterruptedException");
            return false;
        }
    }
}

package com.kira.smartalarm;

import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;

/* loaded from: classes.dex */
public class BootJob extends JobService {
    static final int ID = 4711;

    @Override // android.app.job.JobService
    public boolean onStartJob(JobParameters jobParameters) {
        try {
            Store.log(this, "restart-safe check ran");
            Store.ensure(this);
            if (Store.pending(this) && !AlarmService.ringing) {
                AlarmReceiver.start(this);
            }
        } catch (Throwable th) {
            Store.log(this, "!! restart-safe check failed: " + th.getMessage());
        }
        schedule(this);
        return false;
    }

    @Override // android.app.job.JobService
    public boolean onStopJob(JobParameters jobParameters) {
        return true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void schedule(Context context) {
        try {
            JobScheduler jobScheduler = (JobScheduler) context.getSystemService("jobscheduler");
            if (jobScheduler == null) {
                return;
            }
            JobInfo.Builder builder = new JobInfo.Builder(ID, new ComponentName(context, (Class<?>) BootJob.class));
            builder.setPersisted(true);
            builder.setPeriodic(900000L);
            builder.setRequiredNetworkType(0);
            if (jobScheduler.schedule(builder.build()) != 1) {
                Store.log(context, "!! the phone refused the restart-safe check");
            }
        } catch (Throwable th) {
            Store.log(context, "!! restart-safe check could not be set: " + th.getMessage());
        }
    }
}

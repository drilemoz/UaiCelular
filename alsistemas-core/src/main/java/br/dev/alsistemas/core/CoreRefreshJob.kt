package br.dev.alsistemas.core

import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.app.job.JobParameters
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import kotlin.concurrent.thread

class CoreRefreshJob : JobService() {
    @Volatile private var generation = 0
    override fun onStartJob(params: JobParameters): Boolean {
        val token = ++generation
        thread(name = "AL-Core-refresh") { try { CoreStore(applicationContext).refresh() } finally { if (token == generation) jobFinished(params, false) } }
        return true
    }
    override fun onStopJob(params: JobParameters): Boolean { generation++; return false }
    companion object {
        private const val JOB_ID = 60921
        fun schedule(context: Context, enabled: Boolean) {
            val scheduler = context.getSystemService(JobScheduler::class.java) ?: return
            if (!enabled) { scheduler.cancel(JOB_ID); return }
            if (scheduler.getPendingJob(JOB_ID) == null) scheduler.schedule(JobInfo.Builder(JOB_ID, ComponentName(context, CoreRefreshJob::class.java))
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).setPersisted(true).setPeriodic(CorePolicy.DAY).build())
        }
    }
}

package com.xhs2wx.yearprogress

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

/**
 * WorkManager 后台 Worker
 * 定时唤醒后通知所有 widget 实例刷新
 */
class WidgetUpdateWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val mgr = AppWidgetManager.getInstance(applicationContext)
        val ids = mgr.getAppWidgetIds(
            ComponentName(applicationContext, YearProgressWidget::class.java)
        )
        if (ids.isEmpty()) return Result.success()

        val intent = android.content.Intent(applicationContext, YearProgressWidget::class.java).apply {
            action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
        }
        applicationContext.sendBroadcast(intent)
        return Result.success()
    }
}

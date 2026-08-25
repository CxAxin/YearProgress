package com.xhs2wx.yearprogress

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.widget.RemoteViews
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * YearProgress 桌面小部件
 *
 * 核心思路:
 * 1. AppWidgetManager 调起 onUpdate 时,计算当前时间进度
 * 2. YearProgressRenderer 用 Canvas 画 12 个月份方块 + 当月斜线 + 百分比
 * 3. 渲染成 Bitmap 塞到 ImageView,百分比用 TextView 显示
 * 4. WorkManager 每 30 分钟重新计算并推送一次 RemoteViews
 */
class YearProgressWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        // 每次系统要求更新时,刷新所有实例
        appWidgetIds.forEach { widgetId ->
            updateWidget(context, appWidgetManager, widgetId)
        }
        // 安排下一次定时刷新
        scheduleNextUpdate(context)
    }

    override fun onEnabled(context: Context) {
        // 第一次添加小部件时启动后台更新
        scheduleNextUpdate(context)
    }

    override fun onDisabled(context: Context) {
        // 最后一个实例被删除时取消定时任务
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        // 收到系统时间变更广播时(手动调时间/换时区/跨天),立刻刷新所有实例
        if (intent.action == Intent.ACTION_TIME_CHANGED ||
            intent.action == Intent.ACTION_TIMEZONE_CHANGED ||
            intent.action == Intent.ACTION_DATE_CHANGED
        ) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, YearProgressWidget::class.java))
            ids.forEach { updateWidget(context, mgr, it) }
        }
    }

    private fun updateWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        widgetId: Int
    ) {
        val data = YearProgressRenderer.computeYearProgress(Calendar.getInstance())

        // 1. 渲染方块图为 Bitmap
        val sizeDp = 320 // 渲染目标尺寸,系统会按 widget 实际尺寸缩放
        val density = context.resources.displayMetrics.density
        val sizePx = (sizeDp * density).toInt()
        val bitmap: Bitmap = YearProgressRenderer.render(
            width = sizePx,
            height = sizePx / 2,  // 2:1 比例更适合 4x2 widget
            data = data,
            isDark = isNightMode(context)
        )

        // 2. 构建 RemoteViews
        //    所有视觉元素(标题/方块/斜线/百分比/副标题)都已在 Bitmap 里画好,
        //    layout 只放 1 个 ImageView 显示这张图, 保证视觉一致(不受系统字体影响)
        val views = RemoteViews(context.packageName, R.layout.year_progress_widget)
        views.setImageViewBitmap(R.id.widget_blocks_image, bitmap)

        // 3. 点击 widget 刷新(回到当前屏)
        val refreshIntent = Intent(context, YearProgressWidget::class.java).apply {
            action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, intArrayOf(widgetId))
        }
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val pi = PendingIntent.getBroadcast(context, widgetId, refreshIntent, flags)
        views.setOnClickPendingIntent(R.id.widget_root, pi)

        appWidgetManager.updateAppWidget(widgetId, views)
    }

    private fun isNightMode(context: Context): Boolean {
        val mode = context.resources.configuration.uiMode and
                android.content.res.Configuration.UI_MODE_NIGHT_MASK
        return mode == android.content.res.Configuration.UI_MODE_NIGHT_YES
    }

    private fun scheduleNextUpdate(context: Context) {
        // 每 30 分钟更新一次(WorkManager 最小周期是 15 分钟)
        val request = PeriodicWorkRequestBuilder<WidgetUpdateWorker>(30, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    companion object {
        const val WORK_NAME = "year_progress_widget_update"
    }
}

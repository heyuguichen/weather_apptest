package com.example.teest

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.teest.data.WidgetCache
import com.example.teest.ui.WeatherIcon

/**
 * 桌面天气小组件：显示当前城市的天气摘要（城市、温度、状况、温度范围、图标）。
 * 数据来自 App 加载成功后写入的缓存（WidgetCache），小组件本身不联网。
 * 点击小组件打开主界面。
 */
class WeatherWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onEnabled(context: Context) {
        // 首次添加小组件时，若还没有缓存则刷新一次
        refreshWidgets(context)
    }

    companion object {
        /** 供 App 内部在天气更新后调用，主动刷新所有小组件 */
        fun refreshWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                android.content.ComponentName(context, WeatherWidgetProvider::class.java)
            )
            if (ids.isEmpty()) return
            for (id in ids) {
                updateWidget(context, manager, id)
            }
        }

        private fun updateWidget(
            context: Context,
            manager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_weather)
            val weather = WidgetCache(context).read()

            if (weather != null) {
                views.setTextViewText(R.id.widget_city, weather.city)
                views.setTextViewText(R.id.widget_temp, "${weather.temperature}°")
                views.setTextViewText(R.id.widget_condition, weather.condition)
                views.setTextViewText(
                    R.id.widget_range,
                    "${weather.minTemp}° / ${weather.maxTemp}°"
                )
                views.setImageViewResource(
                    R.id.widget_icon,
                    WeatherIcon.iconRes(weather.weatherCode)
                )
            } else {
                // 无缓存时显示提示
                views.setTextViewText(R.id.widget_city, "天气")
                views.setTextViewText(R.id.widget_temp, "--°")
                views.setTextViewText(R.id.widget_condition, "打开App加载天气")
                views.setTextViewText(R.id.widget_range, "")
                views.setImageViewResource(R.id.widget_icon, R.drawable.weather_icon_cloudy)
            }

            // 点击小组件打开主界面
            val intent = Intent(context, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            manager.updateAppWidget(appWidgetId, views)
        }
    }
}

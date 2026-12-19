package com.example.teest.data

import android.content.Context
import android.content.SharedPreferences

/**
 * 桌面天气小组件的数据缓存。
 * App 在每次加载天气成功后，把关键信息写入 SharedPreferences，
 * 桌面小组件（WeatherWidgetProvider）读取这份缓存来渲染，
 * 无需小组件自己发起网络请求。
 */
class WidgetCache(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("weather_widget_cache", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_CITY = "city"
        private const val KEY_CONDITION = "condition"
        private const val KEY_TEMP = "temperature"
        private const val KEY_MIN_TEMP = "min_temp"
        private const val KEY_MAX_TEMP = "max_temp"
        private const val KEY_CODE = "weather_code"
        private const val KEY_TIME = "update_time"
    }

    /** 保存天气摘要（供小组件显示） */
    fun save(weather: WeatherInfo) {
        val min = weather.forecast.firstOrNull()?.minTemp ?: "--"
        val max = weather.forecast.firstOrNull()?.maxTemp ?: "--"
        prefs.edit()
            .putString(KEY_CITY, weather.city)
            .putString(KEY_CONDITION, weather.condition)
            .putString(KEY_TEMP, weather.temperature)
            .putString(KEY_MIN_TEMP, min)
            .putString(KEY_MAX_TEMP, max)
            .putInt(KEY_CODE, weather.weatherCode)
            .putLong(KEY_TIME, System.currentTimeMillis())
            .apply()
    }

    /** 读取天气摘要；没有缓存时返回 null */
    fun read(): WidgetWeather? {
        val city = prefs.getString(KEY_CITY, null) ?: return null
        return WidgetWeather(
            city = city,
            condition = prefs.getString(KEY_CONDITION, "--") ?: "--",
            temperature = prefs.getString(KEY_TEMP, "--") ?: "--",
            minTemp = prefs.getString(KEY_MIN_TEMP, "--") ?: "--",
            maxTemp = prefs.getString(KEY_MAX_TEMP, "--") ?: "--",
            weatherCode = prefs.getInt(KEY_CODE, 0)
        )
    }
}

/** 小组件展示用的天气摘要 */
data class WidgetWeather(
    val city: String,
    val condition: String,
    val temperature: String,
    val minTemp: String,
    val maxTemp: String,
    val weatherCode: Int
)

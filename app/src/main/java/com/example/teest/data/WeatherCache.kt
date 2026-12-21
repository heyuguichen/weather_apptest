package com.example.teest.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson

/**
 * 天气数据缓存：把最近一次成功获取的完整天气数据序列化到本地，
 * 用于「秒开 + 离线可看」——打开 App 先显示缓存，再后台刷新；
 * 断网时也能看到上次的天气。
 *
 * 与 WidgetCache 的区别：WidgetCache 只存小组件需要的少量摘要字段，
 * 这里存完整的 WeatherInfo（含 forecast、hourly、新增指标等）。
 */
class WeatherCache(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("weather_data_cache", Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val KEY_PREFIX = "cache_"
        private const val KEY_TIME = "cache_time_"
        /** 缓存有效期：30 分钟内视为"新鲜"，超过则触发自动刷新 */
        const val FRESH_MILLIS = 30 * 60 * 1000L
    }

    /** 保存某个城市的天气缓存 */
    fun save(weather: WeatherInfo) {
        prefs.edit()
            .putString(KEY_PREFIX + weather.city, gson.toJson(weather))
            .putLong(KEY_TIME + weather.city, System.currentTimeMillis())
            .apply()
    }

    /** 读取某个城市的天气缓存；无缓存返回 null */
    fun read(city: String): WeatherInfo? {
        val json = prefs.getString(KEY_PREFIX + city, null) ?: return null
        return runCatching { gson.fromJson(json, WeatherInfo::class.java) }.getOrNull()
    }

    /** 某个城市缓存的写入时间；无缓存返回 0 */
    fun lastUpdateTime(city: String): Long =
        prefs.getLong(KEY_TIME + city, 0L)

    /** 缓存是否已过期（超过 FRESH_MILLIS 未更新） */
    fun isStale(city: String): Boolean =
        System.currentTimeMillis() - lastUpdateTime(city) > FRESH_MILLIS
}

package com.example.teest.data

import android.content.Context
import android.content.SharedPreferences

/**
 * 多城市管理：用 SharedPreferences 持久化已添加的城市列表。
 * 轻量、零依赖，避免引入 Room 增加构建负担。
 */
class CityStore(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("weather_cities", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_CITIES = "cities"
        private const val KEY_CURRENT = "current_city"
        private const val SEPARATOR = "|"
        private const val DEFAULT_CITY = "北京"
    }

    /** 获取已添加的城市列表（保持添加顺序） */
    fun getCities(): List<String> {
        val raw = prefs.getString(KEY_CITIES, "") ?: ""
        val cities = raw.split(SEPARATOR).filter { it.isNotBlank() }
        return if (cities.isEmpty()) listOf(DEFAULT_CITY) else cities
    }

    /** 添加城市（去重，返回是否成功添加） */
    fun addCity(city: String): Boolean {
        val trimmed = city.trim()
        if (trimmed.isEmpty()) return false
        val cities = getCities().toMutableList()
        if (cities.contains(trimmed)) return false
        cities.add(trimmed)
        prefs.edit().putString(KEY_CITIES, cities.joinToString(SEPARATOR)).apply()
        return true
    }

    /** 删除城市 */
    fun removeCity(city: String) {
        val cities = getCities().filter { it != city }
        prefs.edit().putString(KEY_CITIES, cities.joinToString(SEPARATOR)).apply()
        if (getCurrentCity() == city) {
            setCurrentCity(cities.firstOrNull() ?: DEFAULT_CITY)
        }
    }

    /** 当前选中的城市 */
    fun getCurrentCity(): String {
        return prefs.getString(KEY_CURRENT, "")?.takeIf { it.isNotBlank() }
            ?: getCities().first()
    }

    fun setCurrentCity(city: String) {
        prefs.edit().putString(KEY_CURRENT, city).apply()
    }
}

package com.example.teest.data

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * 天气数据源接口（Retrofit）。
 *
 * 当前实现：wttr.in（免费、无需密钥）。
 * 未来可替换：和风天气、高德天气等——只需新建一个实现此接口语义的类。
 */
interface WeatherApi {

    /**
     * 查询城市天气。
     * @param city 城市名（支持中文）
     * @param format j1 表示返回 JSON
     * @param lang 语言
     */
    @GET("{city}")
    suspend fun getWeather(
        @retrofit2.http.Path("city") city: String,
        @Query("format") format: String = "j1",
        @Query("lang") lang: String = "zh"
    ): WeatherResponse

    /**
     * 按经纬度查询天气（用于定位反查城市）。
     * @param latLon 格式 "lat,lon"，如 "31.23,121.47"
     */
    @GET("{latLon}")
    suspend fun getWeatherByLocation(
        @retrofit2.http.Path("latLon") latLon: String,
        @Query("format") format: String = "j1",
        @Query("lang") lang: String = "zh"
    ): WeatherResponse
}

package com.example.teest.data

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Open-Meteo 数据源（免费、无需 API Key）。
 * 用于补充 wttr.in 的短板——wttr.in 只返回 3 天预报，
 * 而 Open-Meteo 支持 7~16 天预报。
 *
 * 当前仅用于「未来 7 天预报」；当前天气、逐小时仍由 wttr.in 提供。
 */
interface OpenMeteoApi {

    /**
     * 地理编码：城市名 -> 经纬度。
     * @param name 城市名（支持中文，如 "上海"、"北京"）
     */
    @GET("v1/search")
    suspend fun geocode(
        @Query("name") name: String,
        @Query("count") count: Int = 1,
        @Query("language") language: String = "zh",
        @Query("format") format: String = "json"
    ): GeocodingResponse

    /**
     * 7 天预报。
     * @param latitude 纬度
     * @param longitude 经度
     * @param daily 需要的每日字段（逗号分隔）
     * @param forecastDays 预报天数
     * @param timezone 时区
     */
    @GET("v1/forecast")
    suspend fun forecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("daily") daily: String = "weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max,sunrise,sunset",
        @Query("forecast_days") forecastDays: Int = 7,
        @Query("timezone") timezone: String = "auto"
    ): ForecastResponse

    /**
     * 未来 24 小时逐小时数据（温度 + 降水概率），用于绘制趋势图。
     * @param latitude 纬度
     * @param longitude 经度
     * @param hourly 需要的逐小时字段（逗号分隔）
     */
    @GET("v1/forecast")
    suspend fun hourly24h(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("hourly") hourly: String = "temperature_2m,precipitation_probability",
        @Query("forecast_days") forecastDays: Int = 1,
        @Query("timezone") timezone: String = "auto"
    ): HourlyResponse

    /**
     * 当前天气附加指标（紫外线指数等）。
     * 用同一个 forecast 端点，通过 current 参数取 uv_index。
     */
    @GET("v1/forecast")
    suspend fun currentIndices(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "uv_index",
        @Query("timezone") timezone: String = "auto"
    ): CurrentIndicesResponse

    /**
     * 当前空气质量（美国 AQI 指数）。
     * 注意：空气质量用独立的 air-quality-api 子域名。
     */
    @GET("v1/air-quality")
    suspend fun airQuality(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "us_aqi,pm2_5",
        @Query("timezone") timezone: String = "auto"
    ): AirQualityResponse
}

/** 地理编码响应 */
data class GeocodingResponse(
    @SerializedName("results") val results: List<GeocodingResult>?
)

/** 单个地理编码结果 */
data class GeocodingResult(
    @SerializedName("name") val name: String?,
    @SerializedName("latitude") val latitude: Double?,
    @SerializedName("longitude") val longitude: Double?,
    @SerializedName("country") val country: String?
)

/** 7 天预报响应 */
data class ForecastResponse(
    @SerializedName("daily") val daily: DailyData?
)

/** 每日数据（数组按日期对齐） */
data class DailyData(
    @SerializedName("time") val time: List<String>?,
    @SerializedName("weather_code") val weatherCode: List<Int>?,
    @SerializedName("temperature_2m_max") val tempMax: List<Double>?,
    @SerializedName("temperature_2m_min") val tempMin: List<Double>?,
    @SerializedName("precipitation_probability_max") val precipProbMax: List<Int>?,
    @SerializedName("sunrise") val sunrise: List<String>?,
    @SerializedName("sunset") val sunset: List<String>?
)

/** 逐小时预报响应（温度 + 降水概率，用于趋势图） */
data class HourlyResponse(
    @SerializedName("hourly") val hourly: HourlyData?
)

/** 逐小时数据（数组按时间对齐） */
data class HourlyData(
    @SerializedName("time") val time: List<String>?,
    @SerializedName("temperature_2m") val temperature: List<Double>?,
    @SerializedName("precipitation_probability") val precipProb: List<Int>?
)

/** 当前附加指标响应（紫外线等） */
data class CurrentIndicesResponse(
    @SerializedName("current") val current: CurrentIndices?
)

/** 当前附加指标 */
data class CurrentIndices(
    @SerializedName("uv_index") val uvIndex: Double?,
    @SerializedName("is_day") val isDay: Int?
)

/** 空气质量响应 */
data class AirQualityResponse(
    @SerializedName("current") val current: AirQualityCurrent?
)

/** 当前空气质量 */
data class AirQualityCurrent(
    @SerializedName("us_aqi") val usAqi: Int?,
    @SerializedName("pm2_5") val pm25: Double?
)

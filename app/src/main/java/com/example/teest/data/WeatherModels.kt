package com.example.teest.data

import com.google.gson.annotations.SerializedName

/**
 * 天气数据模型，对应 wttr.in 接口 JSON 结构。
 *
 * 通过抽象出模型层，未来可平滑替换为和风天气、高德天气等数据源：
 * 只需新增一个实现 WeatherDataSource 接口的类，并在 Repository 中切换即可。
 */

/** wttr.in `?format=j1` 返回的顶层结构 */
data class WeatherResponse(
    @SerializedName("current_condition") val currentCondition: List<CurrentCondition>?,
    @SerializedName("nearest_area") val nearestArea: List<NearestArea>?,
    @SerializedName("weather") val weather: List<DailyWeather>?
)

/** 当前天气状况 */
data class CurrentCondition(
    @SerializedName("temp_C") val tempC: String?,
    @SerializedName("FeelsLikeC") val feelsLikeC: String?,
    @SerializedName("humidity") val humidity: String?,
    @SerializedName("windspeedKmph") val windSpeedKmph: String?,
    @SerializedName("winddir16Point") val windDir: String?,
    @SerializedName("weatherDesc") val weatherDesc: List<ValueItem>?,
    @SerializedName("weatherCode") val weatherCode: String?
)

/** 地区信息（城市名） */
data class NearestArea(
    @SerializedName("areaName") val areaName: List<ValueItem>?
)

/** 通用键值包装（wttr.in 大量字段用 [{value: "..."}] 结构） */
data class ValueItem(
    @SerializedName("value") val value: String?
)

/** 未来某天的天气预报 */
data class DailyWeather(
    @SerializedName("date") val date: String?,
    @SerializedName("mintempC") val minTempC: String?,
    @SerializedName("maxtempC") val maxTempC: String?,
    @SerializedName("hourly") val hourly: List<HourlyWeather>?
)

/** 某天的逐小时天气（用于取白天的天气状况与代码） */
data class HourlyWeather(
    @SerializedName("time") val time: String?,
    @SerializedName("tempC") val tempC: String?,
    @SerializedName("weatherDesc") val weatherDesc: List<ValueItem>?,
    @SerializedName("weatherCode") val weatherCode: String?
)

/**
 * 业务层天气模型：剥离接口字段，只保留 UI 需要的信息。
 * 这是"可替换数据源"的关键——UI 与 ViewModel 只依赖本模型，
 * 不关心数据来自哪个接口。
 */
data class WeatherInfo(
    val city: String,
    val condition: String,      // 天气状况，如"晴"
    val temperature: String,    // 温度，如"8℃"
    val feelsLike: String,      // 体感温度
    val humidity: String,       // 湿度
    val windSpeed: String,      // 风速
    val windDirection: String,  // 风向
    val weatherCode: Int,       // 天气代码，用于选择图标（0=晴 等）
    val uvIndex: String? = null,     // 紫外线指数，如 "3.7"；无数据为 null
    val airQuality: Int? = null,     // 空气质量 AQI 指数（美国标准）；无数据为 null
    val sunrise: String? = null,     // 日出时间，如 "06:52"；无数据为 null
    val sunset: String? = null,      // 日落时间，如 "17:42"；无数据为 null
    val forecast: List<DailyForecast> = emptyList(),  // 未来几天预报
    val hourly: List<HourlyForecast> = emptyList(),   // 今天逐小时预报
    val hourly24h: List<HourlyPoint> = emptyList()    // 未来 24 小时温度/降水趋势（用于图表）
)

/** 未来某天的预报（业务模型） */
data class DailyForecast(
    val date: String,       // 日期，如 "12月20日"
    val condition: String,  // 天气状况
    val minTemp: String,    // 最低温
    val maxTemp: String,    // 最高温
    val weatherCode: Int,   // 天气代码，用于图标
    val precipProb: Int? = null  // 降水概率（0-100%）；无数据为 null
)

/** 逐小时预报（业务模型） */
data class HourlyForecast(
    val hour: String,       // 时间，如 "14:00"
    val temperature: String,// 温度，如 "8"
    val weatherCode: Int    // 天气代码，用于图标
)

/** 未来 24 小时趋势点（业务模型，用于绘制温度/降水曲线） */
data class HourlyPoint(
    val hour: String,       // 时间，如 "14:00"
    val temperature: Double,// 温度，摄氏度
    val precipProb: Int     // 降水概率（0-100%）
)

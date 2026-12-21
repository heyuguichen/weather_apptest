package com.example.teest.data

import android.content.Context
import com.example.teest.ui.WeatherIcon
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

/**
 * 天气数据仓库：统一对外提供天气数据，内部封装网络请求与缓存逻辑。
 * 这是"数据源可替换"的核心——上层（ViewModel）只依赖本仓库，
 * 切换数据源时只需改本文件，不影响其它任何层。
 */
class WeatherRepository(context: Context) {

    private val api: WeatherApi
    private val openMeteoApi: OpenMeteoApi
    private val cache = WeatherCache(context)

    init {
        val client = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("User-Agent", "WeatherApp/1.0")
                    .build()
                chain.proceed(request)
            }
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl("https://wttr.in/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        api = retrofit.create(WeatherApi::class.java)

        // Open-Meteo 数据源（用于 7 天预报 + 紫外线/空气质量）
        val openMeteoRetrofit = Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        val geocodingRetrofit = Retrofit.Builder()
            .baseUrl("https://geocoding-api.open-meteo.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        val airQualityRetrofit = Retrofit.Builder()
            .baseUrl("https://air-quality-api.open-meteo.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        // 由于地理编码、预报、空气质量是不同域名，这里用一个组合接口
        openMeteoApi = object : OpenMeteoApi {
            private val geo = geocodingRetrofit.create(OpenMeteoApi::class.java)
            private val fc = openMeteoRetrofit.create(OpenMeteoApi::class.java)
            private val aq = airQualityRetrofit.create(OpenMeteoApi::class.java)
            override suspend fun geocode(name: String, count: Int, language: String, format: String) =
                geo.geocode(name, count, language, format)
            override suspend fun forecast(latitude: Double, longitude: Double, daily: String, forecastDays: Int, timezone: String) =
                fc.forecast(latitude, longitude, daily, forecastDays, timezone)
            override suspend fun hourly24h(latitude: Double, longitude: Double, hourly: String, forecastDays: Int, timezone: String) =
                fc.hourly24h(latitude, longitude, hourly, forecastDays, timezone)
            override suspend fun currentIndices(latitude: Double, longitude: Double, current: String, timezone: String) =
                fc.currentIndices(latitude, longitude, current, timezone)
            override suspend fun airQuality(latitude: Double, longitude: Double, current: String, timezone: String) =
                aq.airQuality(latitude, longitude, current, timezone)
        }
    }

    /**
     * 获取城市天气，并把接口原始模型转换为业务模型。
     * 当前天气、逐小时来自 wttr.in；未来 7 天预报、紫外线、空气质量来自 Open-Meteo。
     * 成功后自动写入缓存。
     */
    suspend fun getWeather(city: String): WeatherInfo = withContext(Dispatchers.IO) {
        val response = api.getWeather(city)
        // 用 wttr.in 解析出的城市名（更规范）去 Open-Meteo 拿预报与附加指标
        val area = response.nearestArea?.firstOrNull()?.areaName?.firstOrNull()?.value ?: city
        val forecast = loadForecast(area)
        val uvIndex = loadUvIndex(area)
        val airQuality = loadAirQuality(area)
        val sunTimes = loadSunTimes(area)
        val hourly24h = loadHourly24h(area)
        val info = response.toWeatherInfo(city, forecast, uvIndex, airQuality, sunTimes, hourly24h)
        // 成功后缓存，供下次秒开 / 离线使用
        cache.save(info)
        info
    }

    /** 读取城市天气缓存（不联网）；无缓存返回 null */
    fun readCache(city: String): WeatherInfo? = cache.read(city)

    /** 缓存是否已过期（超过 30 分钟） */
    fun isCacheStale(city: String): Boolean = cache.isStale(city)

    /**
     * 从 Open-Meteo 获取未来 7 天预报。
     * 步骤：城市名 -> 地理编码(经纬度) -> 7 天预报。
     * 任何一步失败都返回空列表（降级为不显示预报，不影响主天气）。
     */
    private suspend fun loadForecast(city: String): List<DailyForecast> {
        return runCatching {
            val geo = openMeteoApi.geocode(city).results?.firstOrNull()
                ?: return@runCatching emptyList()
            val lat = geo.latitude ?: return@runCatching emptyList()
            val lon = geo.longitude ?: return@runCatching emptyList()
            val resp = openMeteoApi.forecast(lat, lon)
            val daily = resp.daily ?: return@runCatching emptyList()
            val times = daily.time ?: return@runCatching emptyList()
            val codes = daily.weatherCode ?: emptyList()
            val maxT = daily.tempMax ?: emptyList()
            val minT = daily.tempMin ?: emptyList()
            val precip = daily.precipProbMax ?: emptyList()

            times.mapIndexed { i, date ->
                DailyForecast(
                    date = formatDate(date),
                    condition = WeatherIcon.conditionZhWmo(codes.getOrElse(i) { 0 }),
                    minTemp = formatTemp(minT.getOrElse(i) { 0.0 }),
                    maxTemp = formatTemp(maxT.getOrElse(i) { 0.0 }),
                    weatherCode = codes.getOrElse(i) { 0 },
                    precipProb = precip.getOrNull(i)
                )
            }
        }.getOrDefault(emptyList())
    }

    /**
     * 解析城市经纬度（复用地理编码）。
     * 定位、紫外线、空气质量等需要经纬度的场景共用。
     */
    private suspend fun resolveLatLon(city: String): Pair<Double, Double>? {
        return runCatching {
            val geo = openMeteoApi.geocode(city).results?.firstOrNull() ?: return@runCatching null
            val lat = geo.latitude ?: return@runCatching null
            val lon = geo.longitude ?: return@runCatching null
            lat to lon
        }.getOrNull()
    }

    /**
     * 获取紫外线指数（Open-Meteo）。失败返回 null。
     */
    private suspend fun loadUvIndex(city: String): String? {
        return runCatching {
            val (lat, lon) = resolveLatLon(city) ?: return@runCatching null
            val uv = openMeteoApi.currentIndices(lat, lon).current?.uvIndex
            uv?.let { formatDecimal(it) }
        }.getOrNull()
    }

    /**
     * 获取空气质量 AQI（Open-Meteo，美国标准）。失败返回 null。
     */
    private suspend fun loadAirQuality(city: String): Int? {
        return runCatching {
            val (lat, lon) = resolveLatLon(city) ?: return@runCatching null
            openMeteoApi.airQuality(lat, lon).current?.usAqi
        }.getOrNull()
    }

    /**
     * 获取日出/日落时间（Open-Meteo 的 daily 字段，取当天）。
     * 返回 Pair<日出, 日落>，均为 "HH:mm"；失败返回 null。
     */
    private suspend fun loadSunTimes(city: String): Pair<String, String>? {
        return runCatching {
            val (lat, lon) = resolveLatLon(city) ?: return@runCatching null
            val daily = openMeteoApi.forecast(lat, lon).daily ?: return@runCatching null
            val sunrise = daily.sunrise?.firstOrNull()
            val sunset = daily.sunset?.firstOrNull()
            if (sunrise == null || sunset == null) return@runCatching null
            formatTime(sunrise) to formatTime(sunset)
        }.getOrNull()
    }

    /**
     * 获取未来 24 小时温度 + 降水概率（Open-Meteo），用于趋势图。失败返回空列表。
     */
    private suspend fun loadHourly24h(city: String): List<HourlyPoint> {
        return runCatching {
            val (lat, lon) = resolveLatLon(city) ?: return@runCatching emptyList()
            val hourly = openMeteoApi.hourly24h(lat, lon).hourly ?: return@runCatching emptyList()
            val times = hourly.time ?: return@runCatching emptyList()
            val temps = hourly.temperature ?: emptyList()
            val precip = hourly.precipProb ?: emptyList()

            times.mapIndexedNotNull { i, time ->
                if (i >= temps.size) return@mapIndexedNotNull null
                HourlyPoint(
                    hour = formatTime(time),
                    temperature = temps[i],
                    precipProb = precip.getOrElse(i) { 0 }
                )
            }
        }.getOrDefault(emptyList())
    }

    /** 把 Double 温度格式化为整数（四舍五入） */
    private fun formatTemp(v: Double): String = v.roundToInt().toString()

    /** 把 Double 格式化为最多 1 位小数（用于紫外线指数） */
    private fun formatDecimal(v: Double): String {
        return if (v == v.toLong().toDouble()) v.toLong().toString()
        else "%.1f".format(v)
    }

    /**
     * 按经纬度反查城市名（用于定位）。
     * @return 城市名，如 "上海"；查询失败返回 null。
     */
    suspend fun resolveCityByLocation(lat: Double, lon: Double): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val response = api.getWeatherByLocation("$lat,$lon")
                response.nearestArea?.firstOrNull()?.areaName?.firstOrNull()?.value
            }.getOrNull()
        }

    /** 把 wttr.in 原始响应转换为业务模型（forecast 与附加指标由 Open-Meteo 提供） */
    private fun WeatherResponse.toWeatherInfo(
        queryCity: String,
        forecast: List<DailyForecast>,
        uvIndex: String?,
        airQuality: Int?,
        sunTimes: Pair<String, String>?,
        hourly24h: List<HourlyPoint>
    ): WeatherInfo {
        val current = currentCondition?.firstOrNull()
        val area = nearestArea?.firstOrNull()?.areaName?.firstOrNull()?.value

        val condition = WeatherIcon.conditionZh(
            current?.weatherDesc?.firstOrNull()?.value ?: "未知"
        )
        val temp = current?.tempC ?: "--"
        val feelsLike = current?.feelsLikeC ?: "--"
        val humidity = current?.humidity ?: "--"
        val windSpeed = current?.windSpeedKmph ?: "--"
        val windDir = WeatherIcon.windDirectionZh(current?.windDir ?: "无风")
        val code = current?.weatherCode?.toIntOrNull() ?: 0

        return WeatherInfo(
            city = area ?: queryCity,
            condition = condition,
            temperature = temp,
            feelsLike = feelsLike,
            humidity = humidity,
            windSpeed = windSpeed,
            windDirection = windDir,
            weatherCode = code,
            uvIndex = uvIndex,
            airQuality = airQuality,
            sunrise = sunTimes?.first,
            sunset = sunTimes?.second,
            forecast = forecast,
            hourly = toHourly(),
            hourly24h = hourly24h
        )
    }

    /** 把 "2026-12-19" 格式化为 "12月19日" */
    private fun formatDate(date: String?): String {
        if (date.isNullOrBlank()) return ""
        val parts = date.split("-")
        return if (parts.size == 3) "${parts[1].toIntOrNull() ?: parts[1]}月${parts[2].toIntOrNull() ?: parts[2]}日"
        else date
    }

    /**
     * 把 Open-Meteo 的时间字符串格式化为 "HH:mm"。
     * 兼容 "2026-12-19T06:52" 与 "2026-12-19T06:52:00" 两种格式。
     */
    private fun formatTime(time: String?): String {
        if (time.isNullOrBlank()) return ""
        // 取 "T" 之后的时分部分
        val idx = time.indexOf('T')
        if (idx >= 0 && idx + 5 <= time.length) {
            return time.substring(idx + 1, idx + 6)  // "HH:mm"
        }
        return time
    }

    /** 解析今天（weather[0]）的逐小时预报 */
    private fun WeatherResponse.toHourly(): List<HourlyForecast> {
        val today = weather?.firstOrNull() ?: return emptyList()
        val hourly = today.hourly ?: return emptyList()
        return hourly.mapNotNull { h ->
            val hour = formatHour(h.time) ?: return@mapNotNull null
            HourlyForecast(
                hour = hour,
                temperature = h.tempC ?: "--",
                weatherCode = h.weatherCode?.toIntOrNull() ?: 0
            )
        }
    }

    /** 把 "500"（wttr.in 用 0-2300 表示时分）格式化为 "05:00" */
    private fun formatHour(time: String?): String? {
        if (time.isNullOrBlank()) return null
        val t = time.trim().toIntOrNull() ?: return null
        val h = t / 100
        val m = t % 100
        return "%02d:00".format(h)
    }
}

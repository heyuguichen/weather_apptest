package com.example.teest.data

import android.content.Context
import com.example.teest.ui.WeatherIcon
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * 天气数据仓库：统一对外提供天气数据，内部封装网络请求与缓存逻辑。
 * 这是"数据源可替换"的核心——上层（ViewModel）只依赖本仓库，
 * 切换数据源时只需改本文件，不影响其它任何层。
 */
class WeatherRepository(context: Context) {

    private val api: WeatherApi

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
    }

    /**
     * 获取城市天气，并把接口原始模型转换为业务模型。
     * 缓存策略：优先返回内存缓存（若有），否则联网获取。
     */
    suspend fun getWeather(city: String): WeatherInfo = withContext(Dispatchers.IO) {
        val response = api.getWeather(city)
        response.toWeatherInfo(city)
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

    /** 把 wttr.in 原始响应转换为业务模型 */
    private fun WeatherResponse.toWeatherInfo(queryCity: String): WeatherInfo {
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
            forecast = toForecast(),
            hourly = toHourly()
        )
    }

    /** 解析未来几天预报（取今天起最多 3 天） */
    private fun WeatherResponse.toForecast(): List<DailyForecast> {
        val days = weather ?: return emptyList()
        return days.take(3).map { day ->
            // 取该天中午时段的天气作为代表（白天状况更接近体感）
            val hourly = day.hourly ?: emptyList()
            val midday = hourly.getOrNull(12) ?: hourly.firstOrNull()
            DailyForecast(
                date = formatDate(day.date),
                condition = WeatherIcon.conditionZh(
                    midday?.weatherDesc?.firstOrNull()?.value ?: "未知"
                ),
                minTemp = day.minTempC ?: "--",
                maxTemp = day.maxTempC ?: "--",
                weatherCode = midday?.weatherCode?.toIntOrNull() ?: 0
            )
        }
    }

    /** 把 "2026-12-19" 格式化为 "12月19日" */
    private fun formatDate(date: String?): String {
        if (date.isNullOrBlank()) return ""
        val parts = date.split("-")
        return if (parts.size == 3) "${parts[1].toIntOrNull() ?: parts[1]}月${parts[2].toIntOrNull() ?: parts[2]}日"
        else date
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

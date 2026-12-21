package com.example.teest.ui

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.teest.R

/**
 * 天气图标工具：根据 wttr.in 的 weatherCode 映射到直观的 emoji 图标。
 * 使用 emoji 而非图片资源，免去引入图标库或位图，跨平台显示稳定。
 *
 * weatherCode 参考 wttr.in 约定：
 * 0 晴 / 1 多云 / 2 阴 / 3 雾 / 4 雨(阵) / 5 雪(阵) / 6 雨 / 7 雪 / 8 雾凇
 */
object WeatherIcon {

    /** 根据天气代码返回对应 emoji 图标 */
    fun icon(code: Int): String = when (code) {
        0 -> "☀️"   // 晴
        1 -> "⛅"   // 多云
        2 -> "☁️"   // 阴
        3 -> "🌫️"   // 雾
        4 -> "🌦️"   // 阵雨
        5 -> "🌨️"   // 阵雪
        6 -> "🌧️"   // 雨
        7 -> "🌨️"   // 雪
        8 -> "🌪️"   // 雾凇/风暴
        9 -> "⛈️"   // 雷阵雨
        else -> "🌡️" // 其它
    }

    /** 大图标的字体大小参考（供 UI 调用） */
    const val LARGE = 88f

    /**
     * 天气语义类别（用于映射图标/背景）。
     * wttr.in 的 weatherCode 实际返回 WWO(World Weather Online) 三位数代码，
     * 这里把它归一到 9 个语义类别，与图标资源一一对应。
     */
    private const val CATE_SUNNY = 0        // 晴
    private const val CATE_PARTLY = 1       // 多云
    private const val CATE_OVERCAST = 2     // 阴
    private const val CATE_FOG = 3          // 雾
    private const val CATE_RAIN = 4         // 雨
    private const val CATE_SNOW = 5         // 雪
    private const val CATE_WIND = 8         // 风/风暴
    private const val CATE_THUNDER = 9      // 雷阵雨

    /**
     * 把 WWO 三位数天气代码归一为语义类别。
     * 兼容旧的 0-9 简易代码（若传入 0-9 则原样作为类别）。
     * 参考 WWO(World Weather Online) weather code 完整标准：
     * - 晴: 113
     * - 多云: 116, 119
     * - 阴: 122
     * - 雾: 143, 248, 260
     * - 雨: 176, 263, 266, 293, 296, 299, 302, 305, 308, 311, 314, 353, 356, 359
     * - 雪: 179, 227, 323, 326, 329, 332, 335, 338, 368, 371
     * - 雨夹雪/冻雨: 182, 185, 281, 284, 317, 320, 350, 362, 365, 374, 377
     * - 雷雨: 200, 386, 389, 392, 395
     */
    private fun categorize(code: Int): Int = when (code) {
        // 旧 0-9 简易代码直接当作类别
        in 0..9 -> code
        // 晴
        113 -> CATE_SUNNY
        // 多云
        116, 119 -> CATE_PARTLY
        // 阴
        122 -> CATE_OVERCAST
        // 雾
        143, 248, 260 -> CATE_FOG
        // 雷雨
        200, 386, 389, 392, 395 -> CATE_THUNDER
        // 雨夹雪/冻雨 -> 归为雪（视觉上更接近雪）
        182, 185, 281, 284, 317, 320, 350, 362, 365, 374, 377 -> CATE_SNOW
        // 雪
        179, 227, 323, 326, 329, 332, 335, 338, 368, 371 -> CATE_SNOW
        // 雨（含小阵雨 353、中到大阵雨 356、暴雨 359）
        176, 263, 266, 293, 296, 299, 302, 305, 308,
        311, 314, 353, 356, 359 -> CATE_RAIN
        // 其它未知代码：兜底归为"阴"
        else -> CATE_OVERCAST
    }

    /**
     * 把 Open-Meteo 的 WMO 天气代码归一为语义类别。
     * Open-Meteo 用的是 WMO(World Meteorological Organization) 标准代码，
     * 与 wttr.in 的 WWO 三位数代码体系不同，需单独映射。
     * 参考 WMO 4677 天气代码表：
     * - 晴: 0, 1
     * - 局部多云: 2
     * - 阴: 3
     * - 雾/雾凇: 45, 48
     * - 毛毛雨: 51, 53, 55, 56, 57
     * - 雨: 61, 63, 65, 66, 67, 80, 81, 82
     * - 雪: 71, 73, 75, 77, 85, 86
     * - 雷暴: 95, 96, 99
     */
    private fun categorizeWmo(code: Int): Int = when (code) {
        0, 1 -> CATE_SUNNY
        2 -> CATE_PARTLY
        3 -> CATE_OVERCAST
        45, 48 -> CATE_FOG
        51, 53, 55, 56, 57 -> CATE_RAIN          // 毛毛雨
        61, 63, 65, 66, 67 -> CATE_RAIN          // 雨
        71, 73, 75, 77 -> CATE_SNOW              // 雪
        80, 81, 82 -> CATE_RAIN                  // 阵雨
        85, 86 -> CATE_SNOW                      // 阵雪
        95, 96, 99 -> CATE_THUNDER               // 雷暴
        else -> CATE_OVERCAST                    // 未知兜底
    }

    /**
     * 根据天气代码返回对应的天气图标图片资源 id（drawable）。
     * 用于替换 emoji，展示随天气自动切换的卡通图标。
     */
    @DrawableRes
    fun iconRes(code: Int): Int = when (categorize(code)) {
        CATE_SUNNY -> R.drawable.weather_icon_cloudy       // 晴
        CATE_PARTLY -> R.drawable.weather_icon_cloudy      // 多云
        CATE_OVERCAST -> R.drawable.weather_icon_overcast  // 阴
        CATE_FOG -> R.drawable.weather_icon_fog            // 雾
        CATE_RAIN -> R.drawable.weather_icon_rain          // 雨
        CATE_SNOW -> R.drawable.weather_icon_snow          // 雪
        CATE_WIND -> R.drawable.weather_icon_wind          // 风/风暴
        CATE_THUNDER -> R.drawable.weather_icon_thunder    // 雷阵雨
        else -> R.drawable.weather_icon_unknown            // 兜底
    }

    /**
     * 根据 WMO 天气代码（Open-Meteo）返回图标资源 id。
     * 内部把 WMO 归一为语义类别后复用现有图标。
     */
    @DrawableRes
    fun iconResWmo(code: Int): Int = when (categorizeWmo(code)) {
        CATE_SUNNY -> R.drawable.weather_icon_cloudy
        CATE_PARTLY -> R.drawable.weather_icon_cloudy
        CATE_OVERCAST -> R.drawable.weather_icon_overcast
        CATE_FOG -> R.drawable.weather_icon_fog
        CATE_RAIN -> R.drawable.weather_icon_rain
        CATE_SNOW -> R.drawable.weather_icon_snow
        CATE_WIND -> R.drawable.weather_icon_wind
        CATE_THUNDER -> R.drawable.weather_icon_thunder
        else -> R.drawable.weather_icon_unknown
    }

    /**
     * 根据 WMO 天气代码（Open-Meteo）返回中文天气状况描述。
     */
    fun conditionZhWmo(code: Int): String = when (categorizeWmo(code)) {
        CATE_SUNNY -> "晴"
        CATE_PARTLY -> "多云"
        CATE_OVERCAST -> "阴"
        CATE_FOG -> "雾"
        CATE_RAIN -> "雨"
        CATE_SNOW -> "雪"
        CATE_WIND -> "风"
        CATE_THUNDER -> "雷阵雨"
        else -> "未知"
    }

    /**
     * 把天气状况描述统一为中文。
     * wttr.in 即便传 lang=zh，weatherDesc 有时仍返回英文，
     * 这里做英文 -> 中文的兜底翻译。
     */
    fun conditionZh(desc: String): String {
        val d = desc.trim()
        return when (d.lowercase()) {
            "sunny", "clear", "fair" -> "晴"
            "partly cloudy" -> "多云"
            "cloudy", "overcast" -> "阴"
            "mist", "fog", "foggy", "haze" -> "雾"
            "light rain shower", "light drizzle", "patchy rain possible",
            "moderate or heavy rain shower", "showers", "light rain shower" -> "阵雨"
            "light rain", "drizzle", "rain", "moderate rain", "heavy rain",
            "heavy rain at times", "moderate rain at times", "torrential rain shower" -> "雨"
            "light snow", "snow", "moderate snow", "heavy snow", "patchy snow possible",
            "light snow showers", "moderate or heavy snow showers", "blizzard", "blowing snow" -> "雪"
            "thundery outbreaks possible", "thunder", "patchy light rain with thunder" -> "雷阵雨"
            "sleet", "light sleet", "moderate or heavy sleet" -> "雨夹雪"
            "freezing fog", "freezing drizzle" -> "冻雾"
            else -> d  // 已是中文或未知，原样返回
        }
    }

    /**
     * 根据天气代码返回一组注意事项（生活提示）。
     * 复用 categorize 归一后的语义类别，针对不同天气给出贴心的出行/生活建议。
     */
    fun tips(code: Int): List<String> = when (categorize(code)) {
        CATE_SUNNY -> listOf(
            "阳光充足，紫外线较强，外出请做好防晒。",
            "天气晴好，适合晾晒衣物和户外活动。",
            "早晚温差可能较大，注意适时增减衣物。"
        )
        CATE_PARTLY -> listOf(
            "多云天气，云层较厚，紫外线较弱但仍需防晒。",
            "天气较为舒适，适合散步、骑行等户外活动。",
            "云量变化较大，出行可随身带件薄外套。"
        )
        CATE_OVERCAST -> listOf(
            "天空阴沉，光线较暗，驾车请开启车灯并减速慢行。",
            "体感偏凉，注意保暖，谨防感冒。",
            "可适当进行室内活动，外出记得带把伞以防突然降雨。"
        )
        CATE_FOG -> listOf(
            "有雾天气，能见度较低，出行注意交通安全。",
            "驾车请开启雾灯、减速慢行，保持安全车距。",
            "雾天空气质量较差，敏感人群尽量减少外出。"
        )
        CATE_RAIN -> listOf(
            "有降雨，外出请携带雨具，注意防滑。",
            "雨天路滑，驾车请减速慢行，保持车距。",
            "气温偏低，注意防潮保暖，谨防感冒。"
        )
        CATE_SNOW -> listOf(
            "有降雪，路面湿滑，出行注意防滑保暖。",
            "驾车请减速慢行，必要时加装防滑链。",
            "气温较低，请做好防寒保暖，谨防冻伤。"
        )
        CATE_WIND -> listOf(
            "风力较大，请收好阳台、窗外的悬挂物。",
            "外出注意远离广告牌、临时搭建物等高空坠物。",
            "大风天气体感更冷，注意防风保暖。"
        )
        CATE_THUNDER -> listOf(
            "有雷雨，请尽量减少外出，避免在大树下或空旷地带逗留。",
            "雷雨时请关闭门窗，远离金属物品和电源。",
            "外出请携带雨具，注意防雷防雨。"
        )
        else -> listOf(
            "天气多变，外出请留意最新天气预报。",
            "注意适时增减衣物，保持良好作息。"
        )
    }

    /**
     * 把 16 方位英文缩写（N/NE/E/...）翻译为中文。
     * wttr.in 的 winddir16Point 返回英文缩写。
     */
    fun windDirectionZh(dir: String): String {
        val d = dir.trim().uppercase()
        return when (d) {
            "N" -> "北风"
            "NNE" -> "北东北风"
            "NE" -> "东北风"
            "ENE" -> "东东北风"
            "E" -> "东风"
            "ESE" -> "东东南风"
            "SE" -> "东南风"
            "SSE" -> "南东南风"
            "S" -> "南风"
            "SSW" -> "南西南风"
            "SW" -> "西南风"
            "WSW" -> "西西南风"
            "W" -> "西风"
            "WNW" -> "西西北风"
            "NW" -> "西北风"
            "NNW" -> "北西北风"
            "CALM", "" -> "无风"
            else -> dir  // 已是中文或未知，原样返回
        }
    }

    /**
     * 根据天气代码返回对应的背景渐变（浅色）。
     * 晴天偏蓝、阴天/多云偏灰、雨雪偏蓝灰、雾偏灰白、雷暴偏深灰。
     * @param isDark 是否深色模式（深色下整体压暗）
     */
    fun backgroundBrush(code: Int, isDark: Boolean = false): Brush {
        val (top, bottom) = when (categorize(code)) {
            CATE_SUNNY -> { // 晴：明亮蓝天
                if (isDark) Color(0xFF0A2A4A) to Color(0xFF10243E)
                else Color(0xFF4D8DFF) to Color(0xFF1E6FFF)
            }
            CATE_PARTLY -> { // 多云：蓝灰
                if (isDark) Color(0xFF2A3A52) to Color(0xFF1E293B)
                else Color(0xFF8FA9C9) to Color(0xFF5B7A9D)
            }
            CATE_OVERCAST -> { // 阴：灰
                if (isDark) Color(0xFF333C48) to Color(0xFF1F2630)
                else Color(0xFF9BA7B5) to Color(0xFF6B7885)
            }
            CATE_FOG -> { // 雾：灰白
                if (isDark) Color(0xFF3A414B) to Color(0xFF262C34)
                else Color(0xFFBCC4CD) to Color(0xFF8A96A3)
            }
            CATE_RAIN -> { // 雨：灰蓝
                if (isDark) Color(0xFF24344B) to Color(0xFF182231)
                else Color(0xFF6E8BA8) to Color(0xFF4A6A8A)
            }
            CATE_SNOW -> { // 雪：浅蓝灰
                if (isDark) Color(0xFF2B3A52) to Color(0xFF1C2738)
                else Color(0xFFA9C3DC) to Color(0xFF7FA0C2)
            }
            CATE_WIND -> { // 风暴：深灰紫
                if (isDark) Color(0xFF2A2A3E) to Color(0xFF1A1A2A)
                else Color(0xFF7B86A0) to Color(0xFF5A6378)
            }
            CATE_THUNDER -> { // 雷阵雨：蓝灰偏暗
                if (isDark) Color(0xFF1E2E48) to Color(0xFF16202F)
                else Color(0xFF5E7CA8) to Color(0xFF3E5A82)
            }
            else -> { // 其它：默认蓝
                if (isDark) Color(0xFF0A2A4A) to Color(0xFF10243E)
                else Color(0xFF4D8DFF) to Color(0xFF1E6FFF)
            }
        }
        return Brush.verticalGradient(listOf(top, bottom))
    }

    /**
     * 根据主题选择背景：
     * - 主题为"跟随天气"（isAuto）时，按天气代码动态切换；
     * - 固定主题时，使用主题定义的渐变（深色下压暗）。
     */
    fun backgroundBrushForTheme(
        theme: BackgroundThemes.ThemeOption,
        code: Int,
        isDark: Boolean = false
    ): Brush {
        if (theme.isAuto) return backgroundBrush(code, isDark)
        val (top, bottom) = theme.colors
        val resolvedTop = if (isDark) darken(top) else top
        val resolvedBottom = if (isDark) darken(bottom) else bottom
        return Brush.verticalGradient(listOf(resolvedTop, resolvedBottom))
    }

    /** 简单的颜色压暗（深色模式下降低亮度） */
    private fun darken(color: Color, factor: Float = 0.6f): Color =
        Color(
            red = color.red * factor,
            green = color.green * factor,
            blue = color.blue * factor,
            alpha = color.alpha
        )

    /**
     * 根据紫外线指数返回中文等级。
     * 参考 WHO 标准：0-2 低 / 3-5 中等 / 6-7 高 / 8-10 很高 / 11+ 极高。
     */
    fun uvLevelZh(uvIndex: String?): String? {
        if (uvIndex == null) return null
        val uv = uvIndex.toDoubleOrNull() ?: return null
        return when {
            uv < 3 -> "弱"
            uv < 6 -> "中等"
            uv < 8 -> "强"
            uv < 11 -> "很强"
            else -> "极强"
        }
    }

    /**
     * 根据空气质量 AQI 指数（美国标准）返回中文等级。
     * 参考 US EPA 标准：0-50 优 / 51-100 良 / 101-150 轻度污染 /
     * 151-200 中度污染 / 201-300 重度污染 / 301+ 严重污染。
     */
    fun airQualityZh(aqi: Int?): String? {
        if (aqi == null) return null
        return when {
            aqi <= 50 -> "优"
            aqi <= 100 -> "良"
            aqi <= 150 -> "轻度污染"
            aqi <= 200 -> "中度污染"
            aqi <= 300 -> "重度污染"
            else -> "严重污染"
        }
    }
}

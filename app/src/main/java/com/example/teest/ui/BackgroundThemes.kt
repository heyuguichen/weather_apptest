package com.example.teest.ui

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * 背景主题定义：用户可在个人主页选择固定配色，或选择"跟随天气"动态背景。
 */
object BackgroundThemes {

    /** 背景主题项 */
    data class ThemeOption(
        val key: String,          // 持久化用的 key
        val label: String,        // 显示名
        val emoji: String,        // 预览图标
        val colors: Pair<Color, Color>,  // 渐变（顶部 -> 底部）
        val isAuto: Boolean = false      // 是否"跟随天气"
    )

    /** 全部主题（第一个为"跟随天气"） */
    val options: List<ThemeOption> = listOf(
        ThemeOption(
            key = "auto",
            label = "跟随天气",
            emoji = "🌤️",
            colors = Color(0xFF4D8DFF) to Color(0xFF1E6FFF),
            isAuto = true
        ),
        ThemeOption("sky", "天空蓝", "🔵", Color(0xFF4D8DFF) to Color(0xFF1E6FFF)),
        ThemeOption("sunset", "落日橙", "🌅", Color(0xFFFF9A5A) to Color(0xFFFF5E62)),
        ThemeOption("forest", "森林绿", "🌲", Color(0xFF43E97B) to Color(0xFF0BA360)),
        ThemeOption("night", "星空紫", "🌌", Color(0xFF7B5CFF) to Color(0xFF2B1B5E)),
        ThemeOption("rose", "樱花粉", "🌸", Color(0xFFFF9A9E) to Color(0xFFFECFEF))
    )

    /** 根据 key 查找主题 */
    fun find(key: String?): ThemeOption =
        options.firstOrNull { it.key == key } ?: options.first()
}

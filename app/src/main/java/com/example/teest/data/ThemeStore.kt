package com.example.teest.data

import android.content.Context
import android.content.SharedPreferences

/**
 * 背景主题存储：持久化用户在个人主页选择的背景主题。
 */
class ThemeStore(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("app_theme", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_BG = "background_theme"
        private const val KEY_CUSTOM = "custom_background"
        private const val KEY_GALLERY = "gallery_images"
        private const val KEY_AVATAR = "avatar_uri"
        private const val KEY_NICKNAME = "nickname"
        private const val DEFAULT_BG = "auto"  // 默认跟随天气
        private const val SEPARATOR = "\u0001"  // 用控制字符分隔，避免与 URI 冲突
    }

    /** 获取当前背景主题 key */
    fun getBackgroundTheme(): String =
        prefs.getString(KEY_BG, DEFAULT_BG) ?: DEFAULT_BG

    /** 设置背景主题 */
    fun setBackgroundTheme(key: String) {
        prefs.edit().putString(KEY_BG, key).apply()
    }

    /** 获取头像图片 URI（可能为空，为空则用默认 emoji） */
    fun getAvatar(): String? =
        prefs.getString(KEY_AVATAR, null)

    /** 设置头像图片 URI */
    fun setAvatar(uri: String) {
        prefs.edit().putString(KEY_AVATAR, uri).apply()
    }

    /** 获取昵称（默认"天气用户"） */
    fun getNickname(): String =
        prefs.getString(KEY_NICKNAME, "天气用户") ?: "天气用户"

    /** 设置昵称 */
    fun setNickname(name: String) {
        prefs.edit().putString(KEY_NICKNAME, name).apply()
    }

    /** 获取自定义背景图片的 URI（可能为空） */
    fun getCustomBackground(): String? =
        prefs.getString(KEY_CUSTOM, null)

    /** 设置自定义背景图片 URI，并追加到图片库（去重） */
    fun setCustomBackground(uri: String) {
        prefs.edit().putString(KEY_CUSTOM, uri).apply()
        addToGallery(uri)
    }

    /** 清除自定义背景图片 */
    fun clearCustomBackground() {
        prefs.edit().remove(KEY_CUSTOM).apply()
    }

    /** 获取图片库（选过的所有图片 URI，按加入顺序） */
    fun getGallery(): List<String> {
        val raw = prefs.getString(KEY_GALLERY, null) ?: return emptyList()
        return raw.split(SEPARATOR).filter { it.isNotBlank() }
    }

    /** 向图片库追加一张图（去重，最新在前） */
    private fun addToGallery(uri: String) {
        val current = getGallery().filter { it != uri }
        val updated = listOf(uri) + current
        prefs.edit().putString(KEY_GALLERY, updated.joinToString(SEPARATOR)).apply()
    }

    /** 从图片库删除某张图 */
    fun removeFromGallery(uri: String) {
        val updated = getGallery().filter { it != uri }
        prefs.edit().putString(KEY_GALLERY, updated.joinToString(SEPARATOR)).apply()
    }
}

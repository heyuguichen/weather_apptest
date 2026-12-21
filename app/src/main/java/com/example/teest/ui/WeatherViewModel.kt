package com.example.teest.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.teest.data.CityStore
import com.example.teest.data.LocationHelper
import com.example.teest.data.ThemeStore
import com.example.teest.data.WeatherInfo
import com.example.teest.data.WeatherRepository
import com.example.teest.data.WidgetCache
import com.example.teest.WeatherWidgetProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** 天气页面 UI 状态 */
data class WeatherUiState(
    val isLoading: Boolean = false,
    val weather: WeatherInfo? = null,
    val error: String? = null,
    val cities: List<String> = emptyList(),
    val currentCity: String = "",
    val isLocating: Boolean = false,
    val backgroundTheme: String = "auto",
    val customBackground: String? = null,
    val galleryImages: List<String> = emptyList(),
    val avatar: String? = null,
    val nickname: String = "天气用户"
)

/**
 * 天气 ViewModel：持有 UI 状态，调用仓库获取数据。
 * 采用 StateFlow 单向数据流，符合 MVVM 架构。
 */
class WeatherViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WeatherRepository(application)
    private val cityStore = CityStore(application)
    private val locationHelper = LocationHelper(application)
    private val themeStore = ThemeStore(application)
    private val widgetCache = WidgetCache(application)

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    init {
        val cities = cityStore.getCities()
        val current = cityStore.getCurrentCity()
        val theme = themeStore.getBackgroundTheme()
        _uiState.value = _uiState.value.copy(
            cities = cities,
            currentCity = current,
            backgroundTheme = theme,
            customBackground = themeStore.getCustomBackground(),
            galleryImages = themeStore.getGallery(),
            avatar = themeStore.getAvatar(),
            nickname = themeStore.getNickname()
        )
        loadWeather(current)
    }

    /** 加载指定城市天气（先显示缓存秒开，再联网刷新；失败自动重试一次） */
    fun loadWeather(city: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null,
                currentCity = city
            )
            cityStore.setCurrentCity(city)

            // 先尝试用缓存秒开（若存在），避免白屏等待
            val cached = repository.readCache(city)
            if (cached != null) {
                _uiState.value = _uiState.value.copy(
                    weather = cached
                )
            }

            var lastError: Exception? = null
            // 最多尝试 2 次（首次 + 重试 1 次）
            repeat(2) { attempt ->
                try {
                    val weather = repository.getWeather(city)
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        weather = weather
                    )
                    // 更新桌面小组件缓存并刷新
                    widgetCache.save(weather)
                    WeatherWidgetProvider.refreshWidgets(getApplication())
                    return@launch
                } catch (e: Exception) {
                    lastError = e
                    if (attempt == 0) {
                        // 首次失败，等 1.5 秒后重试
                        delay(1500)
                    }
                }
            }

            // 联网失败：若有缓存则保留缓存数据，仅在无缓存时提示错误
            if (cached != null) {
                _uiState.value = _uiState.value.copy(isLoading = false)
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "查询失败：${lastError?.message ?: "请检查网络连接"}"
                )
            }
        }
    }

    /** 刷新当前城市天气 */
    fun refresh() {
        loadWeather(_uiState.value.currentCity)
    }

    /** 添加城市，成功则切换过去并加载 */
    fun addCity(city: String) {
        if (cityStore.addCity(city)) {
            _uiState.value = _uiState.value.copy(cities = cityStore.getCities())
            loadWeather(city)
        }
    }

    /** 删除城市 */
    fun removeCity(city: String) {
        cityStore.removeCity(city)
        val cities = cityStore.getCities()
        _uiState.value = _uiState.value.copy(
            cities = cities,
            currentCity = cityStore.getCurrentCity()
        )
        loadWeather(cityStore.getCurrentCity())
    }

    /**
     * 定位当前城市：获取经纬度 → 反查城市名 → 加入城市列表并加载天气。
     * 未授权或定位失败时，静默降级（保持当前城市不变）。
     */
    fun locateCurrentCity() {
        if (!locationHelper.hasPermission()) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLocating = true)
            val result = runCatching {
                val location = locationHelper.getLocation()
                if (location != null) {
                    repository.resolveCityByLocation(location.first, location.second)
                } else null
            }.getOrNull()

            val city = result?.takeIf { it.isNotBlank() }
            _uiState.value = _uiState.value.copy(isLocating = false)

            if (city != null && city != _uiState.value.currentCity) {
                // 定位到的城市加入列表（若不存在）
                cityStore.addCity(city)
                _uiState.value = _uiState.value.copy(cities = cityStore.getCities())
                loadWeather(city)
            }
        }
    }

    /** 更换背景主题 */
    fun setBackgroundTheme(key: String) {
        themeStore.setBackgroundTheme(key)
        _uiState.value = _uiState.value.copy(backgroundTheme = key)
    }

    /** 设置自定义背景图片（本地图片 URI），并加入图片库 */
    fun setCustomBackground(uri: String) {
        themeStore.setCustomBackground(uri)
        _uiState.value = _uiState.value.copy(
            customBackground = uri,
            galleryImages = themeStore.getGallery()
        )
    }

    /** 清除自定义背景图片 */
    fun clearCustomBackground() {
        themeStore.clearCustomBackground()
        _uiState.value = _uiState.value.copy(customBackground = null)
    }

    /** 从图片库删除某张图；若删的是当前背景图，则同步清空背景 */
    fun removeImageFromGallery(uri: String) {
        themeStore.removeFromGallery(uri)
        val currentBg = themeStore.getCustomBackground()
        _uiState.value = _uiState.value.copy(
            galleryImages = themeStore.getGallery(),
            customBackground = currentBg
        )
    }

    /** 设置头像 */
    fun setAvatar(uri: String) {
        themeStore.setAvatar(uri)
        _uiState.value = _uiState.value.copy(avatar = uri)
    }

    /** 设置昵称 */
    fun setNickname(name: String) {
        themeStore.setNickname(name)
        _uiState.value = _uiState.value.copy(nickname = name)
    }
}

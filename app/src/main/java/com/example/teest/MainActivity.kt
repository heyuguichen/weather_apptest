package com.example.teest

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.teest.data.DailyForecast
import com.example.teest.data.HourlyForecast
import com.example.teest.data.HourlyPoint
import com.example.teest.data.WeatherInfo
import com.example.teest.ui.BackgroundThemes
import com.example.teest.ui.WeatherIcon
import com.example.teest.ui.WeatherUiState
import com.example.teest.ui.WeatherViewModel
import com.example.teest.ui.theme.BrandBlue
import com.example.teest.ui.theme.TeestTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TeestTheme {
                WeatherApp()
            }
        }
    }
}

@Composable
fun WeatherApp(viewModel: WeatherViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = androidx.compose.ui.platform.LocalContext.current

    // 是否显示个人主页
    var showProfile by remember { mutableStateOf(false) }
    // 是否显示图片欣赏窗口
    var showGallery by remember { mutableStateOf(false) }

    // 定位权限请求
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.locateCurrentCity()
        }
    }

    // 选图：从相册/文件选择一张图片作为自定义背景
    val imagePickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            // 授予持久读取权限，保证重启后仍能读取该图片
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            viewModel.setCustomBackground(uri.toString())
        }
    }

    // 选头像：从相册/文件选择一张图片作为头像
    val avatarPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            viewModel.setAvatar(uri.toString())
        }
    }

    // 首次进入时：若无定位权限则请求，有则尝试自动定位
    LaunchedEffect(Unit) {
        val hasPermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        if (hasPermission) {
            viewModel.locateCurrentCity()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    if (showGallery) {
        ImageViewerScreen(
            images = state.galleryImages,
            onBack = { showGallery = false },
            onSetAsBackground = { uri ->
                viewModel.setCustomBackground(uri)
                showGallery = false  // 设完背景关闭窗口回到主页
            },
            onDelete = { uri ->
                viewModel.removeImageFromGallery(uri)
            }
        )
    } else if (showProfile) {
        ProfileScreen(
            state = state,
            onBack = { showProfile = false },
            onThemeSelected = viewModel::setBackgroundTheme,
            onPickImage = { imagePickerLauncher.launch("image/*") },
            onClearImage = viewModel::clearCustomBackground,
            onOpenGallery = { showGallery = true },
            onPickAvatar = { avatarPickerLauncher.launch("image/*") },
            onChangeNickname = viewModel::setNickname
        )
    } else {
        WeatherScreen(
            state = state,
            onCitySelected = viewModel::loadWeather,
            onRefresh = viewModel::refresh,
            onAddCity = viewModel::addCity,
            onRemoveCity = viewModel::removeCity,
            onOpenProfile = { showProfile = true },
            onLocate = {
                if (ContextCompat.checkSelfPermission(
                        context, Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(
                        context, Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                ) {
                    viewModel.locateCurrentCity()
                } else {
                    permissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(
    state: WeatherUiState,
    onCitySelected: (String) -> Unit,
    onRefresh: () -> Unit,
    onAddCity: (String) -> Unit,
    onRemoveCity: (String) -> Unit,
    onLocate: () -> Unit,
    onOpenProfile: () -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    val isDark = isSystemInDarkTheme()
    // 根据主题 + 天气代码选择背景渐变
    val theme = BackgroundThemes.find(state.backgroundTheme)
    val backgroundBrush = remember(state.weather?.weatherCode, state.backgroundTheme) {
        WeatherIcon.backgroundBrushForTheme(
            theme, state.weather?.weatherCode ?: 0, isDark
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("天气", fontWeight = FontWeight.Bold) },
                actions = {
                    // 定位按钮（带文字提示）
                    IconButtonWithTip(
                        tip = "定位当前城市",
                        onClick = onLocate,
                        icon = Icons.Filled.MyLocation
                    )
                    IconButtonWithTip(
                        tip = "添加城市",
                        onClick = { showAddDialog = true },
                        icon = Icons.Filled.Add
                    )
                    // 个人主页入口（带文字提示）
                    IconButtonWithTip(
                        tip = "个人主页",
                        onClick = onOpenProfile,
                        icon = Icons.Filled.Person
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        containerColor = Color.Transparent
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // 背景：优先自定义图片，否则主题渐变
            Background(
                customImageUri = state.customBackground,
                fallbackBrush = backgroundBrush
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                // 城市切换栏
                CitySelector(
                    cities = state.cities,
                    currentCity = state.currentCity,
                    onCitySelected = onCitySelected,
                    onRemoveCity = onRemoveCity,
                    onAddCity = { showAddDialog = true }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 主体内容
                when {
                    state.isLoading -> LoadingView()
                    state.error != null -> ErrorView(state.error, onRefresh)
                    state.weather != null -> WeatherContent(state.weather, onRefresh)
                    else -> EmptyView(onRefresh)
                }
            }
        }
    }

    if (showAddDialog) {
        AddCityDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { city ->
                onAddCity(city)
                showAddDialog = false
            }
        )
    }
}

/** 带文字提示的图标按钮（长按/悬停显示 Tooltip） */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun IconButtonWithTip(
    tip: String,
    onClick: () -> Unit,
    icon: ImageVector
) {
    val tooltipState = rememberTooltipState()
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(),
        tooltip = {
            Text(
                tip,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .background(
                        MaterialTheme.colorScheme.inverseSurface,
                        shape = RoundedCornerShape(6.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                color = MaterialTheme.colorScheme.inverseOnSurface
            )
        },
        state = tooltipState
    ) {
        IconButton(onClick = onClick) {
            Icon(icon, contentDescription = tip)
        }
    }
}

/** 城市横向切换栏 */
@Composable
private fun CitySelector(
    cities: List<String>,
    currentCity: String,
    onCitySelected: (String) -> Unit,
    onRemoveCity: (String) -> Unit,
    onAddCity: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Box {
        // 下拉选择框：显示当前城市 + 下拉箭头
        Surface(
            onClick = { menuExpanded = true },
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
            tonalElevation = 2.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    currentCity,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    Icons.Filled.ArrowDropDown,
                    contentDescription = "展开城市列表",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 城市列表弹窗
        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            modifier = Modifier.fillMaxWidth(0.7f)
        ) {
            cities.forEach { city ->
                DropdownMenuItem(
                    text = {
                        Text(
                            city,
                            fontWeight = if (city == currentCity) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    leadingIcon = {
                        if (city == currentCity) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Icon(
                                Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    onClick = {
                        onCitySelected(city)
                        menuExpanded = false
                    },
                    trailingIcon = if (cities.size > 1) {
                        {
                            Icon(
                                Icons.Filled.Close,
                                contentDescription = "删除$city",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable {
                                        onRemoveCity(city)
                                        menuExpanded = false
                                    }
                            )
                        }
                    } else null
                )
            }
            // 添加城市入口
            DropdownMenuItem(
                text = {
                    Text("添加城市", color = MaterialTheme.colorScheme.primary)
                },
                leadingIcon = {
                    Icon(
                        Icons.Filled.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                onClick = {
                    menuExpanded = false
                    onAddCity()
                }
            )
        }
    }
}

/** 加载中 */
@Composable
private fun LoadingView() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(12.dp))
            Text("正在获取天气…", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** 错误态 */
@Composable
private fun ErrorView(message: String, onRetry: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("😕", fontSize = 48.sp)
            Spacer(modifier = Modifier.height(12.dp))
            Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onRetry) {
                Icon(Icons.Filled.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("重试")
            }
        }
    }
}

/** 空态 */
@Composable
private fun EmptyView(onRefresh: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Button(onClick = onRefresh) {
            Icon(Icons.Filled.Refresh, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("加载天气")
        }
    }
}

/** 天气主卡片 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WeatherContent(weather: WeatherInfo, onRefresh: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // 天气大卡片
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 城市名
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        weather.city,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 天气图标（根据 weatherCode 映射到卡通图标）
                Image(
                    painter = painterResource(WeatherIcon.iconRes(weather.weatherCode)),
                    contentDescription = weather.condition,
                    modifier = Modifier.size(120.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // 大温度
                Text(
                    "${weather.temperature}°",
                    fontSize = 72.sp,
                    fontWeight = FontWeight.Light,
                    color = BrandBlue
                )

                // 天气状况
                Text(
                    weather.condition,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(24.dp))

                // 详情网格（带图标，两行三列）
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        WeatherDetailItem(Icons.Filled.Thermostat, "体感", "${weather.feelsLike}°")
                        WeatherDetailItem(Icons.Filled.WaterDrop, "湿度", "${weather.humidity}%")
                        WeatherDetailItem(Icons.Filled.Air, "风速", "${weather.windSpeed}公里/时")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        WeatherDetailItem(Icons.Filled.Explore, "风向", weather.windDirection)
                        WeatherDetailItem(
                            Icons.Filled.WbSunny,
                            "紫外线",
                            weather.uvIndex?.let { "$it（${WeatherIcon.uvLevelZh(it)}）" } ?: "--"
                        )
                        WeatherDetailItem(
                            Icons.Filled.Eco,
                            "空气",
                            weather.airQuality?.let { "${it} ${WeatherIcon.airQualityZh(it)}" } ?: "--"
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 今天逐小时预报
        if (weather.hourly.isNotEmpty()) {
            HourlyCard(weather.hourly)
            Spacer(modifier = Modifier.height(16.dp))
        }

        // 日出日落
        if (weather.sunrise != null || weather.sunset != null) {
            SunTimesCard(weather.sunrise, weather.sunset)
            Spacer(modifier = Modifier.height(16.dp))
        }

        // 24 小时温度/降水趋势图
        if (weather.hourly24h.isNotEmpty()) {
            TrendChartCard(weather.hourly24h)
            Spacer(modifier = Modifier.height(16.dp))
        }

        // 未来几天预报
        if (weather.forecast.isNotEmpty()) {
            ForecastCard(weather.forecast)
            Spacer(modifier = Modifier.height(16.dp))
        }

        // 天气注意事项
        WeatherTipsCard(weather.weatherCode)
        Spacer(modifier = Modifier.height(16.dp))

        // 刷新按钮（长按/悬停显示下拉刷新提示）
        val refreshTooltipState = rememberTooltipState()
        TooltipBox(
            positionProvider = TooltipDefaults.rememberTooltipPositionProvider(),
            tooltip = {
                Text(
                    "下拉刷新",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .background(
                            MaterialTheme.colorScheme.inverseSurface,
                            shape = RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    color = MaterialTheme.colorScheme.inverseOnSurface
                )
            },
            state = refreshTooltipState
        ) {
            Button(
                onClick = onRefresh,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("刷新")
            }
        }
    }
}

/** 天气注意事项卡片（根据天气代码动态生成生活提示） */
@Composable
private fun WeatherTipsCard(weatherCode: Int) {
    val tips = WeatherIcon.tips(weatherCode)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    "天气注意事项",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            tips.forEachIndexed { index, tip ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        "${index + 1}.",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        tip,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/** 今天逐小时预报卡片（竖版列表） */
@Composable
private fun HourlyCard(hourly: List<HourlyForecast>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    "今日逐小时",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            hourly.forEach { hour ->
                HourlyItem(hour)
            }
        }
    }
}

/** 日出日落卡片 */
@Composable
private fun SunTimesCard(sunrise: String?, sunset: String?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.WbSunny,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    "日出日落",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🌅", fontSize = 32.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        sunrise ?: "--",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "日出",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                // 分隔线
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(48.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🌇", fontSize = 32.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        sunset ?: "--",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "日落",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/** 24 小时温度/降水趋势图卡片 */
@Composable
private fun TrendChartCard(points: List<HourlyPoint>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.WaterDrop,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    "24 小时趋势",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.weight(1f))
                // 图例
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(Color(0xFFFF7043), CircleShape)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("温度", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(Color(0xFF42A5F5), CircleShape)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("降水", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            TrendChart(points)
        }
    }
}

/** 用 Canvas 绘制 24 小时温度折线 + 降水柱状图 */
@Composable
private fun TrendChart(points: List<HourlyPoint>) {
    val tempColor = Color(0xFFFF7043)   // 橙色：温度折线
    val rainColor = Color(0xFF42A5F5)   // 蓝色：降水柱
    val axisColor = MaterialTheme.colorScheme.outlineVariant

    // 温度范围
    val temps = points.map { it.temperature }
    val minT = temps.minOrNull() ?: 0.0
    val maxT = temps.maxOrNull() ?: 1.0
    val tempRange = (maxT - minT).takeIf { it > 0.1 } ?: 1.0

    // 降水范围
    val precipMax = (points.maxOfOrNull { it.precipProb } ?: 0).coerceAtLeast(1)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
    ) {
        val w = size.width
        val h = size.height
        val chartTop = 12.dp.toPx()      // 顶部留白
        val chartBottom = h - 20.dp.toPx() // 底部留白给时间轴
        val chartHeight = chartBottom - chartTop

        if (points.size < 2) return@Canvas

        val stepX = w / (points.size - 1)

        // 绘制降水柱状图（半透明蓝色）
        val barWidth = stepX * 0.55f
        points.forEachIndexed { i, p ->
            val barHeight = (p.precipProb.toFloat() / precipMax) * chartHeight
            val x = i * stepX
            drawRect(
                color = rainColor.copy(alpha = 0.35f),
                topLeft = androidx.compose.ui.geometry.Offset(x - barWidth / 2, chartBottom - barHeight),
                size = androidx.compose.ui.geometry.Size(barWidth, barHeight)
            )
        }

        // 绘制温度折线
        val path = Path()
        points.forEachIndexed { i, p ->
            val x = i * stepX
            val y = chartTop + ((maxT - p.temperature) / tempRange * chartHeight).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(
            path = path,
            color = tempColor,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
        )

        // 绘制温度数据点
        points.forEachIndexed { i, p ->
            val x = i * stepX
            val y = chartTop + ((maxT - p.temperature) / tempRange * chartHeight).toFloat()
            drawCircle(color = tempColor, radius = 3.dp.toPx(), center = androidx.compose.ui.geometry.Offset(x, y))
        }

        // 时间轴标签（每 6 个点显示一个，避免拥挤）
        val labelStep = ((points.size + 5) / 6).coerceAtLeast(1)
        points.forEachIndexed { i, p ->
            if (i % labelStep == 0) {
                val x = i * stepX
                // 用 Compose 文本绘制在 Canvas 上需要 drawContext，这里简单留白，由下方用 Row 显示
            }
        }
    }

    // 时间轴标签（用 Compose 文本，替代 Canvas 内绘制）
    val labelStep = ((points.size + 5) / 6).coerceAtLeast(1)
    Row(modifier = Modifier.fillMaxWidth()) {
        points.forEachIndexed { i, p ->
            if (i % labelStep == 0) {
                Text(
                    p.hour,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

/** 逐小时单行（竖版列表项） */
@Composable
private fun HourlyItem(hour: HourlyForecast) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 时间
        Text(
            hour.hour,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(64.dp)
        )
        // 图标
        Image(
            painter = painterResource(WeatherIcon.iconRes(hour.weatherCode)),
            contentDescription = null,
            modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        // 温度（右对齐）
        Text(
            "${hour.temperature}°",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = androidx.compose.ui.text.style.TextAlign.End
        )
    }
}

/** 未来几天预报卡片（横向滑动查看每天天气） */
@Composable
private fun ForecastCard(forecast: List<DailyForecast>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    "未来天气预报",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    "左右滑动查看",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            // 横向滑动的每日天气卡片
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                forecast.forEach { day ->
                    DailyCard(day)
                }
            }
        }
    }
}

/** 单日天气卡片（横向滑动中的一张） */
@Composable
private fun DailyCard(day: DailyForecast) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
    ) {
        Column(
            modifier = Modifier
                .width(96.dp)
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 日期
            Text(
                day.date,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            // 天气图标
            Image(
                painter = painterResource(WeatherIcon.iconResWmo(day.weatherCode)),
                contentDescription = day.condition,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            // 天气状况
            Text(
                day.condition,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(6.dp))
            // 温度范围
            Text(
                "${day.maxTemp}°",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                "${day.minTemp}°",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            // 降水概率（有数据时显示）
            if (day.precipProb != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "💧",
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        "${day.precipProb}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF42A5F5),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

/** 天气详情单项（带图标） */
@Composable
private fun WeatherDetailItem(icon: ImageVector, label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** 添加城市对话框 */
@Composable
private fun AddCityDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("添加城市") },
        text = {
            Column {
                Text(
                    "输入城市名（支持中文），如：上海、广州、成都",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("城市名") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(input.trim()) },
                enabled = input.isNotBlank()
            ) {
                Text("确定")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

/** 个人主页：展示信息 + 更换背景主题 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileScreen(
    state: WeatherUiState,
    onBack: () -> Unit,
    onThemeSelected: (String) -> Unit,
    onPickImage: () -> Unit,
    onClearImage: () -> Unit,
    onOpenGallery: () -> Unit,
    onPickAvatar: () -> Unit,
    onChangeNickname: (String) -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val currentTheme = BackgroundThemes.find(state.backgroundTheme)
    val backgroundBrush = remember(state.backgroundTheme) {
        WeatherIcon.backgroundBrushForTheme(
            currentTheme, state.weather?.weatherCode ?: 0, isDark
        )
    }

    // 头像选择 / 昵称编辑 弹窗状态
    var showEditAvatar by remember { mutableStateOf(false) }
    var showEditNickname by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("个人主页", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        containerColor = Color.Transparent
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // 背景：优先自定义图片，否则主题渐变
            Background(
                customImageUri = state.customBackground,
                fallbackBrush = backgroundBrush
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // 头像 + 昵称
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 头像（点击更换）
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .size(64.dp)
                                .clickable { showEditAvatar = true }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (state.avatar != null) {
                                    AsyncImage(
                                        model = state.avatar,
                                        contentDescription = "头像",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Text("🕶️", fontSize = 32.sp)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            // 昵称（点击修改）
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { showEditNickname = true }
                            ) {
                                Text(
                                    state.nickname,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    Icons.Filled.Edit,
                                    contentDescription = "修改昵称",
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "关注城市：${state.cities.size} 个",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 更换背景主题
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                    )
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            "更换背景",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "选择你喜欢的背景主题，立即生效",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        // 主题网格（2 列）
                        val options = BackgroundThemes.options
                        val columns = 2
                        options.chunked(columns).forEach { rowOptions ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowOptions.forEach { option ->
                                    ThemeCard(
                                        option = option,
                                        selected = option.key == state.backgroundTheme,
                                        onClick = { onThemeSelected(option.key) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                // 补齐空位（保证对齐）
                                repeat(columns - rowOptions.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        // 恢复默认主题按钮
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedButton(
                            onClick = { onThemeSelected("auto") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            enabled = state.backgroundTheme != "auto"
                        ) {
                            Icon(Icons.Filled.Restore, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("恢复默认主题（跟随天气）")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 自定义背景（选本地图片）
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                    )
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            "自定义背景",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "从相册选择一张图片作为背景，天气页和个人主页都会生效",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        // 选图按钮
                        Button(
                            onClick = onPickImage,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Filled.Image, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("选择图片")
                        }

                        // 清除按钮（仅当已有自定义背景时显示）
                        if (state.customBackground != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = onClearImage,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("清除自定义背景")
                            }
                        }

                        // 图片欣赏入口
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onOpenGallery,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            enabled = state.galleryImages.isNotEmpty()
                        ) {
                            Icon(Icons.Filled.Collections, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (state.galleryImages.isEmpty()) "暂无图片，先选择图片" else "图片欣赏（${state.galleryImages.size} 张）")
                        }
                    }
                }
            }
        }
    }

    // 选择头像对话框
    if (showEditAvatar) {
        AlertDialog(
            onDismissRequest = { showEditAvatar = false },
            title = { Text("更换头像") },
            text = { Text("从相册选择一张图片作为你的头像") },
            confirmButton = {
                TextButton(onClick = {
                    showEditAvatar = false
                    onPickAvatar()
                }) {
                    Text("选择图片")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditAvatar = false }) {
                    Text("取消")
                }
            }
        )
    }

    // 修改昵称对话框
    if (showEditNickname) {
        var input by remember { mutableStateOf(state.nickname) }
        AlertDialog(
            onDismissRequest = { showEditNickname = false },
            title = { Text("修改昵称") },
            text = {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    singleLine = true,
                    placeholder = { Text("输入昵称") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val name = input.trim()
                        if (name.isNotEmpty()) {
                            onChangeNickname(name)
                        }
                        showEditNickname = false
                    },
                    enabled = input.isNotBlank()
                ) {
                    Text("确定")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditNickname = false }) {
                    Text("取消")
                }
            }
        )
    }
}

/** 背景主题卡片 */
@Composable
private fun ThemeCard(
    option: BackgroundThemes.ThemeOption,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (selected) 4.dp else 1.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(option.colors.first, option.colors.second))
                )
                .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(option.emoji, fontSize = 28.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                option.label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
            if (selected) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.9f)
                ) {
                    Text(
                        "✓",
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                        color = Color.Black,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

/**
 * 背景组件：优先显示用户自定义图片，否则回退到主题渐变。
 * 铺满整个父容器（Box），作为最底层的背景层。
 */
@Composable
private fun Background(
    customImageUri: String?,
    fallbackBrush: Brush
) {
    if (customImageUri != null) {
        // 自定义图片：铺满并裁切，覆盖一层半透明黑以提升前景可读性
        AsyncImage(
            model = customImageUri,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.25f))
        )
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(fallbackBrush)
        )
    }
}

/**
 * 图片欣赏窗口：全屏沉浸式查看器。
 * - 左右滑动切换图片（HorizontalPager）
 * - 点按屏幕切换 UI（顶部返回 + 页码）的显隐
 * - 底部操作栏：设为背景 / 删除当前图
 * - 纯黑背景，无天气信息干扰
 */
@Composable
private fun ImageViewerScreen(
    images: List<String>,
    onBack: () -> Unit,
    onSetAsBackground: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    // 是否显示 UI（点按切换）
    var showUi by remember { mutableStateOf(true) }

    val pagerState = rememberPagerState(pageCount = { images.size })

    // 删除后若页码越界，自动回退到最后一个有效页
    LaunchedEffect(images.size) {
        if (images.isNotEmpty() && pagerState.currentPage >= images.size) {
            pagerState.scrollToPage(images.size - 1)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (images.isEmpty()) {
            // 空态
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("📷", fontSize = 48.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "还没有图片，请先在个人主页选择图片",
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        } else {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { showUi = !showUi },
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = images[page],
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // 顶部返回按钮：常驻显示，方便随时退出
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(4.dp)
                .background(Color.Black.copy(alpha = 0.4f), CircleShape)
        ) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "返回",
                tint = Color.White
            )
        }

        // 页码 + 底部提示（点按可隐藏）
        if (showUi) {
            // 顶部页码
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 12.dp)
            ) {
                if (images.isNotEmpty()) {
                    Text(
                        "${pagerState.currentPage + 1} / ${images.size}",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // 底部操作栏 + 提示
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f))
                        )
                    )
                    .padding(16.dp)
            ) {
                if (images.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // 设为背景
                        Button(
                            onClick = {
                                onSetAsBackground(images[pagerState.currentPage])
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("设为背景")
                        }
                        // 删除
                        OutlinedButton(
                            onClick = {
                                onDelete(images[pagerState.currentPage])
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("删除")
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Text(
                    "点击屏幕隐藏 / 显示界面 · 左右滑动切换",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 12.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

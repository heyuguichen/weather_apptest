package com.example.teest.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import androidx.core.content.ContextCompat
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

/**
 * 定位辅助类：基于系统 LocationManager 获取经纬度（零第三方依赖）。
 * 优先使用 GPS，其次网络定位；在设定超时内拿不到则返回 null。
 */
class LocationHelper(private val context: Context) {

    private val locationManager =
        context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    /** 是否已授予定位权限 */
    fun hasPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * 获取最近一次已知定位，超时返回 null。
     * 采用协程挂起，避免阻塞主线程。
     */
    suspend fun getLocation(timeoutMs: Long = 10_000): Pair<Double, Double>? {
        if (!hasPermission()) return null

        return withTimeoutOrNull(timeoutMs) {
            suspendCancellableCoroutine { cont ->
                // 先尝试拿缓存定位
                val cached = try {
                    locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                        ?: locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                } catch (_: SecurityException) {
                    null
                }

                if (cached != null) {
                    cont.resume(cached.latitude to cached.longitude)
                    return@suspendCancellableCoroutine
                }

                var finished = false
                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        if (!finished) {
                            finished = true
                            try { locationManager.removeUpdates(this) } catch (_: Exception) {}
                            cont.resume(location.latitude to location.longitude)
                        }
                    }

                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                    override fun onProviderEnabled(provider: String) {}
                    override fun onProviderDisabled(provider: String) {
                        if (!finished) {
                            finished = true
                            cont.resume(null)
                        }
                    }
                }

                try {
                    locationManager.requestLocationUpdates(
                        LocationManager.NETWORK_PROVIDER,
                        0L, 0f, listener
                    )
                } catch (_: SecurityException) {
                    if (!finished) {
                        finished = true
                        cont.resume(null)
                    }
                }
            }
        }
    }
}

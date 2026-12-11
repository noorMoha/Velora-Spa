package com.veloraspa.app.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

class SpaSystemReceiver(
    private val onAirplaneModeChanged: (Boolean) -> Unit,
    private val onBatteryStatusChanged: (Boolean) -> Unit,
    private val onNetworkChanged: (Boolean) -> Unit
) : BroadcastReceiver() {

    @Suppress("DEPRECATION")
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_AIRPLANE_MODE_CHANGED -> {
                val isAirplaneModeOn = intent.getBooleanExtra("state", false)
                onAirplaneModeChanged(isAirplaneModeOn)
            }

            Intent.ACTION_BATTERY_LOW -> {
                onBatteryStatusChanged(true)
            }

            Intent.ACTION_BATTERY_OKAY -> {
                onBatteryStatusChanged(false)
            }

            ConnectivityManager.CONNECTIVITY_ACTION -> {
                onNetworkChanged(isInternetConnected(context))
            }
        }
    }
}

private fun isInternetConnected(context: Context): Boolean {
    val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = connectivityManager.activeNetwork ?: return false
    val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

@Composable
@Suppress("DEPRECATION")
fun ObserveSystemBroadcasts(
    onAirplaneModeChanged: (Boolean) -> Unit,
    onBatteryStatusChanged: (Boolean) -> Unit,
    onNetworkChanged: (Boolean) -> Unit
) {
    val context = LocalContext.current

    DisposableEffect(context) {
        val receiver = SpaSystemReceiver(
            onAirplaneModeChanged = onAirplaneModeChanged,
            onBatteryStatusChanged = onBatteryStatusChanged,
            onNetworkChanged = onNetworkChanged
        )

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_AIRPLANE_MODE_CHANGED)
            addAction(Intent.ACTION_BATTERY_LOW)
            addAction(Intent.ACTION_BATTERY_OKAY)
            addAction(ConnectivityManager.CONNECTIVITY_ACTION)
        }

        ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_EXPORTED
        )

        onDispose {
            context.unregisterReceiver(receiver)
        }
    }
}
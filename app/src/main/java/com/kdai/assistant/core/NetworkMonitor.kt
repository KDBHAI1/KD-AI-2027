package com.kdai.assistant.core

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

/** Real online/offline status from Android. */
class NetworkMonitor(context: Context) {
    private val cm = context.getSystemService(ConnectivityManager::class.java)

    val isOnline: Flow<Boolean> = callbackFlow {
        val cb = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { trySend(isOnlineNow(cm)) }
            override fun onLost(network: Network) { trySend(isOnlineNow(cm)) }
        }
        cm.registerDefaultNetworkCallback(cb)
        trySend(isOnlineNow(cm))
        awaitClose { cm.unregisterNetworkCallback(cb) }
    }.distinctUntilChanged()

    companion object {
        fun isOnlineNow(cm: ConnectivityManager): Boolean {
            val n = cm.activeNetwork ?: return false
            val c = cm.getNetworkCapabilities(n) ?: return false
            return c.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }

        fun isOnlineNow(ctx: Context): Boolean =
            isOnlineNow(ctx.getSystemService(ConnectivityManager::class.java))
    }
}

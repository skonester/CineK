package com.hhst.youtubelite.player.engine

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.LoadControl
import androidx.media3.exoplayer.analytics.PlayerId
import androidx.media3.exoplayer.source.TrackGroupArray
import androidx.media3.exoplayer.trackselection.ExoTrackSelection
import androidx.media3.exoplayer.upstream.Allocator
import androidx.media3.exoplayer.upstream.DefaultAllocator

/**
 * Network-adaptive [LoadControl] that starts playback quickly and dynamically
 * switches between a battery-saving Wi-Fi buffer and a smooth cellular buffer.
 */
@UnstableApi
internal class AdaptiveLoadControl(
    context: Context?,
    private val isUnmeteredProvider: (() -> Boolean)? = null,
    targetBufferBytes: Int = mediaBufferBudgetBytes(Runtime.getRuntime().maxMemory()),
) : LoadControl {

    private val allocator = DefaultAllocator(true, C.DEFAULT_BUFFER_SEGMENT_SIZE)
    private val wifiControl: DefaultLoadControl = createBufferLoadControl(
        allocator = allocator,
        minBufferMs = WIFI_MIN_BUFFER_MS,
        maxBufferMs = WIFI_MAX_BUFFER_MS,
        targetBufferBytes = targetBufferBytes,
    )
    private val mobileControl: DefaultLoadControl = createBufferLoadControl(
        allocator = allocator,
        minBufferMs = MOBILE_MIN_BUFFER_MS,
        maxBufferMs = MOBILE_MAX_BUFFER_MS,
        targetBufferBytes = targetBufferBytes,
    )
    private val shortsControl: DefaultLoadControl = DefaultLoadControl.Builder()
        .setAllocator(allocator)
        .setBufferDurationsMs(
            SHORTS_MIN_BUFFER_MS,
            SHORTS_MAX_BUFFER_MS,
            SHORTS_BUFFER_FOR_PLAYBACK_MS,
            SHORTS_BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS,
        )
        .setTargetBufferBytes(targetBufferBytes)
        .setPrioritizeTimeOverSizeThresholds(false)
        .build()

    @Volatile
    var shortsMode: Boolean = false

    private val connectivityManager: ConnectivityManager? = if (isUnmeteredProvider == null) {
        runCatching {
            context?.applicationContext?.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        }.getOrNull()
    } else null

    @Volatile
    private var unmetered: Boolean = isUnmeteredProvider?.invoke() ?: readUnmetered(connectivityManager)

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
            unmetered = networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
        }

        override fun onLost(network: Network) {
            unmetered = readUnmetered(connectivityManager)
        }
    }

    init {
        if (isUnmeteredProvider == null) {
            runCatching { connectivityManager?.registerDefaultNetworkCallback(networkCallback) }
        }
    }

    private fun activeControl(): DefaultLoadControl {
        if (shortsMode) return shortsControl
        val useWifi = isUnmeteredProvider?.invoke() ?: unmetered
        return if (useWifi) wifiControl else mobileControl
    }

    override fun onPrepared(playerId: PlayerId) {
        wifiControl.onPrepared(playerId)
        mobileControl.onPrepared(playerId)
        shortsControl.onPrepared(playerId)
    }

    override fun onTracksSelected(
        parameters: LoadControl.Parameters,
        trackGroups: TrackGroupArray,
        trackSelections: Array<out ExoTrackSelection?>,
    ) {
        wifiControl.onTracksSelected(parameters, trackGroups, trackSelections)
        mobileControl.onTracksSelected(parameters, trackGroups, trackSelections)
        shortsControl.onTracksSelected(parameters, trackGroups, trackSelections)
    }

    override fun onStopped(playerId: PlayerId) {
        wifiControl.onStopped(playerId)
        mobileControl.onStopped(playerId)
        shortsControl.onStopped(playerId)
    }

    override fun onReleased(playerId: PlayerId) {
        if (isUnmeteredProvider == null) {
            runCatching { connectivityManager?.unregisterNetworkCallback(networkCallback) }
        }
        wifiControl.onReleased(playerId)
        mobileControl.onReleased(playerId)
        shortsControl.onReleased(playerId)
    }

    override fun getAllocator(playerId: PlayerId): Allocator = allocator

    override fun getBackBufferDurationUs(playerId: PlayerId): Long = 0L

    override fun retainBackBufferFromKeyframe(playerId: PlayerId): Boolean = false

    override fun shouldContinueLoading(parameters: LoadControl.Parameters): Boolean =
        activeControl().shouldContinueLoading(parameters)

    override fun shouldStartPlayback(parameters: LoadControl.Parameters): Boolean =
        activeControl().shouldStartPlayback(parameters)

    companion object {
        const val BUFFER_FOR_PLAYBACK_MS = 500
        const val BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS = 1_500
        const val WIFI_MIN_BUFFER_MS = 25_000
        const val WIFI_MAX_BUFFER_MS = 60_000
        const val MOBILE_MIN_BUFFER_MS = 8_000
        const val MOBILE_MAX_BUFFER_MS = 20_000
        const val SHORTS_MIN_BUFFER_MS = 4_000
        const val SHORTS_MAX_BUFFER_MS = 15_000
        const val SHORTS_BUFFER_FOR_PLAYBACK_MS = 250
        const val SHORTS_BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS = 500

        private fun readUnmetered(cm: ConnectivityManager?): Boolean = runCatching {
            val active = cm?.activeNetwork ?: return@runCatching false
            cm.getNetworkCapabilities(active)
                ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED) == true
        }.getOrDefault(false)

        fun createBufferLoadControl(
            allocator: DefaultAllocator,
            minBufferMs: Int,
            maxBufferMs: Int,
            targetBufferBytes: Int,
        ): DefaultLoadControl = DefaultLoadControl.Builder()
            .setAllocator(allocator)
            .setBufferDurationsMs(
                minBufferMs,
                maxBufferMs,
                BUFFER_FOR_PLAYBACK_MS,
                BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS,
            )
            .setTargetBufferBytes(targetBufferBytes)
            .setPrioritizeTimeOverSizeThresholds(false)
            .build()
    }
}

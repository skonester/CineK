// Modified for CineK on 2026-12-30. See android/NOTICE.md.
package com.hhst.youtubelite.player

import android.app.Activity
import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import com.hhst.youtubelite.extension.ExtensionManager
import com.hhst.youtubelite.extension.PreferenceKeys
import com.hhst.youtubelite.ui.tv.isYouTubeScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.koin.java.KoinJavaComponent.getKoin

internal class PlaybackLifecycle : Application.ActivityLifecycleCallbacks {
    private val main = Handler(Looper.getMainLooper())
    private var started = 0
    private val background = Runnable {
        if (started != 0) return@Runnable
        PlaybackSession.player.value?.let { player ->
            player.setVideoPowerSave(true)
            if (!player.audioOnlyBackground) player.setVideoVisible(false)
            if (!getKoin().get<ExtensionManager>().isEnabled(PreferenceKeys.ENABLE_BACKGROUND_PLAY))
                player.pauseForBackground()
        }
    }

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> {
                    _screenOff.value = true
                    main.removeCallbacks(background)
                    PlaybackSession.player.value?.let { player ->
                        player.setVideoPowerSave(true)
                        if (!player.audioOnlyBackground) player.setVideoVisible(false)
                    }
                }
                Intent.ACTION_SCREEN_ON, Intent.ACTION_USER_PRESENT -> {
                    _screenOff.value = false
                    if (started > 0) {
                        PlaybackSession.player.value?.let { player ->
                            if (!player.audioOnlyBackground) {
                                player.setVideoPowerSave(false)
                                player.setVideoVisible(player.uiState.value.visible)
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onActivityStarted(activity: Activity) {
        if (!isYouTubeScreen(activity)) return
        started++
        main.removeCallbacks(background)
        PlaybackSession.player.value?.let { player ->
            if (!player.audioOnlyBackground && !_screenOff.value) {
                player.setVideoPowerSave(false)
                player.setVideoVisible(player.uiState.value.visible)
            }
        }
    }

    override fun onActivityResumed(activity: Activity) {
        if (!isYouTubeScreen(activity)) return
        // A navigation handoff ends when the destination owns the foreground,
        // not when the source activity behind it comes back or dies.
        com.hhst.youtubelite.core.PipAutoEnter.onActivityResumed(activity)
    }

    override fun onActivityStopped(activity: Activity) {
        if (!isYouTubeScreen(activity)) return
        started = (started - 1).coerceAtLeast(0)
        main.postDelayed(background, 700)
    }

    override fun onActivityCreated(activity: Activity, state: Bundle?) = Unit
    override fun onActivityPaused(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, state: Bundle) = Unit
    override fun onActivityDestroyed(activity: Activity) = Unit

    companion object {
        private val _screenOff = MutableStateFlow(false)
        val screenOff: StateFlow<Boolean> = _screenOff.asStateFlow()

        @Volatile private var registered = false

        fun register(application: Application) {
            if (registered) return
            registered = true
            val lifecycle = PlaybackLifecycle()
            application.registerActivityLifecycleCallbacks(lifecycle)
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_SCREEN_OFF)
                addAction(Intent.ACTION_SCREEN_ON)
                addAction(Intent.ACTION_USER_PRESENT)
            }
            ContextCompat.registerReceiver(
                application,
                lifecycle.screenReceiver,
                filter,
                ContextCompat.RECEIVER_NOT_EXPORTED,
            )
        }
    }
}

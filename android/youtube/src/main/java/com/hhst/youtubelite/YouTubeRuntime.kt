package com.hhst.youtubelite

import android.app.Application
import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.webkit.WebSettings
import androidx.work.Configuration
import androidx.work.WorkManager
import com.hhst.youtubelite.core.Constants
import com.hhst.youtubelite.di.appModule
import com.hhst.youtubelite.diagnostics.AppLog
import com.hhst.youtubelite.downloader.engine.DownloadNetworkRestore
import com.hhst.youtubelite.downloader.engine.DownloadNotificationWatcher
import com.hhst.youtubelite.downloader.engine.DownloadStartupReconciler
import com.hhst.youtubelite.downloader.engine.KoinDownloadWorkerFactory
import com.hhst.youtubelite.extension.ExtensionManager
import com.hhst.youtubelite.extractor.EjsRuntimeProcess
import com.hhst.youtubelite.extractor.Promise
import com.hhst.youtubelite.home.HomeActivity
import com.hhst.youtubelite.player.datasource.PlayerDataSource
import com.hhst.youtubelite.ui.tv.TvFocusRing
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

/**
 * The YouTube section's process-wide state, started from the host app's Application.
 * Playback and downloads start separately, when a screen first needs them.
 */
object YouTubeRuntime {
    private lateinit var app: Application

    @Volatile var mediaRuntimeStarted = false
        private set

    /** The host Application must return this from its [Configuration.Provider]; downloads resume through it. */
    val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(KoinDownloadWorkerFactory()).build()

    /** Opens the YouTube home screen over the current one; Back returns to the caller. */
    fun homeIntent(context: Context): Intent = Intent(context, HomeActivity::class.java)

    /** Call first in Application.onCreate. True means this process only runs the script service. */
    fun isScriptProcess(application: Application): Boolean {
        AppLog.initialize(application)
        return EjsRuntimeProcess.initialize(application)
    }

    fun initialize(application: Application) {
        if (GlobalContext.getOrNull() != null) return
        app = application
        com.hhst.youtubelite.core.YoutubeThumbnail.initialize(app)
        // Restore only for this exact WebView and OS build. Playback need not initialize
        // Chromium on the main thread just to read the same User-Agent on every cold open.
        userAgentStamp()?.let { stamp ->
            app.getSharedPreferences("webview-runtime", MODE_PRIVATE).let { saved ->
                if (saved.getString("stamp", null) == stamp) {
                    Constants.genuineUserAgent = saved.getString("user-agent", "").orEmpty()
                }
            }
        }
        com.hhst.youtubelite.data.media.MediaSession.initialize(com.hhst.youtubelite.data.media.PreferencesAuthStore(app)) {
            GlobalContext.get().get<ExtensionManager>()
                .isEnabled(com.hhst.youtubelite.extension.PreferenceKeys.PRIVATE_BROWSING)
        }
        startKoin {
            androidLogger(Level.ERROR)
            androidContext(app)
            modules(appModule)
        }
        // Home card warm-up still prepares the web fallback while browsing. A direct VOD
        // cold-open must not start an unused JS runtime alongside its first media requests.
        com.hhst.youtubelite.player.PlaybackLifecycle.register(app)
        TvFocusRing.register(app)
        // Publish the persisted appearance before the first activity composes.
        com.hhst.youtubelite.ui.theme.AppAppearance.update(GlobalContext.get().get<ExtensionManager>().themeMode())
    }

    @Synchronized fun startMediaRuntime() {
        if (mediaRuntimeStarted) return
        if (Constants.genuineUserAgent.isBlank()) {
            runCatching { WebSettings.getDefaultUserAgent(app) }.getOrNull()?.takeIf { it.isNotBlank() }?.let { ua ->
                Constants.genuineUserAgent = ua
                userAgentStamp()?.let { stamp ->
                    app.getSharedPreferences("webview-runtime", MODE_PRIVATE).edit()
                        .putString("stamp", stamp).putString("user-agent", ua).apply()
                }
            }
        }
        com.hhst.youtubelite.core.PreferenceStore.app(app).let { kv ->
            if (!kv.getBool("youtube-engine-v1-migrated", false)) {
                kv.keys().filter { it.startsWith("extractor:stream:") || it == "extractor:client_order" }
                    .forEach(kv::remove)
                kv.putBool("youtube-engine-v1-migrated", true)
            }
        }
        WorkManager.getInstance(app)
        Promise.DEFAULT_SCOPE.launch {
            PlayerDataSource.precache(app)
        }
        Promise.DEFAULT_SCOPE.launch {
            GlobalContext.get().get<DownloadStartupReconciler>().reconcile()
        }
        GlobalContext.get().get<DownloadNotificationWatcher>().start()
        DownloadNetworkRestore.start(app)
        mediaRuntimeStarted = true
    }

    private fun userAgentStamp(): String? = runCatching {
        val provider = android.webkit.WebView.getCurrentWebViewPackage() ?: return@runCatching null
        "${provider.packageName}:${androidx.core.content.pm.PackageInfoCompat.getLongVersionCode(provider)}:${android.os.Build.FINGERPRINT}"
    }.getOrNull()
}

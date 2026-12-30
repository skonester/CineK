/*
 * Adapted from ApertureApp.kt in Aperture by XDanfr (https://github.com/XDanfr/Aperture), GPLv3.
 * Modified for CineK on 2026-09-29 and 2026-12-30:
 * - Renamed the application class.
 * - Starts the YouTube section and supplies its background download configuration.
 * The rest is Aperture's. See android/NOTICE.md.
 */
package me.xdan.aperture

import android.app.Application
import androidx.work.Configuration
import com.hhst.youtubelite.YouTubeRuntime
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class CineKApp : Application(), Configuration.Provider {
    override val workManagerConfiguration: Configuration get() = YouTubeRuntime.workManagerConfiguration

    override fun onCreate() {
        super.onCreate()
        // The YouTube section runs its player script in a second process, which needs nothing else.
        if (YouTubeRuntime.isScriptProcess(this)) return
        YouTubeRuntime.initialize(this)
    }
}

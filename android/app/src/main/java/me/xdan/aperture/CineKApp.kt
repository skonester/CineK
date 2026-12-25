/*
 * Adapted from ApertureApp.kt in Aperture by XDanfr (https://github.com/XDanfr/Aperture), GPLv3.
 * Modified for CineK on 2026-09-29:
 * - Renamed the application class.
 * The rest is Aperture's. See android/NOTICE.md.
 */
package me.xdan.aperture

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class CineKApp : Application()

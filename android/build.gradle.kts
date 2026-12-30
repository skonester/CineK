// Adapted from Aperture by XDanfr (https://github.com/XDanfr/Aperture), GPLv3.
// Modified for CineK on 2026-12-30: added the Android library plugin for the YouTube module. See android/NOTICE.md.
// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.google.devtools.ksp) apply false
    alias(libs.plugins.jetbrains.kotlin.plugin.serialization) apply false
    alias(libs.plugins.hilt) apply false
}
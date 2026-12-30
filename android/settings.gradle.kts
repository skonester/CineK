/*
 * Adapted from Aperture by XDanfr (https://github.com/XDanfr/Aperture), GPLv3.
 * Modified for CineK on 2026-09-29 and 2026-12-30:
 * - Renamed the project; removed the toolchain resolver plugin and repository filters.
 * - Added the YouTube module and the JitPack repository for its two libraries.
 * The rest is Aperture's. See android/NOTICE.md.
 */
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // Only for the YouTube module's MediaServiceCore and UPnPCast.
        maven {
            url = uri("https://jitpack.io")
            content {
                includeGroup("com.github.HydeYYHH")
                includeGroup("com.github.yinnho")
            }
        }
    }
}

rootProject.name = "CineKAndroid"
include(":app")
include(":youtube")

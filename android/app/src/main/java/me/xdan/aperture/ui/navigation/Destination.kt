/*
 * Adapted from Aperture by XDanfr (https://github.com/XDanfr/Aperture), GPLv3.
 * Modified for CineK on 2026-10-24 and 2026-11-15:
 * - Added Open, Live TV, Discover, source list and player destinations.
 * - Added isPlayback.
 * The rest is Aperture's. See android/NOTICE.md.
 */
package me.xdan.aperture.ui.navigation

import kotlinx.serialization.Serializable
import androidx.navigation3.runtime.NavKey

@Serializable
sealed interface Destination : NavKey {
    @Serializable
    data object Home : Destination

    @Serializable
    data object Search : Destination

    @Serializable
    data object Movies : Destination

    @Serializable
    data object Shows : Destination

    @Serializable
    data object MyList : Destination

    @Serializable
    data object Settings : Destination

    /** Open a file or stream, and check what the library can see. */
    @Serializable
    data object Open : Destination

    @Serializable
    data object LiveTv : Destination

    /** Browse TMDB thumbnails and find sources for a movie or selected episode. */
    @Serializable
    data object Discover : Destination

    /** Saved Discover title; not a separate drawer category. */
    @Serializable
    data class Sources(val contentId: String) : Destination

    /** Only stable IDs enter the saved backstack; signed media URLs and headers stay in memory. */
    @Serializable
    data class RemotePlayer(val contentId: String, val sessionId: String? = null, val fromBeginning: Boolean = false) : Destination

    /** Stable title/provider identity; page URLs are rebuilt from the saved request. */
    @Serializable
    data class ProviderPlayer(val contentId: String, val provider: String) : Destination

    @Serializable
    data class Player(
        val mediaId: Long,
        val startFromBeginning: Boolean = false
    ) : Destination

    /** A file or stream from outside the library, by URI. */
    @Serializable
    data class ExternalPlayer(
        val uri: String,
        val title: String
    ) : Destination

    /**
     * A live channel, stepping through the rest of its playlist category. The list
     * itself stays in the channel repository; the backstack only saves the keys.
     */
    @Serializable
    data class LivePlayer(
        val sourceId: String,
        val category: String,
        val channelUrl: String,
        val channelName: String
    ) : Destination
}

/** Full-screen playback, which hides the drawer and holds off ambient mode. */
val Destination.isPlayback: Boolean
    get() = this is Destination.Player || this is Destination.ExternalPlayer || this is Destination.LivePlayer ||
        this is Destination.RemotePlayer || this is Destination.ProviderPlayer

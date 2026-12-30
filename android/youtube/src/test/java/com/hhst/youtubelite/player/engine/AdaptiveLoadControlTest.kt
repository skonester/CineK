@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)

package com.hhst.youtubelite.player.engine

import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.LoadControl
import androidx.media3.exoplayer.analytics.PlayerId
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.source.SinglePeriodTimeline
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdaptiveLoadControlTest {

    private val timeline = SinglePeriodTimeline(
        /* durationUs = */ 120_000_000L,
        /* isSeekable = */ true,
        /* isDynamic = */ false,
        /* useLiveConfiguration = */ false,
        /* manifest = */ null,
        /* mediaItem = */ MediaItem.fromUri("https://example.com/video.mp4"),
    )

    private val periodId = MediaSource.MediaPeriodId(timeline.getUidOfPeriod(0))

    private fun params(
        bufferedDurationUs: Long,
        rebuffer: Boolean = false,
    ): LoadControl.Parameters = LoadControl.Parameters(
        PlayerId.UNSET,
        timeline,
        periodId,
        0L,
        bufferedDurationUs,
        1.0f,
        true,
        rebuffer,
        C.TIME_UNSET,
        C.TIME_UNSET,
    )

    @Test
    fun wifiBufferUses25sMinAnd60sMax() {
        val control = AdaptiveLoadControl(
            context = null,
            isUnmeteredProvider = { true },
            targetBufferBytes = 64 * 1024 * 1024,
        )
        control.onPrepared(PlayerId.UNSET)
        assertTrue(control.shouldContinueLoading(params(bufferedDurationUs = 20_000_000L)))
        assertTrue(control.shouldContinueLoading(params(bufferedDurationUs = 50_000_000L)))
        assertFalse(control.shouldContinueLoading(params(bufferedDurationUs = 61_000_000L)))
        control.onReleased(PlayerId.UNSET)
    }

    @Test
    fun mobileBufferUses8sMinAnd20sMax() {
        val control = AdaptiveLoadControl(
            context = null,
            isUnmeteredProvider = { false },
            targetBufferBytes = 64 * 1024 * 1024,
        )
        control.onPrepared(PlayerId.UNSET)
        assertTrue(control.shouldContinueLoading(params(bufferedDurationUs = 5_000_000L)))
        assertFalse(control.shouldContinueLoading(params(bufferedDurationUs = 21_000_000L)))
        control.onReleased(PlayerId.UNSET)
    }

    @Test
    fun fastPlaybackStartThresholdsAre500And1500Ms() {
        val control = AdaptiveLoadControl(
            context = null,
            isUnmeteredProvider = { false },
            targetBufferBytes = 64 * 1024 * 1024,
        )
        control.onPrepared(PlayerId.UNSET)
        assertFalse(control.shouldStartPlayback(params(bufferedDurationUs = 400_000L, rebuffer = false)))
        assertTrue(control.shouldStartPlayback(params(bufferedDurationUs = 600_000L, rebuffer = false)))
        assertFalse(control.shouldStartPlayback(params(bufferedDurationUs = 1_000_000L, rebuffer = true)))
        assertTrue(control.shouldStartPlayback(params(bufferedDurationUs = 1_600_000L, rebuffer = true)))
        control.onReleased(PlayerId.UNSET)
    }
}

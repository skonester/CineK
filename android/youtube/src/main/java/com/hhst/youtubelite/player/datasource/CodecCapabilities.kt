@file:OptIn(UnstableApi::class)
package com.hhst.youtubelite.player.datasource

import android.media.MediaCodecList
import android.media.MediaFormat as PlatformFormat
import android.os.Build
import androidx.annotation.OptIn
import androidx.annotation.VisibleForTesting
import androidx.media3.common.Format as MediaFormat
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.CodecSpecificDataUtil
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.mediacodec.MediaCodecUtil
import com.hhst.youtubelite.extractor.Format

object CodecCapabilities {
    internal class Decoder(val hardware: Boolean, val supports: (Format) -> Boolean)

    private val cache = HashMap<String, List<Decoder>?>()
    private var testDecoders: Map<String, List<Decoder>?>? = null
    @Volatile private var preferredHardwareMimesCache: Array<String>? = null

    private val SOFTWARE_DECODER_MARKERS = listOf(
        "c2.android.",
        "omx.google.",
        "dav1d",
        "av1.decoder",
    )

    internal fun isSoftwareDecoderName(name: String): Boolean {
        val lower = name.lowercase()
        return SOFTWARE_DECODER_MARKERS.any { lower.contains(it) }
    }

    /**
     * Queries platform [MediaCodecList] for hardware-accelerated video decoders
     * and returns prioritized MIME types (H.264 -> VP9 -> H.265).
     * AV1 is intentionally excluded from preferred MIME types to avoid CPU/battery drain.
     */
    fun preferredHardwareVideoMimeTypes(): Array<String> {
        preferredHardwareMimesCache?.let { return it.copyOf() }
        val candidates = listOf(
            MimeTypes.VIDEO_H264,
            MimeTypes.VIDEO_VP9,
            MimeTypes.VIDEO_H265,
        )
        val hardwareSupported = runCatching {
            val codecInfos = MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos
            candidates.filter { mime ->
                codecInfos.any { info ->
                    if (info.isEncoder) return@any false
                    if (isSoftwareDecoderName(info.name)) return@any false
                    val supportsMime = info.supportedTypes.any { it.equals(mime, ignoreCase = true) }
                    if (!supportsMime) return@any false
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        info.isHardwareAccelerated
                    } else {
                        true
                    }
                }
            }
        }.getOrNull().orEmpty()
        val resolved = if (hardwareSupported.isNotEmpty()) {
            hardwareSupported.toTypedArray()
        } else {
            arrayOf(MimeTypes.VIDEO_H264, MimeTypes.VIDEO_VP9)
        }
        preferredHardwareMimesCache = resolved
        return resolved.copyOf()
    }

    fun isDecodable(format: Format): Boolean {
        if (format.audioOnly) return true
        val codec = format.codec?.lowercase()
        val mime = MimeTypes.getVideoMediaMimeType(codec) ?: when {
            codec?.startsWith("av1") == true -> MimeTypes.VIDEO_AV1
            codec?.startsWith("h264") == true -> MimeTypes.VIDEO_H264
            codec?.startsWith("h265") == true || codec?.startsWith("hevc") == true -> MimeTypes.VIDEO_H265
            else -> null
        }
        val av1 = mime == MimeTypes.VIDEO_AV1
        val decoders = mime?.let(::decoders)
            ?: return !av1 && format.height <= 1080
        if (format.width <= 0 || format.height <= 0) return !av1 && format.height <= 1080 && decoders.isNotEmpty()
        return decoders.any { decoder ->
            (decoder.hardware || !av1 && format.height <= 1080) &&
                runCatching { decoder.supports(format) }.getOrDefault(false)
        }
    }

    @Synchronized
    private fun decoders(mime: String): List<Decoder>? {
        testDecoders?.let { return it[mime] }
        if (cache.containsKey(mime)) return cache[mime]
        val result = runCatching {
            MediaCodecUtil.getDecoderInfos(mime, false, false).map { info ->
                val hw = info.hardwareAccelerated && !isSoftwareDecoderName(info.name)
                Decoder(hw) { source ->
                    val format = MediaFormat.Builder().setSampleMimeType(mime).setCodecs(source.codec)
                        .setWidth(source.width).setHeight(source.height)
                        .setFrameRate(source.fps.takeIf { it > 0 }?.toFloat() ?: MediaFormat.NO_VALUE.toFloat())
                        .build()
                    val platform = PlatformFormat.createVideoFormat(mime, source.width, source.height)
                    if (source.fps > 0) platform.setFloat(PlatformFormat.KEY_FRAME_RATE, source.fps.toFloat())
                    CodecSpecificDataUtil.getCodecProfileAndLevel(format)?.let { profile ->
                        platform.setInteger(PlatformFormat.KEY_PROFILE, profile.first)
                        platform.setInteger(PlatformFormat.KEY_LEVEL, profile.second)
                    }
                    val supported = info.capabilities?.let { caps ->
                        if (caps.isFormatSupported(platform)) {
                            true
                        } else if (mime != MimeTypes.VIDEO_AV1) {
                            val videoCaps = caps.videoCapabilities
                            val sizeAndRateOk = hw && source.fps > 0 &&
                                videoCaps?.areSizeAndRateSupported(source.width, source.height, source.fps.toDouble()) == true
                            val fallbackOk = source.height <= 1080 && source.fps <= 60 &&
                                videoCaps?.isSizeSupported(source.width, source.height) == true
                            sizeAndRateOk || fallbackOk
                        } else {
                            false
                        }
                    } == true
                    supported
                }
            }
        }.getOrNull()
        cache[mime] = result
        return result
    }

    @VisibleForTesting
    @Synchronized
    internal fun setDecodersForTest(decoders: Map<String, List<Decoder>?>) {
        testDecoders = decoders
    }

    @VisibleForTesting
    @Synchronized
    fun resetForTest() {
        cache.clear()
        testDecoders = null
        preferredHardwareMimesCache = null
    }
}

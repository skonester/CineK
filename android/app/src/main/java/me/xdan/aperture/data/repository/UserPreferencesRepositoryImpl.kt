/*
 * Adapted from Aperture by XDanfr (https://github.com/XDanfr/Aperture), GPLv3.
 * Modified for CineK on 2026-09-29 and 2026-10-24:
 * - Added stream player, live TV, next episode, subtitle encoding, HD artwork
 *   and Continue Watching preferences.
 * - The default theme is CineK Gold.
 * The rest is Aperture's. See android/NOTICE.md.
 */
package me.xdan.aperture.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import me.xdan.aperture.domain.repository.UserPreferencesRepository
import me.xdan.aperture.domain.model.AmbientBrandPlacement
import me.xdan.aperture.domain.model.AmbientModeType
import me.xdan.aperture.domain.model.LivePlayerApp
import me.xdan.aperture.domain.model.StreamPictureSize
import me.xdan.aperture.domain.model.StreamPlayerSettings
import me.xdan.aperture.domain.model.SubtitleEncoding
import javax.inject.Inject

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

class UserPreferencesRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : UserPreferencesRepository {

    private val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    private val HIDE_FINISHED_FROM_SPOTLIGHT = booleanPreferencesKey("hide_finished_from_spotlight")
    private val FINISHED_SPOTLIGHT_EXCLUSION_DAYS = intPreferencesKey("finished_spotlight_exclusion_days")
    private val ROUNDED_SPOTLIGHT = booleanPreferencesKey("rounded_spotlight")
    private val THEME_ID = stringPreferencesKey("theme_id")
    private val TUTORIAL_REQUIRED = booleanPreferencesKey("tutorial_required")
    private val SHOW_PRESENTATION_MODE = stringPreferencesKey("show_presentation_mode")
    private val SUBTITLE_TEXT_SCALE = floatPreferencesKey("subtitle_text_scale")
    private val SUBTITLE_COLOUR = stringPreferencesKey("subtitle_colour")
    private val SUBTITLE_BACKGROUND_OPACITY = floatPreferencesKey("subtitle_background_opacity")
    private val AMBIENT_MODE = stringPreferencesKey("ambient_mode")
    private val AMBIENT_WALL_BRAND_PLACEMENT = stringPreferencesKey("ambient_wall_brand_placement")
    private val AMBIENT_SHOW_CLOCK = booleanPreferencesKey("ambient_show_clock")
    private val CLASSIC_PLAYER_CONTROLS = booleanPreferencesKey("classic_player_controls")
    private val SHOULD_SHOW_COMPATIBILITY_WARNING = booleanPreferencesKey("should_show_compatibility_warning")
    private val TUNNELING_ENABLED = booleanPreferencesKey("tunneling_enabled")
    private val SOFTWARE_VIDEO_DECODING = booleanPreferencesKey("software_video_decoding")
    private val PLAYBACK_ENGINE = stringPreferencesKey("playback_engine")
    private val STREAM_PICTURE_SIZE = stringPreferencesKey("stream_picture_size")
    private val STREAM_SHOW_CLOCK = booleanPreferencesKey("stream_show_clock")
    private val LIVE_CHANNEL_BANNER = booleanPreferencesKey("live_channel_banner")
    private val STREAM_SWIPE_GESTURES = booleanPreferencesKey("stream_swipe_gestures")
    private val CONFIRM_LIVE_EXIT = booleanPreferencesKey("confirm_live_exit")
    private val LIVE_PLAYER_APP = stringPreferencesKey("live_player_app")
    private val AUTO_PLAY_NEXT_EPISODE = booleanPreferencesKey("auto_play_next_episode")
    private val NEXT_EPISODE_PROMPT_SECONDS = intPreferencesKey("next_episode_prompt_seconds")
    private val HIDE_CONTINUE_WATCHING = booleanPreferencesKey("hide_continue_watching")
    private val SUBTITLE_ENCODING = stringPreferencesKey("subtitle_encoding")
    private val HD_ARTWORK = booleanPreferencesKey("hd_artwork")

    override val isOnboardingCompleted: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[ONBOARDING_COMPLETED] ?: false
        }

    override val hideFinishedFromSpotlight: Flow<Boolean> = context.dataStore.data
        .map { preferences -> preferences[HIDE_FINISHED_FROM_SPOTLIGHT] ?: true }

    override val finishedSpotlightExclusionDays: Flow<Int> = context.dataStore.data
        .map { preferences -> preferences[FINISHED_SPOTLIGHT_EXCLUSION_DAYS] ?: 14 }

    override val roundedSpotlight: Flow<Boolean> = context.dataStore.data
        .map { preferences -> preferences[ROUNDED_SPOTLIGHT] ?: true }

    override val themeId: Flow<String> = context.dataStore.data
        .map { preferences -> preferences[THEME_ID] ?: "cinek" }

    override val isTutorialRequired: Flow<Boolean> = context.dataStore.data
        .map { preferences -> preferences[TUTORIAL_REQUIRED] ?: false }

    override val showPresentationMode: Flow<String> = context.dataStore.data
        .map { preferences -> preferences[SHOW_PRESENTATION_MODE] ?: "grouped" }

    override val subtitleTextScale: Flow<Float> = context.dataStore.data
        .map { preferences -> preferences[SUBTITLE_TEXT_SCALE] ?: 1f }

    override val subtitleColour: Flow<String> = context.dataStore.data
        .map { preferences -> preferences[SUBTITLE_COLOUR] ?: "white" }

    override val subtitleBackgroundOpacity: Flow<Float> = context.dataStore.data
        .map { preferences -> preferences[SUBTITLE_BACKGROUND_OPACITY] ?: 0.55f }

    override val ambientMode: Flow<AmbientModeType> = context.dataStore.data
        .map { preferences -> AmbientModeType.fromPreference(preferences[AMBIENT_MODE]) }

    override val ambientWallBrandPlacement: Flow<AmbientBrandPlacement> = context.dataStore.data
        .map { preferences ->
            AmbientBrandPlacement.fromPreference(preferences[AMBIENT_WALL_BRAND_PLACEMENT])
        }

    override val ambientShowClock: Flow<Boolean> = context.dataStore.data
        .map { preferences -> preferences[AMBIENT_SHOW_CLOCK] ?: false }

    override val classicPlayerControls: Flow<Boolean> = context.dataStore.data
        .map { preferences -> preferences[CLASSIC_PLAYER_CONTROLS] ?: false }

    override val shouldShowCompatibilityWarning: Flow<Boolean> = context.dataStore.data
        .map { preferences -> preferences[SHOULD_SHOW_COMPATIBILITY_WARNING] ?: true }

    override val tunnelingEnabled: Flow<Boolean> = context.dataStore.data
        .map { it[TUNNELING_ENABLED] ?: true }

    override val softwareVideoDecoding: Flow<Boolean> = context.dataStore.data
        .map { it[SOFTWARE_VIDEO_DECODING] ?: true }

    override val playbackEngine: Flow<String> = context.dataStore.data
        .map { it[PLAYBACK_ENGINE] ?: "auto" }

    override val streamPlayerSettings: Flow<StreamPlayerSettings> = context.dataStore.data
        .map {
            val defaults = StreamPlayerSettings()
            StreamPlayerSettings(
                livePlayerApp = LivePlayerApp.fromPreference(it[LIVE_PLAYER_APP]),
                pictureSize = StreamPictureSize.fromPreference(it[STREAM_PICTURE_SIZE]),
                showClock = it[STREAM_SHOW_CLOCK] ?: defaults.showClock,
                channelBanner = it[LIVE_CHANNEL_BANNER] ?: defaults.channelBanner,
                swipeGestures = it[STREAM_SWIPE_GESTURES] ?: defaults.swipeGestures,
                confirmLiveExit = it[CONFIRM_LIVE_EXIT] ?: defaults.confirmLiveExit,
                subtitleEncoding = it[SUBTITLE_ENCODING] ?: defaults.subtitleEncoding
            )
        }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[ONBOARDING_COMPLETED] = completed
        }
    }

    override suspend fun setHideFinishedFromSpotlight(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[HIDE_FINISHED_FROM_SPOTLIGHT] = enabled
        }
    }

    override suspend fun setFinishedSpotlightExclusionDays(days: Int) {
        context.dataStore.edit { preferences ->
            preferences[FINISHED_SPOTLIGHT_EXCLUSION_DAYS] = days.coerceIn(1, 365)
        }
    }

    override suspend fun setRoundedSpotlight(enabled: Boolean) {
        context.dataStore.edit { preferences -> preferences[ROUNDED_SPOTLIGHT] = enabled }
    }

    override suspend fun setThemeId(themeId: String) {
        context.dataStore.edit { preferences -> preferences[THEME_ID] = themeId }
    }

    override suspend fun setTutorialRequired(required: Boolean) {
        context.dataStore.edit { preferences -> preferences[TUTORIAL_REQUIRED] = required }
    }

    override suspend fun setShowPresentationMode(mode: String) {
        context.dataStore.edit { preferences ->
            preferences[SHOW_PRESENTATION_MODE] = if (mode == "episodes") "episodes" else "grouped"
        }
    }

    override suspend fun setSubtitleTextScale(scale: Float) {
        context.dataStore.edit { preferences -> preferences[SUBTITLE_TEXT_SCALE] = scale.coerceIn(0.7f, 1.6f) }
    }

    override suspend fun setSubtitleColour(colour: String) {
        context.dataStore.edit { preferences -> preferences[SUBTITLE_COLOUR] = colour }
    }

    override suspend fun setSubtitleBackgroundOpacity(opacity: Float) {
        context.dataStore.edit { preferences ->
            preferences[SUBTITLE_BACKGROUND_OPACITY] = opacity.coerceIn(0f, 0.9f)
        }
    }

    override suspend fun setAmbientMode(mode: AmbientModeType) {
        context.dataStore.edit { preferences -> preferences[AMBIENT_MODE] = mode.preferenceValue }
    }

    override suspend fun setAmbientWallBrandPlacement(placement: AmbientBrandPlacement) {
        context.dataStore.edit { preferences ->
            preferences[AMBIENT_WALL_BRAND_PLACEMENT] = placement.preferenceValue
        }
    }

    override suspend fun setAmbientShowClock(enabled: Boolean) {
        context.dataStore.edit { preferences -> preferences[AMBIENT_SHOW_CLOCK] = enabled }
    }

    override suspend fun setClassicPlayerControls(enabled: Boolean) {
        context.dataStore.edit { preferences -> preferences[CLASSIC_PLAYER_CONTROLS] = enabled }
    }

    override suspend fun setShouldShowCompatibilityWarning(enabled: Boolean) {
        context.dataStore.edit { preferences -> preferences[SHOULD_SHOW_COMPATIBILITY_WARNING] = enabled }
    }

    override suspend fun setTunnelingEnabled(enabled: Boolean) {
        context.dataStore.edit { it[TUNNELING_ENABLED] = enabled }
    }

    override suspend fun setSoftwareVideoDecoding(enabled: Boolean) {
        context.dataStore.edit { it[SOFTWARE_VIDEO_DECODING] = enabled }
    }

    override suspend fun setPlaybackEngine(engine: String) {
        context.dataStore.edit { it[PLAYBACK_ENGINE] = engine }
    }

    override suspend fun setStreamPictureSize(size: StreamPictureSize) {
        context.dataStore.edit { it[STREAM_PICTURE_SIZE] = size.preferenceValue }
    }

    override suspend fun setStreamShowClock(enabled: Boolean) {
        context.dataStore.edit { it[STREAM_SHOW_CLOCK] = enabled }
    }

    override suspend fun setLiveChannelBanner(enabled: Boolean) {
        context.dataStore.edit { it[LIVE_CHANNEL_BANNER] = enabled }
    }

    override suspend fun setStreamSwipeGestures(enabled: Boolean) {
        context.dataStore.edit { it[STREAM_SWIPE_GESTURES] = enabled }
    }

    override suspend fun setConfirmLiveExit(enabled: Boolean) {
        context.dataStore.edit { it[CONFIRM_LIVE_EXIT] = enabled }
    }

    override suspend fun setLivePlayerApp(app: LivePlayerApp) {
        context.dataStore.edit { it[LIVE_PLAYER_APP] = app.preferenceValue }
    }

    override val autoPlayNextEpisode: Flow<Boolean> = context.dataStore.data
        .map { it[AUTO_PLAY_NEXT_EPISODE] ?: true }

    override val nextEpisodePromptSeconds: Flow<Int> = context.dataStore.data
        .map { it[NEXT_EPISODE_PROMPT_SECONDS] ?: 60 }

    override val hideContinueWatching: Flow<Boolean> = context.dataStore.data
        .map { it[HIDE_CONTINUE_WATCHING] ?: false }

    override val subtitleEncoding: Flow<String> = context.dataStore.data
        .map { it[SUBTITLE_ENCODING] ?: SubtitleEncoding.AUTO }

    override suspend fun setAutoPlayNextEpisode(enabled: Boolean) {
        context.dataStore.edit { it[AUTO_PLAY_NEXT_EPISODE] = enabled }
    }

    override suspend fun setNextEpisodePromptSeconds(seconds: Int) {
        context.dataStore.edit { it[NEXT_EPISODE_PROMPT_SECONDS] = seconds.coerceIn(0, 600) }
    }

    override suspend fun setHideContinueWatching(enabled: Boolean) {
        context.dataStore.edit { it[HIDE_CONTINUE_WATCHING] = enabled }
    }

    override val hdArtwork: Flow<Boolean> = context.dataStore.data.map { it[HD_ARTWORK] ?: false }

    override suspend fun setHdArtwork(enabled: Boolean) {
        context.dataStore.edit { it[HD_ARTWORK] = enabled }
    }

    override suspend fun setSubtitleEncoding(encoding: String) {
        context.dataStore.edit { it[SUBTITLE_ENCODING] = encoding }
    }
}

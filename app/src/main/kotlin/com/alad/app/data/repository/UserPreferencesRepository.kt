package com.alad.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "alad_settings")

class UserPreferencesRepository(private val context: Context) {

    companion object {
        val WS_URL = stringPreferencesKey("ws_url")
        val API_KEY = stringPreferencesKey("api_key")
        val SOURCE_LANG = stringPreferencesKey("source_lang")
        val TARGET_LANG = stringPreferencesKey("target_lang")
        val TARGET_DIALECT = stringPreferencesKey("target_dialect")
        val VOLUME_RATIO = floatPreferencesKey("volume_ratio")
        val IS_DUBBING_MUTED = booleanPreferencesKey("is_dubbing_muted")
        val ORIGINAL_VOLUME = floatPreferencesKey("original_volume")
        val IS_ORIGINAL_MUTED = booleanPreferencesKey("is_original_muted")
        val VOICE_PERSONA = stringPreferencesKey("voice_persona")
        val DUBBING_MODE = stringPreferencesKey("dubbing_mode")
        val SHOW_DUAL_SUBTITLES = booleanPreferencesKey("show_dual_subtitles")
        val TRANSLATION_DELAY_MS = intPreferencesKey("translation_delay_ms")
        val BACKGROUND_TRANSPARENCY = floatPreferencesKey("background_transparency")
        val SUBTITLE_LINES = intPreferencesKey("subtitle_lines")
        val SUBTITLE_FONT_SIZE = floatPreferencesKey("subtitle_font_size")
        val SUBTITLE_TEXT_ALPHA = floatPreferencesKey("subtitle_text_alpha")
        val SUBTITLE_DISPLAY_MODE = stringPreferencesKey("subtitle_display_mode")
        val CUSTOM_PROMPT = stringPreferencesKey("custom_prompt")
        val SPEECH_PACE = stringPreferencesKey("speech_pace")
        val AUTO_RECONNECT = booleanPreferencesKey("auto_reconnect")

        // Ultra-low-latency & playback speed preferences
        val TURBO_SYNC_ENABLED = booleanPreferencesKey("turbo_sync_enabled")
        val PLAYBACK_SPEED = floatPreferencesKey("playback_speed")
        val AUTO_DUCKING_ENABLED = booleanPreferencesKey("auto_ducking_enabled")
        val SILENCE_GATE_ENABLED = booleanPreferencesKey("silence_gate_enabled")
        val VOICE_CLARITY_EQ = booleanPreferencesKey("voice_clarity_eq")
        val BACKUP_API_KEYS = stringPreferencesKey("backup_api_keys")
        val AUTO_HIDE_SUBTITLES = booleanPreferencesKey("auto_hide_subtitles")
        val SUBTITLE_TEXT_OUTLINE = booleanPreferencesKey("subtitle_text_outline")
        val CAPTURE_SOURCE = stringPreferencesKey("capture_source")
        val IDLE_SLEEP_ENABLED = booleanPreferencesKey("idle_sleep_enabled")
        val TAP_THROUGH_ENABLED = booleanPreferencesKey("tap_through_enabled")
        val SUBTITLE_COLOR_HEX = stringPreferencesKey("subtitle_color_hex")
        val SOURCE_SUBTITLE_COLOR_HEX = stringPreferencesKey("source_subtitle_color_hex")
        val SUBTITLE_ALIGNMENT = stringPreferencesKey("subtitle_alignment")
        val EARPIECE_MODE_ENABLED = booleanPreferencesKey("earpiece_mode_enabled")
        val VOICE_BOOST_GAIN = floatPreferencesKey("voice_boost_gain")
        val VOICE_PITCH = floatPreferencesKey("voice_pitch")
        val AUDIO_TONE_PRESET = stringPreferencesKey("audio_tone_preset")
        val SUBTITLE_CORNER_RADIUS = floatPreferencesKey("subtitle_corner_radius")
        val SUBTITLE_BORDER_WIDTH = floatPreferencesKey("subtitle_border_width")
        val SUBTITLE_BORDER_COLOR_HEX = stringPreferencesKey("subtitle_border_color_hex")
        val SUBTITLE_FONT_FAMILY = stringPreferencesKey("subtitle_font_family")
        val SUBTITLE_LINE_SPACING = floatPreferencesKey("subtitle_line_spacing")
        val GEMINI_MODEL_ID = stringPreferencesKey("gemini_model_id")
        val AI_TEMPERATURE = floatPreferencesKey("ai_temperature")
        val PROFANITY_FILTER = booleanPreferencesKey("profanity_filter")
        val KEEP_PROPER_NOUNS = booleanPreferencesKey("keep_proper_nouns")
        val LEARNING_MODE = booleanPreferencesKey("learning_mode")
        val APP_THEME_ACCENT = stringPreferencesKey("app_theme_accent")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val AUTO_LAUNCH_OVERLAY = booleanPreferencesKey("auto_launch_overlay")
        val START_COUNTDOWN_SEC = intPreferencesKey("start_countdown_sec")

        const val CAPTURE_SYSTEM = "SYSTEM_AUDIO"
        const val CAPTURE_MIC = "MICROPHONE"

        const val MODE_HYBRID = "HYBRID"
        const val MODE_AUDIO_ONLY = "AUDIO_ONLY"
        const val MODE_SUBTITLE_ONLY = "SUBTITLE_ONLY"

        const val PACE_NORMAL = "NORMAL"
        const val PACE_RELAXED = "RELAXED"
        const val PACE_FAST = "FAST"

        val AVAILABLE_VOICES = listOf("Achernar", "Aoede", "Autonoe", "Callirrhoe", "Despina", "Erinome", "Gacrux", "Kore", "Laomedeia", "Leda", "Pulcherrima", "Sulafat", "Vindemiatrix", "Zephyr")
    }

    val wsUrlFlow: Flow<String> = context.dataStore.data.map { it[WS_URL] ?: "ws://192.168.1.100:8000/ws/dub" }.distinctUntilChanged()
    val apiKeyFlow: Flow<String> = context.dataStore.data.map { it[API_KEY] ?: "" }.distinctUntilChanged()
    val sourceLangFlow: Flow<String> = context.dataStore.data.map { it[SOURCE_LANG] ?: "en" }.distinctUntilChanged()
    val targetLangFlow: Flow<String> = context.dataStore.data.map { it[TARGET_LANG] ?: "ar" }.distinctUntilChanged()
    val targetDialectFlow: Flow<String> = context.dataStore.data.map { it[TARGET_DIALECT] ?: "" }.distinctUntilChanged()
    val volumeRatioFlow: Flow<Float> = context.dataStore.data.map { it[VOLUME_RATIO] ?: 1.0f }.distinctUntilChanged()
    val isDubbingMutedFlow: Flow<Boolean> = context.dataStore.data.map { it[IS_DUBBING_MUTED] ?: false }.distinctUntilChanged()
    val originalVolumeFlow: Flow<Float> = context.dataStore.data.map { it[ORIGINAL_VOLUME] ?: 0f }.distinctUntilChanged()
    val isOriginalMutedFlow: Flow<Boolean> = context.dataStore.data.map { it[IS_ORIGINAL_MUTED] ?: true }.distinctUntilChanged()
    val voicePersonaFlow: Flow<String> = context.dataStore.data.map { "Kore" }.distinctUntilChanged()
    val dubbingModeFlow: Flow<String> = context.dataStore.data.map { it[DUBBING_MODE] ?: MODE_HYBRID }.distinctUntilChanged()
    val showDualSubtitlesFlow: Flow<Boolean> = context.dataStore.data.map { it[SHOW_DUAL_SUBTITLES] ?: true }.distinctUntilChanged()
    val translationDelayFlow: Flow<Int> = context.dataStore.data.map { it[TRANSLATION_DELAY_MS] ?: 0 }.distinctUntilChanged()
    val backgroundTransparencyFlow: Flow<Float> = context.dataStore.data.map { it[BACKGROUND_TRANSPARENCY] ?: 0f }.distinctUntilChanged()
    val subtitleLinesFlow: Flow<Int> = context.dataStore.data.map { it[SUBTITLE_LINES] ?: 3 }.distinctUntilChanged()
    val subtitleFontSizeFlow: Flow<Float> = context.dataStore.data.map { it[SUBTITLE_FONT_SIZE] ?: 16f }.distinctUntilChanged()
    val subtitleTextAlphaFlow: Flow<Float> = context.dataStore.data.map { it[SUBTITLE_TEXT_ALPHA] ?: 1f }.distinctUntilChanged()
    val subtitleDisplayModeFlow: Flow<String> = context.dataStore.data.map { it[SUBTITLE_DISPLAY_MODE] ?: "BOTH" }.distinctUntilChanged()
    val customPromptFlow: Flow<String> = context.dataStore.data.map { it[CUSTOM_PROMPT] ?: "" }.distinctUntilChanged()
    val speechPaceFlow: Flow<String> = context.dataStore.data.map { it[SPEECH_PACE] ?: PACE_FAST }.distinctUntilChanged()
    val autoReconnectFlow: Flow<Boolean> = context.dataStore.data.map { it[AUTO_RECONNECT] ?: true }.distinctUntilChanged()
    val turboSyncFlow: Flow<Boolean> = context.dataStore.data.map { it[TURBO_SYNC_ENABLED] ?: true }.distinctUntilChanged()
    val playbackSpeedFlow: Flow<Float> = context.dataStore.data.map { it[PLAYBACK_SPEED] ?: 1.15f }.distinctUntilChanged()
    val autoDuckingFlow: Flow<Boolean> = context.dataStore.data.map { it[AUTO_DUCKING_ENABLED] ?: true }.distinctUntilChanged()
    val silenceGateFlow: Flow<Boolean> = context.dataStore.data.map { it[SILENCE_GATE_ENABLED] ?: true }.distinctUntilChanged()
    val voiceClarityEqFlow: Flow<Boolean> = context.dataStore.data.map { it[VOICE_CLARITY_EQ] ?: true }.distinctUntilChanged()
    val backupApiKeysFlow: Flow<String> = context.dataStore.data.map { it[BACKUP_API_KEYS] ?: "" }.distinctUntilChanged()
    val autoHideSubtitlesFlow: Flow<Boolean> = context.dataStore.data.map { it[AUTO_HIDE_SUBTITLES] ?: true }.distinctUntilChanged()
    val subtitleTextOutlineFlow: Flow<Boolean> = context.dataStore.data.map { it[SUBTITLE_TEXT_OUTLINE] ?: true }.distinctUntilChanged()
    val captureSourceFlow: Flow<String> = context.dataStore.data.map { it[CAPTURE_SOURCE] ?: CAPTURE_SYSTEM }.distinctUntilChanged()
    val idleSleepFlow: Flow<Boolean> = context.dataStore.data.map { it[IDLE_SLEEP_ENABLED] ?: true }.distinctUntilChanged()
    val tapThroughFlow: Flow<Boolean> = context.dataStore.data.map { it[TAP_THROUGH_ENABLED] ?: false }.distinctUntilChanged()
    val subtitleColorHexFlow: Flow<String> = context.dataStore.data.map { it[SUBTITLE_COLOR_HEX] ?: "#FFFFFF" }.distinctUntilChanged()
    val sourceSubtitleColorHexFlow: Flow<String> = context.dataStore.data.map { it[SOURCE_SUBTITLE_COLOR_HEX] ?: "#B0BEC5" }.distinctUntilChanged()
    val subtitleAlignmentFlow: Flow<String> = context.dataStore.data.map { it[SUBTITLE_ALIGNMENT] ?: "CENTER" }.distinctUntilChanged()
    val earpieceModeFlow: Flow<Boolean> = context.dataStore.data.map { it[EARPIECE_MODE_ENABLED] ?: false }.distinctUntilChanged()
    val voiceBoostGainFlow: Flow<Float> = context.dataStore.data.map { it[VOICE_BOOST_GAIN] ?: 1.35f }.distinctUntilChanged()
    val voicePitchFlow: Flow<Float> = context.dataStore.data.map { it[VOICE_PITCH] ?: 1.0f }.distinctUntilChanged()
    val audioTonePresetFlow: Flow<String> = context.dataStore.data.map { it[AUDIO_TONE_PRESET] ?: "NORMAL" }.distinctUntilChanged()
    val subtitleCornerRadiusFlow: Flow<Float> = context.dataStore.data.map { it[SUBTITLE_CORNER_RADIUS] ?: 14f }.distinctUntilChanged()
    val subtitleBorderWidthFlow: Flow<Float> = context.dataStore.data.map { it[SUBTITLE_BORDER_WIDTH] ?: 1f }.distinctUntilChanged()
    val subtitleBorderColorHexFlow: Flow<String> = context.dataStore.data.map { it[SUBTITLE_BORDER_COLOR_HEX] ?: "#38BDF8" }.distinctUntilChanged()
    val subtitleFontFamilyFlow: Flow<String> = context.dataStore.data.map { it[SUBTITLE_FONT_FAMILY] ?: "DEFAULT" }.distinctUntilChanged()
    val subtitleLineSpacingFlow: Flow<Float> = context.dataStore.data.map { it[SUBTITLE_LINE_SPACING] ?: 1.25f }.distinctUntilChanged()
    val geminiModelIdFlow: Flow<String> = context.dataStore.data.map { it[GEMINI_MODEL_ID] ?: "models/gemini-3.5-live-translate-preview" }.distinctUntilChanged()
    val aiTemperatureFlow: Flow<Float> = context.dataStore.data.map { it[AI_TEMPERATURE] ?: 0.3f }.distinctUntilChanged()
    val profanityFilterFlow: Flow<Boolean> = context.dataStore.data.map { it[PROFANITY_FILTER] ?: false }.distinctUntilChanged()
    val keepProperNounsFlow: Flow<Boolean> = context.dataStore.data.map { it[KEEP_PROPER_NOUNS] ?: true }.distinctUntilChanged()
    val learningModeFlow: Flow<Boolean> = context.dataStore.data.map { it[LEARNING_MODE] ?: false }.distinctUntilChanged()
    val appThemeAccentFlow: Flow<String> = context.dataStore.data.map { it[APP_THEME_ACCENT] ?: "CYAN_PURPLE" }.distinctUntilChanged()
    val keepScreenOnFlow: Flow<Boolean> = context.dataStore.data.map { it[KEEP_SCREEN_ON] ?: true }.distinctUntilChanged()
    val hapticsEnabledFlow: Flow<Boolean> = context.dataStore.data.map { it[HAPTICS_ENABLED] ?: true }.distinctUntilChanged()
    val autoLaunchOverlayFlow: Flow<Boolean> = context.dataStore.data.map { it[AUTO_LAUNCH_OVERLAY] ?: false }.distinctUntilChanged()
    val startCountdownSecFlow: Flow<Int> = context.dataStore.data.map { it[START_COUNTDOWN_SEC] ?: 0 }.distinctUntilChanged()

    suspend fun updateWsUrl(url: String) { context.dataStore.edit { it[WS_URL] = url } }
    suspend fun updateApiKey(key: String) { context.dataStore.edit { it[API_KEY] = key } }
    suspend fun updateSourceLang(lang: String) { context.dataStore.edit { it[SOURCE_LANG] = lang } }
    suspend fun updateTargetLang(lang: String) { context.dataStore.edit { it[TARGET_LANG] = lang } }
    suspend fun updateTargetDialect(dialect: String) { context.dataStore.edit { it[TARGET_DIALECT] = dialect } }
    suspend fun updateVolumeRatio(ratio: Float) { context.dataStore.edit { it[VOLUME_RATIO] = ratio } }
    suspend fun updateDubbingMuted(muted: Boolean) { context.dataStore.edit { it[IS_DUBBING_MUTED] = muted } }
    suspend fun updateOriginalVolume(volume: Float) { context.dataStore.edit { it[ORIGINAL_VOLUME] = volume } }
    suspend fun updateOriginalMuted(muted: Boolean) { context.dataStore.edit { it[IS_ORIGINAL_MUTED] = muted } }
    suspend fun updateVoicePersona(voice: String) { context.dataStore.edit { it[VOICE_PERSONA] = "Kore" } }
    suspend fun updateDubbingMode(mode: String) { context.dataStore.edit { it[DUBBING_MODE] = mode } }
    suspend fun updateShowDualSubtitles(show: Boolean) { context.dataStore.edit { it[SHOW_DUAL_SUBTITLES] = show } }
    suspend fun updateTranslationDelay(value: Int) { context.dataStore.edit { it[TRANSLATION_DELAY_MS] = value.coerceIn(0, 5000) } }
    suspend fun updateBackgroundTransparency(value: Float) { context.dataStore.edit { it[BACKGROUND_TRANSPARENCY] = value.coerceIn(0f, 100f) } }
    suspend fun updateSubtitleLines(value: Int) { context.dataStore.edit { it[SUBTITLE_LINES] = value.coerceIn(1, 8) } }
    suspend fun updateSubtitleFontSize(value: Float) { context.dataStore.edit { it[SUBTITLE_FONT_SIZE] = value.coerceIn(10f, 32f) } }
    suspend fun updateSubtitleTextAlpha(value: Float) { context.dataStore.edit { it[SUBTITLE_TEXT_ALPHA] = value.coerceIn(0f, 1f) } }
    suspend fun updateSubtitleDisplayMode(value: String) { context.dataStore.edit { it[SUBTITLE_DISPLAY_MODE] = value } }
    suspend fun updateCustomPrompt(prompt: String) { context.dataStore.edit { it[CUSTOM_PROMPT] = prompt.take(600) } }
    suspend fun updateSpeechPace(pace: String) { context.dataStore.edit { it[SPEECH_PACE] = pace } }
    suspend fun updateAutoReconnect(enabled: Boolean) { context.dataStore.edit { it[AUTO_RECONNECT] = enabled } }
    suspend fun updateTurboSync(enabled: Boolean) { context.dataStore.edit { it[TURBO_SYNC_ENABLED] = enabled } }
    suspend fun updatePlaybackSpeed(speed: Float) { context.dataStore.edit { it[PLAYBACK_SPEED] = speed.coerceIn(0.85f, 1.6f) } }
    suspend fun updateAutoDucking(enabled: Boolean) { context.dataStore.edit { it[AUTO_DUCKING_ENABLED] = enabled } }
    suspend fun updateSilenceGate(enabled: Boolean) { context.dataStore.edit { it[SILENCE_GATE_ENABLED] = enabled } }
    suspend fun updateVoiceClarityEq(enabled: Boolean) { context.dataStore.edit { it[VOICE_CLARITY_EQ] = enabled } }
    suspend fun updateBackupApiKeys(keys: String) { context.dataStore.edit { it[BACKUP_API_KEYS] = keys.take(1000) } }
    suspend fun updateAutoHideSubtitles(enabled: Boolean) { context.dataStore.edit { it[AUTO_HIDE_SUBTITLES] = enabled } }
    suspend fun updateSubtitleTextOutline(enabled: Boolean) { context.dataStore.edit { it[SUBTITLE_TEXT_OUTLINE] = enabled } }
    suspend fun updateCaptureSource(source: String) { context.dataStore.edit { it[CAPTURE_SOURCE] = source } }
    suspend fun updateIdleSleep(enabled: Boolean) { context.dataStore.edit { it[IDLE_SLEEP_ENABLED] = enabled } }
    suspend fun updateTapThrough(enabled: Boolean) { context.dataStore.edit { it[TAP_THROUGH_ENABLED] = enabled } }
    suspend fun updateSubtitleColorHex(hex: String) { context.dataStore.edit { it[SUBTITLE_COLOR_HEX] = hex } }
    suspend fun updateSourceSubtitleColorHex(hex: String) { context.dataStore.edit { it[SOURCE_SUBTITLE_COLOR_HEX] = hex } }
    suspend fun updateSubtitleAlignment(align: String) { context.dataStore.edit { it[SUBTITLE_ALIGNMENT] = align } }
    suspend fun updateEarpieceMode(enabled: Boolean) { context.dataStore.edit { it[EARPIECE_MODE_ENABLED] = enabled } }
    suspend fun updateVoiceBoostGain(gain: Float) { context.dataStore.edit { it[VOICE_BOOST_GAIN] = gain.coerceIn(0.8f, 2.5f) } }
    suspend fun updateVoicePitch(pitch: Float) { context.dataStore.edit { it[VOICE_PITCH] = pitch.coerceIn(0.85f, 1.15f) } }
    suspend fun updateAudioTonePreset(preset: String) { context.dataStore.edit { it[AUDIO_TONE_PRESET] = preset } }
    suspend fun updateSubtitleCornerRadius(radius: Float) { context.dataStore.edit { it[SUBTITLE_CORNER_RADIUS] = radius.coerceIn(0f, 28f) } }
    suspend fun updateSubtitleBorderWidth(width: Float) { context.dataStore.edit { it[SUBTITLE_BORDER_WIDTH] = width.coerceIn(0f, 3f) } }
    suspend fun updateSubtitleBorderColorHex(hex: String) { context.dataStore.edit { it[SUBTITLE_BORDER_COLOR_HEX] = hex } }
    suspend fun updateSubtitleFontFamily(family: String) { context.dataStore.edit { it[SUBTITLE_FONT_FAMILY] = family } }
    suspend fun updateSubtitleLineSpacing(spacing: Float) { context.dataStore.edit { it[SUBTITLE_LINE_SPACING] = spacing.coerceIn(1.0f, 1.6f) } }
    suspend fun updateGeminiModelId(modelId: String) { context.dataStore.edit { it[GEMINI_MODEL_ID] = modelId.trim().ifEmpty { "models/gemini-3.5-live-translate-preview" } } }
    suspend fun updateAiTemperature(temp: Float) { context.dataStore.edit { it[AI_TEMPERATURE] = temp.coerceIn(0f, 1f) } }
    suspend fun updateProfanityFilter(enabled: Boolean) { context.dataStore.edit { it[PROFANITY_FILTER] = enabled } }
    suspend fun updateKeepProperNouns(enabled: Boolean) { context.dataStore.edit { it[KEEP_PROPER_NOUNS] = enabled } }
    suspend fun updateLearningMode(enabled: Boolean) { context.dataStore.edit { it[LEARNING_MODE] = enabled } }
    suspend fun updateAppThemeAccent(theme: String) { context.dataStore.edit { it[APP_THEME_ACCENT] = theme } }
    suspend fun updateKeepScreenOn(enabled: Boolean) { context.dataStore.edit { it[KEEP_SCREEN_ON] = enabled } }
    suspend fun updateHapticsEnabled(enabled: Boolean) { context.dataStore.edit { it[HAPTICS_ENABLED] = enabled } }
    suspend fun updateAutoLaunchOverlay(enabled: Boolean) { context.dataStore.edit { it[AUTO_LAUNCH_OVERLAY] = enabled } }
    suspend fun updateStartCountdownSec(sec: Int) { context.dataStore.edit { it[START_COUNTDOWN_SEC] = sec.coerceIn(0, 5) } }
}

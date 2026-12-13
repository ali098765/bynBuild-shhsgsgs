package com.alad.app.data.repository

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

data class TranscriptEntry(
    val startOffsetMs: Long,
    val endOffsetMs: Long,
    val sourceText: String,
    val translatedText: String
)

/**
 * Single source of truth for the real-time dubbing session state.
 * Decouples the Android Service lifecycle from UI components (MainScreen, OverlayWidget).
 */
object DubbingSessionRepository {

    private var isNewTurn = true
    private var isNewSourceTurn = true
    private var currentTranslationTurn = ""
    private var currentSourceTurn = ""
    private var currentTurnStartOffsetMs = 0L
    private var latencySumMs = 0L
    private var latencySamplesCount = 0

    private val _isDubbingRunning = MutableStateFlow(false)
    val isDubbingRunning: StateFlow<Boolean> = _isDubbingRunning.asStateFlow()

    private val _audioAmplitude = MutableStateFlow(0f)
    val audioAmplitude: StateFlow<Float> = _audioAmplitude.asStateFlow()

    private val _connectionStatus = MutableStateFlow("Disconnected")
    val connectionStatus: StateFlow<String> = _connectionStatus.asStateFlow()

    private val _sessionStartTimeMs = MutableStateFlow<Long?>(null)
    val sessionStartTimeMs: StateFlow<Long?> = _sessionStartTimeMs.asStateFlow()

    private val _translatedTurnsCount = MutableStateFlow(0)
    val translatedTurnsCount: StateFlow<Int> = _translatedTurnsCount.asStateFlow()

    private val _lastLatencyMs = MutableStateFlow<Long?>(null)
    val lastLatencyMs: StateFlow<Long?> = _lastLatencyMs.asStateFlow()

    private val _playbackSpeed = MutableStateFlow(1.15f)
    val playbackSpeed: StateFlow<Float> = _playbackSpeed.asStateFlow()

    private val _turboSyncEnabled = MutableStateFlow(true)
    val turboSyncEnabled: StateFlow<Boolean> = _turboSyncEnabled.asStateFlow()

    private val _autoDuckingEnabled = MutableStateFlow(true)
    val autoDuckingEnabled: StateFlow<Boolean> = _autoDuckingEnabled.asStateFlow()

    private val _silenceGateEnabled = MutableStateFlow(true)
    val silenceGateEnabled: StateFlow<Boolean> = _silenceGateEnabled.asStateFlow()

    private val _voiceClarityEqEnabled = MutableStateFlow(true)
    val voiceClarityEqEnabled: StateFlow<Boolean> = _voiceClarityEqEnabled.asStateFlow()

    private val _autoHideSubtitles = MutableStateFlow(true)
    val autoHideSubtitles: StateFlow<Boolean> = _autoHideSubtitles.asStateFlow()

    private val _subtitleTextOutline = MutableStateFlow(true)
    val subtitleTextOutline: StateFlow<Boolean> = _subtitleTextOutline.asStateFlow()

    private val _captureSource = MutableStateFlow(UserPreferencesRepository.CAPTURE_SYSTEM)
    val captureSource: StateFlow<String> = _captureSource.asStateFlow()

    private val _tapThroughEnabled = MutableStateFlow(false)
    val tapThroughEnabled: StateFlow<Boolean> = _tapThroughEnabled.asStateFlow()

    private val _subtitleColorHex = MutableStateFlow("#FFFFFF")
    val subtitleColorHex: StateFlow<String> = _subtitleColorHex.asStateFlow()

    private val _sourceSubtitleColorHex = MutableStateFlow("#B0BEC5")
    val sourceSubtitleColorHex: StateFlow<String> = _sourceSubtitleColorHex.asStateFlow()

    private val _subtitleAlignment = MutableStateFlow("CENTER")
    val subtitleAlignment: StateFlow<String> = _subtitleAlignment.asStateFlow()

    private val _earpieceModeEnabled = MutableStateFlow(false)
    val earpieceModeEnabled: StateFlow<Boolean> = _earpieceModeEnabled.asStateFlow()

    private val _voiceBoostGain = MutableStateFlow(1.35f)
    val voiceBoostGain: StateFlow<Float> = _voiceBoostGain.asStateFlow()

    private val _voicePitch = MutableStateFlow(1.0f)
    val voicePitch: StateFlow<Float> = _voicePitch.asStateFlow()

    private val _audioTonePreset = MutableStateFlow("NORMAL")
    val audioTonePreset: StateFlow<String> = _audioTonePreset.asStateFlow()

    private val _subtitleCornerRadius = MutableStateFlow(14f)
    val subtitleCornerRadius: StateFlow<Float> = _subtitleCornerRadius.asStateFlow()

    private val _subtitleBorderWidth = MutableStateFlow(1f)
    val subtitleBorderWidth: StateFlow<Float> = _subtitleBorderWidth.asStateFlow()

    private val _subtitleBorderColorHex = MutableStateFlow("#38BDF8")
    val subtitleBorderColorHex: StateFlow<String> = _subtitleBorderColorHex.asStateFlow()

    private val _subtitleFontFamily = MutableStateFlow("DEFAULT")
    val subtitleFontFamily: StateFlow<String> = _subtitleFontFamily.asStateFlow()

    private val _subtitleLineSpacing = MutableStateFlow(1.25f)
    val subtitleLineSpacing: StateFlow<Float> = _subtitleLineSpacing.asStateFlow()

    private val _isOverlayLocked = MutableStateFlow(false)
    val isOverlayLocked: StateFlow<Boolean> = _isOverlayLocked.asStateFlow()

    private val _averageLatencyMs = MutableStateFlow<Long?>(null)
    val averageLatencyMs: StateFlow<Long?> = _averageLatencyMs.asStateFlow()

    private val _lastSessionDurationSec = MutableStateFlow(0L)
    val lastSessionDurationSec: StateFlow<Long> = _lastSessionDurationSec.asStateFlow()

    private val _flushEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 4)
    val flushEvents: SharedFlow<Unit> = _flushEvents.asSharedFlow()

    private val _transcriptHistory = MutableStateFlow<List<TranscriptEntry>>(emptyList())
    val transcriptHistory: StateFlow<List<TranscriptEntry>> = _transcriptHistory.asStateFlow()

    // Live translated subtitle text
    private val _liveSubtitleText = MutableStateFlow("")
    val liveSubtitleText: StateFlow<String> = _liveSubtitleText.asStateFlow()

    // Live source audio transcript text (for dual subtitle display)
    private val _liveSourceSubtitleText = MutableStateFlow("")
    val liveSourceSubtitleText: StateFlow<String> = _liveSourceSubtitleText.asStateFlow()

    private val _isSubtitleOverlayVisible = MutableStateFlow(true)
    val isSubtitleOverlayVisible: StateFlow<Boolean> = _isSubtitleOverlayVisible.asStateFlow()

    // Real-time audio mixer session controls
    private val _dubbingVolume = MutableStateFlow(1.0f)
    val dubbingVolume: StateFlow<Float> = _dubbingVolume.asStateFlow()

    private val _isDubbingMuted = MutableStateFlow(false)
    val isDubbingMuted: StateFlow<Boolean> = _isDubbingMuted.asStateFlow()

    private val _originalVolumeRatio = MutableStateFlow(0.30f)
    val originalVolumeRatio: StateFlow<Float> = _originalVolumeRatio.asStateFlow()

    private val _isOriginalMuted = MutableStateFlow(false)
    val isOriginalMuted: StateFlow<Boolean> = _isOriginalMuted.asStateFlow()

    private val _showDualSubtitles = MutableStateFlow(true)
    val showDualSubtitles: StateFlow<Boolean> = _showDualSubtitles.asStateFlow()

    private val _translationDelayMs = MutableStateFlow(0)
    val translationDelayMs: StateFlow<Int> = _translationDelayMs.asStateFlow()
    private val _backgroundTransparency = MutableStateFlow(0f)
    val backgroundTransparency: StateFlow<Float> = _backgroundTransparency.asStateFlow()
    private val _subtitleLines = MutableStateFlow(3)
    val subtitleLines: StateFlow<Int> = _subtitleLines.asStateFlow()
    private val _subtitleFontSize = MutableStateFlow(16f)
    val subtitleFontSize: StateFlow<Float> = _subtitleFontSize.asStateFlow()
    private val _subtitleTextAlpha = MutableStateFlow(1f)
    val subtitleTextAlpha: StateFlow<Float> = _subtitleTextAlpha.asStateFlow()
    private val _subtitleDisplayMode = MutableStateFlow("BOTH")
    val subtitleDisplayMode: StateFlow<String> = _subtitleDisplayMode.asStateFlow()

    fun setTranslationDelayMs(value: Int) { _translationDelayMs.value = value.coerceIn(0, 5000) }
    fun setBackgroundTransparency(value: Float) { _backgroundTransparency.value = value.coerceIn(0f, 100f) }
    fun setSubtitleLines(value: Int) { _subtitleLines.value = value.coerceIn(1, 8) }
    fun setSubtitleFontSize(value: Float) { _subtitleFontSize.value = value.coerceIn(10f, 32f) }
    fun setSubtitleTextAlpha(value: Float) { _subtitleTextAlpha.value = value.coerceIn(0f, 1f) }
    fun setSubtitleDisplayMode(value: String) { _subtitleDisplayMode.value = value }

    fun setPlaybackSpeed(speed: Float) { _playbackSpeed.value = speed.coerceIn(0.85f, 1.6f) }
    fun setTurboSyncEnabled(enabled: Boolean) { _turboSyncEnabled.value = enabled }
    fun setAutoDuckingEnabled(enabled: Boolean) { _autoDuckingEnabled.value = enabled }
    fun setSilenceGateEnabled(enabled: Boolean) { _silenceGateEnabled.value = enabled }
    fun setVoiceClarityEqEnabled(enabled: Boolean) { _voiceClarityEqEnabled.value = enabled }
    fun setAutoHideSubtitles(enabled: Boolean) { _autoHideSubtitles.value = enabled }
    fun setSubtitleTextOutline(enabled: Boolean) { _subtitleTextOutline.value = enabled }
    fun setCaptureSource(source: String) { _captureSource.value = source }
    fun setTapThroughEnabled(enabled: Boolean) { _tapThroughEnabled.value = enabled }
    fun toggleTapThrough() { _tapThroughEnabled.value = !_tapThroughEnabled.value }
    fun setSubtitleColorHex(hex: String) { _subtitleColorHex.value = hex }
    fun setSourceSubtitleColorHex(hex: String) { _sourceSubtitleColorHex.value = hex }
    fun setSubtitleAlignment(align: String) { _subtitleAlignment.value = align }
    fun setEarpieceModeEnabled(enabled: Boolean) { _earpieceModeEnabled.value = enabled }
    fun setVoiceBoostGain(gain: Float) { _voiceBoostGain.value = gain.coerceIn(0.8f, 2.5f) }
    fun setVoicePitch(pitch: Float) { _voicePitch.value = pitch.coerceIn(0.85f, 1.15f) }
    fun setAudioTonePreset(preset: String) { _audioTonePreset.value = preset }
    fun setSubtitleCornerRadius(radius: Float) { _subtitleCornerRadius.value = radius.coerceIn(0f, 28f) }
    fun setSubtitleBorderWidth(width: Float) { _subtitleBorderWidth.value = width.coerceIn(0f, 3f) }
    fun setSubtitleBorderColorHex(hex: String) { _subtitleBorderColorHex.value = hex }
    fun setSubtitleFontFamily(family: String) { _subtitleFontFamily.value = family }
    fun setSubtitleLineSpacing(spacing: Float) { _subtitleLineSpacing.value = spacing.coerceIn(1.0f, 1.6f) }
    fun toggleOverlayLocked() { _isOverlayLocked.value = !_isOverlayLocked.value }
    fun setLastLatencyMs(latencyMs: Long?) {
        _lastLatencyMs.value = latencyMs
        if (latencyMs != null) {
            latencySumMs += latencyMs
            latencySamplesCount += 1
            _averageLatencyMs.value = latencySumMs / latencySamplesCount
        }
    }

    fun requestInstantFlush() {
        clearSubtitle()
        _flushEvents.tryEmit(Unit)
    }

    fun setDubbingRunning(running: Boolean) {
        _isDubbingRunning.value = running
        if (running) {
            if (_sessionStartTimeMs.value == null) {
                _sessionStartTimeMs.value = System.currentTimeMillis()
                _translatedTurnsCount.value = 0
                _transcriptHistory.value = emptyList()
                _lastLatencyMs.value = null
                _averageLatencyMs.value = null
                _lastSessionDurationSec.value = 0L
                latencySumMs = 0L
                latencySamplesCount = 0
                currentTurnStartOffsetMs = 0L
            }
        } else {
            _audioAmplitude.value = 0f
            _connectionStatus.value = "Disconnected"
            _sessionStartTimeMs.value?.let { start ->
                _lastSessionDurationSec.value = ((System.currentTimeMillis() - start) / 1000L).coerceAtLeast(0L)
            }
            _sessionStartTimeMs.value = null
            _lastLatencyMs.value = null
            clearSubtitle()
        }
    }

    fun setAudioAmplitude(amplitude: Float) {
        _audioAmplitude.value = amplitude
    }

    fun setConnectionStatus(status: String) {
        _connectionStatus.value = status
    }

    private fun currentOffsetMs(): Long {
        val start = _sessionStartTimeMs.value ?: return 0L
        return (System.currentTimeMillis() - start).coerceAtLeast(0L)
    }

    fun appendSubtitleText(textChunk: String) {
        val trimmed = textChunk.trim()
        if (trimmed.isEmpty()) return
        if (isNewTurn) {
            isNewTurn = false
            if (isNewSourceTurn) {
                currentTurnStartOffsetMs = currentOffsetMs()
            }
            currentTranslationTurn = trimmed
            _liveSubtitleText.value = if (_liveSubtitleText.value.isEmpty()) trimmed else _liveSubtitleText.value + "\n" + trimmed
        } else {
            val updated = when {
                trimmed.startsWith(currentTranslationTurn, ignoreCase = true) -> trimmed
                currentTranslationTurn.startsWith(trimmed, ignoreCase = true) || currentTranslationTurn.endsWith(trimmed, ignoreCase = true) -> currentTranslationTurn
                else -> currentTranslationTurn + (if (currentTranslationTurn.endsWith(" ") || trimmed.startsWith(" ") || trimmed.startsWith(",") || trimmed.startsWith(".")) trimmed else " " + trimmed)
            }
            currentTranslationTurn = updated
            val old = _liveSubtitleText.value
            val prefix = old.substringBeforeLast("\n", "")
            _liveSubtitleText.value = (if (prefix.isEmpty()) updated else "$prefix\n$updated").takeLast(1600)
        }
    }

    fun appendSourceSubtitleText(textChunk: String) {
        val trimmed = textChunk.trim()
        if (trimmed.isEmpty()) return
        if (isNewSourceTurn) {
            isNewSourceTurn = false
            if (isNewTurn) {
                currentTurnStartOffsetMs = currentOffsetMs()
            }
            currentSourceTurn = trimmed
            _liveSourceSubtitleText.value = if (_liveSourceSubtitleText.value.isEmpty()) trimmed else _liveSourceSubtitleText.value + "\n" + trimmed
        } else {
            val updated = when {
                trimmed.startsWith(currentSourceTurn, ignoreCase = true) -> trimmed
                currentSourceTurn.startsWith(trimmed, ignoreCase = true) || currentSourceTurn.endsWith(trimmed, ignoreCase = true) -> currentSourceTurn
                else -> currentSourceTurn + (if (currentSourceTurn.endsWith(" ") || trimmed.startsWith(" ") || trimmed.startsWith(",") || trimmed.startsWith(".")) trimmed else " " + trimmed)
            }
            currentSourceTurn = updated
            val old = _liveSourceSubtitleText.value
            val prefix = old.substringBeforeLast("\n", "")
            _liveSourceSubtitleText.value = (if (prefix.isEmpty()) updated else "$prefix\n$updated").takeLast(1600)
        }
    }

    fun onTurnComplete() {
        val src = currentSourceTurn.trim()
        val trn = currentTranslationTurn.trim()
        if (src.isNotEmpty() || trn.isNotEmpty()) {
            val endMs = currentOffsetMs().coerceAtLeast(currentTurnStartOffsetMs + 800L)
            val entry = TranscriptEntry(
                startOffsetMs = currentTurnStartOffsetMs,
                endOffsetMs = endMs,
                sourceText = src,
                translatedText = trn
            )
            _transcriptHistory.value = (_transcriptHistory.value + entry).takeLast(500)
            _translatedTurnsCount.value += 1
        }
        isNewTurn = true
        isNewSourceTurn = true
        currentTranslationTurn = ""
        currentSourceTurn = ""
    }

    fun clearSubtitle() {
        _liveSubtitleText.value = ""
        _liveSourceSubtitleText.value = ""
        isNewTurn = true
        isNewSourceTurn = true
        currentTranslationTurn = ""
        currentSourceTurn = ""
    }

    fun clearTranscriptHistory() {
        _transcriptHistory.value = emptyList()
        _translatedTurnsCount.value = 0
        clearSubtitle()
    }

    fun formatTranscriptAsText(): String {
        val entries = _transcriptHistory.value
        if (entries.isEmpty()) return _liveSubtitleText.value
        return entries.joinToString("\n\n") { entry ->
            val timeStr = formatTimestampShort(entry.startOffsetMs)
            buildString {
                append("[$timeStr]\n")
                if (entry.sourceText.isNotBlank()) {
                    append(entry.sourceText).append("\n")
                }
                if (entry.translatedText.isNotBlank()) {
                    append(entry.translatedText)
                }
            }
        }
    }

    fun formatTranscriptAsSrt(): String {
        val entries = _transcriptHistory.value
        if (entries.isEmpty()) return ""
        return entries.mapIndexed { index, entry ->
            val start = formatSrtTimestamp(entry.startOffsetMs)
            val end = formatSrtTimestamp(entry.endOffsetMs)
            val text = entry.translatedText.ifBlank { entry.sourceText }
            "${index + 1}\n$start --> $end\n$text"
        }.joinToString("\n\n")
    }

    private fun formatTimestampShort(ms: Long): String {
        val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }

    private fun formatSrtTimestamp(ms: Long): String {
        val clamped = ms.coerceAtLeast(0L)
        val hours = clamped / 3_600_000L
        val minutes = (clamped % 3_600_000L) / 60_000L
        val seconds = (clamped % 60_000L) / 1_000L
        val millis = clamped % 1_000L
        return String.format(Locale.US, "%02d:%02d:%02d,%03d", hours, minutes, seconds, millis)
    }

    fun toggleSubtitleOverlayVisibility() {
        val newVisibility = !_isSubtitleOverlayVisible.value
        _isSubtitleOverlayVisible.value = newVisibility
        if (newVisibility) {
            clearSubtitle()
        }
    }

    fun setSubtitleOverlayVisibility(visible: Boolean) {
        _isSubtitleOverlayVisible.value = visible
        if (visible) {
            clearSubtitle()
        }
    }

    fun setDubbingVolume(volume: Float) {
        _dubbingVolume.value = volume.coerceIn(0f, 1f)
    }

    fun toggleDubbingMute() {
        _isDubbingMuted.value = !_isDubbingMuted.value
    }

    fun setDubbingMuted(muted: Boolean) {
        _isDubbingMuted.value = muted
    }

    fun setOriginalVolumeRatio(ratio: Float) {
        _originalVolumeRatio.value = ratio.coerceIn(0f, 1f)
    }

    fun toggleOriginalMute() {
        _isOriginalMuted.value = !_isOriginalMuted.value
    }

    fun setOriginalMuted(muted: Boolean) {
        _isOriginalMuted.value = muted
    }

    fun setShowDualSubtitles(show: Boolean) {
        _showDualSubtitles.value = show
    }

    fun resetSession() {
        _isDubbingRunning.value = false
        _audioAmplitude.value = 0f
        _connectionStatus.value = "Disconnected"
        _sessionStartTimeMs.value = null
        _lastLatencyMs.value = null
        clearSubtitle()
    }
}

package com.alad.app.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.alad.app.data.repository.UserPreferencesRepository
import android.util.Log
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class SettingsViewModel(private val repository: UserPreferencesRepository) : ViewModel() {
    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Log.e("SettingsViewModel", "Unhandled coroutine error", throwable)
    }

    private val _userApiKey = MutableStateFlow("")
    val userApiKey: StateFlow<String> = _userApiKey.asStateFlow()

    private val _volumeRatio = MutableStateFlow(1.0f)
    val volumeRatio: StateFlow<Float> = _volumeRatio.asStateFlow()

    private val _originalVolume = MutableStateFlow(0.30f)
    val originalVolume: StateFlow<Float> = _originalVolume.asStateFlow()

    private val _voicePersona = MutableStateFlow("Kore")
    val voicePersona: StateFlow<String> = _voicePersona.asStateFlow()

    private val _dubbingMode = MutableStateFlow(UserPreferencesRepository.MODE_HYBRID)
    val dubbingMode: StateFlow<String> = _dubbingMode.asStateFlow()

    private val _showDualSubtitles = MutableStateFlow(true)
    val showDualSubtitles: StateFlow<Boolean> = _showDualSubtitles.asStateFlow()
    private val _translationDelay = MutableStateFlow(0f)
    val translationDelay: StateFlow<Float> = _translationDelay.asStateFlow()
    private val _backgroundTransparency = MutableStateFlow(0f)
    val backgroundTransparency: StateFlow<Float> = _backgroundTransparency.asStateFlow()
    private val _subtitleLines = MutableStateFlow(3f)
    val subtitleLines: StateFlow<Float> = _subtitleLines.asStateFlow()
    private val _subtitleFontSize = MutableStateFlow(16f)
    val subtitleFontSize: StateFlow<Float> = _subtitleFontSize.asStateFlow()
    private val _subtitleTextAlpha = MutableStateFlow(1f)
    val subtitleTextAlpha: StateFlow<Float> = _subtitleTextAlpha.asStateFlow()
    private val _subtitleDisplayMode = MutableStateFlow("BOTH")
    val subtitleDisplayMode: StateFlow<String> = _subtitleDisplayMode.asStateFlow()

    private val _customPrompt = MutableStateFlow("")
    val customPrompt: StateFlow<String> = _customPrompt.asStateFlow()

    private val _speechPace = MutableStateFlow(UserPreferencesRepository.PACE_NORMAL)
    val speechPace: StateFlow<String> = _speechPace.asStateFlow()

    private val _autoReconnect = MutableStateFlow(true)
    val autoReconnect: StateFlow<Boolean> = _autoReconnect.asStateFlow()

    private val _turboSync = MutableStateFlow(true)
    val turboSync: StateFlow<Boolean> = _turboSync.asStateFlow()

    private val _playbackSpeed = MutableStateFlow(1.15f)
    val playbackSpeed: StateFlow<Float> = _playbackSpeed.asStateFlow()

    private val _autoDucking = MutableStateFlow(true)
    val autoDucking: StateFlow<Boolean> = _autoDucking.asStateFlow()

    private val _silenceGate = MutableStateFlow(true)
    val silenceGate: StateFlow<Boolean> = _silenceGate.asStateFlow()

    private val _voiceClarityEq = MutableStateFlow(true)
    val voiceClarityEq: StateFlow<Boolean> = _voiceClarityEq.asStateFlow()

    private val _apiKeyTestStatus = MutableStateFlow<String?>(null)
    val apiKeyTestStatus: StateFlow<String?> = _apiKeyTestStatus.asStateFlow()

    private val _isTestingApiKey = MutableStateFlow(false)
    val isTestingApiKey: StateFlow<Boolean> = _isTestingApiKey.asStateFlow()

    private val _backupApiKeys = MutableStateFlow("")
    val backupApiKeys: StateFlow<String> = _backupApiKeys.asStateFlow()

    private val _autoHideSubtitles = MutableStateFlow(true)
    val autoHideSubtitles: StateFlow<Boolean> = _autoHideSubtitles.asStateFlow()

    private val _subtitleTextOutline = MutableStateFlow(true)
    val subtitleTextOutline: StateFlow<Boolean> = _subtitleTextOutline.asStateFlow()

    private val _idleSleep = MutableStateFlow(true)
    val idleSleep: StateFlow<Boolean> = _idleSleep.asStateFlow()

    private val _tapThrough = MutableStateFlow(false)
    val tapThrough: StateFlow<Boolean> = _tapThrough.asStateFlow()

    private val _subtitleColorHex = MutableStateFlow("#FFFFFF")
    val subtitleColorHex: StateFlow<String> = _subtitleColorHex.asStateFlow()

    private val _sourceSubtitleColorHex = MutableStateFlow("#B0BEC5")
    val sourceSubtitleColorHex: StateFlow<String> = _sourceSubtitleColorHex.asStateFlow()

    private val _subtitleAlignment = MutableStateFlow("CENTER")
    val subtitleAlignment: StateFlow<String> = _subtitleAlignment.asStateFlow()

    private val _earpieceMode = MutableStateFlow(false)
    val earpieceMode: StateFlow<Boolean> = _earpieceMode.asStateFlow()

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

    private val _geminiModelId = MutableStateFlow("models/gemini-3.5-live-translate-preview")
    val geminiModelId: StateFlow<String> = _geminiModelId.asStateFlow()

    private val _aiTemperature = MutableStateFlow(0.3f)
    val aiTemperature: StateFlow<Float> = _aiTemperature.asStateFlow()

    private val _profanityFilter = MutableStateFlow(false)
    val profanityFilter: StateFlow<Boolean> = _profanityFilter.asStateFlow()

    private val _keepProperNouns = MutableStateFlow(true)
    val keepProperNouns: StateFlow<Boolean> = _keepProperNouns.asStateFlow()

    private val _learningMode = MutableStateFlow(false)
    val learningMode: StateFlow<Boolean> = _learningMode.asStateFlow()

    private val _appThemeAccent = MutableStateFlow("CYAN_PURPLE")
    val appThemeAccent: StateFlow<String> = _appThemeAccent.asStateFlow()

    private val _keepScreenOn = MutableStateFlow(true)
    val keepScreenOn: StateFlow<Boolean> = _keepScreenOn.asStateFlow()

    private val _hapticsEnabled = MutableStateFlow(true)
    val hapticsEnabled: StateFlow<Boolean> = _hapticsEnabled.asStateFlow()

    private val _autoLaunchOverlay = MutableStateFlow(false)
    val autoLaunchOverlay: StateFlow<Boolean> = _autoLaunchOverlay.asStateFlow()

    private val _startCountdownSec = MutableStateFlow(0)
    val startCountdownSec: StateFlow<Int> = _startCountdownSec.asStateFlow()

    init {
        viewModelScope.launch(exceptionHandler) {
            try {
                _userApiKey.value = repository.apiKeyFlow.first()
                _volumeRatio.value = repository.volumeRatioFlow.first()
                _originalVolume.value = repository.originalVolumeFlow.first()
                _voicePersona.value = repository.voicePersonaFlow.first()
                _dubbingMode.value = repository.dubbingModeFlow.first()
                _showDualSubtitles.value = repository.showDualSubtitlesFlow.first()
                _translationDelay.value = repository.translationDelayFlow.first().toFloat()
                _backgroundTransparency.value = repository.backgroundTransparencyFlow.first()
                _subtitleLines.value = repository.subtitleLinesFlow.first().toFloat()
                _subtitleFontSize.value = repository.subtitleFontSizeFlow.first()
                _subtitleTextAlpha.value = repository.subtitleTextAlphaFlow.first()
                _subtitleDisplayMode.value = repository.subtitleDisplayModeFlow.first()
                _customPrompt.value = repository.customPromptFlow.first()
                _speechPace.value = repository.speechPaceFlow.first()
                _autoReconnect.value = repository.autoReconnectFlow.first()
                _turboSync.value = repository.turboSyncFlow.first()
                _playbackSpeed.value = repository.playbackSpeedFlow.first()
                _autoDucking.value = repository.autoDuckingFlow.first()
                _silenceGate.value = repository.silenceGateFlow.first()
                _voiceClarityEq.value = repository.voiceClarityEqFlow.first()
                _backupApiKeys.value = repository.backupApiKeysFlow.first()
                _autoHideSubtitles.value = repository.autoHideSubtitlesFlow.first()
                _subtitleTextOutline.value = repository.subtitleTextOutlineFlow.first()
                _idleSleep.value = repository.idleSleepFlow.first()
                _tapThrough.value = repository.tapThroughFlow.first()
                _subtitleColorHex.value = repository.subtitleColorHexFlow.first()
                _sourceSubtitleColorHex.value = repository.sourceSubtitleColorHexFlow.first()
                _subtitleAlignment.value = repository.subtitleAlignmentFlow.first()
                _earpieceMode.value = repository.earpieceModeFlow.first()
                _voiceBoostGain.value = repository.voiceBoostGainFlow.first()
                _voicePitch.value = repository.voicePitchFlow.first()
                _audioTonePreset.value = repository.audioTonePresetFlow.first()
                _subtitleCornerRadius.value = repository.subtitleCornerRadiusFlow.first()
                _subtitleBorderWidth.value = repository.subtitleBorderWidthFlow.first()
                _subtitleBorderColorHex.value = repository.subtitleBorderColorHexFlow.first()
                _subtitleFontFamily.value = repository.subtitleFontFamilyFlow.first()
                _subtitleLineSpacing.value = repository.subtitleLineSpacingFlow.first()
                _geminiModelId.value = repository.geminiModelIdFlow.first()
                _aiTemperature.value = repository.aiTemperatureFlow.first()
                _profanityFilter.value = repository.profanityFilterFlow.first()
                _keepProperNouns.value = repository.keepProperNounsFlow.first()
                _learningMode.value = repository.learningModeFlow.first()
                _appThemeAccent.value = repository.appThemeAccentFlow.first()
                _keepScreenOn.value = repository.keepScreenOnFlow.first()
                _hapticsEnabled.value = repository.hapticsEnabledFlow.first()
                _autoLaunchOverlay.value = repository.autoLaunchOverlayFlow.first()
                _startCountdownSec.value = repository.startCountdownSecFlow.first()
            } catch (e: Exception) {
                Log.e("SettingsViewModel", "Failed to load preferences", e)
            }
        }
    }

    fun updateApiKey(key: String) {
        _userApiKey.value = key
        viewModelScope.launch(exceptionHandler) {
            repository.updateApiKey(key)
        }
    }

    fun updateVoicePersona(voice: String = "Kore") {
        _voicePersona.value = "Kore"
        viewModelScope.launch(exceptionHandler) { repository.updateVoicePersona("Kore") }
    }

    fun updateTranslationDelay(value: Float) {
        _translationDelay.value = value
        viewModelScope.launch(exceptionHandler) { repository.updateTranslationDelay(value.toInt()) }
    }
    fun updateBackgroundTransparency(value: Float) {
        _backgroundTransparency.value = value
        viewModelScope.launch(exceptionHandler) { repository.updateBackgroundTransparency(value) }
    }
    fun updateSubtitleLines(value: Float) {
        _subtitleLines.value = value
        viewModelScope.launch(exceptionHandler) { repository.updateSubtitleLines(value.toInt()) }
    }
    fun updateSubtitleFontSize(value: Float) {
        _subtitleFontSize.value = value
        viewModelScope.launch(exceptionHandler) { repository.updateSubtitleFontSize(value) }
    }
    fun updateSubtitleTextAlpha(value: Float) {
        _subtitleTextAlpha.value = value
        viewModelScope.launch(exceptionHandler) { repository.updateSubtitleTextAlpha(value) }
    }
    fun updateSubtitleDisplayMode(value: String) {
        _subtitleDisplayMode.value = value
        viewModelScope.launch(exceptionHandler) { repository.updateSubtitleDisplayMode(value) }
    }

    fun updateCustomPrompt(prompt: String) {
        _customPrompt.value = prompt.take(600)
        viewModelScope.launch(exceptionHandler) { repository.updateCustomPrompt(prompt) }
    }

    fun updateSpeechPace(pace: String) {
        _speechPace.value = pace
        viewModelScope.launch(exceptionHandler) { repository.updateSpeechPace(pace) }
    }

    fun updateTurboSync(enabled: Boolean) {
        _turboSync.value = enabled
        com.alad.app.data.repository.DubbingSessionRepository.setTurboSyncEnabled(enabled)
        viewModelScope.launch(exceptionHandler) { repository.updateTurboSync(enabled) }
    }

    fun updatePlaybackSpeed(speed: Float) {
        _playbackSpeed.value = speed
        com.alad.app.data.repository.DubbingSessionRepository.setPlaybackSpeed(speed)
        viewModelScope.launch(exceptionHandler) { repository.updatePlaybackSpeed(speed) }
    }

    fun updateAutoDucking(enabled: Boolean) {
        _autoDucking.value = enabled
        com.alad.app.data.repository.DubbingSessionRepository.setAutoDuckingEnabled(enabled)
        viewModelScope.launch(exceptionHandler) { repository.updateAutoDucking(enabled) }
    }

    fun updateBackupApiKeys(keys: String) {
        _backupApiKeys.value = keys.take(1000)
        viewModelScope.launch(exceptionHandler) { repository.updateBackupApiKeys(keys) }
    }

    fun updateAutoHideSubtitles(enabled: Boolean) {
        _autoHideSubtitles.value = enabled
        com.alad.app.data.repository.DubbingSessionRepository.setAutoHideSubtitles(enabled)
        viewModelScope.launch(exceptionHandler) { repository.updateAutoHideSubtitles(enabled) }
    }

    fun updateSubtitleTextOutline(enabled: Boolean) {
        _subtitleTextOutline.value = enabled
        com.alad.app.data.repository.DubbingSessionRepository.setSubtitleTextOutline(enabled)
        viewModelScope.launch(exceptionHandler) { repository.updateSubtitleTextOutline(enabled) }
    }

    fun updateTapThrough(enabled: Boolean) {
        _tapThrough.value = enabled
        com.alad.app.data.repository.DubbingSessionRepository.setTapThroughEnabled(enabled)
        viewModelScope.launch(exceptionHandler) { repository.updateTapThrough(enabled) }
    }

    fun updateSubtitleColorHex(hex: String) {
        _subtitleColorHex.value = hex
        com.alad.app.data.repository.DubbingSessionRepository.setSubtitleColorHex(hex)
        viewModelScope.launch(exceptionHandler) { repository.updateSubtitleColorHex(hex) }
    }

    fun updateSourceSubtitleColorHex(hex: String) {
        _sourceSubtitleColorHex.value = hex
        com.alad.app.data.repository.DubbingSessionRepository.setSourceSubtitleColorHex(hex)
        viewModelScope.launch(exceptionHandler) { repository.updateSourceSubtitleColorHex(hex) }
    }

    fun updateSubtitleAlignment(align: String) {
        _subtitleAlignment.value = align
        com.alad.app.data.repository.DubbingSessionRepository.setSubtitleAlignment(align)
        viewModelScope.launch(exceptionHandler) { repository.updateSubtitleAlignment(align) }
    }

    fun updateVoiceBoostGain(gain: Float) {
        _voiceBoostGain.value = gain
        com.alad.app.data.repository.DubbingSessionRepository.setVoiceBoostGain(gain)
        viewModelScope.launch(exceptionHandler) { repository.updateVoiceBoostGain(gain) }
    }
    fun updateVoicePitch(pitch: Float) {
        _voicePitch.value = pitch
        com.alad.app.data.repository.DubbingSessionRepository.setVoicePitch(pitch)
        viewModelScope.launch(exceptionHandler) { repository.updateVoicePitch(pitch) }
    }
    fun updateAudioTonePreset(preset: String) {
        _audioTonePreset.value = preset
        com.alad.app.data.repository.DubbingSessionRepository.setAudioTonePreset(preset)
        viewModelScope.launch(exceptionHandler) { repository.updateAudioTonePreset(preset) }
    }
    fun updateSubtitleCornerRadius(radius: Float) {
        _subtitleCornerRadius.value = radius
        com.alad.app.data.repository.DubbingSessionRepository.setSubtitleCornerRadius(radius)
        viewModelScope.launch(exceptionHandler) { repository.updateSubtitleCornerRadius(radius) }
    }
    fun updateSubtitleBorderWidth(width: Float) {
        _subtitleBorderWidth.value = width
        com.alad.app.data.repository.DubbingSessionRepository.setSubtitleBorderWidth(width)
        viewModelScope.launch(exceptionHandler) { repository.updateSubtitleBorderWidth(width) }
    }
    fun updateSubtitleBorderColorHex(hex: String) {
        _subtitleBorderColorHex.value = hex
        com.alad.app.data.repository.DubbingSessionRepository.setSubtitleBorderColorHex(hex)
        viewModelScope.launch(exceptionHandler) { repository.updateSubtitleBorderColorHex(hex) }
    }
    fun updateSubtitleFontFamily(family: String) {
        _subtitleFontFamily.value = family
        com.alad.app.data.repository.DubbingSessionRepository.setSubtitleFontFamily(family)
        viewModelScope.launch(exceptionHandler) { repository.updateSubtitleFontFamily(family) }
    }
    fun updateSubtitleLineSpacing(spacing: Float) {
        _subtitleLineSpacing.value = spacing
        com.alad.app.data.repository.DubbingSessionRepository.setSubtitleLineSpacing(spacing)
        viewModelScope.launch(exceptionHandler) { repository.updateSubtitleLineSpacing(spacing) }
    }
    fun updateGeminiModelId(modelId: String) {
        _geminiModelId.value = modelId
        viewModelScope.launch(exceptionHandler) { repository.updateGeminiModelId(modelId) }
    }
    fun updateAiTemperature(temp: Float) {
        _aiTemperature.value = temp
        viewModelScope.launch(exceptionHandler) { repository.updateAiTemperature(temp) }
    }
    fun updateProfanityFilter(enabled: Boolean) {
        _profanityFilter.value = enabled
        viewModelScope.launch(exceptionHandler) { repository.updateProfanityFilter(enabled) }
    }
    fun updateKeepProperNouns(enabled: Boolean) {
        _keepProperNouns.value = enabled
        viewModelScope.launch(exceptionHandler) { repository.updateKeepProperNouns(enabled) }
    }
    fun updateLearningMode(enabled: Boolean) {
        _learningMode.value = enabled
        viewModelScope.launch(exceptionHandler) { repository.updateLearningMode(enabled) }
    }
    fun updateAppThemeAccent(theme: String) {
        _appThemeAccent.value = theme
        viewModelScope.launch(exceptionHandler) { repository.updateAppThemeAccent(theme) }
    }
    fun updateKeepScreenOn(enabled: Boolean) {
        _keepScreenOn.value = enabled
        viewModelScope.launch(exceptionHandler) { repository.updateKeepScreenOn(enabled) }
    }
    fun updateHapticsEnabled(enabled: Boolean) {
        _hapticsEnabled.value = enabled
        viewModelScope.launch(exceptionHandler) { repository.updateHapticsEnabled(enabled) }
    }
    fun updateAutoLaunchOverlay(enabled: Boolean) {
        _autoLaunchOverlay.value = enabled
        viewModelScope.launch(exceptionHandler) { repository.updateAutoLaunchOverlay(enabled) }
    }
    fun updateStartCountdownSec(sec: Int) {
        _startCountdownSec.value = sec
        viewModelScope.launch(exceptionHandler) { repository.updateStartCountdownSec(sec) }
    }
    fun exportSettingsJson(): String {
        return JSONObject().apply {
            put("speechPace", _speechPace.value)
            put("playbackSpeed", _playbackSpeed.value.toDouble())
            put("voiceBoostGain", _voiceBoostGain.value.toDouble())
            put("voicePitch", _voicePitch.value.toDouble())
            put("audioTonePreset", _audioTonePreset.value)
            put("turboSync", _turboSync.value)
            put("autoDucking", _autoDucking.value)
            put("silenceGate", _silenceGate.value)
            put("voiceClarityEq", _voiceClarityEq.value)
            put("subtitleFontSize", _subtitleFontSize.value.toDouble())
            put("subtitleColorHex", _subtitleColorHex.value)
            put("subtitleAlignment", _subtitleAlignment.value)
            put("geminiModelId", _geminiModelId.value)
            put("aiTemperature", _aiTemperature.value.toDouble())
            put("appThemeAccent", _appThemeAccent.value)
        }.toString(2)
    }

    fun updateEarpieceMode(enabled: Boolean) {
        _earpieceMode.value = enabled
        com.alad.app.data.repository.DubbingSessionRepository.setEarpieceModeEnabled(enabled)
        viewModelScope.launch(exceptionHandler) { repository.updateEarpieceMode(enabled) }
    }

    fun updateIdleSleep(enabled: Boolean) {
        _idleSleep.value = enabled
        viewModelScope.launch(exceptionHandler) { repository.updateIdleSleep(enabled) }
    }

    fun updateVoiceClarityEq(enabled: Boolean) {
        _voiceClarityEq.value = enabled
        com.alad.app.data.repository.DubbingSessionRepository.setVoiceClarityEqEnabled(enabled)
        viewModelScope.launch(exceptionHandler) { repository.updateVoiceClarityEq(enabled) }
    }

    fun testApiKeyConnection() {
        val key = _userApiKey.value.trim()
        if (key.isEmpty()) {
            _apiKeyTestStatus.value = "الرجاء إدخال مفتاح API أولاً"
            return
        }
        _isTestingApiKey.value = true
        _apiKeyTestStatus.value = "جاري فحص الاتصال..."
        val startMs = System.currentTimeMillis()
        viewModelScope.launch(Dispatchers.IO + exceptionHandler) {
            try {
                val client = OkHttpClient.Builder()
                    .connectTimeout(8, TimeUnit.SECONDS)
                    .readTimeout(8, TimeUnit.SECONDS)
                    .build()
                val url = "wss://generativelanguage.googleapis.com/ws/google.ai.generativelanguage.v1beta.GenerativeService.BidiGenerateContent?key=$key"
                val request = Request.Builder().url(url).build()
                client.newWebSocket(request, object : WebSocketListener() {
                    override fun onOpen(webSocket: WebSocket, response: Response) {
                        val ping = (System.currentTimeMillis() - startMs).coerceAtLeast(1L)
                        val setup = JSONObject().apply {
                            put("setup", JSONObject().apply {
                                put("model", "models/gemini-3.5-live-translate-preview")
                            })
                        }
                        webSocket.send(setup.toString())
                        _apiKeyTestStatus.value = "✅ متصل بنجاح (زمن الاستجابة: ${ping}ms)"
                        _isTestingApiKey.value = false
                        webSocket.close(1000, "Test complete")
                    }
                    override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                        val codeInfo = response?.code?.let { " ($it)" } ?: ""
                        _apiKeyTestStatus.value = "❌ فشل الاتصال$codeInfo: ${t.message ?: "تحقق من المفتاح أو الإنترنت"}"
                        _isTestingApiKey.value = false
                    }
                })
            } catch (e: Exception) {
                _apiKeyTestStatus.value = "❌ خطأ: ${e.message}"
                _isTestingApiKey.value = false
            }
        }
    }

    fun updateSilenceGate(enabled: Boolean) {
        _silenceGate.value = enabled
        com.alad.app.data.repository.DubbingSessionRepository.setSilenceGateEnabled(enabled)
        viewModelScope.launch(exceptionHandler) { repository.updateSilenceGate(enabled) }
    }

    fun updateAutoReconnect(enabled: Boolean) {
        _autoReconnect.value = enabled
        viewModelScope.launch(exceptionHandler) { repository.updateAutoReconnect(enabled) }
    }

    fun updateDubbingMode(mode: String) {
        _dubbingMode.value = mode
        viewModelScope.launch(exceptionHandler) {
            repository.updateDubbingMode(mode)
        }
    }

    fun updateShowDualSubtitles(show: Boolean) {
        _showDualSubtitles.value = show
        viewModelScope.launch(exceptionHandler) {
            repository.updateShowDualSubtitles(show)
            com.alad.app.data.repository.DubbingSessionRepository.setShowDualSubtitles(show)
        }
    }

    fun saveSettings() {
        viewModelScope.launch(exceptionHandler) {
            try {
                repository.updateApiKey(_userApiKey.value)
                repository.updateVoicePersona(_voicePersona.value)
                repository.updateDubbingMode(_dubbingMode.value)
                repository.updateShowDualSubtitles(_showDualSubtitles.value)
                repository.updateCustomPrompt(_customPrompt.value)
                repository.updateSpeechPace(_speechPace.value)
                repository.updateAutoReconnect(_autoReconnect.value)
            } catch (e: Exception) {
                Log.e("SettingsViewModel", "Failed to save preferences", e)
            }
        }
    }
}

class SettingsViewModelFactory(private val repository: UserPreferencesRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SettingsViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

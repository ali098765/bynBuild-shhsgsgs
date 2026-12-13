package com.alad.app.presentation.settings

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alad.app.R
import com.alad.app.data.repository.UserPreferencesRepository
import com.alad.app.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel, onBack: () -> Unit = {}) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val apiKey by viewModel.userApiKey.collectAsState()
    val selectedMode by viewModel.dubbingMode.collectAsState()
    val translationDelay by viewModel.translationDelay.collectAsState()
    val backgroundTransparency by viewModel.backgroundTransparency.collectAsState()
    val subtitleFontSize by viewModel.subtitleFontSize.collectAsState()
    val subtitleTextAlpha by viewModel.subtitleTextAlpha.collectAsState()
    val subtitleDisplayMode by viewModel.subtitleDisplayMode.collectAsState()
    val customPrompt by viewModel.customPrompt.collectAsState()
    val speechPace by viewModel.speechPace.collectAsState()
    val autoReconnect by viewModel.autoReconnect.collectAsState()
    val turboSync by viewModel.turboSync.collectAsState()
    val playbackSpeed by viewModel.playbackSpeed.collectAsState()
    val autoDucking by viewModel.autoDucking.collectAsState()
    val silenceGate by viewModel.silenceGate.collectAsState()
    val voiceClarityEq by viewModel.voiceClarityEq.collectAsState()
    val apiKeyTestStatus by viewModel.apiKeyTestStatus.collectAsState()
    val isTestingApiKey by viewModel.isTestingApiKey.collectAsState()
    val backupApiKeys by viewModel.backupApiKeys.collectAsState()
    val autoHideSubtitles by viewModel.autoHideSubtitles.collectAsState()
    val subtitleTextOutline by viewModel.subtitleTextOutline.collectAsState()
    val idleSleep by viewModel.idleSleep.collectAsState()
    val tapThrough by viewModel.tapThrough.collectAsState()
    val subtitleColorHex by viewModel.subtitleColorHex.collectAsState()
    val sourceSubtitleColorHex by viewModel.sourceSubtitleColorHex.collectAsState()
    val subtitleAlignment by viewModel.subtitleAlignment.collectAsState()
    val earpieceMode by viewModel.earpieceMode.collectAsState()
    val voiceBoostGain by viewModel.voiceBoostGain.collectAsState()
    val voicePitch by viewModel.voicePitch.collectAsState()
    val audioTonePreset by viewModel.audioTonePreset.collectAsState()
    val subtitleCornerRadius by viewModel.subtitleCornerRadius.collectAsState()
    val subtitleBorderWidth by viewModel.subtitleBorderWidth.collectAsState()
    val subtitleBorderColorHex by viewModel.subtitleBorderColorHex.collectAsState()
    val subtitleFontFamily by viewModel.subtitleFontFamily.collectAsState()
    val subtitleLineSpacing by viewModel.subtitleLineSpacing.collectAsState()
    val subtitleLines by viewModel.subtitleLines.collectAsState()
    val geminiModelId by viewModel.geminiModelId.collectAsState()
    val aiTemperature by viewModel.aiTemperature.collectAsState()
    val profanityFilter by viewModel.profanityFilter.collectAsState()
    val keepProperNouns by viewModel.keepProperNouns.collectAsState()
    val learningMode by viewModel.learningMode.collectAsState()
    val appThemeAccent by viewModel.appThemeAccent.collectAsState()
    val keepScreenOn by viewModel.keepScreenOn.collectAsState()
    val hapticsEnabled by viewModel.hapticsEnabled.collectAsState()
    val autoLaunchOverlay by viewModel.autoLaunchOverlay.collectAsState()
    val startCountdownSec by viewModel.startCountdownSec.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    var apiKeyVisible by remember { mutableStateOf(false) }

    AmbientBackground {
        Scaffold(
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        onClick = onBack,
                        tint = Color.White
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Text(
                        text = stringResource(R.string.settings),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                }
            },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            containerColor = Color.Transparent
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // 1. API Key Configuration
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    borderColor = NeonCyan,
                    borderAlpha = 0.25f
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(NeonCyan.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Key,
                                    contentDescription = null,
                                    tint = NeonCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = stringResource(R.string.gemini_api_key),
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = "Google AI Studio Live API",
                                    color = TextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = apiKey,
                            onValueChange = viewModel::updateApiKey,
                            placeholder = { Text("AIzaSy...", color = TextSecondary.copy(alpha = 0.6f)) },
                            visualTransformation = if (apiKeyVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0x25FFFFFF),
                                unfocusedContainerColor = Color(0x12FFFFFF),
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            trailingIcon = {
                                IconButton(onClick = { apiKeyVisible = !apiKeyVisible }) {
                                    Icon(
                                        imageVector = if (apiKeyVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (apiKeyVisible) stringResource(R.string.hide) else stringResource(R.string.show),
                                        tint = if (apiKeyVisible) NeonCyan else TextSecondary
                                    )
                                }
                            }
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(NeonCyan.copy(alpha = 0.16f))
                                    .border(1.dp, NeonCyan.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                    .clickable(enabled = !isTestingApiKey) { viewModel.testApiKeyConnection() }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isTestingApiKey) "جاري الفحص..." else "⚡ فحص المفتاح والاتصال",
                                    color = NeonCyan,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            apiKeyTestStatus?.let { status ->
                                Text(
                                    text = status,
                                    color = if (status.startsWith("✅")) NeonCyan else TextSecondary,
                                    fontSize = 11.sp,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = backupApiKeys,
                            onValueChange = viewModel::updateBackupApiKeys,
                            label = { Text("مفاتيح احتياطية (تبديل تلقائي عند انتهاء الحصة)", color = TextSecondary, fontSize = 11.sp) },
                            placeholder = { Text("AIza..., AIza... (افصل بفاصلة أو سطر جديد)", color = TextSecondary.copy(alpha = 0.5f), fontSize = 11.sp) },
                            minLines = 1,
                            maxLines = 3,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0x20FFFFFF),
                                unfocusedContainerColor = Color(0x10FFFFFF),
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.12f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = stringResource(R.string.api_key_guide),
                            color = TextSecondary,
                            fontSize = 13.sp,
                            lineHeight = 20.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            NeonCyan.copy(alpha = 0.15f),
                                            NeonPurple.copy(alpha = 0.15f)
                                        )
                                    )
                                )
                                .border(
                                    BorderStroke(
                                        1.dp,
                                        Brush.horizontalGradient(
                                            listOf(
                                                NeonCyan.copy(alpha = 0.4f),
                                                NeonPurple.copy(alpha = 0.4f)
                                            )
                                        )
                                    ),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    uriHandler.openUri("https://aistudio.google.com/app/apikey")
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.get_api_key),
                                    color = NeonCyan,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )

                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = null,
                                    tint = NeonCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Voice is intentionally fixed to one feminine Gemini voice (Kore); no selector is shown.

                Spacer(modifier = Modifier.height(10.dp))

                // Subtitle appearance and latency controls
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    borderColor = NeonCyan,
                    borderAlpha = 0.25f
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("إعدادات الترجمة والنافذة", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        SettingSlider("تأخير عرض الترجمة: ${"%.2f".format(translationDelay / 1000f)} ثانية", translationDelay, 0f..5000f, 250f) { viewModel.updateTranslationDelay(it) }
                        SettingSlider("شفافية خلفية النافذة: ${backgroundTransparency.toInt()}%", backgroundTransparency, 0f..100f, 5f) { viewModel.updateBackgroundTransparency(it) }
                        SettingSlider("حجم خط الترجمة: ${subtitleFontSize.toInt()}", subtitleFontSize, 10f..32f, 1f) { viewModel.updateSubtitleFontSize(it) }
                        SettingSlider("شفافية نص الترجمة: ${(subtitleTextAlpha * 100).toInt()}%", subtitleTextAlpha * 100f, 0f..100f, 5f) { viewModel.updateSubtitleTextAlpha(it / 100f) }
                        Text("وضع عرض النص", color = TextSecondary, fontSize = 13.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf("TRANSLATION" to "الترجمة فقط", "SOURCE" to "الأصلي فقط", "BOTH" to "كلاهما").forEach { (mode, label) ->
                                Box(
                                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                                        .background(if (subtitleDisplayMode == mode) NeonCyan.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.06f))
                                        .border(1.dp, if (subtitleDisplayMode == mode) NeonCyan else Color.White.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                                        .clickable { viewModel.updateSubtitleDisplayMode(mode) }
                                        .padding(vertical = 12.dp, horizontal = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) { Text(label, color = Color.White, fontSize = 11.sp, fontWeight = if (subtitleDisplayMode == mode) FontWeight.Bold else FontWeight.Normal) }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("إخفاء تلقائي عند السكوت (5 ثوانٍ)", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Text("إخفاء صندوق الترجمة تلقائياً أثناء الصمت حتى لا يغطي الفيديو", color = TextSecondary, fontSize = 11.sp)
                            }
                            Switch(
                                checked = autoHideSubtitles,
                                onCheckedChange = viewModel::updateAutoHideSubtitles,
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = NeonCyan)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("حدود سوداء واضحة للنص (Cinema Outline)", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Text("تظليل حروف الترجمة لوضوح ممتاز فوق المشاهد الساطعة", color = TextSecondary, fontSize = 11.sp)
                            }
                            Switch(
                                checked = subtitleTextOutline,
                                onCheckedChange = viewModel::updateSubtitleTextOutline,
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = NeonCyan)
                            )
                        }
                        Text("لون نص الترجمة", color = TextSecondary, fontSize = 13.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf(
                                "#FFFFFF" to "أبيض",
                                "#FFD54F" to "أصفر سينمائي",
                                "#00E5FF" to "سماوي",
                                "#69F0AE" to "أخضر"
                            ).forEach { (hex, label) ->
                                val selected = subtitleColorHex == hex
                                val swatchColor = Color(android.graphics.Color.parseColor(hex))
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (selected) swatchColor.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f))
                                        .border(1.dp, if (selected) swatchColor else Color.White.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                                        .clickable { viewModel.updateSubtitleColorHex(hex) }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(label, color = swatchColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Text("لون النص الأصلي", color = TextSecondary, fontSize = 13.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf(
                                "#B0BEC5" to "رمادي",
                                "#FFFFFF" to "أبيض",
                                "#80D8FF" to "أزرق فاتح",
                                "#FFE082" to "ذهبي"
                            ).forEach { (hex, label) ->
                                val selected = sourceSubtitleColorHex == hex
                                val swatchColor = Color(android.graphics.Color.parseColor(hex))
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (selected) swatchColor.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f))
                                        .border(1.dp, if (selected) swatchColor else Color.White.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                                        .clickable { viewModel.updateSourceSubtitleColorHex(hex) }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(label, color = swatchColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Text("محاذاة النص", color = TextSecondary, fontSize = 13.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf("START" to "بداية السطر", "CENTER" to "توسيط", "END" to "نهاية السطر").forEach { (align, label) ->
                                val selected = subtitleAlignment == align
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (selected) NeonCyan.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.06f))
                                        .border(1.dp, if (selected) NeonCyan else Color.White.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                                        .clickable { viewModel.updateSubtitleAlignment(align) }
                                        .padding(vertical = 9.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(label, color = Color.White, fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("مرور اللمس عبر الترجمة (Tap-Through)", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Text("تمرير اللمسات للفيديو أو اللعبة أسفل صندوق الترجمة", color = TextSecondary, fontSize = 11.sp)
                            }
                            Switch(
                                checked = tapThrough,
                                onCheckedChange = viewModel::updateTapThrough,
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = NeonCyan)
                            )
                        }

                        SettingSlider("عدد الأسطر القصوى: ${subtitleLines.toInt()}", subtitleLines, 1f..8f, 1f) { viewModel.updateSubtitleLines(it) }
                        SettingSlider("تدوير زوايا الصندوق: ${subtitleCornerRadius.toInt()}dp", subtitleCornerRadius, 0f..28f, 2f) { viewModel.updateSubtitleCornerRadius(it) }
                        SettingSlider("سُمك إطار الصندوق: ${"%.1f".format(subtitleBorderWidth)}dp", subtitleBorderWidth, 0f..3f, 0.5f) { viewModel.updateSubtitleBorderWidth(it) }
                        SettingSlider("تباعد الأسطر: ${"%.2f".format(subtitleLineSpacing)}x", subtitleLineSpacing, 1.0f..1.6f, 0.05f) { viewModel.updateSubtitleLineSpacing(it) }

                        Text("نوع الخط", color = TextSecondary, fontSize = 13.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf("DEFAULT" to "افتراضي", "SANS" to "عصري", "SERIF" to "كلاسيكي", "MONO" to "رقمي").forEach { (fam, lbl) ->
                                val sel = subtitleFontFamily == fam
                                Box(
                                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                                        .background(if (sel) NeonCyan.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.06f))
                                        .border(1.dp, if (sel) NeonCyan else Color.White.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                                        .clickable { viewModel.updateSubtitleFontFamily(fam) }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) { Text(lbl, color = Color.White, fontSize = 11.sp) }
                            }
                        }

                        Text("لون إطار الصندوق", color = TextSecondary, fontSize = 13.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf("#38BDF8" to "سماوي", "#A855F7" to "بنفسجي", "#FFD54F" to "ذهبي", "#FFFFFF" to "أبيض").forEach { (hex, lbl) ->
                                val sel = subtitleBorderColorHex == hex
                                val c = Color(android.graphics.Color.parseColor(hex))
                                Box(
                                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                                        .background(if (sel) c.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f))
                                        .border(1.dp, if (sel) c else Color.White.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                                        .clickable { viewModel.updateSubtitleBorderColorHex(hex) }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) { Text(lbl, color = c, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                            }
                        }

                        Box(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                .background(NeonCoral.copy(alpha = 0.14f))
                                .border(1.dp, NeonCoral.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                .clickable {
                                    context.getSharedPreferences("subtitle_overlay_geometry", android.content.Context.MODE_PRIVATE).edit().clear().apply()
                                    scope.launch { snackbarHostState.showSnackbar("تمت إعادة ضبط موضع وحجم صندوق الترجمة") }
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🔄 إعادة ضبط موضع وحجم نافذة الترجمة", color = NeonCoral, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Text("جميع الأصوات المعروضة نسائية ومدعومة من Gemini Live.", color = TextSecondary, fontSize = 12.sp)
                    }
                }

                                // AI Dubbing Behavior & Connection Card
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    borderColor = NeonPurple,
                    borderAlpha = 0.28f
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "سلوك المترجم والاتصال",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )

                        Text(
                            text = "سرعة النطق",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf(
                                UserPreferencesRepository.PACE_RELAXED to "هادئ وواضح",
                                UserPreferencesRepository.PACE_NORMAL to "طبيعي",
                                UserPreferencesRepository.PACE_FAST to "سريع وموجز"
                            ).forEach { (pace, label) ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (speechPace == pace) NeonPurple.copy(alpha = 0.28f)
                                            else Color.White.copy(alpha = 0.06f)
                                        )
                                        .border(
                                            1.dp,
                                            if (speechPace == pace) NeonPurple else Color.White.copy(alpha = 0.12f),
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable { viewModel.updateSpeechPace(pace) }
                                        .padding(vertical = 11.dp, horizontal = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = if (speechPace == pace) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }

                        Text(
                            text = "توجيهات أو قاموس مصطلحات مخصص (اختياري)",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                        OutlinedTextField(
                            value = customPrompt,
                            onValueChange = viewModel::updateCustomPrompt,
                            placeholder = {
                                Text(
                                    "مثال: ترجم المصطلحات البرمجية بدقة، أو حافظ على أسماء الشخصيات...",
                                    color = TextSecondary.copy(alpha = 0.6f),
                                    fontSize = 12.sp
                                )
                            },
                            minLines = 2,
                            maxLines = 4,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0x25FFFFFF),
                                unfocusedContainerColor = Color(0x12FFFFFF),
                                focusedBorderColor = NeonPurple,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )

                        SettingSlider(
                            label = "سرعة صوت الدبلجة: ${"%.2f".format(playbackSpeed)}x",
                            value = playbackSpeed,
                            range = 0.85f..1.60f,
                            step = 0.05f
                        ) { viewModel.updatePlaybackSpeed(it) }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("وضع المزامنة الفورية (Turbo Sync)", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text("ترجمة فورية عبارة بعبارة + تسريع تلقائي للحاق بالمتحدث", color = TextSecondary, fontSize = 11.sp)
                            }
                            Switch(
                                checked = turboSync,
                                onCheckedChange = viewModel::updateTurboSync,
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = NeonCyan)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("تخفيض صوت الفيديو تلقائياً (Auto-Ducking)", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text("خفض الصوت الأصلي أثناء كلام الدبلجة ورفعه عند التوقف", color = TextSecondary, fontSize = 11.sp)
                            }
                            Switch(
                                checked = autoDucking,
                                onCheckedChange = viewModel::updateAutoDucking,
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = NeonCyan)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("وضع سماعة الأذن الخاصة (Earpiece Mode)", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text("سماع الدبلجة عبر سماعة المكالمات العلوية للخصوصية", color = TextSecondary, fontSize = 11.sp)
                            }
                            Switch(
                                checked = earpieceMode,
                                onCheckedChange = viewModel::updateEarpieceMode,
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = NeonCyan)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("تعزيز وضوح الصوت (Voice Clarity EQ)", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text("تصفية الضجيج المنخفض وإبراز صوت الدبلجة بوضوح", color = TextSecondary, fontSize = 11.sp)
                            }
                            Switch(
                                checked = voiceClarityEq,
                                onCheckedChange = viewModel::updateVoiceClarityEq,
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = NeonCyan)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("تخطي الصمت الذكي (Silence Gate)", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text("تجاهل فترات السكون لتقليل التأخير وتسريع الاستجابة", color = TextSecondary, fontSize = 11.sp)
                            }
                            Switch(
                                checked = silenceGate,
                                onCheckedChange = viewModel::updateSilenceGate,
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = NeonCyan)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("توفير البطارية والبيانات (Idle Sleep)", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text("سكون ذكي عند انقطاع الصوت لأكثر من دقيقة واستيقاظ فوري", color = TextSecondary, fontSize = 11.sp)
                            }
                            Switch(
                                checked = idleSleep,
                                onCheckedChange = viewModel::updateIdleSleep,
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = NeonCyan)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "إعادة الاتصال التلقائي",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "استعادة الجلسة تلقائياً عند ضعف الإنترنت",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                            Switch(
                                checked = autoReconnect,
                                onCheckedChange = viewModel::updateAutoReconnect,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = NeonCyan
                                )
                            )
                        }
                    }
                }

                // Pro Audio DSP & Voice Shaping Card
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    borderColor = NeonCyan,
                    borderAlpha = 0.25f
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("🎛️ معالجة الصوت المتقدمة (Audio DSP)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        SettingSlider("تضخيم صوت الدبلجة (Boost): ${"%.2f".format(voiceBoostGain)}x", voiceBoostGain, 0.8f..2.5f, 0.05f) { viewModel.updateVoiceBoostGain(it) }
                        SettingSlider("حدّة/طبقة الصوت (Pitch): ${"%.2f".format(voicePitch)}x", voicePitch, 0.85f..1.15f, 0.05f) { viewModel.updateVoicePitch(it) }
                        Text("طابع الصوت (Tone EQ)", color = TextSecondary, fontSize = 13.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf("NORMAL" to "متوازن", "CRISP" to "حاد وواضح", "WARM" to "دافئ وعميق").forEach { (preset, lbl) ->
                                val sel = audioTonePreset == preset
                                Box(
                                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                                        .background(if (sel) NeonCyan.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.06f))
                                        .border(1.dp, if (sel) NeonCyan else Color.White.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                                        .clickable { viewModel.updateAudioTonePreset(preset) }
                                        .padding(vertical = 9.dp),
                                    contentAlignment = Alignment.Center
                                ) { Text(lbl, color = Color.White, fontSize = 11.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal) }
                            }
                        }
                    }
                }

                // Pro AI Engine & Translation Rules Card
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    borderColor = NeonPurple,
                    borderAlpha = 0.25f
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("🧠 محرك الذكاء الاصطناعي المتقدم", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("نموذج Gemini Live", color = TextSecondary, fontSize = 13.sp)
                        OutlinedTextField(
                            value = geminiModelId,
                            onValueChange = viewModel::updateGeminiModelId,
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0x20FFFFFF),
                                unfocusedContainerColor = Color(0x10FFFFFF),
                                focusedBorderColor = NeonPurple,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.12f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                        SettingSlider("دقة الترجمة / الإبداع (Temperature): ${"%.2f".format(aiTemperature)}", aiTemperature, 0.0f..1.0f, 0.05f) { viewModel.updateAiTemperature(it) }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("فلترة الكلمات النابية", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Text("تلطيف الألفاظ الحادة تلقائياً أثناء الترجمة", color = TextSecondary, fontSize = 11.sp)
                            }
                            Switch(checked = profanityFilter, onCheckedChange = viewModel::updateProfanityFilter, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = NeonCyan))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("حفظ الأسماء والمصطلحات التقنية", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Text("الإبقاء على أسماء الأعلام والعلامات التجارية بدقة", color = TextSecondary, fontSize = 11.sp)
                            }
                            Switch(checked = keepProperNouns, onCheckedChange = viewModel::updateKeepProperNouns, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = NeonCyan))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("وضع تعلم اللغات (Learning Mode)", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Text("صياغة واضحة ومناسبة لتعلم النطق والمفردات", color = TextSecondary, fontSize = 11.sp)
                            }
                            Switch(checked = learningMode, onCheckedChange = viewModel::updateLearningMode, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = NeonCyan))
                        }
                    }
                }

                // Themes, UX & Backup Card
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    borderColor = NeonCyan,
                    borderAlpha = 0.25f
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("🎨 الثيمات وتجربة الاستخدام", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("ثيم الألوان المميز", color = TextSecondary, fontSize = 13.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf("CYAN_PURPLE" to "سماوي", "EMERALD" to "زمردي", "CRIMSON" to "ذهبي ناري", "MIDNIGHT" to "ليلي").forEach { (themeKey, lbl) ->
                                val sel = appThemeAccent == themeKey
                                Box(
                                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                                        .background(if (sel) NeonCyan.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.06f))
                                        .border(1.dp, if (sel) NeonCyan else Color.White.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                                        .clickable { viewModel.updateAppThemeAccent(themeKey) }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) { Text(lbl, color = Color.White, fontSize = 10.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal) }
                            }
                        }

                        Text("عد تنازلي قبل بدء الالتقاط", color = TextSecondary, fontSize = 13.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf(0 to "فوري (0ث)", 3 to "3 ثوانٍ", 5 to "5 ثوانٍ").forEach { (sec, lbl) ->
                                val sel = startCountdownSec == sec
                                Box(
                                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                                        .background(if (sel) NeonPurple.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.06f))
                                        .border(1.dp, if (sel) NeonPurple else Color.White.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                                        .clickable { viewModel.updateStartCountdownSec(sec) }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) { Text(lbl, color = Color.White, fontSize = 11.sp) }
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("إبقاء الشاشة مضاءة أثناء الدبلجة", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Text("منع إطفاء الشاشة تلقائياً أثناء متابعة الترجمة", color = TextSecondary, fontSize = 11.sp)
                            }
                            Switch(checked = keepScreenOn, onCheckedChange = viewModel::updateKeepScreenOn, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = NeonCyan))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("الاهتزاز التفاعلي (Haptic Feedback)", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Text("تفعيل أو إيقاف الاهتزاز عند لمس الأزرار", color = TextSecondary, fontSize = 11.sp)
                            }
                            Switch(checked = hapticsEnabled, onCheckedChange = viewModel::updateHapticsEnabled, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = NeonCyan))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("تشغيل النافذة العائمة تلقائياً", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Text("فتح الكبسولة العائمة تلقائياً عند بدء الدبلجة", color = TextSecondary, fontSize = 11.sp)
                            }
                            Switch(checked = autoLaunchOverlay, onCheckedChange = viewModel::updateAutoLaunchOverlay, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = NeonCyan))
                        }

                        Box(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                .background(NeonCyan.copy(alpha = 0.14f))
                                .border(1.dp, NeonCyan.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                .clickable {
                                    val jsonBackup = viewModel.exportSettingsJson()
                                    val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(android.content.Intent.EXTRA_SUBJECT, "Motarjem_Settings_Backup.json")
                                        putExtra(android.content.Intent.EXTRA_TEXT, jsonBackup)
                                    }
                                    context.startActivity(android.content.Intent.createChooser(shareIntent, "تصدير نسخة احتياطية للإعدادات"))
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("📤 تصدير نسخة احتياطية للإعدادات (JSON)", color = NeonCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Save Settings Button
                val interactionSource = remember { MutableInteractionSource() }
                val isPressed by interactionSource.collectIsPressedAsState()
                val scale by animateFloatAsState(
                    targetValue = if (isPressed) 0.98f else 1.0f,
                    label = "save_btn_scale"
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .scale(scale)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(NeonCyan, NeonBlue, NeonViolet)
                            )
                        )
                        .border(
                            BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                            shape = RoundedCornerShape(18.dp)
                        )
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = {
                                viewModel.saveSettings()
                                val savedMessage = context.getString(R.string.settings_saved)
                                scope.launch {
                                    try {
                                        snackbarHostState.showSnackbar(savedMessage)
                                    } catch (e: Exception) {
                                        android.util.Log.e("SettingsScreen", "Failed to display snackbar", e)
                                    }
                                }
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Save,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.save_settings),
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            fontSize = 16.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}


@Composable
private fun SettingSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    step: Float,
    onValueChange: (Float) -> Unit
) {
    Column {
        Text(label, color = TextSecondary, fontSize = 12.sp)
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            steps = ((range.endInclusive - range.start) / step).toInt().coerceAtLeast(0) - 1
        )
    }
}

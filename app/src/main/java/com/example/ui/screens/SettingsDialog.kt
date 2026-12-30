package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.ui.AppSettingsState
import com.example.ui.AutoNextMode
import com.example.ui.DEFAULT_FONT_SCALE_PERCENT
import com.example.ui.MAX_AUTO_NEXT_SECONDS
import com.example.ui.MAX_FONT_SCALE_PERCENT
import com.example.ui.MAX_TOUCH_GUARD_MS
import com.example.ui.MIN_AUTO_NEXT_SECONDS
import com.example.ui.MIN_FONT_SCALE_PERCENT
import com.example.ui.MIN_TOUCH_GUARD_MS
import com.example.ui.theme.AppThemeMode
import com.example.util.BrainwaveTrack
import kotlin.math.roundToInt

@Composable
fun SettingsDialog(
    settings: AppSettingsState,
    hasVietnameseVoice: Boolean,
    onToggleSoundEffects: (Boolean) -> Unit,
    onToggleVoice: (Boolean) -> Unit,
    onToggleAutoReadQuestion: (Boolean) -> Unit,
    onTestVoice: () -> Unit,
    onToggleBgm: (Boolean) -> Unit,
    onSelectBgmTrack: (BrainwaveTrack) -> Unit,
    onBgmVolumeChange: (Int) -> Unit,
    onThemeModeChange: (AppThemeMode) -> Unit,
    onAutoNextModeChange: (AutoNextMode) -> Unit,
    onAutoNextSecondsChange: (Int) -> Unit,
    onTouchGuardMsChange: (Int) -> Unit,
    onEyeBreakMinutesChange: (Int) -> Unit,
    onTestEyeBreakNow: () -> Unit,
    onIncreaseFontSize: () -> Unit,
    onDecreaseFontSize: () -> Unit,
    onResetFontSize: () -> Unit,
    onToggleTestMode: (Boolean) -> Unit,
    onRequestReset: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val canDecrease = settings.fontScalePercent > MIN_FONT_SCALE_PERCENT
    val canIncrease = settings.fontScalePercent < MAX_FONT_SCALE_PERCENT

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = colors.surface,
            border = BorderStroke(2.dp, colors.primary.copy(alpha = 0.45f)),
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "⚙️ Cài đặt",
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.onSurface,
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("settings_close_button"),
                    ) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = stringResource(R.string.cd_close),
                            tint = colors.onSurfaceVariant,
                        )
                    }
                }

                // 1. 3-Mode Theme: Light / Warm Evening / Dark
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Filled.DarkMode, contentDescription = null, tint = colors.primary)
                        Column {
                            Text(
                                text = "Ánh sáng màn hình",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.onSurface,
                            )
                            Text(
                                text = when (settings.themeMode) {
                                    AppThemeMode.LIGHT -> "Sáng tươi vui ban ngày"
                                    AppThemeMode.WARM -> "Ánh sáng ấm buổi tối dịu mắt"
                                    AppThemeMode.DARK -> "Nền tối dịu mắt ban đêm"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        AppThemeMode.entries.forEach { mode ->
                            val selected = settings.themeMode == mode
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .testTag("setting_theme_${mode.key}")
                                    .clickable { onThemeModeChange(mode) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) colors.primary else colors.surfaceVariant,
                                border = BorderStroke(1.5.dp, if (selected) colors.primary else colors.outline),
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                                    Text(
                                        text = "${mode.emoji} ${mode.label}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) colors.onPrimary else colors.onSurface,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = colors.outline)

                // 2. Smooth Font Size Stepper (- / +)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Filled.FormatSize, contentDescription = null, tint = colors.primary)
                        Column {
                            Text(
                                text = "Cỡ chữ (${settings.fontScalePercent}%)",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.onSurface,
                            )
                            Text(
                                text = "Bấm + để chữ to dần, bấm − để nhỏ lại",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FilledTonalIconButton(
                            onClick = onDecreaseFontSize,
                            enabled = canDecrease,
                            modifier = Modifier
                                .size(52.dp)
                                .testTag("setting_font_minus"),
                        ) {
                            Icon(Icons.Filled.Remove, contentDescription = "Giảm cỡ chữ")
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .testTag("setting_font_reset")
                                .clickable { onResetFontSize() },
                            shape = RoundedCornerShape(16.dp),
                            color = colors.surfaceVariant,
                            border = BorderStroke(1.5.dp, colors.outline),
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Text(
                                    text = "${settings.fontScalePercent}%",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.onSurface,
                                )
                                if (settings.fontScalePercent != DEFAULT_FONT_SCALE_PERCENT) {
                                    Text(
                                        text = "Chạm về mặc định",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = onIncreaseFontSize,
                            enabled = canIncrease,
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = colors.primary,
                                contentColor = colors.onPrimary,
                                disabledContainerColor = colors.outline.copy(alpha = 0.4f),
                                disabledContentColor = colors.onSurfaceVariant,
                            ),
                            modifier = Modifier
                                .size(52.dp)
                                .testTag("setting_font_plus"),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Tăng cỡ chữ")
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.primaryContainer.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Xem thử: 35 đọc là ba mươi lăm.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.onPrimaryContainer,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        )
                    }
                }

                HorizontalDivider(color = colors.outline)

                // 3. Vietnamese Voice Reading + Auto-read question toggle
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingSwitchRow(
                        icon = { Icon(Icons.Filled.RecordVoiceOver, contentDescription = null, tint = colors.primary) },
                        title = "Giọng đọc tiếng Việt",
                        subtitle = if (settings.voiceEnabled) {
                            "Đọc số chuẩn (vd: 35 → ba mươi lăm)"
                        } else {
                            "Đang tắt giọng đọc"
                        },
                        checked = settings.voiceEnabled,
                        onCheckedChange = onToggleVoice,
                        testTag = "setting_voice_switch",
                    )

                    SettingSwitchRow(
                        icon = { Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = colors.primary) },
                        title = "Tự đọc đề khi sang câu mới",
                        subtitle = if (settings.autoReadQuestion) {
                            "Máy tự đọc câu hỏi mới"
                        } else {
                            "Bé tự đọc (bấm loa nếu cần nghe)"
                        },
                        checked = settings.autoReadQuestion,
                        onCheckedChange = onToggleAutoReadQuestion,
                        testTag = "setting_auto_read_switch",
                    )

                    OutlinedButton(
                        onClick = onTestVoice,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("setting_voice_test_button"),
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Nghe thử giọng đọc (35 + 14 = 49)")
                    }

                    if (!hasVietnameseVoice) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.secondaryContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "Thiết bị chưa có gói giọng Tiếng Việt (app đang tạm dùng giọng mặc định). Bố mẹ có thể tải Tiếng Việt trong Cài đặt máy → Văn bản thành giọng nói.",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSecondaryContainer,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }
                }

                HorizontalDivider(color = colors.outline)

                // 4. Cheerful background music + live volume slider with audio ducking note
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingSwitchRow(
                        icon = { Icon(Icons.Filled.MusicNote, contentDescription = null, tint = colors.primary) },
                        title = "Nhạc vui vẻ cho bé (5 bài)",
                        subtitle = if (settings.bgmEnabled) {
                            "Đang phát: ${settings.bgmTrack.emoji} ${settings.bgmTrack.label}"
                        } else {
                            "Đang tắt nhạc nền"
                        },
                        checked = settings.bgmEnabled,
                        onCheckedChange = onToggleBgm,
                        testTag = "setting_bgm_switch",
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Âm lượng nhạc nền",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.onSurface,
                            )
                            Text(
                                text = "${settings.bgmVolumePercent}%",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = colors.primary,
                            )
                        }
                        Slider(
                            value = settings.bgmVolumePercent.toFloat(),
                            onValueChange = { onBgmVolumeChange(it.roundToInt()) },
                            valueRange = 0f..100f,
                            modifier = Modifier.testTag("setting_bgm_volume_slider"),
                        )
                        Text(
                            text = "Tự hạ nhỏ nhạc (còn 30%) khi giọng đọc cất lên",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        BrainwaveTrack.entries.forEach { track ->
                            val selected = settings.bgmEnabled && settings.bgmTrack == track
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .testTag("setting_bgm_${track.key}")
                                    .clickable { onSelectBgmTrack(track) },
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) colors.tertiaryContainer else colors.surfaceVariant,
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.2.dp,
                                    color = if (selected) colors.tertiary else colors.outline,
                                ),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Text(text = track.emoji, style = MaterialTheme.typography.titleLarge)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = track.label,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) colors.onTertiaryContainer else colors.onSurface,
                                        )
                                        Text(
                                            text = track.description,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) colors.onTertiaryContainer.copy(alpha = 0.85f) else colors.onSurfaceVariant,
                                        )
                                    }
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Filled.GraphicEq,
                                            contentDescription = "Đang bật",
                                            tint = colors.tertiary,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = colors.outline)

                // 5. Anti-spam tap guard (configurable seconds)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val guardSecText = if (settings.touchGuardMs == 0) {
                        "Tắt"
                    } else {
                        "%.1f giây".format(settings.touchGuardMs / 1000f)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Filled.TouchApp, contentDescription = null, tint = colors.primary)
                        Column {
                            Text(
                                text = "Khóa chạm chống bấm nhầm ($guardSecText)",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.onSurface,
                            )
                            Text(
                                text = "Khoá chạm ngắn khi vừa hiện câu hỏi mới",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FilledTonalIconButton(
                            onClick = { onTouchGuardMsChange((settings.touchGuardMs - 100).coerceAtLeast(MIN_TOUCH_GUARD_MS)) },
                            enabled = settings.touchGuardMs > MIN_TOUCH_GUARD_MS,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("setting_touch_guard_minus"),
                        ) {
                            Icon(Icons.Filled.Remove, contentDescription = "Giảm thời gian khóa chạm")
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = colors.surfaceVariant,
                            border = BorderStroke(1.2.dp, colors.outline),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = guardSecText,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.onSurface,
                                )
                            }
                        }

                        FilledTonalIconButton(
                            onClick = { onTouchGuardMsChange((settings.touchGuardMs + 100).coerceAtMost(MAX_TOUCH_GUARD_MS)) },
                            enabled = settings.touchGuardMs < MAX_TOUCH_GUARD_MS,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("setting_touch_guard_plus"),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Tăng thời gian khóa chạm")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf(0 to "0s", 300 to "0.3s", 500 to "0.5s", 1000 to "1.0s").forEach { (ms, label) ->
                            val selected = settings.touchGuardMs == ms
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .testTag("setting_touch_guard_$ms")
                                    .clickable { onTouchGuardMsChange(ms) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) colors.primaryContainer else colors.surfaceVariant,
                                border = BorderStroke(1.5.dp, if (selected) colors.primary else colors.outline),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) colors.onPrimaryContainer else colors.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = colors.outline)

                // 6. Eye-break reminder (locks screen for 5 minutes countdown)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Filled.Visibility, contentDescription = null, tint = colors.primary)
                        Column {
                            Text(
                                text = "Nhắc nghỉ mắt (khóa 5 phút)",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.onSurface,
                            )
                            Text(
                                text = if (settings.eyeBreakMinutes <= 0) {
                                    "Đang tắt nhắc nghỉ mắt"
                                } else {
                                    "Học đủ ${settings.eyeBreakMinutes} phút sẽ khóa 5 phút nhắc bé uống nước, đi vệ sinh"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf(0 to "Tắt", 15 to "15p", 20 to "20p", 30 to "30p").forEach { (mins, label) ->
                            val selected = settings.eyeBreakMinutes == mins
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .testTag("setting_eye_break_$mins")
                                    .clickable { onEyeBreakMinutesChange(mins) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) colors.tertiary else colors.surfaceVariant,
                                border = BorderStroke(1.5.dp, if (selected) colors.tertiary else colors.outline),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) colors.onTertiary else colors.onSurface,
                                    )
                                }
                            }
                        }
                    }

                    if (settings.testModeEnabled) {
                        OutlinedButton(
                            onClick = onTestEyeBreakNow,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("setting_test_eye_break_button"),
                        ) {
                            Icon(Icons.Filled.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Thử khóa nghỉ mắt 5p (Test)")
                        }
                    }
                }

                HorizontalDivider(color = colors.outline)

                // 7. Auto-advance to next question
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Filled.FastForward, contentDescription = null, tint = colors.primary)
                        Column {
                            Text(
                                text = "Tự động qua câu tiếp",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.onSurface,
                            )
                            Text(
                                text = when (settings.autoNextMode) {
                                    AutoNextMode.OFF -> "Bé tự bấm nút Câu tiếp"
                                    AutoNextMode.AFTER_SECONDS -> "Tự qua sau ${settings.autoNextSeconds} giây"
                                    AutoNextMode.AFTER_SPEECH -> "Tự qua ngay khi giọng đọc xong"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        AutoNextMode.entries.forEach { mode ->
                            val selected = settings.autoNextMode == mode
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .testTag("setting_auto_mode_${mode.key}")
                                    .clickable { onAutoNextModeChange(mode) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) colors.tertiary else colors.surfaceVariant,
                                border = BorderStroke(1.5.dp, if (selected) colors.tertiary else colors.outline),
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                                    Text(
                                        text = mode.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) colors.onTertiary else colors.onSurface,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }

                    if (settings.autoNextMode == AutoNextMode.AFTER_SECONDS) {
                        var secondsText by remember { mutableStateOf(settings.autoNextSeconds.toString()) }
                        LaunchedEffect(settings.autoNextSeconds) {
                            if (secondsText.toIntOrNull() != settings.autoNextSeconds) {
                                secondsText = settings.autoNextSeconds.toString()
                            }
                        }
                        OutlinedTextField(
                            value = secondsText,
                            onValueChange = { raw ->
                                val filtered = raw.filter { it.isDigit() }.take(2)
                                secondsText = filtered
                                val parsed = filtered.toIntOrNull()
                                if (parsed != null && parsed in MIN_AUTO_NEXT_SECONDS..MAX_AUTO_NEXT_SECONDS) {
                                    onAutoNextSecondsChange(parsed)
                                }
                            },
                            label = { Text("Nhập số giây ($MIN_AUTO_NEXT_SECONDS–$MAX_AUTO_NEXT_SECONDS)") },
                            suffix = { Text("giây") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("setting_auto_sec_input"),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            listOf(2, 3, 5, 10).forEach { sec ->
                                val selected = settings.autoNextSeconds == sec
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .testTag("setting_auto_sec_$sec")
                                        .clickable {
                                            secondsText = sec.toString()
                                            onAutoNextSecondsChange(sec)
                                        },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) colors.primaryContainer else colors.surfaceVariant,
                                    border = BorderStroke(1.5.dp, if (selected) colors.primary else colors.outline),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${sec}s",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) colors.onPrimaryContainer else colors.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    } else if (settings.autoNextMode == AutoNextMode.AFTER_SPEECH) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.primaryContainer.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = if (settings.voiceEnabled) {
                                    "Máy sẽ đọc đầy đủ lời khen và lời giải (vd: \"Đúng rồi! Bé giỏi quá! 3 + 3 = 6\"), đọc xong sẽ tự qua câu tiếp."
                                } else {
                                    "Lưu ý: Bạn đang tắt giọng đọc, nên app sẽ tự qua câu sau ${settings.autoNextSeconds.coerceAtLeast(2)} giây."
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onPrimaryContainer,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }
                }

                HorizontalDivider(color = colors.outline)

                // 8. Sound effects (chimes)
                SettingSwitchRow(
                    icon = { Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = colors.primary) },
                    title = "Âm thanh hiệu ứng",
                    subtitle = if (settings.soundEnabled) "Chuông đúng / sai / kim cương" else "Đang tắt chuông",
                    checked = settings.soundEnabled,
                    onCheckedChange = onToggleSoundEffects,
                    testTag = "setting_sound_switch",
                )

                HorizontalDivider(color = colors.outline)

                // 9. Parent Test Mode (unlock all 31 stages & Supermarket)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (settings.testModeEnabled) {
                        colors.secondaryContainer
                    } else {
                        colors.surfaceVariant.copy(alpha = 0.7f)
                    },
                    border = BorderStroke(
                        width = if (settings.testModeEnabled) 2.dp else 1.2.dp,
                        color = if (settings.testModeEnabled) colors.secondary else colors.outline,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        SettingSwitchRow(
                            icon = {
                                Icon(
                                    Icons.Filled.Science,
                                    contentDescription = null,
                                    tint = if (settings.testModeEnabled) colors.secondary else colors.onSurfaceVariant,
                                )
                            },
                            title = "Chế độ Test (Bố mẹ)",
                            subtitle = if (settings.testModeEnabled) {
                                "Đang mở khóa tất cả 31 màn & Siêu Thị"
                            } else {
                                "Mở tất cả màn để test nhanh (không mất điểm thật)"
                            },
                            checked = settings.testModeEnabled,
                            onCheckedChange = onToggleTestMode,
                            testTag = "setting_test_mode_switch",
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))

                // 10. Reset progress button
                OutlinedButton(
                    onClick = onRequestReset,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("setting_reset_button"),
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, tint = colors.error, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Xóa tiến độ chơi lại", color = colors.error)
                }

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("setting_done_button"),
                ) {
                    Text("Xong", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f),
        ) {
            icon()
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
    }
}

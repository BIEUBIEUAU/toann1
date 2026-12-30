package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.curriculum.CurriculumRepository
import com.example.data.model.QuizQuestion
import com.example.ui.components.DiamondIconCanvas
import com.example.ui.theme.CardWhite
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMedium
import com.example.ui.theme.MintSoft
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.SunshineGold
import com.example.ui.theme.SunshineSoft

@Composable
fun LessonIntroDialog(
    lessonNumber: Int,
    bestScore: Int,
    hasDiamond: Boolean,
    onStart: () -> Unit,
    onDismiss: () -> Unit,
) {
    val lesson = CurriculumRepository.lessonByNumber(lessonNumber)
    val region = CurriculumRepository.regionById(lesson.regionId)
    val matchCount = lesson.questions.count { it is QuizQuestion.TouchMatch }

    val colors = MaterialTheme.colorScheme
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = colors.surface,
            border = BorderStroke(3.dp, region.accentColor),
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    shape = CircleShape,
                    color = region.accentColor.copy(alpha = 0.16f),
                    modifier = Modifier.size(64.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = region.emoji, fontSize = 32.sp)
                    }
                }
                Spacer(Modifier.height(10.dp))
                val isReview = lesson.number >= 42
                Text(
                    text = if (isReview) "Màn ${lesson.number} · x2 xu" else "Bài ${lesson.number}",
                    style = MaterialTheme.typography.labelLarge,
                    color = region.accentColor,
                )
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.onSurface,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = lesson.shortStory,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(shape = RoundedCornerShape(50), color = colors.tertiaryContainer) {
                        Text(
                            text = if (isReview) "10 câu trộn · ≥8/10 x2 xu!" else "10 câu · ≥8/10 nhận 💎",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                    if (matchCount > 0) {
                        Surface(shape = RoundedCornerShape(50), color = colors.surfaceVariant) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    Icons.Filled.Edit,
                                    contentDescription = null,
                                    tint = SunshineGold,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = "$matchCount nối bút",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.onSurface,
                                )
                            }
                        }
                    }
                }
                if (bestScore > 0 || hasDiamond) {
                    Spacer(Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        DiamondIconCanvas(unlocked = hasDiamond, modifier = Modifier.size(20.dp))
                        Text(
                            text = if (hasDiamond) {
                                if (isReview) "Đã nhận ngôi sao! Cao nhất $bestScore/10" else "Đã nhận kim cương! Cao nhất $bestScore/10"
                            } else {
                                "Cao nhất: $bestScore/10"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.onSurface,
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("intro_cancel_button"),
                    ) {
                        Text(stringResource(R.string.cd_close))
                    }
                    Button(
                        onClick = onStart,
                        colors = ButtonDefaults.buttonColors(containerColor = region.accentColor),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("intro_start_button"),
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.btn_start_lesson), style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}

package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.curriculum.CurriculumRepository
import com.example.data.model.QuizQuestion
import com.example.ui.QuizSessionState
import com.example.ui.components.DiamondBurstOverlay
import com.example.ui.components.QuestionVisualCard
import com.example.ui.components.TouchMatchBoard
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SunshineGold
import com.example.ui.theme.SunshineYellow

@Composable
fun QuizScreen(
    session: QuizSessionState,
    testModeEnabled: Boolean,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onSkipTestQuestion: () -> Unit,
    onSpeak: (String) -> Unit,
    onSelectOption: (Int) -> Unit,
    onConnectMatch: (String, String) -> Unit,
    onClearMatch: () -> Unit,
    onCheckMatch: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val colors = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    val lesson = CurriculumRepository.lessonByNumber(session.lessonNumber)
    val region = CurriculumRepository.regionById(lesson.regionId)
    val questions = session.activeQuestions.ifEmpty { lesson.questions }
    val question = questions.getOrNull(session.questionIndex) ?: return
    val isLast = session.questionIndex == questions.lastIndex
    val stagePrefix = if (lesson.number >= 42) "Màn" else "Bài"

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            // Top bar: Back, progress pills, live score
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("quiz_back_button"),
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = colors.onBackground,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$stagePrefix ${lesson.number} · Câu ${session.questionIndex + 1}/${questions.size}",
                        style = MaterialTheme.typography.titleSmall,
                        color = region.accentColor,
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        repeat(questions.size) { idx ->
                            val bg = when {
                                idx < session.questionIndex -> MintSuccess
                                idx == session.questionIndex -> region.accentColor
                                else -> colors.outline
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(bg),
                            )
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = colors.tertiaryContainer,
                    border = BorderStroke(1.5.dp, MintSuccess.copy(alpha = 0.5f)),
                ) {
                    Text(
                        text = "💎 ${session.answersCorrect}",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("quiz_settings_button"),
                ) {
                    Icon(
                        Icons.Filled.Settings,
                        contentDescription = "Cài đặt",
                        tint = colors.onBackground,
                    )
                }
            }

            if (testModeEnabled) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.secondaryContainer,
                    border = BorderStroke(1.2.dp, colors.secondary.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                Icons.Filled.Science,
                                contentDescription = null,
                                tint = colors.secondary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Chế độ Test",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.onSecondaryContainer,
                            )
                        }
                        if (!session.questionAnswered) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = colors.secondary,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .testTag("quiz_test_skip_button")
                                    .clickable(onClick = onSkipTestQuestion),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = if (isLast) "Kết thúc" else "Bỏ qua câu",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.onSecondary,
                                    )
                                    Icon(
                                        Icons.Filled.FastForward,
                                        contentDescription = null,
                                        tint = colors.onSecondary,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Scrollable Question Body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(top = 10.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = colors.surface,
                    border = BorderStroke(2.dp, region.accentColor.copy(alpha = 0.35f)),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            val helperPainter = if (LocalInspectionMode.current) {
                                painterResource(R.drawable.img_robot_helper)
                            } else {
                                null
                            }
                            AsyncImage(
                                model = R.drawable.img_robot_helper,
                                contentDescription = stringResource(R.string.cd_robot_mascot),
                                placeholder = helperPainter,
                                error = helperPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(colors.surfaceVariant),
                            )
                            Text(
                                text = question.prompt,
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            Surface(
                                shape = CircleShape,
                                color = colors.primaryContainer,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .testTag("speak_question_button")
                                    .clickable { onSpeak(question.speakText) },
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = stringResource(R.string.cd_speaker),
                                        tint = colors.primary,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                QuestionVisualCard(visual = question.visual)

                if (question is QuizQuestion.MultipleChoice && session.hadWrongAttempt && !session.questionAnswered) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.secondaryContainer,
                        border = BorderStroke(1.5.dp, colors.secondary.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("retry_hint_banner"),
                    ) {
                        Text(
                            text = "💡 ${session.feedbackTitle.ifBlank { "Bé đọc kỹ đề rồi thử chọn lại nhé!" }}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSecondaryContainer,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }

                when (question) {
                    is QuizQuestion.MultipleChoice -> {
                        val letters = listOf("A", "B", "C", "D")
                        val badges = listOf(SkyPrimary, CoralAccent, Color(0xFF8E5AE2), SunshineGold)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            question.options.forEachIndexed { idx, opt ->
                                val isSelected = session.selectedOption == idx
                                val isCorrectOpt = idx == question.correctIndex
                                val isWrongLocked = !session.questionAnswered && idx in session.wrongAttemptOptions
                                val isSecondTryWin = session.questionAnswered && session.answeredEventually && isCorrectOpt
                                val bg = when {
                                    session.questionAnswered && isCorrectOpt -> if (isSecondTryWin) {
                                        if (isDark) SunshineGold.copy(alpha = 0.25f) else SunshineYellow.copy(alpha = 0.28f)
                                    } else {
                                        colors.tertiaryContainer
                                    }
                                    session.questionAnswered && isSelected && !isCorrectOpt -> colors.errorContainer
                                    isWrongLocked -> colors.errorContainer.copy(alpha = 0.72f)
                                    else -> colors.surface
                                }
                                val border = when {
                                    session.questionAnswered && isCorrectOpt -> if (isSecondTryWin) SunshineGold else MintSuccess
                                    session.questionAnswered && isSelected && !isCorrectOpt -> ErrorRed
                                    isWrongLocked -> ErrorRed.copy(alpha = 0.6f)
                                    else -> colors.outline
                                }
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .testTag("option_${letters[idx]}")
                                        .clickable(
                                            enabled = !session.questionAnswered && !session.isTouchLocked && !isWrongLocked,
                                        ) {
                                            onSelectOption(idx)
                                        },
                                    shape = RoundedCornerShape(18.dp),
                                    color = bg,
                                    border = BorderStroke(
                                        width = if ((session.questionAnswered && (isSelected || isCorrectOpt)) || isWrongLocked) 2.5.dp else 1.8.dp,
                                        color = border,
                                    ),
                                    shadowElevation = if (session.questionAnswered || isWrongLocked) 0.dp else 2.dp,
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = when {
                                                session.questionAnswered && isCorrectOpt -> if (isSecondTryWin) SunshineGold else MintSuccess
                                                session.questionAnswered && isSelected && !isCorrectOpt -> ErrorRed
                                                isWrongLocked -> ErrorRed.copy(alpha = 0.75f)
                                                else -> badges[idx % badges.size]
                                            },
                                            modifier = Modifier.size(38.dp),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = letters[idx],
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = CardWhite,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                            }
                                        }
                                        Text(
                                            text = opt,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (isWrongLocked) colors.onErrorContainer else colors.onSurface,
                                            modifier = Modifier.weight(1f),
                                        )
                                        if (session.questionAnswered && isCorrectOpt) {
                                            Icon(
                                                Icons.Filled.CheckCircle,
                                                contentDescription = null,
                                                tint = if (isSecondTryWin) SunshineGold else MintSuccess,
                                            )
                                        } else if ((session.questionAnswered && isSelected && !isCorrectOpt) || isWrongLocked) {
                                            Icon(Icons.Filled.Cancel, contentDescription = null, tint = ErrorRed)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    is QuizQuestion.TouchMatch -> {
                        TouchMatchBoard(
                            pairs = question.pairs,
                            rightOrderShuffled = question.rightOrderShuffled,
                            connections = session.matchConnections,
                            matchChecked = session.matchChecked,
                            locked = session.questionAnswered || session.isTouchLocked,
                            onConnect = onConnectMatch,
                            onClear = onClearMatch,
                            onCheck = onCheckMatch,
                        )
                    }
                }

                if (question is QuizQuestion.TouchMatch && session.matchChecked && !session.questionAnswered) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.errorContainer,
                        border = BorderStroke(1.5.dp, ErrorRed.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = session.feedbackTitle.ifBlank {
                                "Có đường nối màu đỏ chưa đúng rồi! Bé kéo lại giúp bạn Rô-bốt nhé!"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onErrorContainer,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }

                AnimatedVisibility(visible = session.questionAnswered) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (session.isCurrentCorrect) {
                            colors.tertiaryContainer
                        } else if (isDark) {
                            SunshineGold.copy(alpha = 0.22f)
                        } else {
                            SunshineYellow.copy(alpha = 0.25f)
                        },
                        border = BorderStroke(
                            2.dp,
                            if (session.isCurrentCorrect) MintSuccess else SunshineGold,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            val titleText = session.feedbackTitle.ifBlank {
                                when {
                                    session.isCurrentCorrect -> "Đúng rồi! Bé giỏi quá!"
                                    session.answeredEventually -> "Đúng ở lần thử 2 rồi!"
                                    else -> "Chưa đúng rồi! Cùng xem đáp án nhé."
                                }
                            }
                            val prefix = when {
                                session.isCurrentCorrect -> "💎"
                                session.answeredEventually -> "👏"
                                else -> "💡"
                            }
                            Text(
                                text = "$prefix $titleText",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (session.isCurrentCorrect) colors.onTertiaryContainer else colors.onSurface,
                            )
                            if (session.answeredEventually) {
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "Câu này bé đúng ở lần thử 2 nên chưa cộng điểm 10/10 nha!",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = question.explanation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurface,
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = session.questionAnswered) {
                val baseLabel = if (isLast) stringResource(R.string.btn_finish_lesson) else stringResource(R.string.btn_next_question)
                val sec = session.autoAdvanceRemainingSec
                val buttonLabel = if (sec != null) "$baseLabel (${sec}s)" else baseLabel

                Button(
                    onClick = onNext,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (session.isCurrentCorrect) MintSuccess else colors.primary,
                        contentColor = CardWhite,
                    ),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .height(56.dp)
                        .testTag("next_question_button"),
                ) {
                    Text(
                        text = buttonLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 18.sp,
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                }
            }
        }

        // Sparkling flying diamond burst animation on every correct answer!
        DiamondBurstOverlay(
            triggerKey = session.diamondBurstTick,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Storefront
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.curriculum.CurriculumRepository
import com.example.data.model.ActiveOverlay
import com.example.ui.components.DiamondBurstOverlay
import com.example.ui.components.DiamondIconCanvas
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.SunshineGold
import com.example.ui.theme.SupermarketTeal

@Composable
fun ResultScreen(
    result: ActiveOverlay.Result,
    totalDiamonds: Int,
    supermarketUnlocked: Boolean,
    onReplay: () -> Unit,
    onBackHome: () -> Unit,
    onOpenSupermarket: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBackHome)

    val colors = MaterialTheme.colorScheme
    val passed = result.score * 100 >= result.total * 80
    val lesson = CurriculumRepository.lessonByNumber(result.lessonNumber)
    val imageRes = if (passed) R.drawable.img_victory_party else R.drawable.img_robot_helper
    val previewPainter = if (LocalInspectionMode.current) painterResource(imageRes) else null

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            AsyncImage(
                model = imageRes,
                contentDescription = stringResource(R.string.cd_victory_banner),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(28.dp)),
            )
            Spacer(Modifier.height(18.dp))
            Text(
                text = if (passed) stringResource(R.string.result_pass_title) else stringResource(R.string.result_retry_title),
                style = MaterialTheme.typography.displaySmall,
                color = if (passed) MintSuccess else colors.primary,
                textAlign = TextAlign.Center,
            )
            val isReviewStage = lesson.number >= 42
            val stagePrefix = if (isReviewStage) "Màn" else "Bài"
            Text(
                text = "$stagePrefix ${lesson.number}: ${lesson.title}",
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(16.dp))

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = colors.surface,
                border = BorderStroke(2.5.dp, if (passed) DiamondCyan else SunshineGold),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        DiamondIconCanvas(unlocked = passed, modifier = Modifier.size(44.dp))
                        Text(
                            text = "${result.score} / ${result.total}",
                            style = MaterialTheme.typography.displaySmall,
                            color = colors.onSurface,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (result.earnedNewDiamond) {
                            when {
                                lesson.number < 41 -> "💎 +1 Kim cương mới! Đã mở khóa Bài ${lesson.number + 1}!"
                                lesson.number == 41 -> "💎 Đủ 21 Kim cương! Đã mở khóa Siêu Thị Kỳ Diệu & Đấu Trường Siêu Sao (x2 xu)!"
                                lesson.number in 42..50 -> "⭐ +1 Ngôi sao Siêu Sao! Đã mở khóa Màn ${lesson.number + 1} (x2 xu)!"
                                else -> "🏆 Chúc mừng! Bé đã chinh phục trọn vẹn 31 màn!"
                            }
                        } else if (passed) {
                            stringResource(R.string.result_pass_desc)
                        } else {
                            stringResource(R.string.result_retry_desc)
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(shape = RoundedCornerShape(50), color = colors.surfaceVariant) {
                            Text(
                                text = if (lesson.number >= 42) "🪙 +${result.earnedXu} xu (x2)" else "🪙 +${result.earnedXu} xu",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                        Surface(shape = RoundedCornerShape(50), color = colors.tertiaryContainer) {
                            Text(
                                text = "💎 $totalDiamonds/${CurriculumRepository.TOTAL_DIAMONDS}",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            if (supermarketUnlocked) {
                Button(
                    onClick = onOpenSupermarket,
                    colors = ButtonDefaults.buttonColors(containerColor = SupermarketTeal),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("result_open_supermarket_button"),
                ) {
                    Icon(Icons.Filled.Storefront, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (totalDiamonds >= CurriculumRepository.TOTAL_DIAMONDS) {
                            "Đủ 21 Kim cương! Đi Siêu Thị ngay!"
                        } else {
                            "Đi Siêu Thị (Chế độ Test)"
                        },
                        fontSize = 17.sp,
                    )
                }
                Spacer(Modifier.height(10.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onReplay,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("replay_lesson_button"),
                ) {
                    Icon(Icons.Filled.Replay, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_replay_lesson))
                }
                Button(
                    onClick = onBackHome,
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("back_home_button"),
                ) {
                    Icon(Icons.Filled.Home, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_back_home))
                }
            }
        }

        if (passed) {
            DiamondBurstOverlay(
                triggerKey = result.lessonNumber * 100 + result.score,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

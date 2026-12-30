package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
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
import com.example.data.local.LessonProgressEntity
import com.example.data.model.LessonInfo
import com.example.data.model.QuizQuestion
import com.example.data.model.RegionInfo
import com.example.ui.MainUiState
import com.example.ui.components.DiamondIconCanvas
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.InkDark
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.MintSoft
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SunshineGold
import com.example.ui.theme.SunshineSoft
import com.example.ui.theme.SunshineYellow
import com.example.ui.theme.SupermarketTeal
import kotlinx.coroutines.delay

@Composable
fun MapScreen(
    uiState: MainUiState,
    onSelectRegionFilter: (Int?) -> Unit,
    onLessonClick: (Int) -> Unit,
    onOpenSupermarket: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismissToast: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val regionsToShow = remember(uiState.selectedRegionFilter) {
        val filter = uiState.selectedRegionFilter
        if (filter == null) CurriculumRepository.regions
        else CurriculumRepository.regions.filter { it.id == filter }
    }

    LaunchedEffect(uiState.mapToastMessage) {
        if (uiState.mapToastMessage != null) {
            delay(2_600L)
            onDismissToast()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                TopJourneyBar(
                    diamonds = uiState.diamondCount,
                    superStars = uiState.superStarCount,
                    xu = uiState.xuBalance,
                    soundEnabled = uiState.soundEnabled,
                    onToggleSound = onToggleSound,
                    onOpenSettings = onOpenSettings,
                )
            }

            if (uiState.settings.testModeEnabled) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.secondaryContainer,
                        border = BorderStroke(1.5.dp, colors.secondary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenSettings)
                            .testTag("map_test_mode_banner"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                Icons.Filled.Science,
                                contentDescription = null,
                                tint = colors.secondary,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Chế độ Test đang bật: đã mở khóa tất cả 31 màn & Siêu Thị (chạm để tắt)",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.onSecondaryContainer,
                            )
                        }
                    }
                }
            }

            item {
                AnimatedVisibility(visible = uiState.mapToastMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.secondaryContainer,
                        border = BorderStroke(1.5.dp, CoralAccent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onDismissToast),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = CoralAccent, modifier = Modifier.size(18.dp))
                            Text(
                                text = uiState.mapToastMessage.orEmpty(),
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.onSecondaryContainer,
                            )
                        }
                    }
                }
            }

            item {
                HeroJourneyCard(
                    diamonds = uiState.diamondCount,
                    unlocked = uiState.supermarketUnlocked,
                    onOpenSupermarket = onOpenSupermarket,
                )
            }

            item {
                RegionFilterRow(
                    selectedRegionId = uiState.selectedRegionFilter,
                    progressByLesson = uiState.progressByLesson,
                    onSelect = onSelectRegionFilter,
                )
            }

            items(regionsToShow, key = { it.id }) { region ->
                val lessonsInRegion = remember(region.id) {
                    CurriculumRepository.allLessons.filter { it.regionId == region.id }
                }
                RegionSectionCard(
                    region = region,
                    lessons = lessonsInRegion,
                    uiState = uiState,
                    onLessonClick = onLessonClick,
                )
            }

            item {
                SupermarketGateCard(
                    diamonds = uiState.diamondCount,
                    unlocked = uiState.supermarketUnlocked,
                    onClick = onOpenSupermarket,
                )
            }
        }
    }
}

@Composable
private fun TopJourneyBar(
    diamonds: Int,
    superStars: Int,
    xu: Int,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = colors.surface,
                border = BorderStroke(2.dp, DiamondCyan.copy(alpha = 0.7f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    DiamondIconCanvas(unlocked = true, modifier = Modifier.size(18.dp))
                    Text(
                        text = "$diamonds/${CurriculumRepository.TOTAL_DIAMONDS}",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.onSurface,
                    )
                    if (superStars > 0) {
                        Text(
                            text = "· ⭐$superStars",
                            style = MaterialTheme.typography.labelMedium,
                            color = SunshineGold,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = colors.surfaceVariant,
                border = BorderStroke(1.5.dp, SunshineGold.copy(alpha = 0.7f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(text = "🪙", fontSize = 15.sp)
                    Text(
                        text = "$xu xu",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurface,
                    )
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onToggleSound,
                modifier = Modifier.testTag("sound_toggle_button"),
            ) {
                Icon(
                    imageVector = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                    contentDescription = stringResource(R.string.cd_sound_toggle),
                    tint = if (soundEnabled) colors.primary else colors.onSurfaceVariant,
                )
            }
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("settings_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = "Cài đặt",
                    tint = colors.primary,
                )
            }
        }
    }
}

@Composable
private fun HeroJourneyCard(
    diamonds: Int,
    unlocked: Boolean,
    onOpenSupermarket: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_map)
    } else {
        null
    }
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = colors.surface,
        border = BorderStroke(2.dp, colors.primary.copy(alpha = 0.25f)),
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 8.5f),
            ) {
                AsyncImage(
                    model = R.drawable.img_hero_map,
                    contentDescription = stringResource(R.string.cd_hero_map),
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, InkDark.copy(alpha = 0.7f)),
                                startY = 80f,
                            ),
                        ),
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        color = CardWhite,
                    )
                    Text(
                        text = "Hành trình 5 Vùng Đất + 10 màn Siêu Sao",
                        style = MaterialTheme.typography.labelLarge,
                        color = SunshineYellow,
                    )
                }
            }
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.diamond_progress_format, diamonds),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                    )
                    Text(
                        text = if (unlocked) "Mở Siêu Thị!" else "Đạt 8/10 câu = 1💎",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (unlocked) SupermarketTeal else colors.primary,
                    )
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { (diamonds.toFloat() / CurriculumRepository.TOTAL_DIAMONDS).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(50)),
                    color = if (unlocked) MintSuccess else DiamondCyan,
                    trackColor = colors.primaryContainer,
                    strokeCap = StrokeCap.Round,
                )
                if (unlocked) {
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = onOpenSupermarket,
                        colors = ButtonDefaults.buttonColors(containerColor = SupermarketTeal),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("hero_open_supermarket_button"),
                    ) {
                        Icon(Icons.Filled.Storefront, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Vào Siêu Thị Kỳ Diệu ngay!")
                    }
                }
            }
        }
    }
}

@Composable
private fun RegionFilterRow(
    selectedRegionId: Int?,
    progressByLesson: Map<Int, LessonProgressEntity>,
    onSelect: (Int?) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterPill(
            label = "Tất cả (${CurriculumRepository.TOTAL_STAGES})",
            selected = selectedRegionId == null,
            accentColor = SkyPrimary,
            onClick = { onSelect(null) },
        )
        CurriculumRepository.regions.forEach { region ->
            val earned = region.lessonRange.count { progressByLesson[it]?.hasDiamond == true }
            val total = region.lessonRange.count()
            FilterPill(
                label = "${region.emoji} ${region.title} $earned/$total",
                selected = selectedRegionId == region.id,
                accentColor = region.accentColor,
                onClick = { onSelect(region.id) },
            )
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = if (selected) accentColor else colors.surface,
        border = BorderStroke(1.5.dp, if (selected) accentColor else colors.outline),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) CardWhite else colors.onSurface,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun RegionSectionCard(
    region: RegionInfo,
    lessons: List<LessonInfo>,
    uiState: MainUiState,
    onLessonClick: (Int) -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    val colors = MaterialTheme.colorScheme
    val earnedCount = lessons.count { uiState.progressByLesson[it.number]?.hasDiamond == true }
    val bgColor = if (isDark) region.accentColor.copy(alpha = 0.14f) else region.softColor

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(24.dp),
        color = bgColor,
        border = BorderStroke(2.dp, region.accentColor.copy(alpha = if (isDark) 0.45f else 0.35f)),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = region.accentColor,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = region.emoji, fontSize = 22.sp)
                        }
                    }
                    Column {
                        Text(
                            text = region.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.onSurface,
                        )
                        Text(
                            text = region.subtitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = colors.surface,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        DiamondIconCanvas(unlocked = earnedCount == lessons.size, modifier = Modifier.size(16.dp))
                        Text(
                            text = "$earnedCount/${lessons.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.onSurface,
                        )
                    }
                }
            }

            lessons.forEachIndexed { idx, lesson ->
                val progress = uiState.progressByLesson[lesson.number]
                val unlocked = uiState.isLessonUnlocked(lesson.number)
                val hasMatch = lesson.questions.any { it is QuizQuestion.TouchMatch }
                LessonMilestoneRow(
                    lesson = lesson,
                    progress = progress,
                    unlocked = unlocked,
                    accentColor = region.accentColor,
                    hasMatchExercise = hasMatch,
                    isIndented = idx % 2 == 1,
                    onClick = { onLessonClick(lesson.number) },
                )
            }
        }
    }
}

@Composable
private fun LessonMilestoneRow(
    lesson: LessonInfo,
    progress: LessonProgressEntity?,
    unlocked: Boolean,
    accentColor: Color,
    hasMatchExercise: Boolean,
    isIndented: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    val earned = progress?.hasDiamond == true
    val best = progress?.bestScore ?: 0
    val attempted = (progress?.attempts ?: 0) > 0

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = if (isIndented) 10.dp else 0.dp, end = if (isIndented) 0.dp else 10.dp)
            .alpha(if (unlocked) 1f else 0.48f)
            .clip(RoundedCornerShape(20.dp))
            .testTag("lesson_card_${lesson.number}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = colors.surface,
        border = BorderStroke(
            width = if (earned) 2.5.dp else 1.5.dp,
            color = when {
                earned -> MintSuccess
                !unlocked -> colors.outline
                else -> accentColor.copy(alpha = 0.4f)
            },
        ),
        shadowElevation = if (unlocked) 2.dp else 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = when {
                    earned -> if (isDark) MintSuccess.copy(alpha = 0.25f) else MintSoft
                    !unlocked -> colors.surfaceVariant
                    else -> accentColor.copy(alpha = 0.16f)
                },
                modifier = Modifier.size(48.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (!unlocked) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = stringResource(R.string.cd_lock),
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                    } else {
                        Text(
                            text = "${lesson.number}",
                            style = MaterialTheme.typography.titleLarge,
                            color = if (earned) MintSuccess else accentColor,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
            val isReview = lesson.number >= 42
            val prevLabel = if (lesson.number - 1 >= 42) "Màn ${lesson.number - 1}" else "Bài ${lesson.number - 1}"
            val curLabel = if (isReview) "Màn ${lesson.number}" else "Bài ${lesson.number}"
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$curLabel. ${lesson.title}",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 3.dp),
                ) {
                    Text(
                        text = when {
                            !unlocked -> "Xong $prevLabel để mở"
                            attempted -> "Cao nhất: $best/10"
                            else -> "10 câu hỏi"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (earned) MintSuccess else colors.onSurfaceVariant,
                    )
                    if (isReview) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SunshineGold.copy(alpha = 0.24f),
                        ) {
                            Text(
                                text = "x2 xu",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) SunshineYellow else InkDark,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                    if (hasMatchExercise && unlocked) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isDark) SunshineGold.copy(alpha = 0.24f) else SunshineSoft,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Icon(
                                    Icons.Filled.Edit,
                                    contentDescription = null,
                                    tint = SunshineGold,
                                    modifier = Modifier.size(11.dp),
                                )
                                Text(
                                    text = "2 nối",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) SunshineYellow else InkDark,
                                )
                            }
                        }
                    }
                }
            }
            if (earned) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    DiamondIconCanvas(
                        unlocked = true,
                        modifier = Modifier.size(30.dp),
                    )
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = stringResource(R.string.cd_check),
                        tint = MintSuccess,
                        modifier = Modifier.size(22.dp),
                    )
                }
            } else if (unlocked) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = stringResource(R.string.btn_start_lesson),
                    tint = accentColor,
                    modifier = Modifier.size(26.dp),
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = stringResource(R.string.cd_lock),
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun SupermarketGateCard(
    diamonds: Int,
    unlocked: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .testTag("supermarket_gate_card")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = if (unlocked) SupermarketTeal.copy(alpha = 0.16f) else colors.surface,
        border = BorderStroke(2.5.dp, if (unlocked) SupermarketTeal else SunshineGold),
        shadowElevation = 3.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (unlocked) SupermarketTeal else SunshineSoft,
                modifier = Modifier.size(58.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (unlocked) Icons.Filled.Storefront else Icons.Filled.Lock,
                        contentDescription = if (unlocked) stringResource(R.string.supermarket_title) else stringResource(R.string.cd_lock),
                        tint = if (unlocked) CardWhite else SunshineGold,
                        modifier = Modifier.size(30.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.supermarket_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onSurface,
                )
                Text(
                    text = if (unlocked) {
                        stringResource(R.string.supermarket_unlocked_hint)
                    } else {
                        "Còn thiếu ${CurriculumRepository.TOTAL_DIAMONDS - diamonds} viên kim cương nữa!"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (unlocked) SupermarketTeal else colors.onSurfaceVariant,
                )
            }
            Text(text = if (unlocked) "🎁" else "🔒", fontSize = 26.sp)
        }
    }
}

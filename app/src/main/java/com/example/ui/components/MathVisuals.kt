package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.QuestionVisual
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMedium
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.RegionClock
import com.example.ui.theme.RegionForest
import com.example.ui.theme.RegionPenguin
import com.example.ui.theme.RegionRuler
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SunshineGold
import com.example.ui.theme.SunshineSoft
import com.example.ui.theme.SunshineYellow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Visually distinguishes tens (darker/bolder) and ones (same hue, slightly softer)
 * for pure two-digit numbers (10..99) to prevent reversal confusion like 15 vs 51.
 */
private fun twoDigitAnnotated(raw: String, baseColor: Color): AnnotatedString {
    val trimmed = raw.trim()
    return buildAnnotatedString {
        if (trimmed.length == 2 && trimmed.all { it.isDigit() }) {
            withStyle(SpanStyle(color = baseColor, fontWeight = FontWeight.ExtraBold)) {
                append(trimmed[0])
            }
            withStyle(SpanStyle(color = baseColor.copy(alpha = 0.66f), fontWeight = FontWeight.Medium)) {
                append(trimmed[1])
            }
        } else {
            withStyle(SpanStyle(color = baseColor)) {
                append(raw)
            }
        }
    }
}

@Composable
fun QuestionVisualCard(
    visual: QuestionVisual,
    modifier: Modifier = Modifier,
) {
    if (visual is QuestionVisual.None) return
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = colors.surfaceVariant,
        border = BorderStroke(2.dp, SunshineYellow.copy(alpha = 0.45f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            when (visual) {
                is QuestionVisual.None -> Unit
                is QuestionVisual.TomatoGroups -> TomatoGroupsView(visual)
                is QuestionVisual.StickBundles -> StickBundlesView(visual)
                is QuestionVisual.NumberCards -> NumberCardsView(visual)
                is QuestionVisual.NumberSequence -> NumberSequenceView(visual)
                is QuestionVisual.NumberTree -> NumberTreeView(visual)
                is QuestionVisual.NumberBoardPatch -> NumberBoardPatchView(visual)
                is QuestionVisual.LengthCompare -> LengthCompareView(visual)
                is QuestionVisual.RulerMeasure -> RulerMeasureView(visual)
                is QuestionVisual.VerticalCalc -> VerticalCalcView(visual)
                is QuestionVisual.AnalogClock -> AnalogClockView(visual)
                is QuestionVisual.CalendarCard -> CalendarCardView(visual)
                is QuestionVisual.BalanceScale -> BalanceScaleView(visual)
                is QuestionVisual.RobotShapes -> RobotShapesView(visual)
                is QuestionVisual.PatternSequence -> PatternSequenceView(visual)
                is QuestionVisual.SquareGridCount -> SquareGridCountView(visual)
                is QuestionVisual.MatchstickEquation -> MatchstickEquationView(visual)
                is QuestionVisual.FruitCount -> FruitCountView(visual)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TomatoGroupsView(visual: QuestionVisual.TomatoGroups) {
    val colors = MaterialTheme.colorScheme
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            repeat(visual.bagsOfTen) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.primaryContainer,
                    border = BorderStroke(1.5.dp, colors.primary.copy(alpha = 0.4f)),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(text = "🍅", fontSize = 20.sp)
                        Text(
                            text = "10",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.onPrimaryContainer,
                        )
                    }
                }
            }
        }
        if (visual.singles > 0) {
            Spacer(Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                repeat(visual.singles) {
                    Text(text = "🍅", fontSize = 22.sp)
                }
            }
        }
        Text(
            text = visual.label ?: "Mỗi túi xanh = 10 quả (1 chục)",
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StickBundlesView(visual: QuestionVisual.StickBundles) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (visual.tens > 0) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    repeat(visual.tens) { idx ->
                        val crossed = idx >= visual.tens - visual.crossedTens
                        Box(
                            modifier = Modifier
                                .width(26.dp)
                                .height(58.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (crossed) BorderSoft else SunshineYellow)
                                .border(1.5.dp, if (crossed) ErrorRed else SunshineGold, RoundedCornerShape(6.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .background(if (crossed) ErrorRed else CoralAccent),
                                )
                                Text(
                                    text = "10",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkDark,
                                    modifier = Modifier.padding(top = 4.dp),
                                )
                            }
                        }
                    }
                }
            }
            if (visual.ones > 0) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    repeat(visual.ones) { idx ->
                        val crossed = idx >= visual.ones - visual.crossedOnes
                        Box(
                            modifier = Modifier
                                .width(8.dp)
                                .height(46.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (crossed) ErrorRed.copy(alpha = 0.45f) else RegionPenguin),
                        )
                    }
                }
            }
        }
        val hint = if (visual.crossedOnes > 0 || visual.crossedTens > 0) {
            "Phần màu đỏ/nhạt là đã bớt đi"
        } else {
            "Mỗi bó vàng = 1 chục (10 que)"
        }
        Text(
            text = hint,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NumberCardsView(visual: QuestionVisual.NumberCards) {
    val colors = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    val highlightBg = if (isDark) SunshineGold.copy(alpha = 0.25f) else SunshineSoft
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        visual.cards.forEachIndexed { idx, value ->
            val highlighted = idx == visual.highlightIndex
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (highlighted) highlightBg else colors.surface,
                border = BorderStroke(
                    width = if (highlighted) 2.5.dp else 1.5.dp,
                    color = if (highlighted) SunshineGold else colors.primary.copy(alpha = 0.4f),
                ),
                tonalElevation = if (highlighted) 2.dp else 0.dp,
            ) {
                val cardColor = if (highlighted) (if (isDark) SunshineYellow else RegionForest) else colors.onSurface
                Text(
                    text = twoDigitAnnotated(value, cardColor),
                    style = if (visual.isComparison) {
                        MaterialTheme.typography.headlineMedium
                    } else {
                        MaterialTheme.typography.titleLarge
                    },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NumberSequenceView(visual: QuestionVisual.NumberSequence) {
    val colors = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    val missingBg = if (isDark) SunshineGold.copy(alpha = 0.25f) else SunshineSoft
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        visual.items.forEachIndexed { index, item ->
            val isMissing = item.contains("?")
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isMissing) missingBg else colors.primaryContainer,
                border = BorderStroke(
                    width = 1.5.dp,
                    color = if (isMissing) SunshineGold else colors.primary.copy(alpha = 0.38f),
                ),
            ) {
                val seqColor = if (isMissing) (if (isDark) SunshineYellow else RegionForest) else colors.onPrimaryContainer
                Text(
                    text = twoDigitAnnotated(item, seqColor),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
            if (index < visual.items.lastIndex && item != "+" && item != "−" && item != "=" &&
                visual.items[index + 1] != "+" && visual.items[index + 1] != "−" && visual.items[index + 1] != "="
            ) {
                Text(
                    text = "›",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.primary,
                    modifier = Modifier.align(Alignment.CenterVertically),
                )
            }
        }
    }
}

@Composable
private fun NumberTreeView(visual: QuestionVisual.NumberTree) {
    val colors = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    val missingBg = if (isDark) SunshineGold.copy(alpha = 0.25f) else SunshineSoft
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            shape = CircleShape,
            color = if (visual.top == "?") missingBg else SunshineYellow,
            border = BorderStroke(2.dp, SunshineGold),
        ) {
            Box(
                modifier = Modifier.size(60.dp),
                contentAlignment = Alignment.Center,
            ) {
                val topColor = if (visual.top == "?" && isDark) SunshineYellow else InkDark
                Text(
                    text = twoDigitAnnotated(visual.top, topColor),
                    style = MaterialTheme.typography.headlineSmall,
                )
            }
        }
        Canvas(
            modifier = Modifier
                .width(120.dp)
                .height(26.dp),
        ) {
            drawLine(
                color = SunshineGold,
                start = Offset(size.width / 2f, 0f),
                end = Offset(size.width * 0.2f, size.height),
                strokeWidth = 6f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = SunshineGold,
                start = Offset(size.width / 2f, 0f),
                end = Offset(size.width * 0.8f, size.height),
                strokeWidth = 6f,
                cap = StrokeCap.Round,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
            listOf(visual.left, visual.right).forEach { value ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (value == "?") missingBg else colors.surface,
                    border = BorderStroke(2.dp, if (value == "?") CoralAccent else colors.primary),
                ) {
                    Box(
                        modifier = Modifier.size(width = 62.dp, height = 46.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        val valColor = if (value == "?") CoralAccent else colors.onSurface
                        Text(
                            text = twoDigitAnnotated(value, valColor),
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NumberBoardPatchView(visual: QuestionVisual.NumberBoardPatch) {
    val colors = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    val missingBg = if (isDark) SunshineGold.copy(alpha = 0.25f) else SunshineSoft
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        visual.rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { cell ->
                    val missing = cell == "?"
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (missing) missingBg else colors.surface,
                        border = BorderStroke(1.5.dp, if (missing) CoralAccent else colors.primary.copy(alpha = 0.4f)),
                    ) {
                        Box(
                            modifier = Modifier.size(54.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            val cellColor = if (missing) CoralAccent else colors.onSurface
                            Text(
                                text = twoDigitAnnotated(cell, cellColor),
                                style = MaterialTheme.typography.titleLarge,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LengthCompareView(visual: QuestionVisual.LengthCompare) {
    val colors = MaterialTheme.colorScheme
    val palette = listOf(RegionPenguin, CoralAccent, RegionRuler, RegionClock)
    if (visual.vertical) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(145.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom,
        ) {
            visual.bars.forEachIndexed { idx, (label, ratio) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .width(42.dp)
                            .height((ratio.coerceIn(0.2f, 1f) * 105f).dp)
                            .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                            .background(palette[idx % palette.size]),
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurface,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    } else {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            visual.bars.forEachIndexed { idx, (label, ratio) ->
                Column {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurface,
                    )
                    Spacer(Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(ratio.coerceIn(0.2f, 1f))
                            .height(22.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette[idx % palette.size]),
                    )
                }
            }
            if (visual.unitLabel != null) {
                Text(
                    text = "Đơn vị: ${visual.unitLabel}",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun RulerMeasureView(visual: QuestionVisual.RulerMeasure) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "${visual.objectName} (từ vạch ${visual.startCm} đến vạch ${visual.startCm + visual.lengthCm})",
            style = MaterialTheme.typography.labelLarge,
            color = colors.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp),
        ) {
            val leftPad = 18f
            val usableW = size.width - leftPad * 2f
            val step = usableW / visual.maxCm.toFloat()

            // Object bar (pencil/ribbon)
            val objStartX = leftPad + visual.startCm * step
            val objW = visual.lengthCm * step
            drawRoundRect(
                color = SunshineYellow,
                topLeft = Offset(objStartX, 6f),
                size = Size(objW, 28f),
                cornerRadius = CornerRadius(10f, 10f),
            )
            drawRoundRect(
                color = CoralAccent,
                topLeft = Offset(objStartX, 6f),
                size = Size((objW * 0.14f).coerceAtMost(22f), 28f),
                cornerRadius = CornerRadius(8f, 8f),
            )

            // Dashed guide lines
            val guideEnd = objStartX + objW
            val guideColor = colors.onSurface.copy(alpha = 0.6f)
            drawLine(guideColor, Offset(objStartX, 34f), Offset(objStartX, 46f), 2.5f)
            drawLine(guideColor, Offset(guideEnd, 34f), Offset(guideEnd, 46f), 2.5f)

            // Ruler body
            drawRoundRect(
                color = Color(0xFFFFD6E7),
                topLeft = Offset(leftPad - 8f, 44f),
                size = Size(usableW + 16f, 36f),
                cornerRadius = CornerRadius(8f, 8f),
            )
            for (cm in 0..visual.maxCm) {
                val x = leftPad + cm * step
                drawLine(
                    color = InkDark,
                    start = Offset(x, 44f),
                    end = Offset(x, 64f),
                    strokeWidth = 3f,
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            val stepLabel = if (visual.maxCm <= 10) 1 else 2
            for (cm in 0..visual.maxCm step stepLabel) {
                Text(
                    text = "$cm",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurface,
                )
            }
        }
    }
}

@Composable
private fun VerticalCalcView(visual: QuestionVisual.VerticalCalc) {
    val colors = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.surface,
        border = BorderStroke(2.dp, colors.primary.copy(alpha = 0.4f)),
    ) {
        Column(
            modifier = Modifier
                .width(150.dp)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.End,
        ) {
            Text(
                text = twoDigitAnnotated(visual.top, colors.onSurface),
                fontSize = 30.sp,
                letterSpacing = 6.sp,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = visual.operator,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = CoralAccent,
                )
                Text(
                    text = twoDigitAnnotated(visual.bottom, colors.onSurface),
                    fontSize = 30.sp,
                    letterSpacing = 6.sp,
                )
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 6.dp),
                thickness = 3.dp,
                color = colors.onSurface,
            )
            val resColor = if (visual.result == "?") (if (isDark) SunshineYellow else RegionForest) else colors.primary
            Text(
                text = twoDigitAnnotated(visual.result, resColor),
                fontSize = 30.sp,
                letterSpacing = 6.sp,
            )
        }
    }
}

@Composable
private fun AnalogClockView(visual: QuestionVisual.AnalogClock) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.size(144.dp),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(144.dp)) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = size.minDimension / 2f - 6f

                drawCircle(color = CoralAccent, radius = radius + 4f, center = center)
                drawCircle(color = CardWhite, radius = radius - 6f, center = center)

                // Hour ticks
                for (i in 1..12) {
                    val angle = ((i * 30 - 90) * PI / 180.0).toFloat()
                    val inner = radius - 19f
                    val outer = radius - 10f
                    drawLine(
                        color = InkDark,
                        start = Offset(center.x + cos(angle) * inner, center.y + sin(angle) * inner),
                        end = Offset(center.x + cos(angle) * outer, center.y + sin(angle) * outer),
                        strokeWidth = if (i % 3 == 0) 5f else 3f,
                        cap = StrokeCap.Round,
                    )
                }

                // Minute hand always at 12 for exact hours
                drawLine(
                    color = SkyPrimary,
                    start = center,
                    end = Offset(center.x, center.y - radius * 0.68f),
                    strokeWidth = 7f,
                    cap = StrokeCap.Round,
                )

                // Hour hand
                val hAngle = (((visual.hour % 12) * 30 - 90) * PI / 180.0).toFloat()
                drawLine(
                    color = InkDark,
                    start = center,
                    end = Offset(
                        center.x + cos(hAngle) * radius * 0.44f,
                        center.y + sin(hAngle) * radius * 0.44f,
                    ),
                    strokeWidth = 10f,
                    cap = StrokeCap.Round,
                )

                drawCircle(color = CoralAccent, radius = 8f, center = center)
            }
            // Crisp hour labels 12, 3, 6, 9 inside dial
            Text(
                text = "12",
                style = MaterialTheme.typography.labelLarge,
                color = InkDark,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 18.dp),
            )
            Text(
                text = "6",
                style = MaterialTheme.typography.labelLarge,
                color = InkDark,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 18.dp),
            )
            Text(
                text = "9",
                style = MaterialTheme.typography.labelLarge,
                color = InkDark,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 20.dp),
            )
            Text(
                text = "3",
                style = MaterialTheme.typography.labelLarge,
                color = InkDark,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 20.dp),
            )
        }
        val hintText = when {
            visual.label != null -> visual.label
            visual.showMinuteHint -> "Kim dài (xanh) & kim ngắn (đen) trùng ở số 12"
            else -> "Kim dài chỉ 12 · Kim ngắn chỉ giờ"
        }
        Text(
            text = hintText,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
private fun CalendarCardView(visual: QuestionVisual.CalendarCard) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SingleCalendarLeaf(visual.month, visual.day.toString(), visual.weekday)
        if (visual.secondDay != null) {
            Text(text = "→", style = MaterialTheme.typography.headlineMedium, color = RegionClock)
            SingleCalendarLeaf(visual.month, visual.secondDay.toString(), visual.secondWeekday ?: "?")
        }
    }
}

@Composable
private fun SingleCalendarLeaf(month: Int, dayText: String, weekday: String) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardWhite,
        border = BorderStroke(2.dp, BorderSoft),
        modifier = Modifier.width(104.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CoralAccent)
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Tháng $month",
                    style = MaterialTheme.typography.labelMedium,
                    color = CardWhite,
                )
            }
            Text(
                text = dayText,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = InkDark,
                modifier = Modifier.padding(top = 6.dp),
            )
            Text(
                text = weekday,
                style = MaterialTheme.typography.labelMedium,
                color = if (weekday == "?") CoralAccent else InkMedium,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }
    }
}

@Composable
private fun BalanceScaleView(visual: QuestionVisual.BalanceScale) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom,
        ) {
            Surface(
                shape = CircleShape,
                color = CoralAccent,
                modifier = Modifier.size(64.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = visual.leftLabel, style = MaterialTheme.typography.headlineSmall, color = CardWhite)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                visual.rightItems.forEachIndexed { idx, value ->
                    Surface(
                        shape = CircleShape,
                        color = if (idx % 2 == 0) SunshineYellow else DiamondCyan,
                        modifier = Modifier.size(56.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = value, style = MaterialTheme.typography.titleLarge, color = InkDark)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(SunshineGold),
        )
        Box(
            modifier = Modifier
                .width(18.dp)
                .height(20.dp)
                .background(SunshineGold.copy(alpha = 0.8f)),
        )
        Text(
            text = "Hai đĩa cân bằng nhau!",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun RobotShapesView(visual: QuestionVisual.RobotShapes) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(modifier = Modifier.size(140.dp)) {
            val cx = size.width / 2f
            // Ears (2 triangles)
            val leftEar = Path().apply {
                moveTo(cx - 32f, 24f)
                lineTo(cx - 48f, 34f)
                lineTo(cx - 32f, 44f)
                close()
            }
            val rightEar = Path().apply {
                moveTo(cx + 32f, 24f)
                lineTo(cx + 48f, 34f)
                lineTo(cx + 32f, 44f)
                close()
            }
            drawPath(leftEar, MintSuccess)
            drawPath(rightEar, MintSuccess)
            // Head (square)
            drawRect(SkyPrimary, topLeft = Offset(cx - 28f, 12f), size = Size(56f, 44f))
            // Eyes (circles)
            drawCircle(SunshineYellow, radius = 6f, center = Offset(cx - 12f, 26f))
            drawCircle(SunshineYellow, radius = 6f, center = Offset(cx + 12f, 26f))
            // Nose (triangle)
            val nose = Path().apply {
                moveTo(cx, 30f)
                lineTo(cx - 7f, 42f)
                lineTo(cx + 7f, 42f)
                close()
            }
            drawPath(nose, MintSuccess)
            // Body (rectangle)
            drawRect(CoralAccent, topLeft = Offset(cx - 32f, 62f), size = Size(64f, 58f))
            // Chest square
            drawRect(SkyPrimary, topLeft = Offset(cx - 14f, 76f), size = Size(28f, 28f))
            // Wheels (3 circles)
            drawCircle(SunshineYellow, radius = 9f, center = Offset(cx - 20f, 130f))
            drawCircle(SunshineYellow, radius = 9f, center = Offset(cx, 130f))
            drawCircle(SunshineYellow, radius = 9f, center = Offset(cx + 20f, 130f))
        }
        Text(
            text = "Đếm kỹ 2 tai và 1 mũi tam giác xanh lá nhé!",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PatternSequenceView(visual: QuestionVisual.PatternSequence) {
    val colors = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    val missingBg = if (isDark) SunshineGold.copy(alpha = 0.25f) else SunshineSoft
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        visual.shapes.forEach { token ->
            val missing = token == "?"
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (missing) missingBg else colors.surface,
                border = BorderStroke(1.5.dp, if (missing) CoralAccent else colors.outline),
            ) {
                Text(
                    text = token,
                    fontSize = 24.sp,
                    color = when (token) {
                        "◆" -> if (isDark) Color(0xFFB39DDB) else RegionForest
                        "▲" -> SunshineGold
                        "●" -> colors.primary
                        "▬" -> Color(0xFFFF5C8D)
                        "?" -> CoralAccent
                        else -> colors.onSurface
                    },
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun SquareGridCountView(visual: QuestionVisual.SquareGridCount) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(modifier = Modifier.size(116.dp)) {
            val cellW = size.width / visual.cols
            val cellH = size.height / visual.rows
            drawRect(color = MintSuccess.copy(alpha = 0.28f), size = size)
            for (r in 0 until visual.rows) {
                for (c in 0 until visual.cols) {
                    drawRect(
                        color = MintSuccess,
                        topLeft = Offset(c * cellW, r * cellH),
                        size = Size(cellW, cellH),
                        style = Stroke(width = 6f),
                    )
                }
            }
        }
        if (visual.title != null) {
            Text(
                text = visual.title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

@Composable
private fun MatchstickEquationView(visual: QuestionVisual.MatchstickEquation) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF0E1722),
            border = BorderStroke(1.5.dp, SunshineGold.copy(alpha = 0.5f)),
        ) {
            Text(
                text = visual.equation,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = SunshineYellow,
                letterSpacing = 6.sp,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
            )
        }
        Text(
            text = visual.hint,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FruitCountView(visual: QuestionVisual.FruitCount) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            repeat(visual.count) {
                Text(text = visual.emoji, fontSize = 24.sp)
            }
        }
        if (visual.extraEmoji != null && visual.extraCount > 0) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                repeat(visual.extraCount) {
                    Text(text = visual.extraEmoji, fontSize = 24.sp)
                }
            }
        }
    }
}

@Composable
fun DiamondIconCanvas(
    unlocked: Boolean,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.25f, h * 0.14f)
            lineTo(w * 0.75f, h * 0.14f)
            lineTo(w * 0.94f, h * 0.40f)
            lineTo(w * 0.5f, h * 0.92f)
            lineTo(w * 0.06f, h * 0.40f)
            close()
        }
        drawPath(path, color = if (unlocked) DiamondCyan else Color(0xFFCFD8E3))
        if (unlocked) {
            val facet = Path().apply {
                moveTo(w * 0.25f, h * 0.14f)
                lineTo(w * 0.5f, h * 0.40f)
                lineTo(w * 0.75f, h * 0.14f)
                close()
            }
            drawPath(facet, color = Color(0xFF9DF2FF))
            drawLine(Color.White.copy(alpha = 0.8f), Offset(w * 0.06f, h * 0.40f), Offset(w * 0.94f, h * 0.40f), 2.5f)
            drawLine(Color.White.copy(alpha = 0.7f), Offset(w * 0.5f, h * 0.40f), Offset(w * 0.5f, h * 0.92f), 2f)
        }
        drawPath(
            path,
            color = if (unlocked) Color(0xFF0087A8) else Color(0xFF9FB0C4),
            style = Stroke(width = 2.5f),
        )
    }
}

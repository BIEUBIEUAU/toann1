package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.MatchPair
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.InkDark
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.RegionClock
import com.example.ui.theme.RegionForest
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SunshineGold
import com.example.ui.theme.SunshineYellow
import kotlin.math.hypot

@Composable
fun TouchMatchBoard(
    pairs: List<MatchPair>,
    rightOrderShuffled: List<String>,
    connections: Map<String, String>,
    matchChecked: Boolean,
    locked: Boolean,
    onConnect: (leftPairId: String, rightText: String) -> Unit,
    onClear: () -> Unit,
    onCheck: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val lineColors = listOf(SkyPrimary, RegionForest, RegionClock, CoralAccent)
    val leftAnchors = remember(pairs) { mutableStateMapOf<String, Offset>() }
    val rightAnchors = remember(rightOrderShuffled) { mutableStateMapOf<String, Offset>() }

    var draggingLeftId by remember { mutableStateOf<String?>(null) }
    var dragTip by remember { mutableStateOf<Offset?>(null) }
    var selectedLeftTap by remember { mutableStateOf<String?>(null) }
    var boardCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

    val allLinked = pairs.all { connections.containsKey(it.id) }

    Column(modifier = modifier.fillMaxWidth()) {
        // Friendly pencil hint bar
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = colors.primaryContainer.copy(alpha = 0.85f),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = stringResource(R.string.match_instruction),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onPrimaryContainer,
                )
            }
        }

        // Interactive Canvas + Left/Right columns
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { boardCoords = it }
                .pointerInput(pairs, rightOrderShuffled, locked) {
                    if (locked) return@pointerInput
                    detectDragGestures(
                        onDragStart = { startOffset ->
                            val nearestLeft = leftAnchors.entries.minByOrNull {
                                hypot(it.value.x - startOffset.x, it.value.y - startOffset.y)
                            }
                            if (nearestLeft != null &&
                                hypot(nearestLeft.value.x - startOffset.x, nearestLeft.value.y - startOffset.y) < 180f
                            ) {
                                draggingLeftId = nearestLeft.key
                                dragTip = startOffset
                                selectedLeftTap = nearestLeft.key
                            } else {
                                draggingLeftId = null
                                dragTip = null
                            }
                        },
                        onDrag = { change, _ ->
                            if (draggingLeftId != null) {
                                change.consume()
                                dragTip = change.position
                            }
                        },
                        onDragCancel = {
                            draggingLeftId = null
                            dragTip = null
                        },
                        onDragEnd = {
                            val leftId = draggingLeftId
                            val tip = dragTip
                            if (leftId != null && tip != null) {
                                val nearestRight = rightAnchors.entries.minByOrNull {
                                    hypot(it.value.x - tip.x, it.value.y - tip.y)
                                }
                                if (nearestRight != null &&
                                    hypot(nearestRight.value.x - tip.x, nearestRight.value.y - tip.y) < 220f
                                ) {
                                    onConnect(leftId, nearestRight.key)
                                    selectedLeftTap = null
                                }
                            }
                            draggingLeftId = null
                            dragTip = null
                        },
                    )
                },
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // LEFT COLUMN
                Column(
                    modifier = Modifier.weight(0.42f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    pairs.forEachIndexed { idx, pair ->
                        val linkedRight = connections[pair.id]
                        val isCorrect = matchChecked && linkedRight == pair.rightText
                        val isWrong = matchChecked && linkedRight != null && linkedRight != pair.rightText
                        val isSelected = selectedLeftTap == pair.id || draggingLeftId == pair.id
                        val borderColor = when {
                            isCorrect -> MintSuccess
                            isWrong -> ErrorRed
                            isSelected -> SunshineGold
                            linkedRight != null -> lineColors[idx % lineColors.size]
                            else -> colors.outline
                        }
                        val bgColor = when {
                            isCorrect -> colors.tertiaryContainer
                            isWrong -> colors.errorContainer
                            isSelected -> colors.surfaceVariant
                            else -> colors.surface
                        }
                        val textColor = when {
                            isCorrect -> colors.onTertiaryContainer
                            isWrong -> colors.onErrorContainer
                            else -> colors.onSurface
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .testTag("match_left_${pair.id}")
                                .clickable(enabled = !locked) {
                                    selectedLeftTap = if (selectedLeftTap == pair.id) null else pair.id
                                },
                            shape = RoundedCornerShape(16.dp),
                            color = bgColor,
                            border = BorderStroke(if (isSelected || matchChecked) 2.5.dp else 1.8.dp, borderColor),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 10.dp, end = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = pair.leftText,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = textColor,
                                    maxLines = 2,
                                    modifier = Modifier.weight(1f),
                                )
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .onGloballyPositioned { coords ->
                                            val root = boardCoords ?: return@onGloballyPositioned
                                            val pos = root.localPositionOf(coords, Offset(coords.size.width / 2f, coords.size.height / 2f))
                                            leftAnchors[pair.id] = pos
                                        }
                                        .clip(CircleShape)
                                        .background(if (linkedRight != null || isSelected) borderColor else SkyPrimary),
                                ) {
                                    if (isCorrect) {
                                        Icon(
                                            Icons.Filled.Check,
                                            contentDescription = null,
                                            tint = CardWhite,
                                            modifier = Modifier
                                                .size(12.dp)
                                                .align(Alignment.Center),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Middle drawing lane for curving pencil lines
                Spacer(modifier = Modifier.weight(0.16f))

                // RIGHT COLUMN
                Column(
                    modifier = Modifier.weight(0.42f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    rightOrderShuffled.forEach { rightText ->
                        val linkedLeftPair = pairs.firstOrNull { connections[it.id] == rightText }
                        val isCorrect = matchChecked && linkedLeftPair != null && linkedLeftPair.rightText == rightText
                        val isWrong = matchChecked && linkedLeftPair != null && linkedLeftPair.rightText != rightText
                        val colorIndex = linkedLeftPair?.let { pairs.indexOf(it) } ?: 0
                        val borderColor = when {
                            isCorrect -> MintSuccess
                            isWrong -> ErrorRed
                            linkedLeftPair != null -> lineColors[colorIndex % lineColors.size]
                            else -> colors.outline
                        }
                        val bgColor = when {
                            isCorrect -> colors.tertiaryContainer
                            isWrong -> colors.errorContainer
                            else -> colors.surface
                        }
                        val textColor = when {
                            isCorrect -> colors.onTertiaryContainer
                            isWrong -> colors.onErrorContainer
                            else -> colors.onSurface
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .testTag("match_right_$rightText")
                                .clickable(enabled = !locked) {
                                    val activeLeft = selectedLeftTap
                                    if (activeLeft != null) {
                                        onConnect(activeLeft, rightText)
                                        selectedLeftTap = null
                                    }
                                },
                            shape = RoundedCornerShape(16.dp),
                            color = bgColor,
                            border = BorderStroke(if (linkedLeftPair != null) 2.5.dp else 1.8.dp, borderColor),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 6.dp, end = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .onGloballyPositioned { coords ->
                                            val root = boardCoords ?: return@onGloballyPositioned
                                            val pos = root.localPositionOf(coords, Offset(coords.size.width / 2f, coords.size.height / 2f))
                                            rightAnchors[rightText] = pos
                                        }
                                        .clip(CircleShape)
                                        .background(if (linkedLeftPair != null) borderColor else CoralAccent),
                                )
                                Text(
                                    text = rightText,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = textColor,
                                    textAlign = TextAlign.Start,
                                    maxLines = 2,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }

            // Overlay Canvas for drawn connections + LIVE pencil stylus following the child's finger!
            Canvas(modifier = Modifier.matchParentSize()) {
                // Saved lines
                connections.forEach { (leftId, rightText) ->
                    val start = leftAnchors[leftId] ?: return@forEach
                    val end = rightAnchors[rightText] ?: return@forEach
                    val pair = pairs.firstOrNull { it.id == leftId } ?: return@forEach
                    val idx = pairs.indexOf(pair)
                    val color = when {
                        matchChecked && pair.rightText == rightText -> MintSuccess
                        matchChecked && pair.rightText != rightText -> ErrorRed
                        else -> lineColors[idx % lineColors.size]
                    }
                    drawSmoothConnector(start, end, color)
                }

                // Active live finger drag + virtual pencil stylus
                val activeLeft = draggingLeftId
                val tip = dragTip
                if (activeLeft != null && tip != null) {
                    val start = leftAnchors[activeLeft]
                    if (start != null) {
                        drawSmoothConnector(start, tip, SunshineGold)
                    }
                    drawPencilAtTip(tip)
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        if (!locked) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onClear,
                    enabled = connections.isNotEmpty(),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("clear_match_button"),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_clear_match))
                }
                Button(
                    onClick = onCheck,
                    enabled = allLinked,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MintSuccess,
                        contentColor = CardWhite,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("check_match_button"),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.btn_check_match),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawSmoothConnector(start: Offset, end: Offset, color: Color) {
    val midX = (start.x + end.x) / 2f
    val path = Path().apply {
        moveTo(start.x, start.y)
        cubicTo(midX, start.y, midX, end.y, end.x, end.y)
    }
    drawPath(
        path = path,
        color = color.copy(alpha = 0.25f),
        style = Stroke(width = 18f, cap = StrokeCap.Round),
    )
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = 9f, cap = StrokeCap.Round),
    )
    drawCircle(color = color, radius = 9f, center = start)
    drawCircle(color = color, radius = 9f, center = end)
}

private fun DrawScope.drawPencilAtTip(tip: Offset) {
    rotate(degrees = -42f, pivot = tip) {
        // Graphite lead tip touches finger position!
        val tipCone = Path().apply {
            moveTo(tip.x, tip.y)
            lineTo(tip.x + 22f, tip.y - 10f)
            lineTo(tip.x + 22f, tip.y + 10f)
            close()
        }
        drawPath(tipCone, Color(0xFFFFE0B2))
        val lead = Path().apply {
            moveTo(tip.x, tip.y)
            lineTo(tip.x + 9f, tip.y - 4f)
            lineTo(tip.x + 9f, tip.y + 4f)
            close()
        }
        drawPath(lead, InkDark)
        // Yellow pencil body
        drawRect(
            color = SunshineYellow,
            topLeft = Offset(tip.x + 22f, tip.y - 10f),
            size = androidx.compose.ui.geometry.Size(58f, 20f),
        )
        drawRect(
            color = SunshineGold,
            topLeft = Offset(tip.x + 22f, tip.y - 10f),
            size = androidx.compose.ui.geometry.Size(58f, 20f),
            style = Stroke(width = 2.5f),
        )
        // Metal band
        drawRect(
            color = Color(0xFFCBD5E1),
            topLeft = Offset(tip.x + 80f, tip.y - 10f),
            size = androidx.compose.ui.geometry.Size(10f, 20f),
        )
        // Pink eraser
        drawRoundRect(
            color = Color(0xFFFF8A9B),
            topLeft = Offset(tip.x + 90f, tip.y - 10f),
            size = androidx.compose.ui.geometry.Size(16f, 20f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f),
        )
    }
}

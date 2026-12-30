package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.DiamondLight
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.SunshineYellow
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun DiamondBurstOverlay(
    triggerKey: Int,
    modifier: Modifier = Modifier,
) {
    if (triggerKey <= 0) return

    val progress = remember(triggerKey) { Animatable(0f) }
    val scale = remember(triggerKey) { Animatable(0.2f) }
    val alpha = remember(triggerKey) { Animatable(1f) }

    LaunchedEffect(triggerKey) {
        launch {
            scale.animateTo(
                targetValue = 1.25f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            )
            scale.animateTo(targetValue = 0.85f, animationSpec = tween(260))
        }
        launch {
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 950, easing = FastOutSlowInEasing),
            )
        }
        launch {
            alpha.animateTo(1f, animationSpec = tween(550))
            alpha.animateTo(0f, animationSpec = tween(400))
        }
    }

    if (alpha.value <= 0.01f) return

    Box(
        modifier = modifier
            .fillMaxSize()
            .alpha(alpha.value),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.42f)
            val maxDist = size.minDimension * 0.36f
            val colors = listOf(DiamondCyan, SunshineYellow, MintSuccess, DiamondLight, Color(0xFFFF8A9B))

            // 12 radiating sparkle particles & mini diamonds
            for (i in 0 until 12) {
                val angle = (i * 30.0) * PI / 180.0
                val dist = maxDist * progress.value * if (i % 2 == 0) 1f else 0.72f
                val px = center.x + (cos(angle) * dist).toFloat()
                val py = center.y + (sin(angle) * dist).toFloat()
                val r = (1f - progress.value * 0.6f) * if (i % 2 == 0) 16f else 11f
                val col = colors[i % colors.size]
                if (i % 2 == 0) {
                    val star = Path().apply {
                        moveTo(px, py - r * 1.4f)
                        lineTo(px + r * 0.4f, py - r * 0.4f)
                        lineTo(px + r * 1.4f, py)
                        lineTo(px + r * 0.4f, py + r * 0.4f)
                        lineTo(px, py + r * 1.4f)
                        lineTo(px - r * 0.4f, py + r * 0.4f)
                        lineTo(px - r * 1.4f, py)
                        lineTo(px - r * 0.4f, py - r * 0.4f)
                        close()
                    }
                    drawPath(star, color = col)
                } else {
                    drawCircle(color = col, radius = r, center = Offset(px, py))
                }
            }
        }

        // Center flying diamond
        Box(
            modifier = Modifier
                .offset { IntOffset(0, (-120f * progress.value).roundToInt()) }
                .scale(scale.value),
            contentAlignment = Alignment.Center,
        ) {
            DiamondIconCanvas(
                unlocked = true,
                modifier = Modifier.size(92.dp),
            )
            Text(
                text = "+1",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.offset(y = 32.dp),
            )
        }
    }
}

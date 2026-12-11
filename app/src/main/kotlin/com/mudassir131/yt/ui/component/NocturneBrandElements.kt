/*
 * Nocturne - by Mudassir
 * Licensed Under GPL-3.0
 */

package com.mudassir131.yt.ui.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val NocturneIndigoAccent = Color(0xFF231F5D)
val NocturneIndigoSoft = Color(0xFF5D57A5)

@Composable
fun nocturneBrandAccent(): Color {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    return if (isDark) MaterialTheme.colorScheme.primary else NocturneIndigoAccent
}

@Composable
fun NocturneWordmark(
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 26.sp,
    color: Color = nocturneBrandAccent(),
) {
    Text(
        text = "Nocturne",
        fontFamily = FontFamily.Cursive,
        fontWeight = FontWeight.SemiBold,
        fontStyle = FontStyle.Italic,
        fontSize = fontSize,
        color = color,
        modifier = modifier,
    )
}

@Composable
fun SpotifyWaveGlyph(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        drawCircle(color = color.copy(alpha = 0.2f))
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.095f, cap = StrokeCap.Round)

        listOf(0.36f to 0.55f, 0.53f to 0.46f, 0.69f to 0.36f).forEach { (yFrac, halfSpan) ->
            val path = Path().apply {
                moveTo(w * (0.5f - halfSpan * 0.55f), h * yFrac)
                quadraticTo(
                    w * 0.5f,
                    h * (yFrac - 0.10f),
                    w * (0.5f + halfSpan * 0.55f),
                    h * (yFrac + 0.04f),
                )
            }
            drawPath(path = path, color = color, style = stroke)
        }
    }
}

@Composable
fun DashedPlaybackRing(
    isPlaying: Boolean,
    ringColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "nocturne_ring")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8000, easing = LinearEasing),
        ),
        label = "ring_angle",
    )

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            rotate(degrees = if (isPlaying) angle else 0f) {
                drawCircle(
                    color = ringColor,
                    style = Stroke(
                        width = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f),
                    ),
                )
            }
        }
        content()
    }
}

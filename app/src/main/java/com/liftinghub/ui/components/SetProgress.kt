package com.liftinghub.ui.components

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import com.liftinghub.ui.theme.Metrics

/**
 * DESIGN §10.4, the wavy progress. Determinate only: the wave carries a real value, so it
 * never runs as decoration. Thickness is clamped 2 to 10dp, the gap is the thumb radius, the
 * track is the accent at 30%.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SetProgress(
    progress: Float,
    modifier: Modifier = Modifier,
    thickness: Dp = Metrics.progressThickness,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = color.copy(alpha = 0.30f),
) {
    val clamp = thickness.coerceIn(Metrics.progressThicknessMin, Metrics.progressThicknessMax)
    val thumb = maxOf(Metrics.progressThumbMin, clamp)
    val density = LocalDensity.current

    LinearWavyProgressIndicator(
        progress = { progress.coerceIn(0f, 1f) },
        modifier = modifier,
        color = color,
        trackColor = trackColor,
        stroke = Stroke(width = with(density) { clamp.toPx() }),
        gapSize = thumb / 2,
    )
}

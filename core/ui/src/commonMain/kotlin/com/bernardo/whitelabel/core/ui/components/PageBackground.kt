package com.bernardo.whitelabel.core.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.bernardo.whitelabel.core.brand.BrandPaper
import com.bernardo.whitelabel.core.ui.theme.LocalPaper
import com.bernardo.whitelabel.core.ui.theme.PreviewTheme
import com.bernardo.whitelabel.core.ui.theme.paperMarks
import kotlin.math.hypot

/**
 * The background every screen sits on: the theme's surface color, with the brand's paper texture
 * when it has one. Screens and bars above it stay transparent so the page shows through.
 */
@Composable
fun PageBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val paper = LocalPaper.current
    Surface(modifier = modifier) {
        Box(propagateMinConstraints = true) {
            if (paper != null) {
                // Its own layer, so scrolling content above does not redraw the texture.
                Spacer(Modifier.matchParentSize().graphicsLayer().paperTexture(paper))
            }
            content()
        }
    }
}

private fun Modifier.paperTexture(paper: BrandPaper): Modifier = drawWithCache {
    val marks = paperMarks(size.width / density, size.height / density)
    val stain = Color(paper.stain)
    val grain = Color(paper.grain)
    val edge = Color(paper.edge)
    val stains = marks.stains.map { mark ->
        val center = Offset(mark.x * density, mark.y * density)
        val radius = mark.radius * density
        val color = stain.copy(alpha = stain.alpha * mark.strength)
        Triple(
            Brush.radialGradient(listOf(color, color.copy(alpha = 0f)), center = center, radius = radius),
            center,
            radius,
        )
    }
    val fibers = Path().apply {
        marks.fibers.forEach {
            moveTo(it.startX * density, it.startY * density)
            lineTo(it.endX * density, it.endY * density)
        }
    }
    val specks = marks.specks.map { Offset(it.x * density, it.y * density) }
    val vignette = Brush.radialGradient(
        0.55f to edge.copy(alpha = 0f),
        1f to edge,
        center = size.center(),
        radius = (hypot(size.width, size.height) / 2f).coerceAtLeast(1f),
    )
    val fiberStroke = Stroke(width = 0.6.dp.toPx(), cap = StrokeCap.Round)
    val speckSize = 1.2.dp.toPx()
    onDrawBehind {
        stains.forEach { (brush, center, radius) -> drawCircle(brush, radius, center) }
        drawPath(fibers, grain, style = fiberStroke)
        drawPoints(specks, PointMode.Points, grain, strokeWidth = speckSize, cap = StrokeCap.Round)
        drawRect(vignette)
    }
}

private fun androidx.compose.ui.geometry.Size.center() = Offset(width / 2f, height / 2f)

@PreviewLightDark
@Composable
private fun PageBackgroundPreview() {
    PreviewTheme {
        val colors = MaterialTheme.colorScheme
        val sample = BrandPaper(
            stain = 0x33808080,
            grain = 0x40808080,
            edge = 0x40000000,
        )
        CompositionLocalProvider(LocalPaper provides sample) {
            PageBackground(modifier = Modifier.fillMaxSize()) {
                Text("Page", color = colors.onSurface, modifier = Modifier.padding(16.dp))
            }
        }
    }
}

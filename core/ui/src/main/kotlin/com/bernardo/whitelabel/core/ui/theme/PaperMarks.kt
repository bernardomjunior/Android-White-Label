package com.bernardo.whitelabel.core.ui.theme

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** A soft blotch. [strength] (0 to 1) scales the stain tint. */
internal data class PaperStain(val x: Float, val y: Float, val radius: Float, val strength: Float)

/** A short straight fiber. */
internal data class PaperFiber(val startX: Float, val startY: Float, val endX: Float, val endY: Float)

internal data class PaperSpeck(val x: Float, val y: Float)

internal data class PaperMarks(
    val stains: List<PaperStain>,
    val fibers: List<PaperFiber>,
    val specks: List<PaperSpeck>,
)

private const val STAINS = 14
private const val AREA_PER_FIBER = 900f
private const val AREA_PER_SPECK = 500f
private const val MAX_FIBERS = 700
private const val MAX_SPECKS = 1200
private const val SEED = 1974

/**
 * Where the marks of a page of [width] by [height] dp go. The same size always gives the same page,
 * so it does not flicker when redrawn. All values are in dp.
 */
internal fun paperMarks(width: Float, height: Float): PaperMarks {
    if (width <= 0f || height <= 0f) return PaperMarks(emptyList(), emptyList(), emptyList())
    val random = Random(SEED)
    val area = width * height
    val shortSide = minOf(width, height)
    val stains = List(STAINS) {
        PaperStain(
            x = random.nextFloat() * width,
            y = random.nextFloat() * height,
            radius = shortSide * (0.08f + random.nextFloat() * 0.35f),
            strength = 0.35f + random.nextFloat() * 0.65f,
        )
    }
    val fibers = List((area / AREA_PER_FIBER).toInt().coerceAtMost(MAX_FIBERS)) {
        val x = random.nextFloat() * width
        val y = random.nextFloat() * height
        // Mostly horizontal, like the strips of a pressed sheet.
        val angle = (random.nextFloat() - 0.5f) * (PI.toFloat() / 5f)
        val length = 3f + random.nextFloat() * 14f
        PaperFiber(x, y, x + cos(angle) * length, y + sin(angle) * length)
    }
    val specks = List((area / AREA_PER_SPECK).toInt().coerceAtMost(MAX_SPECKS)) {
        PaperSpeck(random.nextFloat() * width, random.nextFloat() * height)
    }
    return PaperMarks(stains, fibers, specks)
}

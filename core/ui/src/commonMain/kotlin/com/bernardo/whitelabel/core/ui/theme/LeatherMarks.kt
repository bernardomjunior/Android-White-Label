package com.bernardo.whitelabel.core.ui.theme

import kotlin.math.ceil
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * One bump of the grain. [turn] (degrees) rotates where its lit and shaded sides start, so the
 * grain does not look stamped.
 */
internal data class LeatherPebble(val x: Float, val y: Float, val radiusX: Float, val radiusY: Float, val turn: Float)

/** A soft tonal patch of the hide, lighter or darker than the rest. [strength] (0 to 1) scales its tint. */
internal data class LeatherPatch(val x: Float, val y: Float, val radius: Float, val strength: Float, val light: Boolean)

internal data class LeatherMarks(
    val patches: List<LeatherPatch>,
    val pebbles: List<LeatherPebble>,
)

private const val PATCHES = 10
private const val PEBBLE_SPACING = 5.5f
private const val MAX_PEBBLES = 3000
private const val SEED = 1486

/**
 * Where the marks of a piece of leather of [width] by [height] dp go. The same size always gives the
 * same hide, so it does not flicker when redrawn. All values are in dp.
 */
internal fun leatherMarks(width: Float, height: Float): LeatherMarks {
    if (width <= 0f || height <= 0f) return LeatherMarks(emptyList(), emptyList())
    val random = Random(SEED)
    val long = maxOf(width, height)
    val short = minOf(width, height)
    val patches = List(PATCHES) { index ->
        LeatherPatch(
            x = random.nextFloat() * width,
            y = random.nextFloat() * height,
            radius = short * 0.3f + random.nextFloat() * long * 0.15f,
            strength = 0.4f + random.nextFloat() * 0.6f,
            light = index % 2 == 0,
        )
    }
    // A jittered grid covers the hide evenly; very large pieces get a coarser grain instead of more work.
    val spacing = maxOf(PEBBLE_SPACING, sqrt(width * height / MAX_PEBBLES))
    val columns = ceil(width / spacing).toInt()
    val rows = ceil(height / spacing).toInt()
    val pebbles = List(columns * rows) { index ->
        val column = index % columns
        val row = index / columns
        LeatherPebble(
            x = (column + random.nextFloat()) * spacing,
            y = (row + random.nextFloat()) * spacing,
            radiusX = spacing * (0.35f + random.nextFloat() * 0.35f),
            radiusY = spacing * (0.3f + random.nextFloat() * 0.25f),
            turn = (random.nextFloat() - 0.5f) * 60f,
        )
    }
    return LeatherMarks(patches, pebbles)
}

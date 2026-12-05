package com.bernardo.whitelabel.sample.dnd.bestiary.domain

/** Every challenge rating that exists in 5e, in ascending order. */
val ChallengeRatings: List<Double> = listOf(0.0, 0.125, 0.25, 0.5) + (1..30).map { it.toDouble() }

/** Challenge rating as players write it: `0`, `1/8`, `1/4`, `1/2`, `1`, `30`. */
fun formatChallengeRating(value: Double): String = when (value) {
    0.125 -> "1/8"
    0.25 -> "1/4"
    0.5 -> "1/2"
    else -> if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
}

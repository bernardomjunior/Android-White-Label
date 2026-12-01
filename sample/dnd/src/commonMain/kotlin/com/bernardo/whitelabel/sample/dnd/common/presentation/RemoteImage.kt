package com.bernardo.whitelabel.sample.dnd.common.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage

/**
 * A round avatar: the [fallback] (a monogram) is always drawn, and the picture at [imageUrl]
 * covers it once loaded. A missing or failed picture just leaves the fallback.
 */
@Composable
internal fun AvatarImage(
    imageUrl: String?,
    fallback: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.size(40.dp).clip(CircleShape), contentAlignment = Alignment.Center) {
        fallback()
        if (imageUrl != null) {
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(40.dp),
            )
        }
    }
}

/**
 * A large picture on a tonal card. Takes no space when [imageUrl] is null or the picture fails to
 * load, so a monster without a picture simply has no header.
 */
@Composable
internal fun HeroImage(
    imageUrl: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    if (imageUrl == null) return
    var failed by remember(imageUrl) { mutableStateOf(false) }
    if (failed) return
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        AsyncImage(
            model = imageUrl,
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            onError = { failed = true },
            modifier = Modifier.size(width = 320.dp, height = 240.dp),
        )
    }
}

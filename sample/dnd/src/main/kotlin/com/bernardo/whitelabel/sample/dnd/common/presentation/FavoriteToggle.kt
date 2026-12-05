package com.bernardo.whitelabel.sample.dnd.common.presentation

import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.favorite_add
import com.bernardo.whitelabel.sample.dnd.generated.resources.favorite_remove
import com.bernardo.whitelabel.sample.dnd.generated.resources.ic_star
import com.bernardo.whitelabel.sample.dnd.generated.resources.ic_star_border
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** A star that adds or removes a favorite: filled when [isFavorite]. */
@Composable
internal fun FavoriteToggle(
    isFavorite: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconToggleButton(checked = isFavorite, onCheckedChange = { onToggle() }, modifier = modifier) {
        Icon(
            painter = painterResource(if (isFavorite) Res.drawable.ic_star else Res.drawable.ic_star_border),
            contentDescription = stringResource(if (isFavorite) Res.string.favorite_remove else Res.string.favorite_add),
        )
    }
}

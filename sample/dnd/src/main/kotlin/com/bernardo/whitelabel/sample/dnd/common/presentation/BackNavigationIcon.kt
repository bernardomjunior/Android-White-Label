package com.bernardo.whitelabel.sample.dnd.common.presentation

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.action_back
import com.bernardo.whitelabel.sample.dnd.generated.resources.ic_arrow_back
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Back arrow for a top bar, shown only when [onBack] is non-null (detail shown alone on compact windows). */
@Composable
internal fun BackNavigationIcon(onBack: (() -> Unit)?) {
    if (onBack == null) return
    IconButton(onClick = onBack) {
        Icon(painterResource(Res.drawable.ic_arrow_back), contentDescription = stringResource(Res.string.action_back))
    }
}

package com.bernardo.whitelabel.core.font

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.bernardo.whitelabel.core.font.generated.resources.Res
import com.bernardo.whitelabel.core.font.generated.resources.alegreya
import com.bernardo.whitelabel.core.font.generated.resources.alegreya_italic
import com.bernardo.whitelabel.core.font.generated.resources.alegreya_sans_bold
import com.bernardo.whitelabel.core.font.generated.resources.alegreya_sans_medium
import com.bernardo.whitelabel.core.font.generated.resources.alegreya_sans_regular
import com.bernardo.whitelabel.core.font.generated.resources.alegreya_sc_bold
import com.bernardo.whitelabel.core.font.generated.resources.alegreya_sc_medium
import com.bernardo.whitelabel.core.font.generated.resources.alegreya_sc_regular
import com.bernardo.whitelabel.core.ui.theme.BrandFonts
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.FontResource

/**
 * The fonts of the sample brand (`SampleBrand` in `:core:brand`), an old rulebook look: small
 * capitals for titles, a calligraphic serif for text and its sans companion for the interface.
 * All are from the Alegreya family (SIL Open Font License, see `core/font/licenses/fonts/`). A
 * fork replaces this and the files in `composeResources/font/`.
 */
@Composable
fun sampleBrandFonts(): BrandFonts = BrandFonts(
    heading = FontFamily(
        Font(Res.font.alegreya_sc_regular, FontWeight.Normal),
        Font(Res.font.alegreya_sc_medium, FontWeight.Medium),
        Font(Res.font.alegreya_sc_bold, FontWeight.Bold),
    ),
    body = FontFamily(
        variableFont(Res.font.alegreya, FontWeight.Normal),
        variableFont(Res.font.alegreya, FontWeight.Medium),
        variableFont(Res.font.alegreya, FontWeight.SemiBold),
        variableFont(Res.font.alegreya, FontWeight.Bold),
        variableFont(Res.font.alegreya_italic, FontWeight.Normal, FontStyle.Italic),
        variableFont(Res.font.alegreya_italic, FontWeight.Bold, FontStyle.Italic),
    ),
    label = FontFamily(
        Font(Res.font.alegreya_sans_regular, FontWeight.Normal),
        Font(Res.font.alegreya_sans_medium, FontWeight.Medium),
        Font(Res.font.alegreya_sans_bold, FontWeight.Bold),
    ),
)

/** One weight of a variable font file, which holds every weight along its `wght` axis. */
@Composable
private fun variableFont(
    resource: FontResource,
    weight: FontWeight,
    style: FontStyle = FontStyle.Normal,
) = Font(
    resource = resource,
    weight = weight,
    style = style,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

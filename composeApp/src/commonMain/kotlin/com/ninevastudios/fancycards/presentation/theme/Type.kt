package com.ninevastudios.fancycards.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import fancycards.composeapp.generated.resources.Res
import fancycards.composeapp.generated.resources.open_sans_bold
import fancycards.composeapp.generated.resources.open_sans_bold_italic
import fancycards.composeapp.generated.resources.open_sans_extra_bold
import fancycards.composeapp.generated.resources.open_sans_extra_bold_italic
import fancycards.composeapp.generated.resources.open_sans_light
import fancycards.composeapp.generated.resources.open_sans_light_italic
import fancycards.composeapp.generated.resources.open_sans_medium
import fancycards.composeapp.generated.resources.open_sans_medium_italic
import fancycards.composeapp.generated.resources.open_sans_normal
import fancycards.composeapp.generated.resources.open_sans_normal_italic
import fancycards.composeapp.generated.resources.open_sans_semi_bold
import fancycards.composeapp.generated.resources.open_sans_semi_bold_italic
import org.jetbrains.compose.resources.Font

private val baseline = Typography()

val AppTypography
    @Composable
    get() = Typography().let {
        val openSansFamily = FontFamily(
            Font(
                resource = Res.font.open_sans_normal,
                weight = FontWeight.Normal,
                style = FontStyle.Normal
            ),
            Font(
                resource = Res.font.open_sans_normal_italic,
                weight = FontWeight.Normal,
                style = FontStyle.Italic
            ),
            Font(
                resource = Res.font.open_sans_bold,
                weight = FontWeight.Bold,
                style = FontStyle.Normal
            ),
            Font(
                resource = Res.font.open_sans_bold_italic,
                weight = FontWeight.Bold,
                style = FontStyle.Italic
            ),
            Font(
                resource = Res.font.open_sans_extra_bold,
                weight = FontWeight.ExtraBold,
                style = FontStyle.Normal
            ),
            Font(
                resource = Res.font.open_sans_extra_bold_italic,
                weight = FontWeight.ExtraBold,
                style = FontStyle.Italic
            ),
            Font(
                resource = Res.font.open_sans_light,
                weight = FontWeight.Light,
                style = FontStyle.Normal
            ),
            Font(
                resource = Res.font.open_sans_light_italic,
                weight = FontWeight.Light,
                style = FontStyle.Italic
            ),
            Font(
                resource = Res.font.open_sans_medium,
                weight = FontWeight.Medium,
                style = FontStyle.Normal
            ),
            Font(
                resource = Res.font.open_sans_medium_italic,
                weight = FontWeight.Medium,
                style = FontStyle.Italic
            ),
            Font(
                resource = Res.font.open_sans_semi_bold,
                weight = FontWeight.SemiBold,
                style = FontStyle.Normal
            ),
            Font(
                resource = Res.font.open_sans_semi_bold_italic,
                weight = FontWeight.SemiBold,
                style = FontStyle.Italic
            ),
        )
        it.copy(
            displayLarge = baseline.displayLarge.copy(fontFamily = openSansFamily),
            displayMedium = baseline.displayMedium.copy(fontFamily = openSansFamily),
            displaySmall = baseline.displaySmall.copy(fontFamily = openSansFamily),
            headlineLarge = baseline.headlineLarge.copy(fontFamily = openSansFamily),
            headlineMedium = baseline.headlineMedium.copy(fontFamily = openSansFamily),
            headlineSmall = baseline.headlineSmall.copy(fontFamily = openSansFamily),
            titleLarge = baseline.titleLarge.copy(fontFamily = openSansFamily),
            titleMedium = baseline.titleMedium.copy(fontFamily = openSansFamily),
            titleSmall = baseline.titleSmall.copy(fontFamily = openSansFamily),
            bodyLarge = baseline.bodyLarge.copy(fontFamily = openSansFamily),
            bodyMedium = baseline.bodyMedium.copy(fontFamily = openSansFamily),
            bodySmall = baseline.bodySmall.copy(fontFamily = openSansFamily),
            labelLarge = baseline.labelLarge.copy(fontFamily = openSansFamily),
            labelMedium = baseline.labelMedium.copy(fontFamily = openSansFamily),
            labelSmall = baseline.labelSmall.copy(fontFamily = openSansFamily),
        )
    }

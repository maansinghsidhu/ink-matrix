package com.northfield.inkmatrix.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

val SwatchPaperLight = Color(0xFFF9F8FC)
val SwatchPaperLowLight = Color(0xFFF3F0FA)
val SwatchPaperMidLight = Color(0xFFECE7F6)
val SwatchPaperHighLight = Color(0xFFE3DCF2)
val PlastisolInkLight = Color(0xFF16151D)
val MutedInkLight = Color(0xFF4A455C)

val PantoneVioletLight = Color(0xFF5B3CC4)
val PantoneVioletContainerLight = Color(0xFFE7E0FF)
val PantoneVioletOnContainerLight = Color(0xFF220E6B)

val CrimsonPressLight = Color(0xFFB81D2B)
val CoralSwatchAccent = Color(0xFFF2545B)
val DischargeTealLight = Color(0xFF0F6B5C)
val DischargeTealContainerLight = Color(0xFFCFF5EC)
val DischargeTealOnContainerLight = Color(0xFF05332B)

val SwatchOutlineLight = Color(0xFF6F6985)
val SwatchOutlineVariantLight = Color(0xFFCFC8E2)

val ExposureDark = Color(0xFF16151D)
val ExposureLowDark = Color(0xFF1D1B26)
val ExposureMidDark = Color(0xFF252230)
val ExposureHighDark = Color(0xFF2F2B3D)
val RagPaperDarkText = Color(0xFFF4F2FA)
val MutedInkDark = Color(0xFFC7C1D9)

val PantoneVioletDark = Color(0xFFB8A6FF)
val OnPantoneVioletDark = Color(0xFF1E0B5C)
val PantoneVioletContainerDark = Color(0xFF5B3CC4)

val CoralPressDark = Color(0xFFFF7A80)
val OnCoralPressDark = Color(0xFF16151D)
val CoralContainerDark = Color(0xFF7B1722)
val OnCoralContainerDark = Color(0xFFFFDAD9)

val DischargeTealDark = Color(0xFF5CE0C8)
val OnDischargeTealDark = Color(0xFF05332B)
val DischargeContainerDark = Color(0xFF0D4E43)
val OnDischargeContainerDark = Color(0xFFCFF5EC)

val SwatchOutlineDark = Color(0xFF928BA8)
val SwatchOutlineVariantDark = Color(0xFF3D384F)

val InkMatrixLightColorScheme =
    lightColorScheme(
        primary = PantoneVioletLight,
        onPrimary = Color.White,
        primaryContainer = PantoneVioletContainerLight,
        onPrimaryContainer = PantoneVioletOnContainerLight,
        secondary = CrimsonPressLight,
        onSecondary = Color.White,
        secondaryContainer = CoralSwatchAccent,
        onSecondaryContainer = PlastisolInkLight,
        tertiary = DischargeTealLight,
        onTertiary = Color.White,
        tertiaryContainer = DischargeTealContainerLight,
        onTertiaryContainer = DischargeTealOnContainerLight,
        background = SwatchPaperLight,
        onBackground = PlastisolInkLight,
        surface = SwatchPaperLight,
        onSurface = PlastisolInkLight,
        surfaceVariant = SwatchPaperMidLight,
        onSurfaceVariant = MutedInkLight,
        surfaceContainerLow = SwatchPaperLowLight,
        surfaceContainer = SwatchPaperMidLight,
        surfaceContainerHigh = SwatchPaperHighLight,
        outline = SwatchOutlineLight,
        outlineVariant = SwatchOutlineVariantLight,
        error = CrimsonPressLight,
        onError = Color.White,
    )

val InkMatrixDarkColorScheme =
    darkColorScheme(
        primary = PantoneVioletDark,
        onPrimary = OnPantoneVioletDark,
        primaryContainer = PantoneVioletContainerDark,
        onPrimaryContainer = Color.White,
        secondary = CoralPressDark,
        onSecondary = OnCoralPressDark,
        secondaryContainer = CoralContainerDark,
        onSecondaryContainer = OnCoralContainerDark,
        tertiary = DischargeTealDark,
        onTertiary = OnDischargeTealDark,
        tertiaryContainer = DischargeContainerDark,
        onTertiaryContainer = OnDischargeContainerDark,
        background = ExposureDark,
        onBackground = RagPaperDarkText,
        surface = ExposureDark,
        onSurface = RagPaperDarkText,
        surfaceVariant = ExposureMidDark,
        onSurfaceVariant = MutedInkDark,
        surfaceContainerLow = ExposureLowDark,
        surfaceContainer = ExposureMidDark,
        surfaceContainerHigh = ExposureHighDark,
        outline = SwatchOutlineDark,
        outlineVariant = SwatchOutlineVariantDark,
        error = CoralPressDark,
        onError = OnCoralPressDark,
    )

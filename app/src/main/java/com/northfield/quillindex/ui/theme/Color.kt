package com.northfield.quillindex.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

val ArchivalVellum = Color(0xFFF7F3E9)
val ArchivalFolioLowest = Color(0xFFFFFDF8)
val ArchivalPaperLow = Color(0xFFF1ECE0)
val ArchivalLedgerRow = Color(0xFFEAE3D3)
val ArchivalSurfaceHigh = Color(0xFFE2DAC7)
val ArchivalInkDark = Color(0xFF1E1916)
val ArchivalInkMuted = Color(0xFF534A42)

val IronGallBurgundy = Color(0xFF881337)
val IronGallContainer = Color(0xFFF8DCE3)
val IronGallOnContainer = Color(0xFF5C0A24)

val ArchivalCobalt = Color(0xFF1D4ED8)
val ArchivalCobaltContainer = Color(0xFFDCE6FC)
val ArchivalCobaltOnContainer = Color(0xFF13318A)

val AgedBrass = Color(0xFF6D4C1D)
val AgedBrassContainer = Color(0xFFF3E5CE)
val AgedBrassOnContainer = Color(0xFF3E2A0B)

val LightOutline = Color(0xFF6D6257)
val LightOutlineVariant = Color(0xFFD2C8B6)
val LightError = Color(0xFFB42318)

val WalnutArchive = Color(0xFF161412)
val WalnutLowest = Color(0xFF110F0D)
val WalnutLow = Color(0xFF1F1B18)
val WalnutContainer = Color(0xFF27221E)
val WalnutHigh = Color(0xFF312B26)
val WalnutInkLight = Color(0xFFF3EDE2)
val WalnutInkMuted = Color(0xFFC9BEB0)

val DarkCarmine = Color(0xFFF48CA8)
val DarkCarmineOn = Color(0xFF49041B)
val DarkCarmineContainer = Color(0xFF6B102E)
val DarkCarmineOnContainer = Color(0xFFFFDCE5)

val DarkSkyCobalt = Color(0xFF93B4FD)
val DarkSkyOn = Color(0xFF0A256E)
val DarkSkyContainer = Color(0xFF1A3A8F)
val DarkSkyOnContainer = Color(0xFFE0EAFF)

val DarkWarmGilt = Color(0xFFDFB87C)
val DarkWarmGiltOn = Color(0xFF362409)
val DarkWarmGiltContainer = Color(0xFF523914)
val DarkWarmGiltOnContainer = Color(0xFFF7E8CF)

val DarkOutline = Color(0xFF9A8F82)
val DarkOutlineVariant = Color(0xFF443C35)
val DarkError = Color(0xFFF89098)
val DarkOnError = Color(0xFF4F070E)

val QuillLightColorScheme = lightColorScheme(
    primary = IronGallBurgundy,
    onPrimary = Color.White,
    primaryContainer = IronGallContainer,
    onPrimaryContainer = IronGallOnContainer,
    secondary = ArchivalCobalt,
    onSecondary = Color.White,
    secondaryContainer = ArchivalCobaltContainer,
    onSecondaryContainer = ArchivalCobaltOnContainer,
    tertiary = AgedBrass,
    onTertiary = Color.White,
    tertiaryContainer = AgedBrassContainer,
    onTertiaryContainer = AgedBrassOnContainer,
    background = ArchivalVellum,
    onBackground = ArchivalInkDark,
    surface = ArchivalVellum,
    onSurface = ArchivalInkDark,
    surfaceVariant = ArchivalLedgerRow,
    onSurfaceVariant = ArchivalInkMuted,
    surfaceContainerLowest = ArchivalFolioLowest,
    surfaceContainerLow = ArchivalPaperLow,
    surfaceContainer = ArchivalLedgerRow,
    surfaceContainerHigh = ArchivalSurfaceHigh,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = LightError,
    onError = Color.White,
)

val QuillDarkColorScheme = darkColorScheme(
    primary = DarkCarmine,
    onPrimary = DarkCarmineOn,
    primaryContainer = DarkCarmineContainer,
    onPrimaryContainer = DarkCarmineOnContainer,
    secondary = DarkSkyCobalt,
    onSecondary = DarkSkyOn,
    secondaryContainer = DarkSkyContainer,
    onSecondaryContainer = DarkSkyOnContainer,
    tertiary = DarkWarmGilt,
    onTertiary = DarkWarmGiltOn,
    tertiaryContainer = DarkWarmGiltContainer,
    onTertiaryContainer = DarkWarmGiltOnContainer,
    background = WalnutArchive,
    onBackground = WalnutInkLight,
    surface = WalnutArchive,
    onSurface = WalnutInkLight,
    surfaceVariant = WalnutContainer,
    onSurfaceVariant = WalnutInkMuted,
    surfaceContainerLowest = WalnutLowest,
    surfaceContainerLow = WalnutLow,
    surfaceContainer = WalnutContainer,
    surfaceContainerHigh = WalnutHigh,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = DarkError,
    onError = DarkOnError,
)

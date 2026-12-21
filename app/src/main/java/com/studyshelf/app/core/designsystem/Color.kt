package com.studyshelf.app.core.designsystem

import androidx.compose.ui.graphics.Color

object StudyShelfPalette {
    val BlushBackground = Color(0xFFFDF1F5)
    val SurfaceWhite = Color(0xFFFFFFFF)
    val SurfaceSoft = Color(0xFFFFF8FA)
    val TimerCardPink = Color(0xFFF8C9DC)
    val TimerRingTrack = Color(0xFFFDF4F7)
    val DonutTrackEmpty = Color(0xFFEBDAE1)
    val BorderSoft = Color(0xFFF0DCE4)

    val BerryPrimary = Color(0xFF9E2A5B)
    val BerryDark = Color(0xFF7D1E46)
    val RoseAccent = Color(0xFFC84B7B)
    val PendingBadge = Color(0xFFC9447A)

    val InkPrimary = Color(0xFF2E1A24)
    val InkSecondary = Color(0xFF7A5E6A)
    val InkMuted = Color(0xFFA08692)

    val SuccessGreen = Color(0xFF1B7F4B)
    val SuccessBg = Color(0xFFE4F6EC)
    val ErrorRose = Color(0xFFC43D6E)
    val ErrorBg = Color(0xFFFDE6EE)
}

data class SubjectPaletteOption(
    val id: String,
    val label: String,
    val cardColorHex: Long,
    val accentColorHex: Long,
) {
    val cardColor: Color get() = Color(cardColorHex)
    val accentColor: Color get() = Color(accentColorHex)
}

val DefaultSubjectPalette: List<SubjectPaletteOption> = listOf(
    SubjectPaletteOption(
        id = "lavender",
        label = "Lavanda",
        cardColorHex = 0xFFECE5F8,
        accentColorHex = 0xFF7A63C9,
    ),
    SubjectPaletteOption(
        id = "lilac",
        label = "Lilás",
        cardColorHex = 0xFFE7D5F7,
        accentColorHex = 0xFF9858C8,
    ),
    SubjectPaletteOption(
        id = "peach",
        label = "Pêssego",
        cardColorHex = 0xFFF8DDD5,
        accentColorHex = 0xFFD97254,
    ),
    SubjectPaletteOption(
        id = "mint",
        label = "Menta",
        cardColorHex = 0xFFDEF3EA,
        accentColorHex = 0xFF2D9B70,
    ),
    SubjectPaletteOption(
        id = "sky",
        label = "Azul Céu",
        cardColorHex = 0xFFE0EEFA,
        accentColorHex = 0xFF4483C4,
    ),
    SubjectPaletteOption(
        id = "rose",
        label = "Rosa Chá",
        cardColorHex = 0xFFF9DCE7,
        accentColorHex = 0xFFC84B7B,
    ),
    SubjectPaletteOption(
        id = "butter",
        label = "Amarelo Suave",
        cardColorHex = 0xFFFAF0D4,
        accentColorHex = 0xFFC2902B,
    ),
    SubjectPaletteOption(
        id = "sage",
        label = "Sálvia",
        cardColorHex = 0xFFE8F1DD,
        accentColorHex = 0xFF6B9242,
    ),
)

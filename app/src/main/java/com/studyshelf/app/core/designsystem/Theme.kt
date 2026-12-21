package com.studyshelf.app.core.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val StudyShelfColorScheme = lightColorScheme(
    primary = StudyShelfPalette.BerryPrimary,
    onPrimary = StudyShelfPalette.SurfaceWhite,
    primaryContainer = StudyShelfPalette.TimerCardPink,
    onPrimaryContainer = StudyShelfPalette.InkPrimary,
    secondary = StudyShelfPalette.RoseAccent,
    onSecondary = StudyShelfPalette.SurfaceWhite,
    secondaryContainer = StudyShelfPalette.SurfaceSoft,
    onSecondaryContainer = StudyShelfPalette.InkPrimary,
    background = StudyShelfPalette.BlushBackground,
    onBackground = StudyShelfPalette.InkPrimary,
    surface = StudyShelfPalette.SurfaceWhite,
    onSurface = StudyShelfPalette.InkPrimary,
    surfaceVariant = StudyShelfPalette.SurfaceSoft,
    onSurfaceVariant = StudyShelfPalette.InkSecondary,
    outline = StudyShelfPalette.BorderSoft,
    error = StudyShelfPalette.ErrorRose,
    onError = StudyShelfPalette.SurfaceWhite,
)

private val StudyShelfShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun StudyShelfTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = StudyShelfColorScheme,
        typography = StudyShelfTypography,
        shapes = StudyShelfShapes,
        content = content,
    )
}

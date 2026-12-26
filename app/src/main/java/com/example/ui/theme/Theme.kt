package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val RoyalLudoColorScheme = lightColorScheme(
    primary = WalnutMedium,
    onPrimary = CardCream,
    primaryContainer = ParchmentWarm,
    onPrimaryContainer = WalnutDark,
    secondary = BrassGold,
    onSecondary = WalnutDark,
    secondaryContainer = LudoYellowSoft,
    onSecondaryContainer = InkEspresso,
    tertiary = LudoRed,
    onTertiary = Color.White,
    tertiaryContainer = LudoRedSoft,
    onTertiaryContainer = LudoRedDeep,
    background = ParchmentBg,
    onBackground = InkEspresso,
    surface = CardCream,
    onSurface = InkEspresso,
    surfaceVariant = ParchmentWarm,
    onSurfaceVariant = InkMuted,
    outline = CardBorder,
    outlineVariant = Color(0xFFEFE3CE),
    error = ErrorCrimson,
    onError = Color.White,
)

val RoyalLudoShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun RoyalLudoTheme(
    content: @Composable () -> Unit,
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = true
                controller.isAppearanceLightNavigationBars = true
            }
        }
    }

    MaterialTheme(
        colorScheme = RoyalLudoColorScheme,
        typography = RoyalLudoTypography,
        shapes = RoyalLudoShapes,
        content = content,
    )
}

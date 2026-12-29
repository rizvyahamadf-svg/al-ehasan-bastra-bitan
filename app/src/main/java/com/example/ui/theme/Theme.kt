package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class SemanticColors(
    val salePositive: Color,
    val saleContainer: Color,
    val expenseNegative: Color,
    val expenseContainer: Color,
    val goldAccent: Color,
    val goldContainer: Color,
    val onGoldContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val exchange: Color,
    val exchangeContainer: Color,
    val onExchangeContainer: Color,
    val subtleBorder: Color,
)

private val LightSemanticColors = SemanticColors(
    salePositive = EmeraldPrimary,
    saleContainer = EmeraldContainer,
    expenseNegative = RubyExpense,
    expenseContainer = RubyContainer,
    goldAccent = GoldAccent,
    goldContainer = GoldSoft,
    onGoldContainer = OnGoldContainer,
    warning = AmberWarning,
    warningContainer = AmberContainer,
    onWarningContainer = OnAmberContainer,
    exchange = IndigoExchange,
    exchangeContainer = IndigoExchangeContainer,
    onExchangeContainer = OnIndigoExchangeContainer,
    subtleBorder = HairlineOutline,
)

private val DarkSemanticColors = SemanticColors(
    salePositive = DarkEmeraldPrimary,
    saleContainer = DarkEmeraldContainer,
    expenseNegative = DarkRubyExpense,
    expenseContainer = DarkRubyContainer,
    goldAccent = DarkGoldAccent,
    goldContainer = DarkGoldContainer,
    onGoldContainer = DarkGoldAccent,
    warning = Color(0xFFFBBF24),
    warningContainer = Color(0xFF473006),
    onWarningContainer = Color(0xFFFDE68A),
    exchange = DarkIndigoExchange,
    exchangeContainer = DarkIndigoExchangeContainer,
    onExchangeContainer = Color(0xFFE0E7FF),
    subtleBorder = DarkOutline,
)

val LocalSemanticColors = staticCompositionLocalOf { LightSemanticColors }

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = GoldAccent,
    onSecondary = Color.White,
    secondaryContainer = GoldSoft,
    onSecondaryContainer = OnGoldContainer,
    tertiary = EmeraldBright,
    onTertiary = Color.White,
    error = RubyExpense,
    onError = Color.White,
    errorContainer = RubyContainer,
    onErrorContainer = OnRubyContainer,
    background = IvoryBackground,
    onBackground = InkPrimary,
    surface = IvorySurface,
    onSurface = InkPrimary,
    surfaceVariant = IvorySurfaceVariant,
    onSurfaceVariant = InkSecondary,
    outline = HairlineOutline,
    outlineVariant = Color(0xFFE7E2D8),
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkEmeraldPrimary,
    onPrimary = DarkOnEmerald,
    primaryContainer = DarkEmeraldContainer,
    onPrimaryContainer = DarkInkPrimary,
    secondary = DarkGoldAccent,
    onSecondary = Color(0xFF312202),
    secondaryContainer = DarkGoldContainer,
    onSecondaryContainer = DarkGoldAccent,
    tertiary = EmeraldBright,
    onTertiary = Color.White,
    error = DarkRubyExpense,
    onError = Color(0xFF3F0606),
    errorContainer = DarkRubyContainer,
    onErrorContainer = Color(0xFFFECACA),
    background = DarkBackground,
    onBackground = DarkInkPrimary,
    surface = DarkSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkSecondary,
    outline = DarkOutline,
    outlineVariant = Color(0xFF283732),
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun AlEhasanTheme(
    isBengali: Boolean = true,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors
    val typography = buildAppTypography(isBengali)

    CompositionLocalProvider(LocalSemanticColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = AppShapes,
            content = content,
        )
    }
}

package norbertfila.com.ui.theme

import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val CalculatorColors =
    lightColorScheme(
        primary = CalculatorOrange,
        onPrimary = Color.White,
        background = Color.White,
        surface = Color.White,
        onSurface = CalculatorInk,
        onSurfaceVariant = Color(0xFF5C5C5C),
        surfaceContainer = Color(0xFFF5F5F5),
        outlineVariant = Color(0xFFE5E5E5),
    )

@Composable
fun SimpleCalculatorTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalOverscrollFactory provides null,
    ) {
        MaterialTheme(colorScheme = CalculatorColors, typography = Typography, content = content)
    }
}

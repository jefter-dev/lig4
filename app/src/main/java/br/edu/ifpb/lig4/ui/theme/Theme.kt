package br.edu.ifpb.lig4.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Lig4ColorScheme = darkColorScheme(
    primary = HumanRedPrimary,
    secondary = CpuBluePrimary,
    tertiary = VictoryGold,
    background = DeepBackground,
    surface = SurfaceSlate,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFFF8FAFC),
    onSurface = Color(0xFFF1F5F9)
)

@Composable
fun Lig4Theme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Lig4ColorScheme,
        content = content
    )
}

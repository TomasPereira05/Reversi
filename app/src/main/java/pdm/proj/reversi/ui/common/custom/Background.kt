package pdm.proj.reversi.ui.common.custom

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import pdm.proj.reversi.ui.settings.ThemeManager


@Composable
fun Background(): Modifier {
    val isDarkTheme = when (ThemeManager.selectedTheme) {
        "Dark" -> true
        "Light" -> false
        else -> isSystemInDarkTheme()
    }
    val backgroundColor = if (isDarkTheme) Color.DarkGray else Color.White
    return Modifier.background(backgroundColor)
}
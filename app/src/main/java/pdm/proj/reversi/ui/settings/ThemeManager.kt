package pdm.proj.reversi.ui.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object ThemeManager {
    var selectedTheme by mutableStateOf("Automatic")
}
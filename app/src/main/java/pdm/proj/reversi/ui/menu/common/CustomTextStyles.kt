package pdm.proj.reversi.ui.menu.common

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object CustomTextStyles {
    val Title = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 80.sp,
        letterSpacing = 0.5.sp,
        shadow = Shadow(
            color = Color.Gray,
            offset = Offset(8f, 8f),
            blurRadius = 16f
        )
    )
    val Button = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 24.sp,
    )
}
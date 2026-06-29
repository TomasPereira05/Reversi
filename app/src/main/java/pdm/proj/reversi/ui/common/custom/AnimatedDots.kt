package pdm.proj.reversi.ui.common.custom

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AnimatedDots() {
    var dotCount by remember { mutableStateOf(1) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        scope.launch {
            while (true) {
                dotCount = (dotCount % 3) + 1
                delay(500)
            }
        }
    }

    Row() {
        repeat(3) { index ->
            AnimatedVisibility(visible = index < dotCount) {
                Text(text = ".", fontSize = 18.sp, color = Color.Black)
            }
        }
    }
}
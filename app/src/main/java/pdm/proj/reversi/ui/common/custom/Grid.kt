package pdm.proj.reversi.ui.common.custom

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/*
Custom 2x2 grid that represents the Reversi board in the beginningScreen.
 */

@Composable
fun Grid() {
    val colors = listOf(Color.Black, Color.White, Color.White, Color.Black)
    var colorIndex = 0

    Column(
        modifier = Modifier
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        for (i in 0 until 2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                for (j in 0 until 2) {
                    Box(
                        modifier = Modifier
                            .size(75.dp)
                            .background(Color(0xFF006400))
                            .border(2.dp, Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(75.dp)
                                .background(Color(0xFF006400), shape = RoundedCornerShape(12.dp))
                                .border(2.dp, Color.Black),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(65.dp)
                                    .background(colors[colorIndex], shape = CircleShape)
                            )
                            colorIndex++
                        }
                    }
                }
            }
        }
    }
}
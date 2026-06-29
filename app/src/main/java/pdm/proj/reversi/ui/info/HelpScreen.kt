package pdm.proj.reversi.ui.info

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HelpScreen(onClose: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onClose,
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = Color.Black
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "How to play Reversi",
                fontSize = 18.sp,
                fontWeight = FontWeight.Normal,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            Spacer(modifier = Modifier.weight(1f))
        }

        Text(
            text = "Rules:",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
        )
        Text(
            text = """
                1. Each Reversi piece has two sides, black and white.
                2. Each player is assigned either a black or white color.
                3. Players take turns placing their pieces on an empty tile, which would outflank one or more of the opponent's pieces. Outflanking means that you have to surround your opponent's pieces horizontally, vertically, or diagonally with two pieces of your color on both sides.
                4. Once the opponent's pieces are surrounded, they will be flipped and have the same color as your own pieces.
                5. You can continue taking turns if the opponent doesn't have any available turns.
                6. The game ends when both players don't have any legal moves.
            """.trimIndent(),
            style = MaterialTheme.typography.bodyMedium,
            lineHeight = 22.sp,
            modifier = Modifier.padding(vertical = 8.dp),
        )

        Text(
            text = "Goal:",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
        )
        Text(
            text = "The player with the most pieces of their color on the board wins.",
            style = MaterialTheme.typography.bodyMedium,
            lineHeight = 22.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )
    }
}

@Composable
@Preview
fun HelpScreenPreview() {
    HelpScreen {}
}

package pdm.proj.reversi.ui.game

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import pdm.proj.reversi.domain.game.Player
import pdm.proj.reversi.ui.common.custom.Pieces

@Composable
fun Cell(
    modifier: Modifier = Modifier.size(CELL_DIM),
    player: Player?,
    isPlayable: Boolean = false,
    onClick: () -> Unit = {}
) {

    val alpha by animateFloatAsState(
        targetValue = if (isPlayable && player == null) 0.4f else 1f,
        label = ""
    )

    Box(
        modifier = modifier
            .clickable(onClick = onClick)
            .background(Color.Transparent)
            .border(1.dp, Color.Black)
            .graphicsLayer(alpha = alpha),
        contentAlignment = Alignment.Center
    ) {
        if (player != null) {
            Pieces(player)
        } else if (isPlayable) {
            Canvas(
                modifier = Modifier
                    .size(CELL_DIM / 2)
                    .graphicsLayer(alpha = 0.5f)
            ) {
                drawCircle(
                    color = Color.Green,
                    radius = size.minDimension / 2
                )
            }
        }
    }
}

@Composable
@Preview
fun CellPreview() {
    Cell(player = Player.X)
}

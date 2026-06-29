package pdm.proj.reversi.ui.common.custom

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import pdm.proj.reversi.domain.game.Piece
import pdm.proj.reversi.domain.game.Player

@Composable
fun Pieces(player: Player?, pieceSize: Int = 35) {
    val color = when (player) {
        Piece.BLACK.player -> Color.Black
        Piece.WHITE.player -> Color.White
        else -> Color.Transparent
    }
    Box(
        modifier = Modifier
            .size(pieceSize.dp)
            .background(color, shape = CircleShape)
    )
}
package pdm.proj.reversi.ui.game

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import pdm.proj.reversi.TAG
import pdm.proj.reversi.domain.game.BOARD_SIZE
import pdm.proj.reversi.domain.game.Moves
import pdm.proj.reversi.domain.game.Position

val CELL_DIM = 40.dp
val BOARD_DIM = BOARD_SIZE * CELL_DIM // 400.dp

@Composable
fun BoardView(
    moves: Moves?,
    validMoves: List<Position>,
    onClick: (Position) -> Unit
) {
    Log.v(TAG, "BoardView: moves = $moves, validMoves = $validMoves")
    Box(
        modifier = Modifier
            .size(BOARD_DIM)
            .background(Color(0xFF006400))
            .border(2.dp, Color.Black)
    ) {
        Column {
            repeat(BOARD_SIZE) { row ->
                Row {
                    repeat(BOARD_SIZE) { col ->
                        val pos = Position(row, col)
                        Cell(
                            player = moves?.get(pos),
                            isPlayable = validMoves.contains(pos)
                        ) {
                            onClick(pos)
                        }
                    }
                }
            }
        }
    }
}
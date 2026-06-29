package pdm.proj.reversi.domain.game

const val BOARD_SIZE = 8
const val BOARD_CELLS = BOARD_SIZE * BOARD_SIZE

typealias Moves = Map<Position, Player>

sealed class Board(val moves: Moves) {
    open val hasWinner: Boolean get() = false
    open val winner: Player? get() = null
    open val score: Score get() = Score()
}

open class BoardRun(moves: Moves, val turn: Player) : Board(moves)
class BoardEnd(moves: Moves) : Board(moves)

fun Board.play(pos: Position): Board = when (this) {
    is BoardRun -> {
        require(pos.isValidMove(moves, turn)) { "Invalid move" }
        val newMoves = moves + (pos to turn)
        val newBoard = BoardRun(newMoves, turn.other) // Change turn

        val surroundedMoves = newBoard.getPiecesSurrounded(pos)

        val revertedMoves = if (surroundedMoves.isNotEmpty()) {
            newBoard.revertPieces(surroundedMoves)
        } else {
            newMoves
        }
        val revertedBoard = newBoard.copy(revertedMoves)

        when {
            newBoard.hasNoValidMoves(turn) -> BoardEnd(revertedMoves)
            newBoard.hasNoValidMoves(turn.other) -> BoardEnd(revertedMoves)
            newBoard.playerHasNoValidMoves(turn) -> revertedBoard.copy(turn = turn.other) // Skip turn
            else -> revertedBoard
        }
    }

    is BoardEnd -> error("Game is already over")
}

fun BoardRun.getValidMoves(player: Player): List<Position> {
    val validMoves = mutableListOf<Position>()
    for (row in 0 until BOARD_SIZE) {
        for (col in 0 until BOARD_SIZE) {
            val pos = Position(row, col)
            if (pos.isValidMove(moves, player)) {
                validMoves.add(pos)
            }
        }
    }
    return validMoves
}

// Initial board state
@Suppress("FunctionName")
fun Board(turn: Player): BoardRun {
    val initialMoves = mapOf(
        Position(3, 3) to Player.O,
        Position(3, 4) to Player.X,
        Position(4, 3) to Player.X,
        Position(4, 4) to Player.O
    )
    return BoardRun(initialMoves, turn)
}

private fun BoardRun.hasNoValidMoves(turn: Player) =
    getValidMoves(turn).isEmpty()

private fun BoardRun.playerHasNoValidMoves(player: Player) = getValidMoves(player).isEmpty()

private fun BoardRun.copy(moves: Moves? = null, turn: Player? = null) =
    BoardRun(moves ?: this.moves, turn ?: this.turn)
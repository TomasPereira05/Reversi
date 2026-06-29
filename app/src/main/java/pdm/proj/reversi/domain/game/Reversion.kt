package pdm.proj.reversi.domain.game

import pdm.proj.reversi.domain.game.Position.Companion.invoke


fun BoardRun.revertPieces(surroundedMoves: Moves): Moves {
    val pastPlayer =
        turn.other // The player that played the last move since the turn has already changed
    val updatedMoves = moves.toMutableMap()

    // Place the current player's move on the board
    surroundedMoves.forEach { (position, _) ->
        updatedMoves[position] = pastPlayer
    }

    return updatedMoves
}

fun BoardRun.getPiecesSurrounded(pos: Position): Moves {
    val currentPlayer =
        turn.other // The player that played the last move since the turn has already changed
    val piecesToRevert = mutableMapOf<Position, Player>()

    Direction.entries.forEach { direction ->
        piecesToRevert.putAll(findRevertiblePiecesInDirection(moves, pos, currentPlayer, direction))
    }

    return piecesToRevert
}

private fun findRevertiblePiecesInDirection(
    moves: Moves,
    pos: Position,
    currentPlayer: Player,
    direction: Direction
): Moves {
    val opponent = currentPlayer.other
    val positionsInLine = mutableListOf<Position>()
    var row = pos.row + direction.rowDelta
    var col = pos.col + direction.colDelta

    while (row in 0 until BOARD_SIZE && col in 0 until BOARD_SIZE) {
        val currentPos = Position(row, col)
        val piece = moves[currentPos]

        when (piece) {
            opponent -> positionsInLine.add(currentPos)
            currentPlayer -> return positionsInLine.associateWith { currentPlayer }
            else -> break
        }

        row += direction.rowDelta
        col += direction.colDelta
    }

    return emptyMap()
}

package pdm.proj.reversi.domain.game

import pdm.proj.reversi.domain.game.Position.Companion.invoke

@JvmInline
value class Position private constructor(private val index: Int) {
    val row: Int get() = index / BOARD_SIZE
    val col: Int get() = index % BOARD_SIZE

    companion object {
        // All allowed positions
        private val positions = List(BOARD_CELLS) { Position(it) }

        operator fun invoke(idx: Int): Position {
            require(idx in 0..<BOARD_CELLS) { "Invalid $idx position" }
            return positions[idx]
        }

        operator fun invoke(row: Int, col: Int): Position {
            require(row in 0 until BOARD_SIZE) { "Row $row invalid" }
            require(col in 0 until BOARD_SIZE) { "Col $col invalid" }
            return Position(row * BOARD_SIZE + col)
        }

        fun fromString(value: String): Position {
            val regex = """Position\(index=(\d+)\)""".toRegex()
            val matchResult = regex.matchEntire(value)
            val index = matchResult?.groups?.get(1)?.value?.toInt()
                ?: throw NumberFormatException("Invalid Position string: $value")
            return Position(index)
        }
    }

    fun isValidMove(moves: Moves, player: Player): Boolean {
        if (this.isOccupied(moves)) return false

        for (direction in Direction.entries) {
            if (anyCapturesInDirection(moves, player, direction)) {
                return true
            }
        }

        return false
    }

    private fun anyCapturesInDirection(
        moves: Moves,
        player: Player,
        direction: Direction
    ): Boolean {
        var row = this.row + direction.rowDelta
        var col = this.col + direction.colDelta
        var foundOpponent = false
        val opponent = player.other

        while (true) {
            val currentPos = try {
                Position(row, col) // Will throw if out of bounds
            } catch (e: IllegalArgumentException) {
                return false // Out of bounds, stop searching in this direction
            }

            val piece =
                moves[currentPos] ?: return false // Empty space, stop searching in this direction
            when (piece) {
                opponent -> foundOpponent = true // Found opponent piece, keep going
                player -> return foundOpponent // Found player's own piece after opponent(s), valid capture
                else -> return false // Empty space or invalid move, stop searching in this direction
            }

            row += direction.rowDelta
            col += direction.colDelta
        }
    }

    fun isOccupied(moves: Moves): Boolean = moves[this] != null
}
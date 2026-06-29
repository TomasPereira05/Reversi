package pdm.proj.reversi.domain.game

/**
 * Enum corresponding to directions for adjacent cells (8 possible directions: horizontal, vertical, diagonal)
 * @property rowDelta the change in the row index
 * @property colDelta the change in the column index
 */

enum class Direction(val rowDelta: Int, val colDelta: Int) {
    UP(-1, 0),
    DOWN(1, 0),
    LEFT(0, -1),
    RIGHT(0, 1),
    UP_LEFT(-1, -1),
    UP_RIGHT(-1, 1),
    DOWN_LEFT(1, -1),
    DOWN_RIGHT(1, 1);

    val opposite get() = entries.first { it.rowDelta == -rowDelta && it.colDelta == -colDelta }

    val isDiagonal get() = rowDelta != 0 && colDelta != 0
    val isVertical get() = rowDelta != 0
    val isHorizontal get() = colDelta != 0

}
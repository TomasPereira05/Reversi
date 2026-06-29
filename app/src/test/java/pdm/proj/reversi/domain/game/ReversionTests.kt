package pdm.proj.reversi.domain.game

import org.junit.Assert.*
import org.junit.Test

class ReversionTests {

    @Test
    fun `test revert pieces`() {
        val board = Board(Player.X)
        val newBoard = board.play(Position(2, 3)) as BoardRun
        assertEquals(Player.X, newBoard.moves[Position(3, 3)])
    }

    @Test
    fun `test get pieces surrounded logic`() {
        val moves: Moves = mapOf(
            Position(0, 0) to Player.X,
            Position(0, 1) to Player.O,
            Position(0, 2) to Player.O,
            Position(0, 3) to Player.X
        )
        val boardRun = BoardRun(moves = moves, turn = Player.O)
        val surrounded = boardRun.getPiecesSurrounded(Position(0, 3))
        assertTrue(surrounded.keys.containsAll(listOf(Position(0, 1), Position(0, 2))))
    }

    @Test
    fun `test revert pieces logic`() {
        val moves: Moves = mapOf(
            Position(0, 0) to Player.X,
            Position(0, 1) to Player.O,
            Position(0, 2) to Player.O,
            Position(0, 3) to Player.X
        )
        val boardRun = BoardRun(moves = moves, turn = Player.O)
        val surrounded = boardRun.getPiecesSurrounded(Position(0, 3))
        val updatedMoves = boardRun.revertPieces(surrounded)

        assertEquals(Player.X, updatedMoves[Position(0, 1)])
        assertEquals(Player.X, updatedMoves[Position(0, 2)])
    }
}
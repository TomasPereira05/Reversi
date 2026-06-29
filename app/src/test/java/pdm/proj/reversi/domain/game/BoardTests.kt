package pdm.proj.reversi.domain.game

import org.junit.Assert.*
import org.junit.Test

class BoardTests {

    @Test
    fun `test initial board setup`() {
        val board = Board(Player.X)
        assertEquals(Player.O, board.moves[Position(3, 3)])
        assertEquals(Player.X, board.moves[Position(3, 4)])
        assertEquals(Player.X, board.moves[Position(4, 3)])
        assertEquals(Player.O, board.moves[Position(4, 4)])
    }

    @Test
    fun `test valid move`() {
        val board = Board(Player.X)
        val newBoard = board.play(Position(2, 3)) as BoardRun
        assertEquals(Player.X, newBoard.moves[Position(2, 3)])
    }

    @Test(expected = IllegalArgumentException::class)
    fun `test invalid move`() {
        val board = Board(Player.X)
        board.play(Position(0, 0))
    }

    @Test
    fun `test get valid moves`() {
        val board = Board(Player.X)
        val validMoves = board.getValidMoves(board.turn)
        assertTrue("There should be valid moves available", validMoves.isNotEmpty())
    }

    @Test
    fun `test new moves after play`() {
        val board = Board(Player.X)
        val position = Position(2, 3)
        val newBoard = board.play(position) as BoardRun
        assertEquals("The new move should be added to the board", Player.X, newBoard.moves[position])
    }

    @Test(expected = IllegalStateException::class)
    fun `test play on BoardEnd throws error`() {
        val board = BoardEnd(mapOf(Position(0, 0) to Player.X))
        board.play(Position(1, 1))
    }
}
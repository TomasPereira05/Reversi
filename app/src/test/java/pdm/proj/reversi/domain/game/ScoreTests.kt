package pdm.proj.reversi.domain.game

import org.junit.Assert.*
import org.junit.Test

class ScoreTests {

    @Test
    fun `test count score calculation`() {
        val moves: Moves = mapOf(
            Position(0, 0) to Player.X,
            Position(0, 1) to Player.O,
            Position(1, 0) to Player.X
        )
        val score = countScore(moves)
        assertEquals(2, score[Player.X])
        assertEquals(1, score[Player.O])
    }

    @Test
    fun `test get winner logic`() {
        val moves: Moves = mapOf(
            Position(0, 0) to Player.X,
            Position(0, 1) to Player.X,
            Position(1, 0) to Player.O
        )
        val score = countScore(moves)
        assertEquals(Player.X, score.getWinner())
    }

    @Test
    fun `test get player score`() {
        val moves: Moves = mapOf(
            Position(0, 0) to Player.O,
            Position(0, 1) to Player.O
        )
        val score = countScore(moves)
        assertEquals(2, score.getPlayerScore(Player.O))
        assertEquals(0, score.getPlayerScore(Player.X))
    }
}
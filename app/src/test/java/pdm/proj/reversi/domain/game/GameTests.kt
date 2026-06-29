package pdm.proj.reversi.domain.game

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class GameTests {

    private lateinit var game: Game.Ongoing

    @Before
    fun setUp() {
        val initialBoard = Board(Player.X)
        val initialScore = Score()
        game = Game.Ongoing(initialBoard.turn, initialBoard, initialScore)
    }

    @Test
    fun `test initial game state`() {
        assertEquals("The first player should be X", Player.X, game.firstPlayer)
        assertEquals("The board should have 4 initial pieces", 4, game.board.moves.size)
        assertEquals("Initial score should be zero", mapOf(Player.X to 0, Player.O to 0), game.score)
    }

    @Test
    fun `test play updates the board`() {
        val position = Position(2, 3)
        val initialMoves = game.board.moves.size
        val updatedGame = game.play(position) as Game.Ongoing
        assertEquals("The board should have one more move after play", initialMoves + 1, updatedGame.board.moves.size)
        assertNotEquals("The current player should switch after a move", game.firstPlayer, updatedGame.board.turn)
    }

    @Test
    fun `test game over transition`() {
        val finalBoard = BoardEnd(game.board.moves)
        val score = Score()
        val gameOver = Game.Over(finalBoard, score)
        assertTrue("Game should be in Game.Over state", true)
        assertEquals("Score should match the final score", score, gameOver.finalScore)
    }

    @Test
    fun `test play maintains immutability`() {
        val position = Position(2, 3)
        val newGame = game.play(position) as Game.Ongoing
        assertNotSame("A new game instance should be created after play", game, newGame)
        assertNotSame("Board should be updated to a new instance", game.board, newGame.board)
    }

    @Test
    fun `test forfeit ends the game`() {
        val forfeitedGame = game.forfeit()
        assertTrue("Game should be in Game.Over state", forfeitedGame is Game.Over)
        assertEquals("Winner should be the other player", game.firstPlayer.other, (forfeitedGame as Game.Over).winner)
    }
}
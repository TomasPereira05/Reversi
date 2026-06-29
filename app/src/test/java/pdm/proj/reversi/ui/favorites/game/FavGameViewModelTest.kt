package pdm.proj.reversi.ui.favorites.game

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import pdm.proj.reversi.domain.user.FavoriteGame
import pdm.proj.reversi.domain.game.Player
import pdm.proj.reversi.domain.game.Position
import pdm.proj.reversi.domain.user.User
import pdm.proj.reversi.domain.game.Game
import pdm.proj.reversi.utils.MockMainDispatcherRule

@OptIn(ExperimentalCoroutinesApi::class)
class FavGameViewModelTest {

    @get:Rule
    val mainDispatcherRule = MockMainDispatcherRule()

    @Mock
    private lateinit var game: Game

    private lateinit var viewModel: FavGameViewModel

    @Before
    fun setUp() {
        MockitoAnnotations.initMocks(this)
        val moves = listOf(
            mapOf(Position(0, 0) to Player.X),
            mapOf(Position(0, 1) to Player.O),
            mapOf(Position(0, 2) to Player.X)
        )
        val user = User(id = "user1")
        val otherPlayer = User(id = "user2")
        val fav = FavoriteGame("game1", game, moves, otherPlayer, user, "2024-12-21 00:00:00")
        viewModel = FavGameViewModel(fav)
    }

    @Test
    fun testNextMove() = runTest {
        viewModel.nextMove()
        mainDispatcherRule.advanceUntilIdle()
        assertEquals(1, viewModel.currentMoveIndex.value)

        viewModel.nextMove()
        mainDispatcherRule.advanceUntilIdle()
        assertEquals(2, viewModel.currentMoveIndex.value)

        // Ensure it doesn't go out of bounds
        viewModel.nextMove()
        mainDispatcherRule.advanceUntilIdle()
        assertEquals(2, viewModel.currentMoveIndex.value)
    }

    @Test
    fun testPreviousMove() = runTest {
        viewModel.nextMove()
        mainDispatcherRule.advanceUntilIdle()
        viewModel.nextMove()
        mainDispatcherRule.advanceUntilIdle()

        viewModel.previousMove()
        mainDispatcherRule.advanceUntilIdle()
        assertEquals(1, viewModel.currentMoveIndex.value)

        viewModel.previousMove()
        mainDispatcherRule.advanceUntilIdle()
        assertEquals(0, viewModel.currentMoveIndex.value)

        // Ensure it doesn't go out of bounds
        viewModel.previousMove()
        mainDispatcherRule.advanceUntilIdle()
        assertEquals(0, viewModel.currentMoveIndex.value)
    }
}
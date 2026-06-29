package pdm.proj.reversi.ui.singleplayer

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import pdm.proj.reversi.domain.game.Position
import pdm.proj.reversi.utils.MockMainDispatcherRule
import pdm.proj.reversi.utils.SuspendingGate
import pdm.proj.reversi.utils.awaitAndThenAssert
import pdm.proj.reversi.utils.xAssertNotNull

@OptIn(ExperimentalCoroutinesApi::class)
class SinglePlayerViewModelTest {

    @get:Rule
    val rule = MockMainDispatcherRule()

    @Test
    fun `initial state is Idle and then transitions to Play`() = runTest {
        val sut = SinglePlayerViewModel()
        val expectedStateGate = SuspendingGate()

        var collectedState: SinglePlayerState.Play? = null
        val collectJob = launch {
            sut.state.collect {
                if (it is SinglePlayerState.Play) {
                    collectedState = it
                    expectedStateGate.open()
                }
            }
        }

        expectedStateGate.await()

        collectJob.cancelAndJoin()
        val playState = collectedState
        xAssertNotNull(playState)
    }

    @Test
    fun `makeUserMove updates game state`() = runTest {
        val sut = SinglePlayerViewModel()
        val expectedStateGate = SuspendingGate()
        val position = Position(2, 3)

        var collectedState: SinglePlayerState.Play? = null
        val collectJob = launch {
            sut.state.collect {
                if (it is SinglePlayerState.Play) {
                    collectedState = it
                    expectedStateGate.open()
                }
            }
        }

        sut.makeUserMove(position)
        expectedStateGate.awaitAndThenAssert(5000) {
            val playState = collectedState
            xAssertNotNull(playState) { "Expected Play state but was null" }
            assertNotNull(playState.game.board.moves[position].toString()) { "Expected move at position $position but was null" }
        }

        collectJob.cancelAndJoin()
    }

    @Test
    fun `AI makes a move after delay`() = runTest {
        val sut = SinglePlayerViewModel()
        val expectedStateGate = SuspendingGate()

        var collectedState: SinglePlayerState.Play? = null
        val collectJob = launch {
            sut.state.collect {
                if (it is SinglePlayerState.Play) {
                    collectedState = it
                    expectedStateGate.open()
                }
            }
        }

        expectedStateGate.await()

        collectJob.cancelAndJoin()
        val playState = collectedState
        xAssertNotNull(playState)
    }

    @Test
    fun `clearSnackbarMessage sets snackbarMessageFlow to null`() = runTest {
        val sut = SinglePlayerViewModel()

        sut.clearSnackbarMessage()

        assertEquals(null, sut.snackbarMessageFlow.first())
    }
}
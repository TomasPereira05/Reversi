package pdm.proj.reversi.ui.lobby

import android.util.Log
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.slot
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import pdm.proj.reversi.comms.Lobby
import pdm.proj.reversi.comms.LobbyEvent
import pdm.proj.reversi.domain.game.lobby.Duel
import pdm.proj.reversi.domain.user.User
import pdm.proj.reversi.utils.MockMainDispatcherRule
import pdm.proj.reversi.utils.SuspendingGate
import pdm.proj.reversi.utils.xAssertIs

@OptIn(ExperimentalCoroutinesApi::class)
class LobbyScreenViewModelTest {

    @Before
    fun setUp() {
        mockkStatic(Log::class)
        every { Log.v(any(), any()) } returns 0
        every { Log.d(any(), any()) } returns 0
        every { Log.e(any(), any()) } returns 0
    }

    @get:Rule
    val rule = MockMainDispatcherRule()

    private val testLobby: Lobby = mockk(relaxed = true) {
        val localPlayer = slot<User>()
        coEvery { enter(capture(localPlayer)) } returns flow {
            emit(LobbyEvent.RosterUpdated(
                buildList {
                    add(localPlayer.captured)
                    addAll(otherTestPlayersInLobby)
                }
            ))

            delay(1000)
            val challenge = Duel(
                player1 = otherTestPlayersInLobby.first(),
                player2 = localPlayer.captured
            )
            emit(LobbyEvent.ChallengeReceived(challenge))
        }

        val opponent = slot<User>()
        coEvery { issueChallenge(capture(opponent)) } answers {
            Duel(
                player1 = localPlayer.captured,
                player2 = opponent.captured
            )
        }

        coEvery { leave() } returns Unit
    }

    @Test
    fun enterLobby_produces_InsideLobby_with_the_local_player_excluded_from_the_list() = runTest {
        val sut = LobbyViewModel(testLobby, localTestUser)
        val insideLobbyGate = SuspendingGate()
        var collectedState: LobbyScreenState.InsideLobby? = null

        val collectJob = launch {
            sut.enterLobby()
            sut.screenState.collect {
                if (it is LobbyScreenState.InsideLobby) {
                    collectedState = it
                    insideLobbyGate.open()
                }
            }
        }

        insideLobbyGate.await()
        collectJob.cancelAndJoin()

        val state = xAssertIs<LobbyScreenState.InsideLobby>(collectedState)
        assertEquals(otherTestPlayersInLobby.size, state.otherPlayers.size)
        assertTrue(state.otherPlayers.containsAll(otherTestPlayersInLobby))
    }

    @Test
    fun sendChallenge_produces_SentChallenge() = runTest {
        val sut = LobbyViewModel(testLobby, localTestUser)
        val insideLobbyGate = SuspendingGate()
        val sentChallengeGate = SuspendingGate()
        var collectedState: LobbyScreenState? = null

        sut.enterLobby()
        val collectJob = launch {
            sut.screenState.collect {
                collectedState = it
                when (it) {
                    is LobbyScreenState.InsideLobby -> insideLobbyGate.open()
                    is LobbyScreenState.SentChallenge -> sentChallengeGate.open()
                    else -> {}
                }
            }
        }

        withTimeout(10000) { insideLobbyGate.await() }

        val opponent = otherTestPlayersInLobby.first()
        sut.sendChallenge(opponent)

        sentChallengeGate.awaitAndThenAssert(10000) {
            collectJob.cancelAndJoin()
            val state = xAssertIs<LobbyScreenState.SentChallenge>(collectedState)
            assertEquals(localTestUser, state.localPlayer)
            assertEquals(opponent, state.challenge.player2)
        }
    }

    @Test
    fun received_challenge_produces_IncomingChallenge() = runTest {
        val sut = LobbyViewModel(testLobby, localTestUser)
        val insideLobbyGate = SuspendingGate()
        val incomingChallengeGate = SuspendingGate()
        var collectedState: LobbyScreenState? = null

        sut.enterLobby()
        val collectJob = launch {
            sut.screenState.collect {
                collectedState = it
                when (it) {
                    is LobbyScreenState.InsideLobby -> insideLobbyGate.open()
                    is LobbyScreenState.IncomingChallenge -> incomingChallengeGate.open()
                    else -> {}
                }
            }
        }

        withTimeout(10000) { insideLobbyGate.await() }

        incomingChallengeGate.awaitAndThenAssert(10000) {
            collectJob.cancelAndJoin()
            val state = xAssertIs<LobbyScreenState.IncomingChallenge>(collectedState) {
                "Expected IncomingChallenge, but got ${collectedState?.javaClass?.simpleName}"
            }
            assertEquals(localTestUser, state.localPlayer)
            assertEquals(otherTestPlayersInLobby.first(), state.challenge.player1)
        }
    }

    @Test
    fun leaveLobby_produces_OutsideLobby() = runTest {
        val sut = LobbyViewModel(testLobby, localTestUser)
        val insideLobbyGate = SuspendingGate()
        val outsideLobbyGate = SuspendingGate()
        var collectedState: LobbyScreenState? = null

        sut.enterLobby()
        val collectJob = launch {
            sut.screenState.collect {
                collectedState = it
                when (it) {
                    is LobbyScreenState.InsideLobby -> insideLobbyGate.open()
                    is LobbyScreenState.OutsideLobby -> outsideLobbyGate.open()
                    else -> {}
                }
            }
        }

        insideLobbyGate.await()

        sut.leaveLobby()

        outsideLobbyGate.await()
        collectJob.cancelAndJoin()

        xAssertIs<LobbyScreenState.OutsideLobby>(collectedState)
    }

    @Test(expected = IllegalStateException::class)
    fun enterLobby_when_already_inside_throws() {
        val sut = LobbyViewModel(testLobby, localTestUser)
        sut.enterLobby()
        sut.enterLobby()
    }

    @Test(expected = IllegalStateException::class)
    fun leaveLobby_when_not_inside_throws() {
        val sut = LobbyViewModel(testLobby, localTestUser)
        sut.leaveLobby()
    }

    @Test(expected = IllegalStateException::class)
    fun sendChallenge_when_not_inside_throws() {
        val sut = LobbyViewModel(testLobby, localTestUser)
        sut.sendChallenge(otherTestPlayersInLobby.first())
    }
}

private val localTestUser = User("local")

private val otherTestPlayersInLobby: List<User> = buildList {
    repeat(3) {
        add(User("remote $it"))
    }
}

suspend inline fun SuspendingGate.awaitAndThenAssert(timeout: Long, block: () -> Unit) {
    try { withTimeout(timeout) { await() } }
    catch (_: TimeoutCancellationException) { }
    finally { block() }
}
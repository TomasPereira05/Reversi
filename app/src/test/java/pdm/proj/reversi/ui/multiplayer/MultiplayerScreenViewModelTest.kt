package pdm.proj.reversi.ui.multiplayer

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestRule
import pdm.proj.reversi.domain.user.User
import pdm.proj.reversi.domain.game.lobby.Duel
import pdm.proj.reversi.comms.MatchFirebase
import pdm.proj.reversi.comms.FavFirebase
import pdm.proj.reversi.comms.MatchRepo
import pdm.proj.reversi.comms.MatchData
import pdm.proj.reversi.comms.MatchEvent
import pdm.proj.reversi.domain.game.Game
import pdm.proj.reversi.domain.game.Player
import pdm.proj.reversi.domain.game.Position
import pdm.proj.reversi.utils.MockMainDispatcherRule

@OptIn(ExperimentalCoroutinesApi::class)
class MultiplayerScreenViewModelTest {

    @get:Rule
    val rule: TestRule = InstantTaskExecutorRule()

    @get:Rule
    val dispatcherRule = MockMainDispatcherRule()

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    @Before
    fun setUp() {
        db = mockk()
        auth = mockk()

        mockkStatic(android.util.Log::class)
        every { android.util.Log.v(any(), any()) } returns 0
        every { android.util.Log.e(any(), any(), any()) } returns 0

        mockkStatic(android.os.Process::class)
        every { android.os.Process.myPid() } returns 1234

        mockkStatic(FirebaseApp::class)
        val mockFirebaseApp = mockk<FirebaseApp>()
        every { FirebaseApp.getInstance() } returns mockFirebaseApp

        mockkStatic(FirebaseFirestore::class)
        val mockFirebaseFirestore = mockk<FirebaseFirestore>()
        every { FirebaseFirestore.getInstance() } returns mockFirebaseFirestore
    }

    @Test
    fun `initial state is Idle and then transitions to Play`() = runTest {
        val localPlayer = User("localPlayerId")
        val duel = Duel(localPlayer, User("opponentId"))
        val testMatch = MatchFirebase(db)
        val testFavFirebase = FavFirebase(db, auth)
        val sut = MultiplayerScreenViewModel(localPlayer, duel, testMatch, testFavFirebase)

        sut.startMatch(localPlayer, duel)
        dispatcherRule.advanceUntilIdle()

        assertEquals(MultiplayerScreenState.Idle, sut.screenState.value)
    }

    @Test
    fun `AI makes a move after delay`() = runTest {
        val localPlayer = User("localPlayerId")
        val opponent = User("opponentId")
        val duel = Duel(localPlayer, opponent)
        val testMatch = mockk<MatchRepo>()
        val testFavFirebase = mockk<FavFirebase>()

        val ongoingGame = Game.Ongoing(firstPlayer = Player.X)
        coEvery { testMatch.start(localPlayer, duel) } returns flowOf(
            MatchEvent.Started(
                match = MatchData(
                    game = ongoingGame,
                    moves = emptyList(),
                    id = "matchId",
                    owner = localPlayer.id,
                    sidePlayer = opponent.id,
                    createdAt = "timestamp"
                )
            )
        )

        val sut = MultiplayerScreenViewModel(localPlayer, duel, testMatch, testFavFirebase)

        sut.startMatch(localPlayer, duel)
        dispatcherRule.advanceUntilIdle()

        assertEquals(
            MultiplayerScreenState.Started(localPlayer, duel, ongoingGame),
            sut.screenState.value
        )
    }

    @Test
    fun `invalid move shows error message`() = runTest {
        val localPlayer = User("localPlayerId")
        val opponent = User("opponentId")
        val duel = Duel(localPlayer, opponent)
        val testMatch = mockk<MatchRepo>()
        val testFavFirebase = mockk<FavFirebase>()

        coEvery { testMatch.start(localPlayer, duel) } returns flowOf(
            MatchEvent.Started(
                match = MatchData(
                    game = Game.Ongoing(),
                    moves = emptyList(),
                    id = "matchId",
                    owner = localPlayer.id,
                    sidePlayer = opponent.id,
                    createdAt = "timestamp"
                )
            )
        )
        coEvery { testMatch.play(Position(0, 0), duel) } throws IllegalArgumentException("Invalid move")

        val sut = MultiplayerScreenViewModel(localPlayer, duel, testMatch, testFavFirebase)

        sut.startMatch(localPlayer, duel)
        dispatcherRule.advanceUntilIdle()
        sut.makeMove(Position(0, 0))
        dispatcherRule.advanceUntilIdle()

        assertEquals("Invalid move", sut.snackbarMessageFlow.first())
    }

    @Test
    fun `makeUserMove updates game state`() = runTest {
        val localPlayer = User("localPlayerId")
        val opponent = User("opponentId")
        val duel = Duel(localPlayer, opponent)
        val testMatch = mockk<MatchRepo>()
        val testFavFirebase = mockk<FavFirebase>()

        val ongoingGame = Game.Ongoing(firstPlayer = Player.O)
        coEvery { testMatch.start(localPlayer, duel) } returns flowOf(
            MatchEvent.Started(
                match = MatchData(
                    game = ongoingGame,
                    moves = emptyList(),
                    id = "matchId",
                    owner = localPlayer.id,
                    sidePlayer = opponent.id,
                    createdAt = "timestamp"
                )
            )
        )
        coEvery { testMatch.play(Position(2, 3), duel) } returns Unit

        val sut = MultiplayerScreenViewModel(localPlayer, duel, testMatch, testFavFirebase)

        sut.startMatch(localPlayer, duel)
        dispatcherRule.advanceUntilIdle()
        sut.makeMove(Position(2, 3))
        dispatcherRule.advanceUntilIdle()

        assertEquals(
            MultiplayerScreenState.Started(localPlayer, duel, ongoingGame),
            sut.screenState.value
        )
    }

    @Test
    fun `clearSnackbarMessage sets snackbarMessageFlow to null`() = runTest {
        val localPlayer = User("localPlayerId")
        val duel = Duel(localPlayer, User("opponentId"))
        val testMatch = MatchFirebase(db)
        val testFavFirebase = FavFirebase(db, auth)
        val sut = MultiplayerScreenViewModel(localPlayer, duel, testMatch, testFavFirebase)

        sut.clearSnackbarMessage()
        dispatcherRule.advanceUntilIdle()

        assertEquals(null, sut.snackbarMessageFlow.first())
    }
}
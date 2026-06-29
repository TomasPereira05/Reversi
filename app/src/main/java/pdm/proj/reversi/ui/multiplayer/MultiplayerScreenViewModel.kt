package pdm.proj.reversi.ui.multiplayer

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pdm.proj.reversi.TAG
import pdm.proj.reversi.comms.FavFirebase
import pdm.proj.reversi.comms.MatchRepo
import pdm.proj.reversi.comms.MatchEvent
import pdm.proj.reversi.domain.game.Game
import pdm.proj.reversi.domain.game.Player
import pdm.proj.reversi.domain.game.Position
import pdm.proj.reversi.domain.game.lobby.Duel
import pdm.proj.reversi.domain.user.User

sealed class MultiplayerScreenState {
    data object Idle : MultiplayerScreenState()
    data class Started(val localPlayerMarker: User, val duel: Duel, val game: Game.Ongoing) :
        MultiplayerScreenState()

    data class Finished(val localPlayerMarker: User, val game: Game.Over) : MultiplayerScreenState()
}

class MultiplayerScreenViewModel(
    localPlayer: User,
    val duel: Duel,
    private val match: MatchRepo,
    private val favFirebase: FavFirebase
) : ViewModel() {

    private val supervisorJob = SupervisorJob()
    private val customScope = CoroutineScope(Dispatchers.Main + supervisorJob)

    private val _screenStateFlow =
        MutableStateFlow<MultiplayerScreenState>(MultiplayerScreenState.Idle)
    val screenState: StateFlow<MultiplayerScreenState> get() = _screenStateFlow

    private val _snackbarMessageFlow = MutableStateFlow<String?>(null)
    val snackbarMessageFlow = _snackbarMessageFlow.asStateFlow()

    private val _shouldSaveGameFlow = MutableStateFlow(false)
    val shouldSaveGameFlow: StateFlow<Boolean> get() = _shouldSaveGameFlow

    init {
        startMatch(localPlayer, duel)
    }

    fun startMatch(localPlayer: User, duel: Duel) {
        Log.v(TAG, "Starting match with localPlayer: $localPlayer and duel: $duel")
        viewModelScope.launch(supervisorJob) {
            try {
                match.start(localPlayer, duel).collect { matchEvent ->
                    _screenStateFlow.value = when (matchEvent) {
                        is MatchEvent.Started -> {
                            Log.v(TAG, "Match started with game: ${matchEvent.match.game}")
                            MultiplayerScreenState.Started(
                                localPlayerMarker = localPlayer,
                                game = matchEvent.match.game,
                                duel = duel
                            )
                        }

                        is MatchEvent.MovePlayed -> {
                            Log.v(TAG, "Move played with game: ${matchEvent.match.game}")
                            MultiplayerScreenState.Started(
                                localPlayerMarker = localPlayer,
                                game = matchEvent.match.game,
                                duel = duel
                            )
                        }

                        is MatchEvent.Ended -> {
                            Log.v(TAG, "Match ended with game: ${matchEvent.match.game}")
                            observeShouldSaveGame(
                                localPlayer,
                                matchEvent.match.moves,
                                matchEvent.match.id,
                                matchEvent.match.game,
                                matchEvent.match.owner,
                                matchEvent.match.sidePlayer,
                                matchEvent.match.createdAt
                            )

                            MultiplayerScreenState.Finished(
                                localPlayerMarker = localPlayer,
                                game = matchEvent.match.game
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error in startMatch: ${e.message}", e)
            }
        }
    }

    fun makeMove(at: Position) {
        viewModelScope.launch {
            val currentState = _screenStateFlow.value
            if (currentState is MultiplayerScreenState.Started) {
                try {
                    match.play(at, currentState.duel)
                } catch (e: IllegalStateException) {
                    Log.e(TAG, "IllegalStateException in makeMove: ${e.message}", e)
                    _snackbarMessageFlow.value = "It's not your turn"
                } catch (e: IllegalArgumentException) {
                    Log.e(TAG, "IllegalArgumentException in makeMove: ${e.message}", e)
                    _snackbarMessageFlow.value = "Invalid move"
                } catch (e: Exception) {
                    Log.e(TAG, "Exception in makeMove: ${e.message}", e)
                    _snackbarMessageFlow.value = "An unexpected error occurred"
                }
            }
        }
    }

    fun addGameToFavorites(
        user: User,
        moves: List<Map<Position, Player>>,
        matchId: String,
        game: Game,
        owner: String,
        sidePlayer: String,
        createdAt: String
    ) {
        Log.v(TAG, "Preparing to add game to favorites")
        viewModelScope.launch {
            try {
                val otherPlayer = if (user.id == owner) {
                    sidePlayer
                } else {
                    owner
                }
                Log.v(
                    TAG,
                    "Calling addFavorite with user: $user, moves: $moves, matchId: $matchId, game: $game, otherPlayer: $otherPlayer"
                )
                favFirebase.addFavorite(user, moves, matchId, game, otherPlayer, createdAt)
            } catch (e: Exception) {
                Log.e(TAG, "Error adding game to favorites: ${e.message}", e)
            }
        }
    }

    private fun observeShouldSaveGame(
        user: User,
        moves: List<Map<Position, Player>>,
        matchId: String,
        game: Game,
        owner: String,
        sidePlayer: String,
        createdAt: String
    ) {
        viewModelScope.launch {
            shouldSaveGameFlow.collect { shouldSaveGame ->
                if (shouldSaveGame) {
                    val currentState = _screenStateFlow.value
                    if (currentState is MultiplayerScreenState.Finished) {
                        addGameToFavorites(
                            user = user,
                            moves = moves,
                            matchId = matchId,
                            game = game,
                            owner = owner,
                            sidePlayer = sidePlayer,
                            createdAt = createdAt
                        )
                    }
                }
            }
        }
    }

    fun setShouldSaveGame() {
        Log.v(TAG, "Setting shouldSaveGame to true")
        _shouldSaveGameFlow.value = true
    }

    fun forfeit() {
        customScope.launch {
            try {
                match.close()
            } catch (e: Exception) {
                Log.e(TAG, "Error in forfeit: ${e.message}", e)
            }
        }
    }

    companion object {
        fun factory(localPlayer: User, challenge: Duel, match: MatchRepo, favFirebase: FavFirebase) =
            viewModelFactory {
                initializer {
                    MultiplayerScreenViewModel(
                        localPlayer,
                        challenge,
                        match,
                        favFirebase
                    )
                }
            }
    }

    fun clearSnackbarMessage() {
        _snackbarMessageFlow.value = null
    }

    override fun onCleared() {
        super.onCleared()
        Log.v(TAG, "ViewModel onCleared called")
    }

}
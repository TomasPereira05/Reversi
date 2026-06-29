package pdm.proj.reversi.ui.lobby

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pdm.proj.reversi.TAG
import pdm.proj.reversi.comms.Lobby
import pdm.proj.reversi.comms.LobbyEvent
import pdm.proj.reversi.domain.game.lobby.Duel
import pdm.proj.reversi.domain.user.User

sealed interface LobbyScreenState {
    data object EnteringLobby : LobbyScreenState
    data class InsideLobby(val localPlayer: User, val otherPlayers: List<User>) : LobbyScreenState
    data object OutsideLobby : LobbyScreenState
    data class LobbyAccessError(val cause: Throwable) : LobbyScreenState
    data class IncomingChallenge(val localPlayer: User, val challenge: Duel) : LobbyScreenState
    data class SentChallenge(val localPlayer: User, val challenge: Duel) : LobbyScreenState
}

class LobbyViewModel(
    private val lobby: Lobby,
    private val user: User
) : ViewModel() {

    companion object {
        fun factory(lobby: Lobby, user: User) = viewModelFactory {
            initializer { LobbyViewModel(lobby, user) }
        }
    }

    private val _screenStateFlow: MutableStateFlow<LobbyScreenState> = MutableStateFlow(
        LobbyScreenState.OutsideLobby
    )

    val screenState: Flow<LobbyScreenState>
        get() = _screenStateFlow.asStateFlow()

    fun enterLobby() {
        check(_screenStateFlow.value is LobbyScreenState.OutsideLobby) { "Cannot enter lobby twice" }
        _screenStateFlow.value = LobbyScreenState.EnteringLobby

        viewModelScope.launch {
            val localPlayerInfo = user
            try {
                lobby.enter(localPlayerInfo).collect { evt ->
                    when (evt) {
                        is LobbyEvent.RosterUpdated -> {
                            Log.d(TAG, "Roster updated vm")
                            Log.d(TAG, "Players in lobby: ${evt.players.joinToString { it.info.username }}")
                            Log.d(TAG, "Local player is in lobby")
                            val otherPlayersInLobby = evt.players.filter { it.id != localPlayerInfo.id }
                            Log.d(TAG, "Players in lobby: ${otherPlayersInLobby.joinToString { it.info.username }}")
                            _screenStateFlow.value = LobbyScreenState.InsideLobby(
                                localPlayerInfo,
                                otherPlayersInLobby
                            )
                            Log.d(TAG, "Players in lobby: ${evt.players.joinToString { it.info.username }}")
                        }
                        is LobbyEvent.ChallengeReceived -> {
                            Log.d(TAG, "Challange")
                            _screenStateFlow.value = LobbyScreenState.IncomingChallenge(localPlayerInfo, evt.challenge)
                        }
                    }
                }
            } catch (cause: Throwable) {
                _screenStateFlow.value = LobbyScreenState.LobbyAccessError(cause)
                Log.e(TAG, "Error entering lobby: ${cause.message}", cause)
            } finally {
                Log.v(TAG, "LobbyScreenViewModel: Reaching the collect coroutine on thread ${Thread.currentThread().name}")
            }
        }
    }

    fun sendChallenge(player: User) {
        check(_screenStateFlow.value is LobbyScreenState.InsideLobby) { "Cannot send challenge until inside the lobby" }
        viewModelScope.launch {
            val localPlayer = (_screenStateFlow.value as LobbyScreenState.InsideLobby).localPlayer
            try {
                val challenge = lobby.issueChallenge(to = player)
                _screenStateFlow.value = LobbyScreenState.SentChallenge(localPlayer, challenge)
            } catch (cause: Throwable) {
                Log.e(TAG, "Error sending challenge: ${cause.message}", cause)
            }
        }
    }

    fun leaveLobby() {
        check(_screenStateFlow.value !is LobbyScreenState.OutsideLobby) { "Cannot leave lobby twice" }
        _screenStateFlow.value = LobbyScreenState.OutsideLobby
        viewModelScope.launch {
            try {
                lobby.leave()
            } catch (cause: Throwable) {
                Log.e(TAG, "Error leaving lobby: ${cause.message}", cause)
            }
        }
    }
}
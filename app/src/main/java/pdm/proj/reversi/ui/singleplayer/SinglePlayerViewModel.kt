package pdm.proj.reversi.ui.singleplayer

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pdm.proj.reversi.TAG
import pdm.proj.reversi.domain.game.BoardRun
import pdm.proj.reversi.domain.game.Game
import pdm.proj.reversi.domain.game.Player
import pdm.proj.reversi.domain.game.Position
import pdm.proj.reversi.domain.game.getValidMoves
import pdm.proj.reversi.ui.singleplayer.SinglePlayerState.*

sealed class SinglePlayerState {
    object Idle : SinglePlayerState()
    data class Play(val game: Game.Ongoing) : SinglePlayerState()
    data class Over(val game: Game.Over) : SinglePlayerState()
}

class SinglePlayerViewModel() : ViewModel() {

    companion object {
        fun factory() = viewModelFactory {
            initializer { SinglePlayerViewModel() }
        }
    }

    private val _state = MutableStateFlow<SinglePlayerState>(Idle)
    val state: Flow<SinglePlayerState>
        get() = _state.asStateFlow()

    private val _snackbarMessageFlow = MutableStateFlow<String?>(null)
    val snackbarMessageFlow = _snackbarMessageFlow.asStateFlow()

    init {
        initializeGame()
    }

    private val aiMoveDelay = 2500L

    private fun initializeGame() {
        viewModelScope.launch {
            _state.value = Idle
            delay(1000)
            val initialGame = Game.Ongoing()
            _state.value = Play(initialGame)
            monitorGame()
        }
    }

    private fun monitorGame() {
        viewModelScope.launch {
            _state.collect { currentState ->
                if (currentState is Play) {
                    if (currentState.game.board.turn == Player.O) {
                        makeAiMove(currentState.game)
                    }
                }
            }
        }
    }

    private suspend fun makeAiMove(game: Game.Ongoing) {
        delay(aiMoveDelay)
        if (game.board.turn == Player.O) {
            val aiPosition = calculateAiMove(game.board) ?: return
            makeMove(aiPosition)
        }
    }

    fun makeUserMove(pos: Position) {
        val currentState = _state.value
        if (currentState is Play && currentState.game.board.turn == Player.X) {
            makeMove(pos)
        }
    }

    private fun makeMove(pos: Position) {
        val currentState = _state.value
        if (currentState is Play) {
            try {
                val newGame = currentState.game.play(pos)
                _state.value = when (newGame) {
                    is Game.Ongoing -> Play(newGame)
                    is Game.Over -> Over(newGame)
                }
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

    private fun calculateAiMove(board: BoardRun): Position? {
        val availableMoves = board.getValidMoves(board.turn)
        return if (availableMoves.isNotEmpty()) availableMoves.random() else null
    }

    fun clearSnackbarMessage() {
        _snackbarMessageFlow.value = null
    }
}
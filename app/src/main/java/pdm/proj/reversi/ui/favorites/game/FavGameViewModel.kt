package pdm.proj.reversi.ui.favorites.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import pdm.proj.reversi.domain.user.FavoriteGame
import pdm.proj.reversi.domain.game.Player
import pdm.proj.reversi.domain.game.Position
import pdm.proj.reversi.domain.user.User

class FavGameViewModel(fav: FavoriteGame) : ViewModel() {

    companion object {
        fun factory(fav: FavoriteGame) = viewModelFactory {
            initializer { FavGameViewModel(fav) }
        }
    }

    private val _currentMoveIndex = MutableStateFlow(0)
    val currentMoveIndex: StateFlow<Int> get() = _currentMoveIndex

    val moves: List<Map<Position, Player>> = fav.moves
    val user: User = fav.user
    val otherPlayer: User = fav.otherUser

    fun nextMove() {
        viewModelScope.launch {
            if (_currentMoveIndex.value < moves.size - 1) {
                _currentMoveIndex.value += 1
            }
        }
    }

    fun previousMove() {
        viewModelScope.launch {
            if (_currentMoveIndex.value > 0) {
                _currentMoveIndex.value -= 1
            }
        }
    }
}
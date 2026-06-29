package pdm.proj.reversi.ui.favorites.user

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
import pdm.proj.reversi.comms.FavRepo
import pdm.proj.reversi.domain.user.FavoriteGame
import pdm.proj.reversi.domain.user.User

sealed interface UserFavScreenState {
    data object Idle : UserFavScreenState
    data object Loading : UserFavScreenState
    data class Loaded(val favorites: List<FavoriteGame>) : UserFavScreenState
    data class Error(val message: String) : UserFavScreenState
    data object Empty : UserFavScreenState
}

class UserFavViewModel(
    private val fav: FavRepo,
    private val user: User
) : ViewModel() {

    companion object {
        fun factory(fav: FavRepo, user: User) = viewModelFactory {
            initializer { UserFavViewModel(fav, user) }
        }
    }

    private val _screenStateFlow: MutableStateFlow<UserFavScreenState> =
        MutableStateFlow(UserFavScreenState.Idle)
    val screenState: Flow<UserFavScreenState> get() = _screenStateFlow.asStateFlow()

    init {
        loadFavorites()
    }

    fun loadFavorites() {
        Log.v(TAG, "Loading favorites")
        _screenStateFlow.value = UserFavScreenState.Loading
        viewModelScope.launch {
            try {
                val favorites = fav.getFavorites(user.id)
                _screenStateFlow.value = if (favorites.isEmpty()) {
                    UserFavScreenState.Empty
                } else {
                    Log.v(TAG, "Favorites loaded")
                    Log.v(TAG, favorites.toString())
                    UserFavScreenState.Loaded(favorites)
                }
            } catch (e: Exception) {
                onError(e.message ?: "An error occurred")
            }
        }
    }

    private fun onError(message: String) {
        _screenStateFlow.value = UserFavScreenState.Error(message)
    }
}
package pdm.proj.reversi.ui.menu

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import pdm.proj.reversi.comms.UserRepo
import pdm.proj.reversi.domain.user.User
import pdm.proj.reversi.ui.auth.TAG_Loggin

sealed interface MenuScreenState {
    data class LoggedIn(val user: User) : MenuScreenState
    data object LoggedOut : MenuScreenState
}

class MenuScreenViewModel(
    val userRepo: UserRepo
) : ViewModel() {

    companion object {
        fun factory(userRepo: UserRepo): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MenuScreenViewModel(userRepo) as T
                }
            }
    }

    var state = mutableStateOf<MenuScreenState>(MenuScreenState.LoggedOut)
        private set

    val user get() = (state.value as? MenuScreenState.LoggedIn)?.user

    init {
        checkLoginStatus()
    }

    fun checkLoginStatus() {
        viewModelScope.launch {
            val user = userRepo.getUserInfo()
            if (user != null) {
                Log.d(TAG_Loggin, "User is logged in")
                state.value = MenuScreenState.LoggedIn(user)
            } else {
                Log.d(TAG_Loggin, "User is logged out")
                state.value = MenuScreenState.LoggedOut
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            userRepo.logoutUser()
            state.value = MenuScreenState.LoggedOut
        }
    }

    var showMore by mutableStateOf(false)
        private set

    fun toggleMoreOptions() {
        showMore = !showMore
    }
}
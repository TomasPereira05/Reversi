package pdm.proj.reversi.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pdm.proj.reversi.ReversiApplication
import pdm.proj.reversi.comms.UserRepo
import pdm.proj.reversi.domain.IOState
import pdm.proj.reversi.domain.idle
import pdm.proj.reversi.domain.loaded
import pdm.proj.reversi.domain.user.User

const val TAG_Loggin = "Loggin"

sealed interface LoginScreenState {
    data object Loading : LoginScreenState
    data object Login : LoginScreenState
    data object Register : LoginScreenState
}

class LoginScreenViewModel(
    val userRepo: UserRepo,
    private val app: ReversiApplication
) : ViewModel() {

    private val _loginSuccess = MutableLiveData<Boolean>()
    val loginSuccess: LiveData<Boolean> get() = _loginSuccess

    companion object {
        fun factory(app: ReversiApplication): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return LoginScreenViewModel(app.userRepo, app) as T
                }
            }
    }

    private val _state = MutableStateFlow<LoginScreenState>(LoginScreenState.Loading)
    val state: StateFlow<LoginScreenState> get() = _state.asStateFlow()

    private val _snackbarMessageFlow = MutableStateFlow<String?>(null)
    val snackbarMessageFlow = _snackbarMessageFlow.asStateFlow()

    private val _userInfoFlow: MutableStateFlow<IOState<User?>> = MutableStateFlow(idle())

    init {
        load()
    }

    private fun load() {
        _state.value = LoginScreenState.Loading
        viewModelScope.launch {
            delay(2000)
            _state.value = LoginScreenState.Login
        }
    }

    fun onRegisterClicked() {
        _state.value = LoginScreenState.Register
    }

    fun signUp(email: String, password: String, username: String) {
        viewModelScope.launch {
            val success = userRepo.registerUser(email, password, username)
            if (success) {
                val newUser = userRepo.getUserInfo()
                _userInfoFlow.value = loaded(Result.success(newUser))
                app.currentUser = newUser
                _loginSuccess.value = true
            } else {
                _snackbarMessageFlow.value = "Signup failed"
            }
        }
    }

    fun onLoginClicked() {
        _state.value = LoginScreenState.Login
    }

    fun logIn(email: String, password: String) {
        viewModelScope.launch {
            val success = userRepo.loginUser(email, password)
            if (success) {
                val user = userRepo.getUserInfo()
                _userInfoFlow.value = loaded(Result.success(user))
                app.currentUser = user
                _loginSuccess.value = true
            } else {
                _snackbarMessageFlow.value = "Login failed"
            }
        }
    }

    fun clearSnackbarMessage() {
        _snackbarMessageFlow.value = null
    }
}
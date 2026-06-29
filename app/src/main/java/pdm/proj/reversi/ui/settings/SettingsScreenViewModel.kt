package pdm.proj.reversi.ui.settings

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.launch
import pdm.proj.reversi.TAG
import pdm.proj.reversi.comms.UserRepo

class SettingsScreenViewModel(private val userRepo: UserRepo) : ViewModel() {

    companion object {
        fun factory(user: UserRepo) = viewModelFactory {
            initializer { SettingsScreenViewModel(user) }
        }
    }

    fun updateTheme(theme: String) {
        ThemeManager.selectedTheme = theme
    }

    fun updateUsername(newUsername: String) {
        viewModelScope.launch {
            val userId = userRepo.getUserId()
            val currentuser = userId?.let { userRepo.getUserById(it) }
            Log.v(TAG, "Updating username for: $currentuser")
            if (currentuser != null) {
                val updatedUser =
                    currentuser.copy(info = currentuser.info.copy(username = newUsername))
                userRepo.updateUserInfo(updatedUser)
            }
        }
    }
}
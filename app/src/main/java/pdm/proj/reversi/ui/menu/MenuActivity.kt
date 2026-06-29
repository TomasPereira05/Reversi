package pdm.proj.reversi.ui.menu

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import pdm.proj.reversi.DependenciesContainer
import pdm.proj.reversi.ReversiApplication
import pdm.proj.reversi.TAG
import pdm.proj.reversi.ui.about.AboutActivity
import pdm.proj.reversi.ui.auth.LoginActivity
import pdm.proj.reversi.ui.auth.LoginScreenViewModel
import pdm.proj.reversi.ui.common.theme.ReversiTheme
import pdm.proj.reversi.ui.favorites.user.UserFavActivity
import pdm.proj.reversi.ui.info.HelpActivity
import pdm.proj.reversi.ui.lobby.LobbyActivity
import pdm.proj.reversi.ui.menu.common.MenuActions
import pdm.proj.reversi.ui.settings.SettingsActivity
import pdm.proj.reversi.ui.singleplayer.SingleplayerActivity

enum class MenuDestination {
    Singleplayer,
    Multiplayer,
    Saves,
    About,
    Info,
    Settings,
    Login
}

class MenuActivity : ComponentActivity() {

    private val vm by viewModels<MenuScreenViewModel> {
        MenuScreenViewModel.factory((application as DependenciesContainer).userRepo)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ReversiTheme {
                MenuScreen(
                    vm = vm,
                    action = MenuActions(
                        onSingleplayerClicked = { navigateTo(MenuDestination.Singleplayer) },
                        onMultiplayerClicked = { navigateTo(MenuDestination.Multiplayer) },
                        onSavesClicked = { navigateTo(MenuDestination.Saves) },
                        onAboutClicked = { navigateTo(MenuDestination.About) },
                        onInfoClicked = { navigateTo(MenuDestination.Info) },
                        onSettingsClicked = { navigateTo(MenuDestination.Settings) },
                        onLoginClicked = { navigateTo(MenuDestination.Login) },
                        onMoreClicked = { vm.toggleMoreOptions() }
                    )
                )
            }
        }
    }

    private fun navigateTo(destination: MenuDestination) {
        when (destination) {
            MenuDestination.Singleplayer -> SingleplayerActivity.navigateTo(this)
            MenuDestination.Multiplayer -> vm.user?.let { LobbyActivity.navigateTo(this, it) }
            MenuDestination.Saves -> vm.user?.let { UserFavActivity.navigateTo(this, it) }
            MenuDestination.About -> AboutActivity.navigateTo(this)
            MenuDestination.Info -> HelpActivity.navigateTo(this)
            MenuDestination.Settings -> SettingsActivity.navigateTo(this)
            MenuDestination.Login -> LoginActivity.navigateTo(this)
        }
    }

    override fun onStart() {
        super.onStart()
        vm.checkLoginStatus()
        Log.v(TAG, "MainMenuActivity.onStart")
    }

    override fun onStop() {
        super.onStop()
        Log.v(TAG, "MainMenuActivity.onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.v(TAG, "MainMenuActivity.onDestroy")
    }

}
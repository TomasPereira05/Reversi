package pdm.proj.reversi.ui.lobby

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import pdm.proj.reversi.DependenciesContainer
import pdm.proj.reversi.comms.UserInfoExtra
import pdm.proj.reversi.comms.toUserInfo
import pdm.proj.reversi.domain.user.User
import pdm.proj.reversi.ui.multiplayer.MultiplayerActivity

private const val USER_EXTRA = "User"
private const val TAG = "LobbyActivity"

class LobbyActivity : ComponentActivity() {

    companion object {
        fun navigateTo(ctx: Context, user: User) {
            ctx.startActivity(createIntent(ctx, user))
        }

        fun createIntent(ctx: Context, user: User): Intent {
            val intent = Intent(ctx, LobbyActivity::class.java)
            intent.putExtra(USER_EXTRA, UserInfoExtra(user))
            return intent
        }
    }

    private val vm by viewModels<LobbyViewModel> {
        LobbyViewModel.factory((application as DependenciesContainer).lobby, userExtra)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val currentState = vm.screenState.collectAsState(LobbyScreenState.EnteringLobby).value
            val playersInLobby =
                if (currentState is LobbyScreenState.InsideLobby) currentState.otherPlayers
                else emptyList()

            LobbyScreen(
                playersInLobby = playersInLobby,
                onPlayerSelected = { vm.sendChallenge(it) },
                onNavigateBack = { finish() },
            )
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                try {
                    vm.enterLobby()
                    vm.screenState.collect { state ->
                        when (state) {
                            is LobbyScreenState.SentChallenge -> {
                                MultiplayerActivity.navigateTo(
                                    this@LobbyActivity,
                                    state.localPlayer,
                                    state.challenge
                                )
                            }

                            is LobbyScreenState.IncomingChallenge -> {
                                MultiplayerActivity.navigateTo(
                                    this@LobbyActivity,
                                    state.localPlayer,
                                    state.challenge
                                )
                            }

                            is LobbyScreenState.LobbyAccessError -> {
                                Log.e(
                                    TAG,
                                    "Lobby access error: ${state.cause.message}",
                                    state.cause
                                )
                            }

                            else -> Unit
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error in state collection: ${e.message}", e)
                } finally {
                    vm.leaveLobby()
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.v(TAG, "LobbyActivity.onDestroy")
        vm.leaveLobby()
    }

    private val userExtra: User by lazy {
        checkNotNull(getUserExtra()).toUserInfo()
    }

    @Suppress("DEPRECATION")
    private fun getUserExtra(): UserInfoExtra? =
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU)
            intent.getParcelableExtra(USER_EXTRA, UserInfoExtra::class.java)
        else
            intent.getParcelableExtra(USER_EXTRA)
}
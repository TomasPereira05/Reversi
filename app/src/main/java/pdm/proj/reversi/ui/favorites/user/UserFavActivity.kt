package pdm.proj.reversi.ui.favorites.user

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import pdm.proj.reversi.DependenciesContainer
import pdm.proj.reversi.TAG
import pdm.proj.reversi.comms.UserInfoExtra
import pdm.proj.reversi.comms.toUserInfo
import pdm.proj.reversi.domain.user.User
import pdm.proj.reversi.ui.common.theme.ReversiTheme
import pdm.proj.reversi.ui.favorites.game.FavGameActivity

private const val USER_EXTRA = "User"

class UserFavActivity : ComponentActivity() {

    companion object {
        fun navigateTo(ctx: Context, user: User) {
            ctx.startActivity(createIntent(ctx, user))
        }

        fun createIntent(ctx: Context, user: User): Intent {
            val intent = Intent(ctx, UserFavActivity::class.java)
            intent.putExtra(USER_EXTRA, UserInfoExtra(user))
            return intent
        }
    }

    private val vm by viewModels<UserFavViewModel> {
        UserFavViewModel.Companion.factory((application as DependenciesContainer).favRepo, userExtra)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ReversiTheme {
                UserFavScreen(
                    vm = vm,
                    onNavigateBack = { finish() },
                    onGameClick = { gameId ->
                        FavGameActivity.Companion.navigateTo(this, gameId, userExtra)
                    }
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.v(TAG, "FavActivity.onStart")
    }

    override fun onStop() {
        super.onStop()
        Log.v(TAG, "FavActivity.onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.v(TAG, "FavActivity.onDestroy")
    }

    private val userExtra: User by lazy {
        checkNotNull(getUserExtra()).toUserInfo()
    }

    @Suppress("DEPRECATION")
    private fun getUserExtra(): UserInfoExtra? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            intent.getParcelableExtra(USER_EXTRA, UserInfoExtra::class.java)
        else
            intent.getParcelableExtra(USER_EXTRA)
}
package pdm.proj.reversi.ui.favorites.game

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import kotlinx.coroutines.runBlocking
import pdm.proj.reversi.DependenciesContainer
import pdm.proj.reversi.comms.UserInfoExtra
import pdm.proj.reversi.comms.toUserInfo
import pdm.proj.reversi.domain.user.FavoriteGame
import pdm.proj.reversi.domain.user.User
import pdm.proj.reversi.ui.common.theme.ReversiTheme

private const val GAME_ID_EXTRA = "GameId"
private const val USER_EXTRA = "User"

class FavGameActivity : ComponentActivity() {
    companion object {
        fun navigateTo(ctx: Context, gameId: String, user: User) {
            ctx.startActivity(createIntent(ctx, gameId, user))
        }

        private fun createIntent(ctx: Context, gameId: String, user: User): Intent {
            val intent = Intent(ctx, FavGameActivity::class.java)
            intent.putExtra(GAME_ID_EXTRA, gameId)
            intent.putExtra(USER_EXTRA, UserInfoExtra(user))
            return intent
        }
    }

    private val gameId: String by lazy {
        intent.getStringExtra(GAME_ID_EXTRA)!!
    }

    private val user: User by lazy {
        checkNotNull(getUserExtra()).toUserInfo()
    }

    private val viewModel by viewModels<FavGameViewModel> {
        FavGameViewModel.Companion.factory(getFavorite(gameId))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ReversiTheme {
                FavGameScreen(viewModel = viewModel, onNavigateBack = { finish() })
            }
        }
    }

    private fun getFavorite(gameId: String): FavoriteGame {
        val favRepo = (application as DependenciesContainer).favRepo
        return runBlocking {
            favRepo.getFavorite(user.id, gameId)
                ?: throw IllegalArgumentException("Favorite not found")
        }
    }

    @Suppress("DEPRECATION")
    private fun getUserExtra(): UserInfoExtra? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            intent.getParcelableExtra(USER_EXTRA, UserInfoExtra::class.java)
        else
            intent.getParcelableExtra(USER_EXTRA)
}
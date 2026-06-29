package pdm.proj.reversi.ui.multiplayer

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.lifecycle.ViewModelProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import pdm.proj.reversi.ReversiApplication
import pdm.proj.reversi.TAG
import pdm.proj.reversi.comms.FavFirebase
import pdm.proj.reversi.domain.game.lobby.Duel
import pdm.proj.reversi.domain.game.lobby.ParcelableDuel
import pdm.proj.reversi.domain.user.ParcelableUser
import pdm.proj.reversi.domain.user.User
import pdm.proj.reversi.ui.common.theme.ReversiTheme
import pdm.proj.reversi.ui.menu.MenuActivity

class MultiplayerActivity : ComponentActivity() {

    companion object {
        fun navigateTo(activity: Activity, localPlayer: User, duel: Duel) {
            val bundle = Bundle().apply {
                putParcelable("localPlayer", ParcelableUser(localPlayer))
                putParcelable("duel", ParcelableDuel(duel))
            }
            val intent = Intent(activity, MultiplayerActivity::class.java).apply {
                putExtras(bundle)
            }
            activity.startActivity(intent)
        }
    }

    private val match by lazy { (application as ReversiApplication).matchFactory() }

    private val favFirebase =
        FavFirebase(FirebaseFirestore.getInstance(), FirebaseAuth.getInstance())

    private val localPlayer by lazy { intent.getParcelableExtra<ParcelableUser>("localPlayer")?.user }

    private val vm by viewModels<MultiplayerScreenViewModel> {
        val duel = intent.getParcelableExtra<ParcelableDuel>("duel")?.duel

        if (localPlayer == null || duel == null) {
            Log.e(TAG, "localPlayer or duel is null")
            finish()
            ViewModelProvider.NewInstanceFactory()
        } else {
            Log.v(TAG, "Creating ViewModel with localPlayer: $localPlayer and duel: $duel")
            MultiplayerScreenViewModel.factory(localPlayer!!, duel, match, favFirebase)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.v(TAG, "MultiplayerActivity.onCreate")
        setContent {
            ReversiTheme {
                MultiplayerScreen(onNavigateBack = { navigateToMainMenu() }, vm = vm)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.v(TAG, "MultiplayerActivity.onDestroy")
        vm.forfeit()
    }

    private fun navigateToMainMenu() {
        val intent = Intent(this, MenuActivity::class.java)
        startActivity(intent)
        finish()
    }
}
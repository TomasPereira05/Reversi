package pdm.proj.reversi.ui.singleplayer

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import pdm.proj.reversi.ui.common.theme.ReversiTheme

class SingleplayerActivity : ComponentActivity() {

    companion object {
        fun navigateTo(origin: ComponentActivity) {
            val intent = Intent(origin, SingleplayerActivity::class.java)
            origin.startActivity(intent)
        }
    }

    private val vm by viewModels<SinglePlayerViewModel> {
        SinglePlayerViewModel.factory()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ReversiTheme {
                SingleplayerScreen(
                    vm = vm,
                    onNavigateBack = { finish() }
                )
            }
        }
    }
}
package pdm.proj.reversi.ui.settings

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import pdm.proj.reversi.DependenciesContainer
import pdm.proj.reversi.TAG
import pdm.proj.reversi.ui.common.theme.ReversiTheme

class SettingsActivity : ComponentActivity() {

    companion object {
        fun navigateTo(activity: Activity) {
            val intent = Intent(activity, SettingsActivity::class.java)
            activity.startActivity(intent)
        }
    }

    private val vm by viewModels<SettingsScreenViewModel> {
        SettingsScreenViewModel.factory((application as DependenciesContainer).userRepo)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.v(TAG, "SettingsActivity.onCreate")
        setContent {
            ReversiTheme {
                SettingsScreen(onNavigateBack = { finish() }, viewModel = vm)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.v(TAG, "SettingsActivity.onStart")
    }

    override fun onStop() {
        super.onStop()
        Log.v(TAG, "SettingsActivity..onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.v(TAG, "SettingsActivity.onDestroy")
    }

}
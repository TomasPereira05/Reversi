package pdm.proj.reversi.ui.auth

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import pdm.proj.reversi.ReversiApplication
import pdm.proj.reversi.TAG
import pdm.proj.reversi.ui.common.theme.ReversiTheme

class LoginActivity : ComponentActivity() {

    companion object {
        fun navigateTo(origin: Activity) {
            val intent = Intent(origin, LoginActivity::class.java)
            origin.startActivity(intent)
        }
    }

    private val viewModel: LoginScreenViewModel by viewModels {
        LoginScreenViewModel.factory(application as ReversiApplication)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.v(TAG, "LoginActivity.onCreate")
        enableEdgeToEdge()
        setContent {
            ReversiTheme {
                LoginScreen(
                    viewModel = viewModel,
                    onNavigateBack = { finish() },
                    loginSuccess = viewModel.loginSuccess,
                    onLoginClicked = { viewModel.onLoginClicked() },
                    onRegisterClicked = { viewModel.onRegisterClicked() }
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.v(TAG, "LoginActivity.onStart")
    }

    override fun onStop() {
        super.onStop()
        Log.v(TAG, "LoginActivity.onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.v(TAG, "LoginActivity.onDestroy")
    }
}
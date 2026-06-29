package pdm.proj.reversi.ui.auth

import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.LiveData
import kotlinx.coroutines.launch
import pdm.proj.reversi.ui.common.custom.CustomTopAppBar

@Composable
fun LoginScreen(
    viewModel: LoginScreenViewModel,
    onNavigateBack: () -> Unit,
    loginSuccess: LiveData<Boolean>,
    onLoginClicked: () -> Unit,
    onRegisterClicked: () -> Unit
) {
    val success by loginSuccess.observeAsState(false)
    val state by viewModel.state.collectAsState()
    val snackbarMessage by viewModel.snackbarMessageFlow.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            coroutineScope.launch {
                snackbarHostState.showSnackbar(
                    message = it,
                    duration = SnackbarDuration.Short
                )
                viewModel.clearSnackbarMessage()
            }
        }
    }

    Scaffold(
        topBar = {
            CustomTopAppBar(
                title = "Login",
                onNavigateBack = onNavigateBack
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        when (state) {
            is LoginScreenState.Loading -> LoadingView(onNavigateBack, paddingValues)
            is LoginScreenState.Login -> LoginView(viewModel, onNavigateBack, onRegisterClicked)
            is LoginScreenState.Register -> RegisterView(viewModel, onNavigateBack, onLoginClicked)
        }
    }

    if (success) {
        onNavigateBack()
    }
}
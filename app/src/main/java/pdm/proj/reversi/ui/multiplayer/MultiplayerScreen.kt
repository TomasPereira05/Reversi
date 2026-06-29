package pdm.proj.reversi.ui.multiplayer

import android.util.Log
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import pdm.proj.reversi.TAG

@Composable
fun MultiplayerScreen(
    vm: MultiplayerScreenViewModel,
    onNavigateBack: () -> Unit
) {
    val state by vm.screenState.collectAsState()
    val snackbarMessage by vm.snackbarMessageFlow.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            coroutineScope.launch {
                snackbarHostState.showSnackbar(
                    message = it,
                    duration = SnackbarDuration.Short
                )
                vm.clearSnackbarMessage()
            }
        }
    }

    Log.v(TAG, "MultiplayerScreen state: $state")

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        when (state) {
            is MultiplayerScreenState.Idle -> {
                Log.v(TAG, "State: Idle")
                IdleView(onNavigateBack)
            }

            is MultiplayerScreenState.Started -> {
                Log.v(TAG, "State: Started")
                val game = (state as MultiplayerScreenState.Started).game
                PlayView(
                    game = game,
                    onMoveRequested = vm::makeMove,
                    onNavigateBack = onNavigateBack,
                    paddingValues = paddingValues,
                    viewModel = vm,
                )
            }

            is MultiplayerScreenState.Finished -> {
                Log.v(TAG, "State: Finished")
                val game = (state as MultiplayerScreenState.Finished).game
                GameOverView(
                    score = game.finalScore,
                    winner = game.winner,
                    onNavigateBack = onNavigateBack,
                    vm = vm,
                )
            }
        }
    }
}
package pdm.proj.reversi.ui.singleplayer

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

@Composable
fun SingleplayerScreen(
    vm: SinglePlayerViewModel,
    onNavigateBack: () -> Unit
) {
    val state by vm.state.collectAsState(initial = SinglePlayerState.Idle)
    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarMessage by vm.snackbarMessageFlow.collectAsState()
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

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        when (state) {
            is SinglePlayerState.Idle -> IdleView(onNavigateBack)
            is SinglePlayerState.Play -> PlayView(
                game = (state as SinglePlayerState.Play).game,
                onMoveRequested = vm::makeUserMove,
                onNavigateBack = onNavigateBack,
                paddingvalues = paddingValues
            )

            is SinglePlayerState.Over -> {
                val gameOverState = state as SinglePlayerState.Over
                GameOverView(
                    score = gameOverState.game.finalScore,
                    winner = gameOverState.game.winner,
                    onNavigateBack = onNavigateBack
                )
            }
        }
    }
}


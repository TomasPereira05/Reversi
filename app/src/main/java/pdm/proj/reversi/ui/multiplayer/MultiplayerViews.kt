package pdm.proj.reversi.ui.multiplayer

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pdm.proj.reversi.R
import pdm.proj.reversi.TAG
import pdm.proj.reversi.domain.game.Game
import pdm.proj.reversi.domain.game.Player
import pdm.proj.reversi.domain.game.Position
import pdm.proj.reversi.domain.game.Score
import pdm.proj.reversi.domain.game.getPlayerScore
import pdm.proj.reversi.domain.game.getValidMoves
import pdm.proj.reversi.domain.user.User
import pdm.proj.reversi.ui.common.custom.BackButton
import pdm.proj.reversi.ui.common.custom.Background
import pdm.proj.reversi.ui.common.custom.CustomTopAppBar
import pdm.proj.reversi.ui.game.BoardView

@Composable
fun PlayView(
    game: Game.Ongoing,
    onMoveRequested: (Position) -> Unit,
    onNavigateBack: () -> Unit,
    paddingValues: PaddingValues,
    viewModel: MultiplayerScreenViewModel
) {
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        topBar = { CustomTopAppBar(title = "Reversi", onNavigateBack) },
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState
            )
        },
        modifier = Modifier.fillMaxSize(),
    ) { innerPaddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(Background())
                .padding(innerPaddingValues),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PlayerAvatar(
                    player = viewModel.duel.player1,
                    isCurrentPlayer = game.board.turn == Player.X
                )
                PlayerAvatar(
                    player = viewModel.duel.player2,
                    isCurrentPlayer = game.board.turn == Player.O
                )
            }
            Row {
                Log.v(
                    TAG,
                    "PlayView: BoardView with moves = ${game.board.moves}, validMoves = ${
                        game.board.getValidMoves(game.board.turn)
                    }"
                )
                BoardView(
                    moves = game.board.moves,
                    onClick = onMoveRequested,
                    validMoves = game.board.let { it.getValidMoves(it.turn) }
                )
            }
        }
    }
}

@Composable
fun IdleView(onNavigateBack: () -> Unit) {
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        topBar = { CustomTopAppBar(title = "Reversi", onNavigateBack) },
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState
            )
        },
        modifier = Modifier.fillMaxSize(),
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(Background())
                .padding(paddingValues),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameOverView(
    score: Score,
    winner: Player?,
    onNavigateBack: () -> Unit,
    vm: MultiplayerScreenViewModel,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var isFavorite by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Game",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                },
                navigationIcon = {
                    BackButton { onNavigateBack() }
                },
                actions = {
                    IconButton(onClick = {
                        isFavorite = !isFavorite
                        vm.setShouldSaveGame()
                    }) {
                        Icon(
                            painterResource(id = if (isFavorite) R.drawable.baseline_favorite_24 else R.drawable.baseline_favorite_border_24),
                            contentDescription = "Favorite"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState
            )
        },
        modifier = Modifier.fillMaxSize(),
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(Background())
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (winner == null) "It's a draw!" else "${winner.name} wins!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.Black,
                    fontSize = 48.sp
                )
                Image(
                    painter = painterResource(id = R.drawable.icons8_trophy_48),
                    contentDescription = "Trophy Icon",
                    modifier = Modifier.size(96.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        PlayerAvatar(player = vm.duel.player1, isCurrentPlayer = false)
                        Text(
                            text = "${score.getPlayerScore(Player.X)}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.Black,
                            fontSize = 48.sp
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        PlayerAvatar(player = vm.duel.player2, isCurrentPlayer = false)
                        Text(
                            text = "${score.getPlayerScore(Player.O)}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.Black,
                            fontSize = 48.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PlayerAvatar(player: User, isCurrentPlayer: Boolean) {
    val avatar = player.info.avatar
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(
                    color = Color.Transparent,
                    shape = CircleShape
                )
                .border(
                    width = 2.dp,
                    color = if (isCurrentPlayer) Color.Blue else Color.Transparent,
                    shape = CircleShape
                )
                .shadow(4.dp, CircleShape)
        ) {
            Image(
                painter = painterResource(id = avatar),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        }
        Text(
            text = player.info.username,
            color = Color.Black
        )
    }
}
package pdm.proj.reversi.ui.favorites.game

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import pdm.proj.reversi.domain.game.BOARD_SIZE
import pdm.proj.reversi.domain.game.Player
import pdm.proj.reversi.domain.game.Position
import pdm.proj.reversi.domain.game.Position.Companion.invoke
import pdm.proj.reversi.domain.user.User
import pdm.proj.reversi.ui.common.custom.CustomTopAppBar
import pdm.proj.reversi.ui.game.BOARD_DIM
import pdm.proj.reversi.ui.game.Cell

@Composable
fun FavGameScreen(viewModel: FavGameViewModel, onNavigateBack: () -> Unit) {
    val currentMoveIndex = viewModel.currentMoveIndex.collectAsState()
    val moves = viewModel.moves
    val currentPlayer =
        if (moves.getOrNull(currentMoveIndex.value)?.values?.contains(Player.X) == true) Player.X else Player.O

    Scaffold(
        topBar = {
            CustomTopAppBar(
                title = "Saves",
                onNavigateBack = onNavigateBack
            )
        },
        modifier = Modifier.fillMaxSize(),
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .padding(paddingValues),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PlayerAvatar(player = viewModel.user, isCurrentPlayer = currentPlayer == Player.X)
                PlayerAvatar(
                    player = viewModel.otherPlayer,
                    isCurrentPlayer = currentPlayer == Player.O
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentWidth(Alignment.CenterHorizontally)
            ) {
                FavBoardView(moves = moves.getOrNull(currentMoveIndex.value))
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(onClick = { viewModel.previousMove() }) {
                    Text("Previous")
                }
                Button(onClick = { viewModel.nextMove() }) {
                    Text("Next")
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

@Composable
fun FavBoardView(moves: Map<Position, Player>?) {
    Box(
        modifier = Modifier
            .size(BOARD_DIM)
            .background(Color(0xFF006400))
            .border(2.dp, Color.Black)
    ) {
        Column {
            repeat(BOARD_SIZE) { row ->
                Row {
                    repeat(BOARD_SIZE) { col ->
                        val pos = Position(row, col)
                        val player = moves?.get(pos)
                        Cell(player = player)
                    }
                }
            }
        }
    }
}
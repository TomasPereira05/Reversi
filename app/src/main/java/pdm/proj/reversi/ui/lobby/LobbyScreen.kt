package pdm.proj.reversi.ui.lobby

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import pdm.proj.reversi.domain.user.User
import pdm.proj.reversi.domain.user.UserInfo
import pdm.proj.reversi.ui.common.custom.CustomTopAppBar
import pdm.proj.reversi.ui.common.theme.ReversiTheme

const val LobbyScreenTag = "LobbyScreen"

@Composable
fun LobbyScreen(
    playersInLobby: List<User>,
    onPlayerSelected: (User) -> Unit,
    onNavigateBack: () -> Unit,
) {
    ReversiTheme {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .testTag(LobbyScreenTag),
            topBar = {
                CustomTopAppBar(
                    title = "Lobby",
                    onNavigateBack = onNavigateBack
                )
            },
        ) { innerPadding ->
            Column(
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
            ) {
                Spacer(modifier = Modifier.height(32.dp))
                Text(
                    text = "Choose an adversary",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                if (playersInLobby.isEmpty()) {
                    Text(
                        text = "No players found",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 32.dp)
                    ) {
                        items(playersInLobby) {
                            PlayerInfoView(playerInfo = it, onPlayerSelected)
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LobbyScreenPreview() {
    LobbyScreen(
        playersInLobby = players,
        onPlayerSelected = { },
        onNavigateBack = { },
    )
}

private val players = buildList {
    repeat(30) {
        add(User("asdadsa", UserInfo("tomas", "tomas@gmail.com")))
    }
}

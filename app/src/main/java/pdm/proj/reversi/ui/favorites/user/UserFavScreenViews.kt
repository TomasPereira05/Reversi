package pdm.proj.reversi.ui.favorites.user

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import pdm.proj.reversi.domain.user.FavoriteGame
import pdm.proj.reversi.ui.common.custom.Background
import pdm.proj.reversi.ui.common.custom.CustomTopAppBar
import pdm.proj.reversi.ui.common.theme.ReversiTheme

const val FavInfoViewTag = "PlayerInfoView"

@Composable
fun UserFavInfoView(
    fav: FavoriteGame,
    onGameClick: (String) -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onGameClick(fav.gameId) }
            .testTag(FavInfoViewTag)
    ) {
        Column(
            modifier = Modifier.padding(8.dp)
        ) {
            Text(
                text = "${fav.user.info.username} vs ${fav.otherUser.info.username}",
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Start,
                maxLines = 1,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = fav.createdAt,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Start,
                maxLines = 1,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun IdleView(onNavigateBack: () -> Unit) {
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
                .then(Background())
                .padding(paddingValues),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row { Text(text = "Loading favorites") }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun IdleViewPreview() {
    ReversiTheme {
        IdleView(onNavigateBack = {})
    }
}

@Composable
fun LoadingView(onNavigateBack: () -> Unit) {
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
                .then(Background())
                .padding(paddingValues),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row { Text(text = "Loading favorites") }
            CircularProgressIndicator()
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LoadingViewPreview() {
    ReversiTheme {
        LoadingView(onNavigateBack = {})
    }
}

@Composable
fun LoadedView(favorites: List<FavoriteGame>, onNavigateBack: () -> Unit, onGameClick: (String) -> Unit) {
    Scaffold(
        topBar = {
            CustomTopAppBar(
                title = "Saves",
                onNavigateBack = onNavigateBack
            )
        },
        modifier = Modifier.fillMaxSize(),
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .then(Background())
                .padding(paddingValues),
        ) {
            items(favorites) { fav ->
                UserFavInfoView(fav, onGameClick)
            }
        }
    }
}

@Composable
fun ErrorView(message: String, onNavigateBack: () -> Unit) {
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
                .then(Background())
                .padding(paddingValues),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row { Text(text = "Error: $message") }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ErrorViewPreview() {
    ReversiTheme {
        ErrorView("An error occurred", onNavigateBack = {})
    }
}

@Composable
fun EmptyView(onNavigateBack: () -> Unit) {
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
                .then(Background())
                .padding(paddingValues),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row { Text(text = "No favorites yet") }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun EmptyViewPreview() {
    ReversiTheme {
        EmptyView(onNavigateBack = {})
    }
}
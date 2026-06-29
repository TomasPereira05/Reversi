package pdm.proj.reversi.ui.menu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import pdm.proj.reversi.ui.common.custom.Background
import pdm.proj.reversi.ui.common.custom.InfoButton
import pdm.proj.reversi.ui.common.custom.LoginButton
import pdm.proj.reversi.ui.common.custom.MoreButton
import pdm.proj.reversi.ui.menu.common.Logo
import pdm.proj.reversi.ui.menu.common.MenuActions
import pdm.proj.reversi.ui.menu.common.MoreIconMenu
import pdm.proj.reversi.ui.menu.common.Saves
import pdm.proj.reversi.ui.menu.common.Singleplayer
import pdm.proj.reversi.ui.menu.common.Title

@Composable
fun LoggedOutView(
    showMore: Boolean,
    actions: MenuActions,
    vm: MenuScreenViewModel
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(Background())
            .padding(top = 16.dp)
    ) {
        // TopBar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopStart),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LoginButton { actions.onLoginClicked() }
        }
        // MainScreen
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Title()
            Logo()
            LoggedOutMenuButtons(actions.onSingleplayerClicked, actions.onSavesClicked)

        }
        // BottomBar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomStart),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            InfoButton { actions.onInfoClicked() }
            MoreButton { actions.onMoreClicked() }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 6.dp, bottom = 56.dp)
        ) {
            MoreIconMenu(
                showMore = showMore,
                onSettingsClicked = { actions.onSettingsClicked() },
                onAboutClicked = { actions.onAboutClicked() },
                logIn = false,
                vm = vm,
            )
        }
    }
}

@Composable
fun LoggedOutMenuButtons(onPlayClicked: () -> Unit, onSavesClicked: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Singleplayer(onPlayClicked)
        Saves(onSavesClicked)
    }
}
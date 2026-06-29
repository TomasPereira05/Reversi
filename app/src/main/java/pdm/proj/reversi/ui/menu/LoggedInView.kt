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
import pdm.proj.reversi.domain.user.User
import pdm.proj.reversi.ui.common.custom.Background
import pdm.proj.reversi.ui.common.custom.InfoButton
import pdm.proj.reversi.ui.common.custom.MoreButton
import pdm.proj.reversi.ui.menu.common.Logo
import pdm.proj.reversi.ui.menu.common.MenuActions
import pdm.proj.reversi.ui.menu.common.MoreIconMenu
import pdm.proj.reversi.ui.menu.common.Multiplayer
import pdm.proj.reversi.ui.menu.common.Saves
import pdm.proj.reversi.ui.menu.common.Singleplayer
import pdm.proj.reversi.ui.menu.common.Title
import pdm.proj.reversi.ui.menu.common.UserProfile

@Composable
fun LoggedInView(
    user: User,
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
                .padding(start = 12.dp)
                .align(Alignment.TopStart),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            UserProfile(userAvatar = user.info.avatar)
        }
        // MainScreen
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Title()
            Logo()
            LoggedInMenuButtons(
                actions.onSingleplayerClicked,
                actions.onSavesClicked,
                actions.onMultiplayerClicked
            )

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
                logIn = true,
                vm = vm,
            )
        }
    }
}

@Composable
fun LoggedInMenuButtons(
    onPlayClicked: () -> Unit,
    onSavesClicked: () -> Unit,
    onMultiplayerClicked: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Singleplayer(onPlayClicked)
        Multiplayer(onMultiplayerClicked)
        Saves(onSavesClicked)
    }
}
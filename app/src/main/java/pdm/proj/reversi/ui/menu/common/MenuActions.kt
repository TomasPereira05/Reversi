package pdm.proj.reversi.ui.menu.common

data class MenuActions(
    val onSingleplayerClicked: () -> Unit,
    val onMultiplayerClicked: () -> Unit,
    val onSavesClicked: () -> Unit,
    val onAboutClicked: () -> Unit,
    val onInfoClicked: () -> Unit,
    val onSettingsClicked: () -> Unit,
    val onLoginClicked: () -> Unit,
    val onMoreClicked: () -> Unit
)
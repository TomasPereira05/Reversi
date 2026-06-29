package pdm.proj.reversi.ui.menu

import androidx.compose.runtime.Composable
import pdm.proj.reversi.ui.menu.common.MenuActions

@Composable
fun MenuScreen(vm: MenuScreenViewModel, action: MenuActions) {
    val currentState = vm.state.value
    when (currentState) {
        is MenuScreenState.LoggedIn -> {
            LoggedInView(
                user = currentState.user,
                actions = action,
                showMore = vm.showMore,
                vm = vm
            )
        }

        is MenuScreenState.LoggedOut -> LoggedOutView(
            actions = action,
            showMore = vm.showMore,
            vm = vm
        )
    }
}
package pdm.proj.reversi.ui.favorites.user

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

@Composable
fun UserFavScreen(vm: UserFavViewModel, onNavigateBack: () -> Unit, onGameClick: (String) -> Unit) {
    val state by vm.screenState.collectAsState(UserFavScreenState.Idle)
    when (val currentState = state) {
        is UserFavScreenState.Idle -> IdleView(onNavigateBack)
        is UserFavScreenState.Loading -> LoadingView(onNavigateBack)
        is UserFavScreenState.Loaded -> LoadedView(
            currentState.favorites,
            onNavigateBack,
            onGameClick
        )
        is UserFavScreenState.Error -> ErrorView(currentState.message, onNavigateBack)
        is UserFavScreenState.Empty -> EmptyView(onNavigateBack)
    }
}
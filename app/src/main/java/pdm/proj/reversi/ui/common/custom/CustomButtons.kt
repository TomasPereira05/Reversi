package pdm.proj.reversi.ui.common.custom

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import pdm.proj.reversi.R
import pdm.proj.reversi.ui.menu.MenuScreenViewModel

private val ICON_SIZE = 56.dp
const val NAVIGATE_BACK_TEST_TAG = "NavigateBack"

// Custom ArrowBackButton that uses the ArrowBack icon from the Material Icons library
@Composable
fun BackButton(onClick: () -> Unit) {
    IconButton(onClick, Modifier.testTag(NAVIGATE_BACK_TEST_TAG)) {
        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
    }
}

@Composable
fun RetryButton(onClick: () -> Unit) {
    IconButton(onClick) {
        RetryIcon()
    }
}

@Composable
fun RetryIcon() {
    Icon(
        imageVector = Icons.Default.Autorenew,
        contentDescription = "Retry",
        modifier = Modifier.size(ICON_SIZE),
        tint = Color.Red
    )
}

@Composable
fun InfoButton(onClick: () -> Unit) {
    IconButton(onClick) {
        InfoIcon()
    }
}

@Composable
fun InfoIcon() {
    Image(
        painter = painterResource(id = R.drawable.help_icon),
        modifier = Modifier.size(ICON_SIZE),
        contentDescription = "Info"
    )
}

@Composable
fun LoginButton(onClick: () -> Unit) {
    IconButton(onClick, Modifier.size(ICON_SIZE)) {
        LoginIcon()
    }
}

@Composable
fun LoginIcon() {
    Image(
        painter = painterResource(id = R.drawable.baseline_login_24),
        contentDescription = "Login"
    )
}

@Composable
fun LogoutIcon() {
    Image(
        painter = painterResource(id = R.drawable.baseline_logout_24),
        contentDescription = "Logout"
    )
}

@Composable
fun LogoutButton(viewModel: MenuScreenViewModel) {
    IconButton({ viewModel.logout() }, Modifier.size(ICON_SIZE)) {
        LogoutIcon()
    }
}

@Composable
fun MoreButton(onClick: () -> Unit) {
    IconButton(onClick, Modifier.size(ICON_SIZE)) {
        Icon(Icons.Default.MoreVert, contentDescription = "More options")
    }
}

@Composable
fun SettingsButton(onClick: () -> Unit) {
    IconButton(onClick, Modifier.size(ICON_SIZE)) {
        Icon(Icons.Default.Settings, contentDescription = "Settings")
    }
}

@Composable
fun AboutButton(onClick: () -> Unit) {
    IconButton(onClick, Modifier.size(ICON_SIZE)) {
        Icon(Icons.Default.Info, contentDescription = "About the app")
    }
}
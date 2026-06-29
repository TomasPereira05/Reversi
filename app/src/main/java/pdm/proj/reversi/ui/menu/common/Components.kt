package pdm.proj.reversi.ui.menu.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import pdm.proj.reversi.R
import pdm.proj.reversi.ui.common.custom.AboutButton
import pdm.proj.reversi.ui.common.custom.LogoutButton
import pdm.proj.reversi.ui.common.custom.SettingsButton
import pdm.proj.reversi.ui.menu.MenuScreenViewModel

private val IMAGE_SIZE = 40.dp

@Composable
fun Title() {
    Text(
        text = stringResource(id = R.string.app_name),
        style = CustomTextStyles.Title,
    )
}

@Composable
fun Logo() {
    Image(
        painter = painterResource(id = R.drawable.logo),
        contentDescription = "Reversi logo",
        modifier = Modifier
            .size(300.dp)
            .padding(32.dp)
    )
}

@Composable
fun Singleplayer(onPlayClicked: () -> Unit) {
    Button(
        onClick = { onPlayClicked() },
        colors = ButtonDefaults.textButtonColors(
            containerColor = Color.LightGray,
            contentColor = Color.Black
        ),
        modifier = Modifier.border(2.dp, Color.Transparent, shape = RoundedCornerShape(12.dp))
    ) {
        Text(
            text = "Singleplayer",
            style = CustomTextStyles.Button,
        )
    }
}

@Composable
fun Multiplayer(onPlayClicked: () -> Unit) {
    Button(
        onClick = { onPlayClicked() },
        colors = ButtonDefaults.textButtonColors(
            containerColor = Color.LightGray,
            contentColor = Color.Black
        ),
        modifier = Modifier.border(2.dp, Color.Transparent, shape = RoundedCornerShape(12.dp))
    ) {
        Text(
            text = "Multiplayer",
            style = CustomTextStyles.Button,
        )
    }
}

@Composable
fun Saves(onSavesClicked: () -> Unit) {
    Button(
        onClick = { onSavesClicked() },
        colors = ButtonDefaults.textButtonColors(
            containerColor = Color.LightGray,
            contentColor = Color.Black
        ),
        modifier = Modifier.border(2.dp, Color.Transparent, shape = RoundedCornerShape(12.dp))
    ) {
        Text(
            text = "Saves",
            style = CustomTextStyles.Button,
        )
    }
}

@Composable
fun UserProfile(userAvatar: Int) {
    Image(
        modifier = Modifier
            .clip(CircleShape)
            .size(IMAGE_SIZE)
            .border(2.dp, Color.LightGray, CircleShape),
        painter = painterResource(id = userAvatar),
        contentDescription = "User profile",
        contentScale = ContentScale.Crop
    )
}

@Composable
fun MoreIconMenu(
    showMore: Boolean,
    logIn: Boolean,
    onSettingsClicked: () -> Unit,
    onAboutClicked: () -> Unit,
    vm: MenuScreenViewModel,
) {
    if (showMore) {
        Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Column(
                modifier = Modifier.wrapContentSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SettingsButton { onSettingsClicked() }
                AboutButton { onAboutClicked() }
                if (logIn) {
                    LogoutButton(vm)
                }
            }
        }
    }
}
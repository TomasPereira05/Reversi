package pdm.proj.reversi.ui.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import pdm.proj.reversi.R
import pdm.proj.reversi.comms.UserFirebase
import pdm.proj.reversi.ui.common.custom.Background
import pdm.proj.reversi.ui.common.custom.CustomTopAppBar
import pdm.proj.reversi.ui.common.theme.ReversiTheme

@Composable
fun SettingsScreen(onNavigateBack: () -> Unit, viewModel: SettingsScreenViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(Background())
    ) {
        CustomTopAppBar(
            title = "Settings",
            onNavigateBack = onNavigateBack
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            ThemeSettings(viewModel)
            LanguageSettings()
            HorizontalDivider(thickness = 1.dp, color = Color.Gray)
            UserSetting(viewModel)
        }
    }
}

@Composable
@Preview(showBackground = true, showSystemUi = true)
fun SettingsScreenPreview() {
    val userRepo = UserFirebase(FirebaseFirestore.getInstance(), FirebaseAuth.getInstance())
    val viewModel = SettingsScreenViewModel(userRepo)
    ReversiTheme {
        SettingsScreen(onNavigateBack = {}, viewModel)
    }
}

@Composable
fun UserSetting(vm: SettingsScreenViewModel) {
    var username by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text = "User Settings", style = MaterialTheme.typography.headlineSmall)
        TextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                coroutineScope.launch {
                    vm.updateUsername(username)
                }
            },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Save")
        }
    }
}

@Composable
fun LanguageSettings() {
    var selectedLanguage by remember { mutableStateOf("English") }

    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.baseline_language_24),
            contentDescription = "Language Icon",
            modifier = Modifier.padding(end = 8.dp)
        )
        Text(text = "Language")
        Spacer(modifier = Modifier.weight(1f))
        Button(
            onClick = { selectedLanguage = "English" },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (selectedLanguage == "English") Color.Gray else Color.LightGray
            )
        ) {
            Text("🇬🇧")
        }
        Spacer(modifier = Modifier.width(8.dp))
        Button(
            onClick = { selectedLanguage = "Portuguese" },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (selectedLanguage == "Portuguese") Color.Gray else Color.LightGray
            )
        ) {
            Text("🇵🇹")
        }
    }
}

@Composable
fun ThemeSettings(viewModel: SettingsScreenViewModel) {
    var expanded by remember { mutableStateOf(false) }

    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.outline_brightness_6_24),
            contentDescription = "Theme Icon",
            modifier = Modifier.padding(end = 8.dp)
        )
        Text(text = "Theme")
        Spacer(modifier = Modifier.weight(1f))
        Box {
            Text(
                text = ThemeManager.selectedTheme,
                modifier = Modifier.clickable { expanded = true }
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                DropdownMenuItem(
                    onClick = {
                        viewModel.updateTheme("Dark")
                        expanded = false
                    },
                    text = {
                        Text("Dark")
                    })
                DropdownMenuItem(
                    onClick = {
                        viewModel.updateTheme("Light")
                        expanded = false
                    },
                    text = {
                        Text("Light")
                    })
                DropdownMenuItem(
                    onClick = {
                        viewModel.updateTheme("Automatic")
                        expanded = false
                    },
                    text = {
                        Text("Automatic")
                    })
            }
        }
    }
}



package pdm.proj.reversi.ui.auth

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import pdm.proj.reversi.ui.common.custom.CustomTopAppBar
import pdm.proj.reversi.ui.common.custom.login.BottomComponent
import pdm.proj.reversi.ui.common.custom.login.CheckboxComponent
import pdm.proj.reversi.ui.common.custom.login.HeadingTextComponent
import pdm.proj.reversi.ui.common.custom.login.MyTextFieldComponent
import pdm.proj.reversi.ui.common.custom.login.NormalTextComponent
import pdm.proj.reversi.ui.common.custom.login.PasswordTextFieldComponent

@Composable
fun RegisterView(vm: LoginScreenViewModel, onNavigateBack: () -> Unit, onLogin: () -> Unit) {

    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    Scaffold(
        topBar = {
            CustomTopAppBar(
                title = "Register",
                onNavigateBack = onNavigateBack
            )
        },
        modifier = Modifier
            .fillMaxSize()
            .clickable { focusManager.clearFocus() },
    ) { paddingValues ->
        Surface(
            color = Color.White,
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(28.dp)
            ) {
                NormalTextComponent(value = "Hello there,")
                HeadingTextComponent(value = "Create an Account")
                Spacer(modifier = Modifier.height(25.dp))

                Column {
                    MyTextFieldComponent(
                        labelValue = "Username",
                        icon = Icons.Outlined.Person,
                        textValue = username,
                        onTextChanged = { username = it }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    MyTextFieldComponent(
                        labelValue = "Email",
                        icon = Icons.Outlined.Email,
                        textValue = email,
                        onTextChanged = { email = it }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    PasswordTextFieldComponent(
                        labelValue = "Password",
                        icon = Icons.Outlined.Lock,
                        textValue = password,
                        onTextChanged = { password = it }
                    )
                    CheckboxComponent()
                    BottomComponent(
                        textQuery = "Already have an account? ",
                        textClickable = "Login",
                        action = "Register",
                        onClick = onLogin,
                        onActionClick = {
                            if (email.isNotEmpty() && password.isNotEmpty() && username.isNotEmpty()) {
                                vm.signUp(email, password, username)
                            } else {
                                Log.v(TAG_Loggin, "Email or password or username is empty")
                            }
                        }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PreviewRegisterScreen() {
    // ReversiTheme { RegisterView(onNavigateBack = {}, onLogin = {},) }
}
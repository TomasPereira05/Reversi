package pdm.proj.reversi.ui.auth

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import pdm.proj.reversi.ui.common.custom.Background
import pdm.proj.reversi.ui.common.custom.CustomTopAppBar

@Composable
fun LoadingView(onNavigateBack: () -> Unit, paddingValues: PaddingValues) {
    Scaffold(
        topBar = {
            CustomTopAppBar(
                title = "Login",
                onNavigateBack = onNavigateBack
            )
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPaddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(Background())
                .padding(innerPaddingValues),
            contentAlignment = Alignment.Center
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            CircularProgressIndicator()
        }
    }
}
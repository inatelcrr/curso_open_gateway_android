package br.inatel.ogwcursoandroid

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.inatel.ogwcursoandroid.ui.MainActivityViewModel
import br.inatel.ogwcursoandroid.ui.MainApp
import br.inatel.ogwcursoandroid.ui.theme.OpenGatewayCursoAndroidTheme
import br.inatel.ogwcursoandroid.ui.user.SignInScreen
import dagger.hilt.android.AndroidEntryPoint
import kotlin.getValue

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OpenGatewayCursoAndroidTheme {
                val viewModel: MainActivityViewModel by viewModels()
                val splashScreen = installSplashScreen()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                splashScreen.setKeepOnScreenCondition {
                    uiState.loading
                }

                Surface(
                    modifier = Modifier
                        .fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (uiState.isLogged) {
                        MainApp()
                    } else {
                        SignInScreen()
                    }
                }
            }
        }
    }
}
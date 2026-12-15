package br.inatel.ogwcursoandroid.ui.user

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import br.inatel.ogwcursoandroid.R
import kotlinx.coroutines.flow.collectLatest

@Composable
fun SignInScreen(
    viewModel: SignInViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var errorDialogDetails by remember { mutableStateOf<Pair<String, String>?>(null) }
    var settingsDialogDetails by remember { mutableStateOf<Pair<String, String>?>(null) }

    val settingsDialogTitle = stringResource(R.string.str_open_network_settings)
    val settingsDialogDescription = stringResource(R.string.str_network_settings_instructions)

    LaunchedEffect(Unit) {
        viewModel.eventFlow.collectLatest { event ->
            when (event) {
                is SignInEvent.NavigateToCellularSettings -> {
                    settingsDialogDetails = settingsDialogTitle to settingsDialogDescription
                }

                is SignInEvent.SignInCompleted -> {
                    //Do nothing
                }

                is SignInEvent.SignInError -> {
                    errorDialogDetails = event.title to event.description
                }
            }
        }
    }

    errorDialogDetails?.let {
        AlertDialog(
            onDismissRequest = { errorDialogDetails = null },
            title = { Text(text = it.first) },
            text = { Text(text = it.second) },
            confirmButton = {
                TextButton(onClick = { errorDialogDetails = null }) {
                    Text(stringResource(R.string.str_ok))
                }
            }
        )
    }

    settingsDialogDetails?.let {
        AlertDialog(
            onDismissRequest = { settingsDialogDetails = null },
            title = { Text(text = it.first) },
            text = { Text(text = it.second) },
            confirmButton = {
                TextButton(onClick = {
                    val intent = Intent(Settings.ACTION_WIFI_SETTINGS)
                    context.startActivity(intent)
                }) {
                    Text(stringResource(R.string.str_open_settings))
                }
            },
            dismissButton = {
                TextButton(onClick = { settingsDialogDetails = null }) {
                    Text(stringResource(R.string.str_cancel))
                }
            }
        )
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        SignInContent(
            uiState = uiState,
            onPhoneNumberChange = { phoneNumber ->
                viewModel.updateUiState(uiState.signInDetails.copy(phoneNumber = phoneNumber))
            },
            onSignInClick = {
                viewModel.initiateSignIn()
            },
        )

        if (uiState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.width(64.dp),
                color = MaterialTheme.colorScheme.secondary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
        }
    }
}

@Composable
private fun SignInContent(
    uiState: SignInUiState,
    onPhoneNumberChange: (String) -> Unit,
    onSignInClick: () -> Unit,
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(vertical = 64.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.str_sign_in),
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = stringResource(R.string.str_enter_your_phone_number),
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = uiState.signInDetails.phoneNumber,
            onValueChange = onPhoneNumberChange,
            placeholder = {
                Text(
                    text = "+5535999999888",
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
                )
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.str_phone_number)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                keyboardController?.hide()
                onSignInClick()
            },
            enabled = uiState.isValidInput && !uiState.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.str_sign_in))
        }
    }
}

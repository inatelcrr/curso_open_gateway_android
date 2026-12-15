package br.inatel.ogwcursoandroid.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import br.inatel.ogwcursoandroid.R

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onUserInfoClick: () -> Unit = {},
    onUserRegistrationClick: () -> Unit = {},
    onRidesClick: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = modifier,
    ) { contentPadding ->
        HomeContent(
            phoneNumber = uiState.phoneNumber,
            onUserInfoClick = onUserInfoClick,
            onUserRegistrationClick = onUserRegistrationClick,
            onRidesClick = onRidesClick,
            modifier = Modifier.padding(contentPadding)
        )
    }
}

@Composable
private fun HomeContent(
    phoneNumber: String,
    onUserInfoClick: () -> Unit,
    onUserRegistrationClick: () -> Unit,
    onRidesClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.str_bem_vindo),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        if (phoneNumber.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.str_autenticado_com, phoneNumber),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.str_demo_welcome),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = stringResource(R.string.str_acoes_disponiveis),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(16.dp))

        HomeActionCard(
            title = stringResource(R.string.str_user_info),
            description = stringResource(R.string.str_veja_as_suas_informacoes),
            onClick = onUserInfoClick
        )

        Spacer(modifier = Modifier.height(12.dp))

        HomeActionCard(
            title = stringResource(R.string.str_user_registration),
            description = stringResource(R.string.str_valide_seus_dados_cadastrais),
            onClick = onUserRegistrationClick
        )

        Spacer(modifier = Modifier.height(12.dp))

        HomeActionCard(
            title = stringResource(R.string.ride),
            description = stringResource(R.string.str_visualize_as_caronas_disponiveis),
            onClick = onRidesClick
        )
    }
}

@Composable
private fun HomeActionCard(
    title: String,
    description: String,
    onClick: () -> Unit
) {
    OutlinedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

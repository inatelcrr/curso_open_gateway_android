package br.inatel.ogwcursoandroid.ui.ride

import android.os.Parcelable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.inatel.ogwcursoandroid.R
import br.inatel.ogwcursoandroid.services.network.ride.dto.DriverVerifications
import br.inatel.ogwcursoandroid.services.network.ride.dto.PassengerVerifications
import br.inatel.ogwcursoandroid.services.network.ride.dto.RideSharingErrorStatus
import kotlinx.parcelize.Parcelize

@Parcelize
data class RideDetail(
    val rideId: String,
    val origin: String,
    val destination: String,
    val car: String,
    val driver: String,
    val driverPhoneNumber: String
) : Parcelable

@Composable
fun RideDetailScreen(
    ride: RideDetail,
    viewModel: RideDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(ride) {
        viewModel.clearState()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        RideInfoCard(ride)

        Button(
            onClick = { viewModel.takeRide(ride.rideId) },
            enabled = !uiState.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(R.string.str_verificar_carona))
        }

        if (uiState.isLoading) {
            CircularProgressIndicator()
        }

        uiState.message?.let {
            Text(
                text = it,
                color = if (uiState.error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }

        uiState.passengerVerifications?.let {
            PassengerVerificationsCard(it)
        }

        uiState.driverVerifications?.let {
            DriverVerificationsCard(it)
        }

        if (uiState.errorStatus != RideSharingErrorStatus.NONE) {
            ErrorStatusCard(uiState.errorStatus)
        }
    }
}

@Composable
fun RideInfoCard(ride: RideDetail) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.str_detalhes_da_carona),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            HorizontalDivider(thickness = 0.5.dp)
            Text(text = stringResource(R.string.str_carro, ride.car), style = MaterialTheme.typography.bodyLarge)
            Text(text = stringResource(R.string.str_motorista, ride.driver), style = MaterialTheme.typography.bodyMedium)
            Text(text = stringResource(R.string.str_telefone_do_motorista, ride.driverPhoneNumber), style = MaterialTheme.typography.bodyMedium)
            Text(text = stringResource(R.string.str_origem, ride.origin), style = MaterialTheme.typography.bodyMedium)
            Text(text = stringResource(R.string.str_destino, ride.destination), style = MaterialTheme.typography.bodyMedium)
            Text(
                text = stringResource(R.string.str_id, ride.rideId),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}

@Composable
fun PassengerVerificationsCard(verifications: PassengerVerifications) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.str_verifica_es_do_passageiro),
                style = MaterialTheme.typography.titleMedium
            )
            Text(text = stringResource(
                R.string.str_numero_de_telefone_verificado,
                verifications.phoneNumberVerified.toYesNo()
            ))
            Text(text = stringResource(
                R.string.str_data_de_troca_de_cart_o_sim_valida,
                verifications.simSwapValid.toYesNo()
            ))
            Text(text = stringResource(
                R.string.str_data_de_troca_de_cartao_sim_de_dispositivo_valida,
                verifications.deviceSwapValid.toYesNo()
            ))
            Text(text = stringResource(
                R.string.str_registro_do_passageiro_valido,
                verifications.userRegistrationValid.toYesNo()
            ))
            Text(text = stringResource(
                R.string.str_autorizado_a_solicitar_a_carona,
                verifications.approved.toYesNo()
            ))
        }
    }
}

@Composable
fun DriverVerificationsCard(verifications: DriverVerifications) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.str_verificaoes_do_motorista),
                style = MaterialTheme.typography.titleMedium
            )
            Text(text = stringResource(
                R.string.str_trocou_de_cartao_sim_recentemente,
                verifications.simSwaped.toYesNo()
            ))
            Text(text = stringResource(
                R.string.str_ligacao_em_progresso,
                verifications.callInProgress.toYesNo()
            ))
            Text(text = stringResource(
                R.string.str_uma_linha_antiga,
                verifications.kycTenureValid.toYesNo()
            ))
        }
    }
}

fun Boolean?.toYesNo(): String = when (this) {
    true -> "Sim"
    false -> "Não"
    null -> "Indefinido"
}

@Composable
fun ErrorStatusCard(errorStatus: RideSharingErrorStatus) {
    val errorStr = when (errorStatus) {
        RideSharingErrorStatus.NONE -> stringResource(R.string.str_nenhum)
        RideSharingErrorStatus.TRANSACTION_NOT_FOUND -> stringResource(R.string.str_transacao_nao_encontrada)
        RideSharingErrorStatus.WRONG_FLOW_TYPE -> stringResource(R.string.str_fluxo_errado)
        RideSharingErrorStatus.WRONG_PHONE_NUMBER -> stringResource(R.string.str_telefone_errado)
        RideSharingErrorStatus.NO_AUTHORIZATION_CODE -> stringResource(R.string.str_sem_cadigo_de_autorizacao_do_open_gateway)
        RideSharingErrorStatus.RIDE_NOT_FOUND -> stringResource(R.string.strcarona_nao_encontrada)
        RideSharingErrorStatus.PASSENGER_REGISTRATION_NOT_FOUND -> stringResource(R.string.strregistro_de_passageiro_nao_encontrado)
        RideSharingErrorStatus.PASSENGER_NAME_NOT_MATCH -> stringResource(R.string.nome_do_passageiro_nao_confere)
        RideSharingErrorStatus.PASSENGER_DOCUMENT_NOT_MATCH -> stringResource(R.string.str_documento_do_passageiro_nao_confere)
        RideSharingErrorStatus.PASSENGER_VERIFICATIONS_FAILED -> stringResource(R.string.str_falha_nas_verificacoes_do_passageiro)
    }
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.str_status_de_erro),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.error
            )
            Text(text = stringResource(R.string.str_erro, errorStr))
        }
    }
}

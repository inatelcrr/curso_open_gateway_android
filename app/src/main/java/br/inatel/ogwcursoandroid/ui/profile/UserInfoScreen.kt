package br.inatel.ogwcursoandroid.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import br.inatel.ogwcursoandroid.services.network.userphoneinfo.dto.UserPhoneInfoGrantedScope
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun UserInfoScreen(
    viewModel: UserInfoViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchUserPhoneInfo()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
        ,
        contentAlignment = Alignment.Center
    ) {
        when {
            uiState.isLoading -> {
                CircularProgressIndicator()
            }
            uiState.errorMessage != null -> {
                Text(
                    text = uiState.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }
            uiState.userPhoneInfoContent != null -> {
                UserInfoContent(userPhoneInfo = uiState.userPhoneInfoContent!!)
            }
            else -> {
                Text(stringResource(R.string.str_no_user_information_available))
            }
        }
    }
}

@Composable
private fun UserInfoContent(userPhoneInfo: UserPhoneInfoContent) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            InfoSection {
                InfoRow(stringResource(R.string.phone_number_label), userPhoneInfo.phoneNumber)
            }
        }

        item {
            InfoSection(title = stringResource(R.string.status_label)) {
                InfoRow(stringResource(R.string.granted_scope_label),
                    when (userPhoneInfo.grantedScope) {
                        UserPhoneInfoGrantedScope.READ -> stringResource(
                            R.string.str_read
                        )
                        UserPhoneInfoGrantedScope.READ_WRITE -> stringResource(
                            R.string.str_read_write
                        )
                        else -> stringResource(R.string.str_unknown)
                    }
                )
            }
        }

        item {
            InfoSection(title = stringResource(R.string.open_gateway_label)) {
                userPhoneInfo.latestOpenGatewayVerification?.let {
                    InfoRow(stringResource(R.string.latest_verification_label), formatDate(it))
                }
                userPhoneInfo.isSimSwapValid?.let {
                    InfoRow(stringResource(R.string.sim_swap_valid_label), if (it) "Yes" else "No")
                }
                userPhoneInfo.latestSimSwapChange?.let {
                    InfoRow(stringResource(R.string.latest_sim_swap_label), formatDate(it))
                }
                userPhoneInfo.isDeviceSwapValid?.let {
                    InfoRow(stringResource(R.string.device_swap_valid_label), if (it) "Yes" else "No")
                }
                userPhoneInfo.latestDeviceSwap?.let {
                    InfoRow(stringResource(R.string.latest_device_swap_label), formatDate(it))
                }
                userPhoneInfo.isNumberVerificationValid?.let {
                    InfoRow(stringResource(R.string.number_verification_valid_label), if (it) "Yes" else "No")
                }
            }
        }

        item {
            InfoSection {
                InfoRow(stringResource(R.string.created_at_label), formatDate(userPhoneInfo.createdAt))
            }
        }

        item {
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
fun InfoRow(label: String, value: String?) {
    if (!value.isNullOrEmpty()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End
            )
        }
    }
}

@Composable
fun InfoSection(
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            if (title != null) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(8.dp))
            }
            content()
        }
    }
}


fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy, h:mm a", Locale.getDefault())
    val date = Date(timestamp)
    return sdf.format(date)
}


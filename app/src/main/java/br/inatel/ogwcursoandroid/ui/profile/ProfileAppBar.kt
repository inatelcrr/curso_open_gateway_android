package br.inatel.ogwcursoandroid.ui.profile

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import br.inatel.ogwcursoandroid.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileAppBar(
    title: String,
    modifier: Modifier = Modifier,
    showValidateKycInfo: Boolean = true,
    enableValidateKycInfoButton: Boolean = true,
    showBackButton: Boolean = true,
    onValidateKycInfoClick: () -> Unit,
    onBackClick: () -> Unit,
) {
    CenterAlignedTopAppBar(
        modifier = modifier,
        title = {
            Text(text = title)
        },
        actions = {
            if (showValidateKycInfo) {
                IconButton(onClick = onValidateKycInfoClick, enabled = enableValidateKycInfoButton) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = stringResource(R.string.str_validate_kyc_info)
                    )
                }
            }
        },
        navigationIcon = {
            if (showBackButton) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.str_back)
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
        ),
    )
}

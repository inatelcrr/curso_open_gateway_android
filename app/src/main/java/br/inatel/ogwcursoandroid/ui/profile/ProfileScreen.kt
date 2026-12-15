package br.inatel.ogwcursoandroid.ui.profile

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.layout.rememberPaneExpansionState
import androidx.compose.material3.adaptive.navigation.BackNavigationBehavior
import androidx.compose.material3.adaptive.navigation.NavigableListDetailPaneScaffold
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import br.inatel.ogwcursoandroid.R
import br.inatel.ogwcursoandroid.services.authentication.SignOutResult
import br.inatel.ogwcursoandroid.ui.navigation.ProfileDetailPaneDestination
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    initialDestination: ProfileDetailPaneDestination? = null,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val userRegistrationViewModel: UserRegistrationViewModel = hiltViewModel()
    val coroutineScope = rememberCoroutineScope()
    val scaffoldNavigator = rememberListDetailPaneScaffoldNavigator<ProfileDetailPaneDestination>()
    var enableSignOut by rememberSaveable { mutableStateOf(true) }
    var errorDialogDetails by remember { mutableStateOf<Pair<String, String>?>(null) }

    val userRegistrationUiState by userRegistrationViewModel.uiState.collectAsState()

    val paneExpansionState = rememberPaneExpansionState()
    LaunchedEffect(Unit) {
        paneExpansionState.setFirstPaneProportion(0.25f)
    }

    LaunchedEffect(initialDestination) {
        initialDestination?.let {
            scaffoldNavigator.navigateTo(
                ListDetailPaneScaffoldRole.Detail,
                it
            )
        }
    }

    Scaffold(
        modifier = modifier
        ,
        topBar = {
            val title = when (scaffoldNavigator.currentDestination?.contentKey) {
                ProfileDetailPaneDestination.UserInfo -> stringResource(R.string.user_info_title)
                ProfileDetailPaneDestination.UserRegistration -> stringResource(R.string.user_registration_title)
                else -> stringResource(R.string.profile_title)
            }
            ProfileAppBar(
                title = title,
                showValidateKycInfo = scaffoldNavigator.currentDestination?.contentKey == ProfileDetailPaneDestination.UserRegistration,
                enableValidateKycInfoButton = !userRegistrationUiState.isValidating,
                showBackButton = scaffoldNavigator.canNavigateBack() &&
                        scaffoldNavigator.scaffoldValue[ListDetailPaneScaffoldRole.List] != PaneAdaptedValue.Expanded,
                onValidateKycInfoClick = {
                    keyboardController?.hide()
                    userRegistrationViewModel.validateKycMatchInfo()
                },
                onBackClick = {
                    if (scaffoldNavigator.canNavigateBack()) {
                        coroutineScope.launch {
                            scaffoldNavigator.navigateBack(BackNavigationBehavior.PopUntilScaffoldValueChange)
                        }
                    }
                }
            )
        },
    ) { contentPadding ->
        Box(
            modifier = Modifier
                .padding(contentPadding)
                .padding(horizontal = 16.dp)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            NavigableListDetailPaneScaffold(
                navigator = scaffoldNavigator,
                paneExpansionState = paneExpansionState,
                listPane = {
                    AnimatedPane {
                        ProfileContent(
                            enableSignOut = enableSignOut,
                            onUserInfoClick = {
                                coroutineScope.launch {
                                    scaffoldNavigator.navigateTo(
                                        ListDetailPaneScaffoldRole.Detail,
                                        ProfileDetailPaneDestination.UserInfo
                                    )
                                }
                            },
                            onUserRegistrationClick = {
                                coroutineScope.launch {
                                    scaffoldNavigator.navigateTo(
                                        ListDetailPaneScaffoldRole.Detail,
                                        ProfileDetailPaneDestination.UserRegistration
                                    )
                                }
                            },
                            onSignOutClick = {
                                coroutineScope.launch {
                                    enableSignOut = false
                                    val signOutResult = viewModel.signOut()
                                    enableSignOut = true
                                    when (signOutResult) {
                                        is SignOutResult.SignOutSucceed -> {
                                            //Do nothing
                                        }

                                        is SignOutResult.SignOutError -> {
                                            errorDialogDetails =
                                                signOutResult.title to signOutResult.description
                                        }
                                    }
                                }
                            },
                        )
                    }
                },
                detailPane = {
                    AnimatedPane {
                        scaffoldNavigator.currentDestination?.contentKey?.let { destination ->
                            when (destination) {
                                ProfileDetailPaneDestination.UserInfo -> UserInfoScreen()
                                ProfileDetailPaneDestination.UserRegistration -> UserRegistrationScreen(
                                    viewModel = userRegistrationViewModel
                                )
                            }
                        }
                    }
                },
            )

            if (!enableSignOut) {
                CircularProgressIndicator(
                    modifier = Modifier.width(64.dp),
                    color = MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
            }

            if (errorDialogDetails != null) {
                AlertDialog(
                    onDismissRequest = { errorDialogDetails = null },
                    title = { Text(text = errorDialogDetails!!.first) },
                    text = { Text(text = errorDialogDetails!!.second) },
                    confirmButton = {
                        TextButton(onClick = { errorDialogDetails = null }) {
                            Text(stringResource(R.string.str_ok))
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun ProfileContent(
    enableSignOut: Boolean,
    onSignOutClick: () -> Unit,
    onUserInfoClick: () -> Unit,
    onUserRegistrationClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
        ,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Button(
            onClick = onUserInfoClick,
            modifier = Modifier
                .fillMaxWidth()
            ,
        ) {
            Text(stringResource(R.string.str_user_info))
        }

        Spacer(modifier = Modifier.padding(8.dp))

        Button(
            onClick = onUserRegistrationClick,
            modifier = Modifier
                .fillMaxWidth()
            ,
        ) {
            Text(stringResource(R.string.str_user_registration))
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onSignOutClick,
            enabled = enableSignOut,
            shape = MaterialTheme.shapes.small,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Red,
                contentColor = Color.White
            ),
            modifier = Modifier
                .padding(top = 16.dp, bottom = 32.dp)
                .widthIn(max = 320.dp),
        ) {
            Text(text = stringResource(R.string.str_sign_out))
        }
    }
}
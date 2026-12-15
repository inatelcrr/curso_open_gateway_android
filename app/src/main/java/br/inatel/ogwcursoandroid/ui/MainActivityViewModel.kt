package br.inatel.ogwcursoandroid.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.inatel.ogwcursoandroid.services.authentication.AuthenticationManager
import br.inatel.ogwcursoandroid.services.preferences.EncryptedPreferenceKeys
import br.inatel.ogwcursoandroid.services.preferences.EncryptedPreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import kotlinx.coroutines.flow.flow

@HiltViewModel
class MainActivityViewModel @Inject constructor(
    private val authenticationManager: AuthenticationManager,
    private val encryptedPreferencesManager: EncryptedPreferencesManager,
) : ViewModel() {
    val uiState = flow {
        authenticationManager.isLogged.collect { isLogged ->
            if (isLogged) {
                authenticationManager.userAuthenticationInfo.phoneNumber?.let { currentPhoneNumber ->
                    val authenticatedPhoneNumber = encryptedPreferencesManager.getValue(EncryptedPreferenceKeys.AuthenticatedPhoneNumber)
                    if (authenticatedPhoneNumber == null || authenticatedPhoneNumber != currentPhoneNumber) {
                        encryptedPreferencesManager.saveValue(currentPhoneNumber, EncryptedPreferenceKeys.AuthenticatedPhoneNumber)
                    }
                }
            }

            emit (MainUiState(
                loading = false,
                isLogged = isLogged,
            ))
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = MainUiState(
            loading = true,
            isLogged = false,
        )
    )

}

data class MainUiState(
    val loading: Boolean = true,
    val isLogged: Boolean = false,
)

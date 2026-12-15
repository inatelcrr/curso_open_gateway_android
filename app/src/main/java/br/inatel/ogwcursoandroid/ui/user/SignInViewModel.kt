package br.inatel.ogwcursoandroid.ui.user

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.inatel.ogwcursoandroid.R
import br.inatel.ogwcursoandroid.services.authentication.AuthenticationManager
import br.inatel.ogwcursoandroid.services.authentication.SignInResult
import br.inatel.ogwcursoandroid.services.authentication.SignUpResult
import br.inatel.ogwcursoandroid.services.authentication.UserRegisteredResult
import br.inatel.ogwcursoandroid.services.network.NetworkManager
import br.inatel.ogwcursoandroid.services.preferences.EncryptedPreferenceKeys
import br.inatel.ogwcursoandroid.services.preferences.EncryptedPreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class SignInViewModel @Inject constructor(
    private val authenticationManager: AuthenticationManager,
    private val networkManager: NetworkManager,
    private val encryptedPreferencesManager: EncryptedPreferencesManager,
    @param:ApplicationContext private val context: Context
) : ViewModel() {
    private val _uiState = MutableStateFlow(SignInUiState(SignInDetails()))
    val uiState: StateFlow<SignInUiState> = _uiState.asStateFlow()

    private val _eventFlow = MutableSharedFlow<SignInEvent>()
    val eventFlow = _eventFlow.asSharedFlow()

    init {
        val tempPhoneNumber = encryptedPreferencesManager.getValue(EncryptedPreferenceKeys.TempPhoneNumber)
        tempPhoneNumber?.let { phoneNumber ->
            val newSignInDetails = SignInDetails(
                phoneNumber = phoneNumber,
            )
            _uiState.update { it.copy(
                isValidInput = this.validateInput(newSignInDetails),
                signInDetails = newSignInDetails
            )}
        }
    }

    fun initiateSignIn() {
        if (networkManager.isCellularAvailable(context)) {
            encryptedPreferencesManager.saveValue(uiState.value.signInDetails.phoneNumber, EncryptedPreferenceKeys.TempPhoneNumber)
            _uiState.update { it.copy(isLoading = true) }
            viewModelScope.launch {
                val userRegisteredResult = withContext(Dispatchers.IO) {
                    authenticationManager.isUserRegistered(
                        _uiState.value.signInDetails.phoneNumber,
                    )
                }
                var isUserRegistered = when (userRegisteredResult) {
                    is UserRegisteredResult.UserRegistered -> {
                        userRegisteredResult.isUserRegistered
                    }

                    is UserRegisteredResult.UserRegisteredError -> {
                        _eventFlow.emit(
                            SignInEvent.SignInError(
                                userRegisteredResult.title,
                                userRegisteredResult.description
                            )
                        )
                        false
                    }
                }

                if (!isUserRegistered) {
                    val result = withContext(Dispatchers.IO) {
                        authenticationManager.signUp(
                            _uiState.value.signInDetails.phoneNumber,
                        )
                    }
                    isUserRegistered = when (result) {
                        is SignUpResult.SignUpCompleted -> {
                            true
                        }

                        is SignUpResult.UserAlreadyExists -> {
                            true
                        }

                        is SignUpResult.CellularNetworkInterfaceNotAvailable -> {
                            _eventFlow.emit(SignInEvent.NavigateToCellularSettings(result.description))
                            false
                        }

                        is SignUpResult.SignUpError -> {
                            _eventFlow.emit(
                                SignInEvent.SignInError(
                                    result.title,
                                    result.description
                                )
                            )
                            false
                        }
                    }
                }

                if (isUserRegistered) {
                    val result = withContext(Dispatchers.IO) {
                        authenticationManager.signIn(
                            _uiState.value.signInDetails.phoneNumber,
                        )
                    }
                    when (result) {
                        is SignInResult.SignInCompleted -> {
                            _eventFlow.emit(SignInEvent.SignInCompleted)
                        }

                        is SignInResult.CellularNetworkInterfaceNotAvailable ->
                            _eventFlow.emit(SignInEvent.NavigateToCellularSettings(result.description))

                        is SignInResult.SignInError ->
                            _eventFlow.emit(
                                SignInEvent.SignInError(
                                    result.title,
                                    result.description
                                )
                            )
                    }
                }
                _uiState.update { it.copy(isLoading = false) }
            }
        } else {
            viewModelScope.launch {
                _eventFlow.emit(SignInEvent.NavigateToCellularSettings(context.getString(R.string.str_cellular_network_not_current_available)))
            }
        }
    }

    fun updateUiState(newSignInDetails: SignInDetails) {
        _uiState.update { currentState ->
            currentState.copy(
                signInDetails = newSignInDetails,
                isValidInput = this.validateInput(newSignInDetails)
            )
        }
    }

    private fun validateInput(signInDetails: SignInDetails): Boolean {
        return with(signInDetails) {
            val phoneRegex = Regex("^\\+[0-9]{1,3}[0-9]{7,14}$")
            phoneNumber.isNotBlank() && phoneRegex.matches(phoneNumber)
        }
    }

}

data class SignInUiState(
    val signInDetails: SignInDetails,
    val isValidInput: Boolean = false,
    val isLoading: Boolean = false
)

data class SignInDetails(
    val phoneNumber: String = "",
)

sealed interface SignInEvent {
    data object SignInCompleted : SignInEvent
    data class NavigateToCellularSettings(val description: String) : SignInEvent
    data class SignInError(val title: String, val description: String) : SignInEvent
}

package br.inatel.ogwcursoandroid.ui.profile

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.inatel.ogwcursoandroid.R
import br.inatel.ogwcursoandroid.services.authentication.AuthenticationManager
import br.inatel.ogwcursoandroid.services.authentication.AuthorizationCodeTransactionResult
import br.inatel.ogwcursoandroid.services.kycmatch.FetchKycMatchApiResult
import br.inatel.ogwcursoandroid.services.kycmatch.KycMatchManager
import br.inatel.ogwcursoandroid.services.kycmatch.ValidateKycMatchApiResult
import br.inatel.ogwcursoandroid.services.network.authentication.dto.AuthorizationCodeFlow
import br.inatel.ogwcursoandroid.services.network.kycmatch.dto.KycMatchApiRequest
import br.inatel.ogwcursoandroid.services.network.kycmatch.dto.KycMatchApiResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserRegistrationViewModel @Inject constructor(
    private val authenticationManager: AuthenticationManager,
    private val kycMatchManager: KycMatchManager,
    @param:ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserRegistrationUiState(UserRegistrationContent()))
    val uiState: StateFlow<UserRegistrationUiState> = _uiState.asStateFlow()

    private val _uiDetailsState = MutableStateFlow(UserRegistrationDetails())
    val uiDetailsState: StateFlow<UserRegistrationDetails> = _uiDetailsState.asStateFlow()

    private val _kycValidationEventFlow = MutableSharedFlow<ValidateKycMatchResult>()
    val kycValidationEventFlow = _kycValidationEventFlow.asSharedFlow()

    init {
        observeLoginStatus()
    }

    private fun observeLoginStatus() {
        viewModelScope.launch {
            authenticationManager.isLogged.collect { loggedIn ->
                if (!loggedIn) {
                    clearState()
                }
            }
        }
    }

    fun validateKycMatchInfo() {
        val userName = authenticationManager.userAuthenticationInfo.userName
        val phoneNumber = authenticationManager.userAuthenticationInfo.phoneNumber

        if (userName == null || phoneNumber == null) {
            viewModelScope.launch {
                _kycValidationEventFlow.emit(
                    ValidateKycMatchResult.Error(
                        context.getString(R.string.str_failed_to_validate_your_records),
                        context.getString(R.string.str_user_not_logged_in)
                    )
                )
            }
        } else {
            viewModelScope.launch {
                _uiState.update { it.copy(isValidating = true) }
                val authorizationCodeTransactionResult =
                    authenticationManager.startAuthorizationCodeFlow(
                        phoneNumber,
                        AuthorizationCodeFlow.USER_REGISTRATION
                    )
                when (authorizationCodeTransactionResult) {
                    is AuthorizationCodeTransactionResult.Ok -> {
                        val kycMatchApiResult = kycMatchManager.validateKycMatch(
                            kycMatchApiRequest = userRegistrationContentToKycMatchApiRequest(
                                authorizationCodeTransactionResult.authorizationCodeTransactionResponse.transactionId,
                                uiState.value.userRegistrationContent
                            )
                        )
                        when (kycMatchApiResult) {
                            is ValidateKycMatchApiResult.ValidateKycMatchCompleted -> {
                                updateUiDetailsState(kycMatchApiResult.kycMatchApiResponse)
                                _kycValidationEventFlow.emit(ValidateKycMatchResult.Succeed)
                            }
                            is ValidateKycMatchApiResult.TooManyRequests -> {
                                //Do Nothing
                            }
                            is ValidateKycMatchApiResult.ValidateKycMatchError -> {
                                _kycValidationEventFlow.emit(ValidateKycMatchResult.Error(kycMatchApiResult.title, kycMatchApiResult.description))
                            }
                        }
                    }

                    is AuthorizationCodeTransactionResult.Error -> {
                        _kycValidationEventFlow.emit(
                            ValidateKycMatchResult.Error(authorizationCodeTransactionResult.title, authorizationCodeTransactionResult.description)
                        )
                    }

                    is AuthorizationCodeTransactionResult.UnsupportedFlow -> {
                        _kycValidationEventFlow.emit(ValidateKycMatchResult.Error(authorizationCodeTransactionResult.title, authorizationCodeTransactionResult.description))
                    }
                }
                _uiState.update { it.copy(isValidating = false) }
            }
        }
    }

    fun fetchKycMatchInfo() {
        _uiState.update {
            it.copy(
                isLoading = true,
                error = false,
                message = null
            )
        }
        val userName = authenticationManager.userAuthenticationInfo.userName

        if (userName == null) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    error = true,
                    message = context.getString(R.string.str_user_not_logged_in)
                )
            }
            return
        }

        viewModelScope.launch {
            var kycMatchApiResponse: KycMatchApiResponse? = null
            when(val fetchKycMatchResult = kycMatchManager.fetchKycMatch()) {
                is FetchKycMatchApiResult.FetchKycMatchCompleted -> {
                    kycMatchApiResponse = fetchKycMatchResult.kycMatchApiResponse
                }
                else -> {
                    //Do Nothing
                }
            }

            if (kycMatchApiResponse != null) {
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        error = false,
                        message = null,
                        userRegistrationContent = kycMatchApiResponseToUserRegistrationContent(
                            kycMatchApiResponse
                        )
                    )
                }
                updateUiDetailsState(kycMatchApiResponse)
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = true,
                        message = context.getString(R.string.str_failed_to_load_user_information)
                    )
                }
            }
        }
    }

    fun updateUiState(userRegistrationContent: UserRegistrationContent) {
        _uiState.update { currentState ->
            currentState.copy(
                userRegistrationContent = userRegistrationContent,
            )
        }
    }

    private fun updateUiDetailsState(kycMatchApiResponse:  KycMatchApiResponse) {
        _uiDetailsState.value = UserRegistrationDetails(
            validatedAt = kycMatchApiResponse.validatedAt,
            name = UserRegistrationInfo(
                isApproved = kycMatchApiResponse.name?.isApproved ?: false,
                isChecked = kycMatchApiResponse.name?.isChecked ?: false,
                isAvailable = kycMatchApiResponse.name?.isAvailable ?: false,
                match = kycMatchApiResponse.name?.match ?: false,
                matchScore = kycMatchApiResponse.name?.matchScore ?: 0
            ),
            idDocument = UserRegistrationInfo(
                isApproved = kycMatchApiResponse.idDocument?.isApproved ?: false,
                isChecked = kycMatchApiResponse.idDocument?.isChecked ?: false,
                isAvailable = kycMatchApiResponse.idDocument?.isAvailable ?: false,
                match = kycMatchApiResponse.idDocument?.match ?: false,
                matchScore = kycMatchApiResponse.idDocument?.matchScore ?: 0
            ),
            email = UserRegistrationInfo(
                isApproved = kycMatchApiResponse.email?.isApproved ?: false,
                isChecked = kycMatchApiResponse.email?.isChecked ?: false,
                isAvailable = kycMatchApiResponse.email?.isAvailable ?: false,
                match = kycMatchApiResponse.email?.match ?: false,
                matchScore = kycMatchApiResponse.email?.matchScore ?: 0
            ),
            streetName = UserRegistrationInfo(
                isApproved = kycMatchApiResponse.streetName?.isApproved ?: false,
                isChecked = kycMatchApiResponse.streetName?.isChecked ?: false,
                isAvailable = kycMatchApiResponse.streetName?.isAvailable ?: false,
                match = kycMatchApiResponse.streetName?.match ?: false,
                matchScore = kycMatchApiResponse.streetName?.matchScore ?: 0
            ),
            streetNumber = UserRegistrationInfo(
                isApproved = kycMatchApiResponse.streetNumber?.isApproved ?: false,
                isChecked = kycMatchApiResponse.streetNumber?.isChecked ?: false,
                isAvailable = kycMatchApiResponse.streetNumber?.isAvailable ?: false,
                match = kycMatchApiResponse.streetNumber?.match ?: false,
                matchScore = kycMatchApiResponse.streetNumber?.matchScore ?: 0
            ),
        )
    }

    private fun kycMatchApiResponseToUserRegistrationContent(kycMatchApiResponse:  KycMatchApiResponse): UserRegistrationContent {
        return UserRegistrationContent(
            name = kycMatchApiResponse.name?.content ?: "",
            idDocument = kycMatchApiResponse.idDocument?.content ?: "",
            email = kycMatchApiResponse.email?.content ?: "",
            streetName = kycMatchApiResponse.streetName?.content ?: "",
            streetNumber = kycMatchApiResponse.streetNumber?.content ?: "",
        )
    }

    private fun userRegistrationContentToKycMatchApiRequest(transactionId: String, userRegistrationContent: UserRegistrationContent): KycMatchApiRequest {
        return KycMatchApiRequest(
            name = userRegistrationContent.name.ifEmpty { null },
            idDocument = userRegistrationContent.idDocument.ifEmpty { null },
            email = userRegistrationContent.email.ifEmpty { null },
            streetName = userRegistrationContent.streetName.ifEmpty { null },
            streetNumber = userRegistrationContent.streetNumber.ifEmpty { null },
            transactionId = transactionId,
        )
    }

    private fun clearState() {
        _uiState.update {
            UserRegistrationUiState(
                userRegistrationContent = UserRegistrationContent(),
                isLoading = false,
                isValidating = false,
                error = false,
                message = null
            )
        }
        _uiDetailsState.update {
            UserRegistrationDetails()
        }
    }
}

data class UserRegistrationUiState(
    val userRegistrationContent: UserRegistrationContent,
    val isValidating: Boolean = false,
    val isLoading: Boolean = true,
    val error: Boolean = false,
    val message: String? = null
)

data class UserRegistrationContent(
    val name: String = "",
    val idDocument: String = "",
    val email: String = "",
    val streetName: String = "",
    val streetNumber: String = "",
)

data class UserRegistrationInfo(
    val match: Boolean = false,
    val matchScore: Int = 0,
    val isApproved: Boolean = false,
    val isChecked: Boolean = false,
    val isAvailable: Boolean = false
)

data class UserRegistrationDetails(
    val validatedAt: Long = 0,
    val name: UserRegistrationInfo = UserRegistrationInfo(),
    val idDocument: UserRegistrationInfo = UserRegistrationInfo(),
    val email: UserRegistrationInfo = UserRegistrationInfo(),
    val streetName: UserRegistrationInfo = UserRegistrationInfo(),
    val streetNumber: UserRegistrationInfo = UserRegistrationInfo(),
)

sealed interface ValidateKycMatchResult {
    data object Succeed : ValidateKycMatchResult
    data class Error(val title: String, val description: String) : ValidateKycMatchResult
}

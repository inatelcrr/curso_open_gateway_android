package br.inatel.ogwcursoandroid.ui.profile

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.inatel.ogwcursoandroid.R
import br.inatel.ogwcursoandroid.services.authentication.AuthenticationManager
import br.inatel.ogwcursoandroid.services.network.userphoneinfo.dto.UserPhoneInfoApiResponse
import br.inatel.ogwcursoandroid.services.network.userphoneinfo.dto.UserPhoneInfoGrantedScope
import br.inatel.ogwcursoandroid.services.user.FetchUserPhoneInfoApiResult
import br.inatel.ogwcursoandroid.services.user.UserManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.Long
import kotlin.String

@HiltViewModel
class UserInfoViewModel @Inject constructor(
    private val authenticationManager: AuthenticationManager,
    private val userManager: UserManager,
    @param:ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserInfoUiState())
    val uiState: StateFlow<UserInfoUiState> = _uiState.asStateFlow()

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

    private fun clearState() {
        _uiState.update {
            UserInfoUiState(
                isLoading = false,
                userPhoneInfoContent = null,
                errorMessage = null
            )
        }
    }
    fun fetchUserPhoneInfo() {
        _uiState.update {
            it.copy(
                isLoading = true,
                errorMessage = null,
            )
        }

        val userName = authenticationManager.userAuthenticationInfo.userName

        if (userName == null) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = context.getString(R.string.str_user_not_logged_in)
                )
            }
            return
        }

        viewModelScope.launch {
            try {
                var userPhoneInfoApiResponse: UserPhoneInfoApiResponse? = null
                when (val userPhoneInfoResult = userManager.fetchUserPhoneInfo()) {
                    is FetchUserPhoneInfoApiResult.FetchUserPhoneInfoCompleted -> {
                        userPhoneInfoApiResponse = userPhoneInfoResult.userPhoneInfoApiResponse
                    }
                    else -> {
                        //Do nothing
                    }
                }

                if (userPhoneInfoApiResponse != null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            userPhoneInfoContent = userPhoneInfoApiResponseToUserPhoneInfoContent(userPhoneInfoApiResponse)
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = context.getString(R.string.str_user_information_not_found)
                        )
                    }
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = context.getString(R.string.str_failed_to_load_user_information)
                    )
                }
            }
        }
    }

    private fun userPhoneInfoApiResponseToUserPhoneInfoContent(userPhoneInfoApiResponse: UserPhoneInfoApiResponse): UserPhoneInfoContent {
        return UserPhoneInfoContent(
            id = userPhoneInfoApiResponse.id,
            phoneNumber = userPhoneInfoApiResponse.phoneNumber,
            createdAt = userPhoneInfoApiResponse.createdAt,
            grantedScope = userPhoneInfoApiResponse.grantedScope,
            latestOpenGatewayVerification = userPhoneInfoApiResponse.latestOpenGatewayVerification,
            isSimSwapValid = userPhoneInfoApiResponse.isSimSwapValid,
            latestSimSwapChange = userPhoneInfoApiResponse.latestSimSwapChange,
            isDeviceSwapValid = userPhoneInfoApiResponse.isDeviceSwapValid,
            latestDeviceSwap = userPhoneInfoApiResponse.latestDeviceSwap,
            isNumberVerificationValid = userPhoneInfoApiResponse.isNumberVerificationValid
        )
    }
}

data class UserPhoneInfoContent(
    val id: String,
    val phoneNumber: String,
    val createdAt: Long,
    val grantedScope: UserPhoneInfoGrantedScope?,
    val latestOpenGatewayVerification: Long?,
    val isSimSwapValid: Boolean?,
    val latestSimSwapChange: Long?,
    val isDeviceSwapValid: Boolean?,
    val latestDeviceSwap: Long?,
    val isNumberVerificationValid: Boolean?
)

data class UserInfoUiState(
    val isLoading: Boolean = true,
    val userPhoneInfoContent: UserPhoneInfoContent? = null,
    val errorMessage: String? = null
)

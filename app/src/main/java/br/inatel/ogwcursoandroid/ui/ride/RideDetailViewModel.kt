package br.inatel.ogwcursoandroid.ui.ride

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.inatel.ogwcursoandroid.R
import br.inatel.ogwcursoandroid.services.authentication.AuthenticationManager
import br.inatel.ogwcursoandroid.services.authentication.AuthorizationCodeTransactionResult
import br.inatel.ogwcursoandroid.services.network.authentication.dto.AuthorizationCodeFlow
import br.inatel.ogwcursoandroid.services.network.ride.dto.DriverVerifications
import br.inatel.ogwcursoandroid.services.network.ride.dto.PassengerVerifications
import br.inatel.ogwcursoandroid.services.network.ride.dto.RideSharingErrorStatus
import br.inatel.ogwcursoandroid.services.ride.RideSharingManager
import br.inatel.ogwcursoandroid.services.ride.TakeRideApiResult
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RideDetailViewModel @Inject constructor(
    private val authenticationManager: AuthenticationManager,
    private val rideSharingManager: RideSharingManager,
    @param:ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(RideDetailUiState())
    val uiState = _uiState.asStateFlow()


    init {
        observeLoginStatus()
    }

    fun takeRide(rideId: String) {
        val phoneNumber = authenticationManager.userAuthenticationInfo.phoneNumber

        if (phoneNumber == null) {
            viewModelScope.launch {
                _uiState.update {
                    RideDetailUiState(
                        error = true,
                        message = context.getString(R.string.str_user_not_logged_in)
                    )
                }
            }
        } else {
            viewModelScope.launch {
                _uiState.update {
                    RideDetailUiState(
                        isLoading = true
                    )
                }
                val authorizationCodeTransactionResult =
                    authenticationManager.startAuthorizationCodeFlow(
                        phoneNumber,
                        AuthorizationCodeFlow.RIDE_SHARING
                    )
                when (authorizationCodeTransactionResult) {
                    is AuthorizationCodeTransactionResult.Ok -> {
                        val takeRideApiResult = rideSharingManager.takeRide(
                            rideId = rideId,
                            transactionId = authorizationCodeTransactionResult.authorizationCodeTransactionResponse.transactionId
                        )
                        when (takeRideApiResult) {
                            is TakeRideApiResult.TakeRideCompleted -> {
                                _uiState.update {
                                    RideDetailUiState(
                                        rideId = rideId,
                                        passengerVerifications = takeRideApiResult.rideSharingResponse.passengerVerifications,
                                        driverVerifications = takeRideApiResult.rideSharingResponse.driverVerifications,
                                        errorStatus = takeRideApiResult.rideSharingResponse.errorStatus,
                                        isLoading = false,
                                        error = false,
                                        message = null
                                    )
                                }
                            }

                            is TakeRideApiResult.TooManyRequests -> {
                                //Do Nothing
                            }
                            is TakeRideApiResult.TakeRideMatchError -> {
                                _uiState.update {
                                    RideDetailUiState(
                                        error = true,
                                        message = takeRideApiResult.title
                                    )
                                }
                            }
                        }
                    }

                    is AuthorizationCodeTransactionResult.Error -> {
                        _uiState.update {
                            RideDetailUiState(
                                error = true,
                                message = authorizationCodeTransactionResult.title
                            )
                        }
                    }

                    is AuthorizationCodeTransactionResult.UnsupportedFlow -> {
                        _uiState.update {
                            RideDetailUiState(
                                error = true,
                                message = authorizationCodeTransactionResult.title
                            )
                        }
                    }
                }
            }
        }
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

    fun clearState() {
        _uiState.update {
            RideDetailUiState()
        }
    }
}

data class RideDetailUiState(
    val rideId: String? = null,
    val passengerVerifications: PassengerVerifications? = null,
    val driverVerifications: DriverVerifications? = null,
    val errorStatus: RideSharingErrorStatus = RideSharingErrorStatus.NONE,
    val isLoading: Boolean = false,
    val error: Boolean = false,
    val message: String? = null
)

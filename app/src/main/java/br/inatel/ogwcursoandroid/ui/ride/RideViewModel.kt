package br.inatel.ogwcursoandroid.ui.ride

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.inatel.ogwcursoandroid.services.authentication.AuthenticationManager
import br.inatel.ogwcursoandroid.services.network.ride.dto.RideSharingApiDto
import br.inatel.ogwcursoandroid.services.ride.RideSharingManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.String

@HiltViewModel
class RideViewModel @Inject constructor(
    private val authenticationManager: AuthenticationManager,
    private val rideSharingManager: RideSharingManager
) : ViewModel() {
    private val _uiState = MutableStateFlow(RideUiState())
    val uiState: StateFlow<RideUiState> = _uiState.asStateFlow()

    init {
        observeLoginStatus()
    }

    fun fetchRides() {
        _uiState.update {
            it.copy(
                isLoading = true,
                error = false,
                message = null
            )
        }

        viewModelScope.launch {
            val rides = rideSharingManager.fetchRides()

            _uiState.update { currentState ->
                currentState.copy(
                    rides = rides.map { it.toRideUiInfo() },
                    isLoading = false,
                    error = false,
                    message = null,
                )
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

    private fun clearState() {
        _uiState.update {
            RideUiState(
                rides = emptyList(),
                isLoading = false,
                error = false,
                message = null
            )
        }
    }
}

data class RideUiState(
    val rides: List<RideUiInfo> = emptyList(),
    val isLoading: Boolean = true,
    val error: Boolean = false,
    val message: String? = null
)

data class RideUiInfo(
    val id: String,
    val destination: String,
    val origin: String,
    val car: String,
    val driver: String,
    val driverPhoneNumber: String
)

fun RideSharingApiDto.toRideUiInfo(): RideUiInfo {
    return RideUiInfo(
        id = this.id,
        destination = this.destination,
        origin = this.origin,
        car = this.car,
        driver = this.driver,
        driverPhoneNumber =this.driverPhoneNumber
    )
}
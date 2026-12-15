package br.inatel.ogwcursoandroid.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.inatel.ogwcursoandroid.services.authentication.AuthenticationManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val authenticationManager: AuthenticationManager
) : ViewModel() {
    val uiState = flow {
        val phoneNumber = authenticationManager.userAuthenticationInfo.phoneNumber ?: ""
        emit(HomeUiState(phoneNumber = phoneNumber))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = HomeUiState()
    )
}

data class HomeUiState(
    val phoneNumber: String = ""
)

package br.inatel.ogwcursoandroid.ui.profile

import androidx.lifecycle.ViewModel
import br.inatel.ogwcursoandroid.services.authentication.AuthenticationManager
import br.inatel.ogwcursoandroid.services.authentication.SignOutResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authenticationManager: AuthenticationManager,
) : ViewModel() {
    suspend fun signOut(): SignOutResult {
        val result = withContext(Dispatchers.IO) {
            authenticationManager.signOut()
        }
        return result
    }
}
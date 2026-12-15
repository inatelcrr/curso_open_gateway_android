package br.inatel.ogwcursoandroid.services.configuration

import android.util.Log
import br.inatel.ogwcursoandroid.services.authentication.AuthenticationManager
import br.inatel.ogwcursoandroid.services.network.authentication.AuthenticationRetrofitService
import br.inatel.ogwcursoandroid.services.network.kycmatch.KycMatchApiService
import br.inatel.ogwcursoandroid.services.network.ride.RideSharingApiService
import br.inatel.ogwcursoandroid.services.network.userphoneinfo.UserPhoneInfoApiService
import br.inatel.ogwcursoandroid.services.preferences.EncryptedPreferencesManager
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "ConfigurationAppManager"

@Singleton
class ConfigurationAppManager @Inject constructor(
    private val authenticationManager: AuthenticationManager,
    private val encryptedPreferencesManager: EncryptedPreferencesManager,
    private val authenticationRetrofitService: AuthenticationRetrofitService,
    private val userPhoneInfoApiService: UserPhoneInfoApiService,
    private val kycMatchApiService: KycMatchApiService,
    private val rideSharingApiService: RideSharingApiService
    ) {

    suspend fun initializeApp() {
        Log.d(TAG, "Initializing configuration manager")
        this.encryptedPreferencesManager.initialize()
        this.authenticationRetrofitService.initialize()
        this.authenticationManager.initialize()
        this.userPhoneInfoApiService.initialize()
        this.kycMatchApiService.initialize()
        this.rideSharingApiService.initialize()
    }
}
package br.inatel.ogwcursoandroid.services.configuration

import br.inatel.ogwcursoandroid.services.authentication.AuthenticationManager
import br.inatel.ogwcursoandroid.services.network.authentication.AuthenticationRetrofitService
import br.inatel.ogwcursoandroid.services.network.kycmatch.KycMatchApiService
import br.inatel.ogwcursoandroid.services.network.ride.RideSharingApiService
import br.inatel.ogwcursoandroid.services.network.userphoneinfo.UserPhoneInfoApiService
import br.inatel.ogwcursoandroid.services.preferences.EncryptedPreferencesManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ConfigurationAppManagerModule {
    @Provides
    @Singleton
    fun provideConfigurationAppManager(
        authenticationManager: AuthenticationManager,
        encryptedPreferencesManager: EncryptedPreferencesManager,
        authenticationRetrofitService: AuthenticationRetrofitService,
        userPhoneInfoApiService: UserPhoneInfoApiService,
        kycMatchApiService: KycMatchApiService,
        rideSharingApiService: RideSharingApiService
    ): ConfigurationAppManager {
        return ConfigurationAppManager(
            authenticationManager,
            encryptedPreferencesManager,
            authenticationRetrofitService,
            userPhoneInfoApiService,
            kycMatchApiService,
            rideSharingApiService
        )
    }
}
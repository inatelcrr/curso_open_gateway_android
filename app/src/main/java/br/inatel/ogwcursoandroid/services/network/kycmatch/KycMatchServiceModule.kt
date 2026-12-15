package br.inatel.ogwcursoandroid.services.network.kycmatch

import br.inatel.ogwcursoandroid.services.network.core.ApiAuthorizationInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object KycMatchServiceModule {
    @Provides
    @Singleton
    fun provideKycMatchApiServiceRetrofitService(
        apiAuthorizationInterceptor: ApiAuthorizationInterceptor
    ): KycMatchApiService {
        return KycMatchApiService(apiAuthorizationInterceptor)
    }
}
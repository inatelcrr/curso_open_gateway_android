package br.inatel.ogwcursoandroid.services.network.userphoneinfo

import br.inatel.ogwcursoandroid.services.network.core.ApiAuthorizationInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UserPhoneInfoServiceModule {
    @Provides
    @Singleton
    fun provideUserPhoneInfoRetrofitService(
        apiAuthorizationInterceptor: ApiAuthorizationInterceptor
    ): UserPhoneInfoApiService {
        return UserPhoneInfoApiService(apiAuthorizationInterceptor)
    }
}
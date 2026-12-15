package br.inatel.ogwcursoandroid.services.network.authentication

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AuthenticationRetrofitServiceModule {
    @Provides
    @Singleton
    fun provideAuthenticationRetrofitService(
    ): AuthenticationRetrofitService {
        return AuthenticationRetrofitService()
    }
}
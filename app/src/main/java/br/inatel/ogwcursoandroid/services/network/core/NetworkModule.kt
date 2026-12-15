package br.inatel.ogwcursoandroid.services.network.core

import br.inatel.ogwcursoandroid.services.authentication.AuthenticationManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideApiAuthorizationInterceptor(
        authenticationManager: AuthenticationManager
    ): ApiAuthorizationInterceptor {
        return ApiAuthorizationInterceptor(authenticationManager)
    }
}
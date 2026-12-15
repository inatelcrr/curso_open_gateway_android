package br.inatel.ogwcursoandroid.services.kycmatch

import android.content.Context
import br.inatel.ogwcursoandroid.services.network.kycmatch.KycMatchApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object KycMatchManagerModule {
    @Provides
    @Singleton
    fun provideKycMatchManager(
        @ApplicationContext applicationContext: Context,
        kycMatchApiService: KycMatchApiService,
    ): KycMatchManager {
        return KycMatchManager(applicationContext, kycMatchApiService)
    }
}
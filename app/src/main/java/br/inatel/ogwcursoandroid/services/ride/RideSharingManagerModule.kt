package br.inatel.ogwcursoandroid.services.ride

import android.content.Context
import br.inatel.ogwcursoandroid.services.network.ride.RideSharingApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RideSharingManagerModule {
    @Provides
    @Singleton
    fun provideRideSharingManager(
        @ApplicationContext applicationContext: Context,
        rideSharingApiService: RideSharingApiService,
    ): RideSharingManager {
        return RideSharingManager(applicationContext, rideSharingApiService)
    }
}
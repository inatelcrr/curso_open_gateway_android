package br.inatel.ogwcursoandroid.services.user

import android.content.Context
import br.inatel.ogwcursoandroid.services.network.userphoneinfo.UserPhoneInfoApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UserManagerModule {
    @Provides
    @Singleton
    fun provideUserManager(
        @ApplicationContext applicationContext: Context,
        userPhoneInfoApiService: UserPhoneInfoApiService,
    ): UserManager {
        return UserManager(applicationContext, userPhoneInfoApiService)
    }
}
package br.inatel.ogwcursoandroid.services.preferences

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object EncryptedPreferencesManagerModule {
    @Provides
    @Singleton
    fun provideEncryptedPreferencesManager(
        @ApplicationContext appContext: Context,
    ): EncryptedPreferencesManager {
        return EncryptedPreferencesManager(appContext)
    }
}
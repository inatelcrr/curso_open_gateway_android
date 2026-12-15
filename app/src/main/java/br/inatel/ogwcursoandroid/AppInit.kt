package br.inatel.ogwcursoandroid

import android.app.Application
import android.util.Log
import br.inatel.ogwcursoandroid.services.configuration.ConfigurationAppManager
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import javax.inject.Inject

private const val TAG = "AppInit"

@HiltAndroidApp
class AppInit: Application() {
    @Inject
    lateinit var configurationAppManager: ConfigurationAppManager

    override fun onCreate() {
        super.onCreate()

        Log.d(TAG, "Initializing the app")
        runBlocking {
            withContext(Dispatchers.IO) {
                configurationAppManager.initializeApp()
            }
        }
    }
}
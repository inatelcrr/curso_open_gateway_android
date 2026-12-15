package br.inatel.ogwcursoandroid.services.network.authentication

import br.inatel.ogwcursoandroid.utils.AppConfiguration
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthenticationRetrofitService @Inject constructor(
) {
    private var _retrofitService: AuthenticationApiService? = null
    val retrofitService: AuthenticationApiService
        get() = _retrofitService ?: throw IllegalStateException("Retrofit service not initialized")

    fun initialize() {
        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .callTimeout(60, TimeUnit.SECONDS)
            .build()

        val retrofit = Retrofit.Builder()
            .addConverterFactory(Json.asConverterFactory("application/json".toMediaType()))
            .baseUrl(AppConfiguration.authorizationCodeBaseUrl)
            .client(okHttpClient)
            .build()
        this._retrofitService = retrofit.create(AuthenticationApiService::class.java)
    }
}
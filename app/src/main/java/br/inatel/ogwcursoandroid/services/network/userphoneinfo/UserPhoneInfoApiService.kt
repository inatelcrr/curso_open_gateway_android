package br.inatel.ogwcursoandroid.services.network.userphoneinfo

import br.inatel.ogwcursoandroid.services.network.core.ApiAuthorizationInterceptor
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
class UserPhoneInfoApiService @Inject constructor(
    private val apiAuthorizationInterceptor: ApiAuthorizationInterceptor
) {
    private var _retrofitService: UserPhoneInfoRestApiService? = null
    val retrofitService: UserPhoneInfoRestApiService
        get() = _retrofitService ?: throw IllegalStateException("Retrofit service not initialized")

    fun initialize() {
        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .callTimeout(60, TimeUnit.SECONDS)
            .addInterceptor(apiAuthorizationInterceptor)
            .build()

        val retrofit = Retrofit.Builder()
            .addConverterFactory(Json.asConverterFactory("application/json".toMediaType()))
            .baseUrl(AppConfiguration.mobileBaseUrl)
            .client(okHttpClient)
            .build()
        this._retrofitService = retrofit.create(UserPhoneInfoRestApiService::class.java)
    }
}

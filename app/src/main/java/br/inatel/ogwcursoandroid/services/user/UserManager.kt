package br.inatel.ogwcursoandroid.services.user

import android.content.Context
import br.inatel.ogwcursoandroid.R
import br.inatel.ogwcursoandroid.services.network.userphoneinfo.UserPhoneInfoApiService
import br.inatel.ogwcursoandroid.services.network.userphoneinfo.dto.UserPhoneInfoApiResponse
import javax.inject.Inject
import javax.inject.Singleton

sealed interface FetchUserPhoneInfoApiResult {
    data class FetchUserPhoneInfoCompleted(val userPhoneInfoApiResponse: UserPhoneInfoApiResponse) : FetchUserPhoneInfoApiResult
    data object TooManyRequests : FetchUserPhoneInfoApiResult
    data class FetchUserPhoneInfoError(val title: String, val description: String) : FetchUserPhoneInfoApiResult
}

@Singleton
class UserManager @Inject constructor(
    private val context: Context,
    private val userPhoneInfoApiService: UserPhoneInfoApiService,
) {
    suspend fun fetchUserPhoneInfo(): FetchUserPhoneInfoApiResult {
        val response = userPhoneInfoApiService.retrofitService.getUserPhoneInfo()
        if (response.isSuccessful) {
            response.body()?.let { userPhoneInfoApiResponse ->
                return FetchUserPhoneInfoApiResult.FetchUserPhoneInfoCompleted(userPhoneInfoApiResponse)
            }
        } else if (response.code() == 429) {
            return FetchUserPhoneInfoApiResult.TooManyRequests
        }
        return FetchUserPhoneInfoApiResult.FetchUserPhoneInfoError(
            title = context.getString(R.string.str_operation_failed),
            description = context.getString(R.string.str_failed_to_fetch_the_user_phone_info)
        )
    }
}
package br.inatel.ogwcursoandroid.services.kycmatch

import android.content.Context
import br.inatel.ogwcursoandroid.R
import br.inatel.ogwcursoandroid.services.network.kycmatch.KycMatchApiService
import br.inatel.ogwcursoandroid.services.network.kycmatch.dto.KycMatchApiRequest
import br.inatel.ogwcursoandroid.services.network.kycmatch.dto.KycMatchApiResponse
import javax.inject.Inject
import javax.inject.Singleton

sealed interface ValidateKycMatchApiResult {
    data class ValidateKycMatchCompleted(val kycMatchApiResponse: KycMatchApiResponse) : ValidateKycMatchApiResult
    data object TooManyRequests : ValidateKycMatchApiResult
    data class ValidateKycMatchError(val title: String, val description: String) : ValidateKycMatchApiResult
}

sealed interface FetchKycMatchApiResult {
    data class FetchKycMatchCompleted(val kycMatchApiResponse: KycMatchApiResponse) : FetchKycMatchApiResult
    data object TooManyRequests : FetchKycMatchApiResult
    data class FetchKycMatchError(val title: String, val description: String) : FetchKycMatchApiResult
}

@Singleton
class KycMatchManager @Inject constructor(
    private val context: Context,
    private val kycMatchApiService: KycMatchApiService,
) {
    suspend fun fetchKycMatch(): FetchKycMatchApiResult {
        val response = kycMatchApiService.retrofitService.fetchKycMatch()
        if (response.isSuccessful) {
            response.body()?.let { kycMatchApiResponse ->
                return FetchKycMatchApiResult.FetchKycMatchCompleted(kycMatchApiResponse)
            }
        } else if (response.code() == 429) {
            return FetchKycMatchApiResult.TooManyRequests
        }
        return FetchKycMatchApiResult.FetchKycMatchError(
            title = context.getString(R.string.str_operation_failed),
            description = context.getString(R.string.str_failed_to_fetch_the_kyc_match)
        )
    }

    suspend fun validateKycMatch(kycMatchApiRequest: KycMatchApiRequest): ValidateKycMatchApiResult {
        val response = kycMatchApiService.retrofitService.validateKycMatch(kycMatchApiRequest)
        if (response.isSuccessful) {
            response.body()?.let { kycMatchApiResponse ->
                return ValidateKycMatchApiResult.ValidateKycMatchCompleted(kycMatchApiResponse)
            }
        } else if (response.code() == 429) {
            return ValidateKycMatchApiResult.TooManyRequests
        }
        return ValidateKycMatchApiResult.ValidateKycMatchError(
            title = context.getString(R.string.str_operation_failed),
            description = context.getString(R.string.str_failed_to_fetch_the_kyc_match)
        )
    }
}
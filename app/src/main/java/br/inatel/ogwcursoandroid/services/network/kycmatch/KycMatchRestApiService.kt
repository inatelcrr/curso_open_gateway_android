package br.inatel.ogwcursoandroid.services.network.kycmatch

import br.inatel.ogwcursoandroid.services.network.kycmatch.dto.KycMatchApiRequest
import br.inatel.ogwcursoandroid.services.network.kycmatch.dto.KycMatchApiResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface KycMatchRestApiService {
    @POST("userregistration")
    suspend fun validateKycMatch(@Body kycMatchApiRequest: KycMatchApiRequest): Response<KycMatchApiResponse>

    @GET("userregistration")
    suspend fun fetchKycMatch(): Response<KycMatchApiResponse>
}
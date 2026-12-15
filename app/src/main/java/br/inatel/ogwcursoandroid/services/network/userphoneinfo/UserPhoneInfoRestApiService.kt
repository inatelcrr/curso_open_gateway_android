package br.inatel.ogwcursoandroid.services.network.userphoneinfo

import br.inatel.ogwcursoandroid.services.network.userphoneinfo.dto.UserPhoneInfoApiResponse
import retrofit2.Response
import retrofit2.http.GET

interface UserPhoneInfoRestApiService {
    @GET("userphonesinfo")
    suspend fun getUserPhoneInfo(): Response<UserPhoneInfoApiResponse>
}
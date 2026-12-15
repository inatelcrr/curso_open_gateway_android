package br.inatel.ogwcursoandroid.services.network.ride

import br.inatel.ogwcursoandroid.services.network.ride.dto.RideSharingApiDto
import br.inatel.ogwcursoandroid.services.network.ride.dto.RideSharingRequest
import br.inatel.ogwcursoandroid.services.network.ride.dto.RideSharingResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface RideSharingRestApiService {
    @POST("ridesharing")
    suspend fun takeRide(@Body rideSharingRequest: RideSharingRequest): Response<RideSharingResponse>

    @GET("ridesharing")
    suspend fun fetchRides(): List<RideSharingApiDto>
}
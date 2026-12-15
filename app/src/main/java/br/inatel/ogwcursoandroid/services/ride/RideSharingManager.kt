package br.inatel.ogwcursoandroid.services.ride

import android.content.Context
import br.inatel.ogwcursoandroid.R
import br.inatel.ogwcursoandroid.services.network.ride.RideSharingApiService
import br.inatel.ogwcursoandroid.services.network.ride.dto.RideSharingApiDto
import br.inatel.ogwcursoandroid.services.network.ride.dto.RideSharingRequest
import br.inatel.ogwcursoandroid.services.network.ride.dto.RideSharingResponse
import javax.inject.Inject
import javax.inject.Singleton

sealed interface TakeRideApiResult {
    data class TakeRideCompleted(val rideSharingResponse: RideSharingResponse) : TakeRideApiResult
    data object TooManyRequests : TakeRideApiResult
    data class TakeRideMatchError(val title: String, val description: String) : TakeRideApiResult
}

@Singleton
class RideSharingManager @Inject constructor(
    private val context: Context,
    private val rideSharingApiService: RideSharingApiService,
) {
    suspend fun fetchRides(): List<RideSharingApiDto> {
        return rideSharingApiService.retrofitService.fetchRides()
    }

    suspend fun takeRide(rideId: String, transactionId: String): TakeRideApiResult {
        val response = rideSharingApiService.retrofitService
            .takeRide(RideSharingRequest(rideId = rideId, transactionId = transactionId))
        if (response.isSuccessful) {
            response.body()?.let { rideSharingResponse ->
                return TakeRideApiResult.TakeRideCompleted(rideSharingResponse)
            }
        } else if (response.code() == 429) {
            return TakeRideApiResult.TooManyRequests
        }
        return TakeRideApiResult.TakeRideMatchError(
            title = context.getString(R.string.str_operation_failed),
            description = context.getString(R.string.str_failed_to_take_ride)
        )
    }
}

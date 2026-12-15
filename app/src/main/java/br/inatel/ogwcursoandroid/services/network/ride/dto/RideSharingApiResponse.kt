package br.inatel.ogwcursoandroid.services.network.ride.dto

import kotlinx.serialization.Serializable

@Serializable
data class PassengerVerifications (
    val phoneNumberVerified: Boolean? = null,
    val simSwapValid: Boolean? = null,
    val deviceSwapValid: Boolean? = null,
    val userRegistrationValid: Boolean? = null,
    val approved: Boolean? = null
)

@Serializable
data class DriverVerifications (
    val simSwaped: Boolean? = null,
    val callInProgress: Boolean? = null,
    val kycTenureValid: Boolean? = null
)

enum class RideSharingErrorStatus {
    NONE, TRANSACTION_NOT_FOUND, WRONG_FLOW_TYPE, WRONG_PHONE_NUMBER, NO_AUTHORIZATION_CODE, RIDE_NOT_FOUND, PASSENGER_REGISTRATION_NOT_FOUND,
    PASSENGER_NAME_NOT_MATCH, PASSENGER_DOCUMENT_NOT_MATCH, PASSENGER_VERIFICATIONS_FAILED
}

@Serializable
data class RideSharingResponse (
    val rideId: String,
    val passengerVerifications: PassengerVerifications? = null,
    val driverVerifications: DriverVerifications? = null,
    val errorStatus: RideSharingErrorStatus
)
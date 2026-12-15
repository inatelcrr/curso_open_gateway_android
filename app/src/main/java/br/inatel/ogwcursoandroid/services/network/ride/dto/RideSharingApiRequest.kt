package br.inatel.ogwcursoandroid.services.network.ride.dto

import kotlinx.serialization.Serializable

@Serializable
data class RideSharingRequest (
    val rideId: String,
    val transactionId: String
)
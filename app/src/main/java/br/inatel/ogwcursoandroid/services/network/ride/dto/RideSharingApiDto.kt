package br.inatel.ogwcursoandroid.services.network.ride.dto

import kotlinx.serialization.Serializable

@Serializable
data class RideSharingApiDto (
    val id: String,
    val destination: String,
    val origin: String,
    val car: String,
    val driver: String,
    val driverPhoneNumber: String
)
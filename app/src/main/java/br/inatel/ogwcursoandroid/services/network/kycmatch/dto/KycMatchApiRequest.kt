package br.inatel.ogwcursoandroid.services.network.kycmatch.dto

import kotlinx.serialization.Serializable

@Serializable
data class KycMatchApiRequest(
    val transactionId: String,
    val name: String? = null,
    val idDocument: String? = null,
    val email: String? = null,
    val streetName: String? = null,
    val streetNumber: String? = null,
)
package br.inatel.ogwcursoandroid.services.network.kycmatch.dto

import kotlinx.serialization.Serializable

@Serializable
data class KycMatchDataValidationApiResponse(
    val content: String,
    val match: Boolean,
    val matchScore: Int,
    val isApproved: Boolean,
    val isChecked: Boolean,
    val isAvailable: Boolean
)

@Serializable
data class KycMatchApiResponse(
    val validatedAt: Long,
    val idDocument: KycMatchDataValidationApiResponse? = null,
    val name: KycMatchDataValidationApiResponse? = null,
    val streetName: KycMatchDataValidationApiResponse? = null,
    val streetNumber: KycMatchDataValidationApiResponse? = null,
    val email: KycMatchDataValidationApiResponse? = null,
)
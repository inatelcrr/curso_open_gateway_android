package br.inatel.ogwcursoandroid.services.network.userphoneinfo.dto

import kotlinx.serialization.Serializable

enum class UserPhoneInfoGrantedScope {
    READ, READ_WRITE
}

@Serializable
data class UserPhoneInfoApiResponse(
    val id: String,
    val phoneNumber: String,
    val createdAt: Long,
    val grantedScope: UserPhoneInfoGrantedScope?,
    val latestOpenGatewayVerification: Long?,
    val isSimSwapValid: Boolean?,
    val latestSimSwapChange: Long?,
    val isDeviceSwapValid: Boolean?,
    val latestDeviceSwap: Long?,
    val isNumberVerificationValid: Boolean?
)
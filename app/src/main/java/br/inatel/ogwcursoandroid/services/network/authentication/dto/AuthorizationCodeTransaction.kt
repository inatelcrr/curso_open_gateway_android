package br.inatel.ogwcursoandroid.services.network.authentication.dto

import kotlinx.serialization.Serializable

@Serializable
data class AuthorizationCodeTransactionRequest(
    val phoneNumber: String,
    val flowType: AuthorizationCodeFlow
)

@Serializable
data class AuthorizationCodeTransactionResponse(
    val transactionId: String,
    val expiresInSeconds: Int,
    val baseUrl: String,
    val clientId: String,
    val callbackUrl: String,
    val state: String
)

@Serializable
data class SignInAnswer(
    val transactionId: String,
    val flowType: AuthorizationCodeFlow,
)

enum class AuthorizationCodeFlow {
    SIGNIN, SIGNUP, USER_REGISTRATION, RIDE_SHARING
}

@Serializable
data class AuthorizationCodeStateRequest(
    val phoneNumber: String,
    val transactionId: String,
    val authorizationCodeFlow: AuthorizationCodeFlow
)
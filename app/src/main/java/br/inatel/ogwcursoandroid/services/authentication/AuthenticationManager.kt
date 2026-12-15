package br.inatel.ogwcursoandroid.services.authentication

import android.content.Context
import android.util.Base64
import android.util.Log
import javax.inject.Inject
import javax.inject.Singleton
import aws.sdk.kotlin.services.cognitoidentityprovider.CognitoIdentityProviderClient
import aws.sdk.kotlin.services.cognitoidentityprovider.model.AttributeType
import aws.sdk.kotlin.services.cognitoidentityprovider.model.AuthFlowType
import aws.sdk.kotlin.services.cognitoidentityprovider.model.ChallengeNameType
import aws.sdk.kotlin.services.cognitoidentityprovider.model.CodeMismatchException
import aws.sdk.kotlin.services.cognitoidentityprovider.model.ExpiredCodeException
import aws.sdk.kotlin.services.cognitoidentityprovider.model.GlobalSignOutRequest
import aws.sdk.kotlin.services.cognitoidentityprovider.model.InitiateAuthRequest
import aws.sdk.kotlin.services.cognitoidentityprovider.model.InvalidParameterException
import aws.sdk.kotlin.services.cognitoidentityprovider.model.NotAuthorizedException
import aws.sdk.kotlin.services.cognitoidentityprovider.model.RespondToAuthChallengeRequest
import aws.sdk.kotlin.services.cognitoidentityprovider.model.SignUpRequest
import aws.sdk.kotlin.services.cognitoidentityprovider.model.TooManyRequestsException
import aws.sdk.kotlin.services.cognitoidentityprovider.model.UsernameExistsException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.ZoneId
import java.time.ZonedDateTime
import com.auth0.android.jwt.JWT
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.Request
import java.net.URLEncoder
import aws.sdk.kotlin.services.cognitoidentityprovider.model.UserNotFoundException
import br.inatel.ogwcursoandroid.R
import br.inatel.ogwcursoandroid.services.network.CellularRequestResult

import br.inatel.ogwcursoandroid.services.network.NetworkManager
import br.inatel.ogwcursoandroid.services.network.authentication.AuthenticationRetrofitService
import br.inatel.ogwcursoandroid.services.network.authentication.dto.AuthorizationCodeFlow
import br.inatel.ogwcursoandroid.services.network.authentication.dto.AuthorizationCodeStateRequest
import br.inatel.ogwcursoandroid.services.network.authentication.dto.AuthorizationCodeTransactionRequest
import br.inatel.ogwcursoandroid.services.network.authentication.dto.AuthorizationCodeTransactionResponse
import br.inatel.ogwcursoandroid.services.network.authentication.dto.SignInAnswer
import br.inatel.ogwcursoandroid.services.preferences.EncryptedPreferenceKeys
import br.inatel.ogwcursoandroid.services.preferences.EncryptedPreferencesManager
import br.inatel.ogwcursoandroid.utils.AppConfiguration

private const val TAG = "AuthenticationManager"

sealed interface SignUpResult {
    data object SignUpCompleted : SignUpResult
    data object UserAlreadyExists : SignUpResult
    data class CellularNetworkInterfaceNotAvailable(val description: String) : SignUpResult
    data class SignUpError(val title: String, val description: String) : SignUpResult
}

sealed interface SignInResult {
    data object SignInCompleted : SignInResult
    data class CellularNetworkInterfaceNotAvailable(val description: String) : SignInResult
    data class SignInError(val title: String, val description: String) : SignInResult
}

sealed interface UserRegisteredResult {
    data class UserRegistered(val isUserRegistered: Boolean) : UserRegisteredResult
    data class UserRegisteredError(val title: String, val description: String) : UserRegisteredResult
}

sealed interface SignOutResult {
    data object SignOutSucceed : SignOutResult
    data class SignOutError(val title: String, val description: String) : SignOutResult
}

sealed interface AuthOperationResult {
    data object Ok : AuthOperationResult
    data class Error(val title: String, val description: String) : AuthOperationResult
}

sealed interface AuthorizationCodeFlowResult {
    data object Ok : AuthorizationCodeFlowResult
    data class Error(val title: String, val description: String) : AuthorizationCodeFlowResult
}

sealed interface AuthorizationCodeTransactionResult {
    data class Ok(val authorizationCodeTransactionResponse: AuthorizationCodeTransactionResponse) :
        AuthorizationCodeTransactionResult

    data class UnsupportedFlow(val title: String, val description: String) :
        AuthorizationCodeTransactionResult

    data class Error(val title: String, val description: String) :
        AuthorizationCodeTransactionResult
}

@Singleton
class AuthenticationManager @Inject constructor(
    private val context: Context,
    private val encryptedPreferencesManager: EncryptedPreferencesManager,
    private val authenticationRetrofitService: AuthenticationRetrofitService,
    private val networkManager: NetworkManager,
) {
    private var _userAuthenticationInfo: UserAuthenticationInfo = UserAuthenticationInfo()

    val userAuthenticationInfo: UserAuthenticationInfo
        get() = _userAuthenticationInfo.copy()

    private var _isLogged = MutableStateFlow(false)
    val isLogged: StateFlow<Boolean> = _isLogged.asStateFlow()

    suspend fun initialize() {
        this.fetchAuthUser(true)
    }

    suspend fun fetchAuthUser(forceRefresh: Boolean = false) {
        val accessToken = encryptedPreferencesManager.getValue(EncryptedPreferenceKeys.AccessToken)
        val idToken = encryptedPreferencesManager.getValue(EncryptedPreferenceKeys.IdToken)

        if (accessToken == null || idToken == null) {
            setUserLoggedOut()
            return
        }

        try {
            val decodedIdToken = JWT(idToken)
            val decodedAccessToken = JWT(accessToken)

            val userName = decodedIdToken.getClaim("cognito:username").asString()
            val phoneNumber = decodedIdToken.getClaim("phone_number").asString()
            val accessTokenExpiresAtDate = decodedAccessToken.expiresAt

            if (userName == null || phoneNumber == null || accessTokenExpiresAtDate == null) {
                setUserLoggedOut()
                return
            }

            val accessTokenExpiresAt = ZonedDateTime.ofInstant(
                accessTokenExpiresAtDate.toInstant(), ZoneId.systemDefault()
            )

            if (accessTokenExpiresAt.isBefore(
                    ZonedDateTime.now().plusMinutes(1).withZoneSameInstant(ZoneId.of("UTC"))
                )
            ) {
                if (forceRefresh) {
                    val refreshToken =
                        encryptedPreferencesManager.getValue(EncryptedPreferenceKeys.RefreshToken)
                    if (refreshToken == null) {
                        setUserLoggedOut()
                        return
                    }

                    val refreshResult = this.refreshToken(refreshToken)
                    if (refreshResult is AuthOperationResult.Ok) {
                        this.fetchAuthUser(forceRefresh = false)
                    } else {
                        setUserLoggedOut()
                        return
                    }
                } else {
                    setUserLoggedOut()
                    return
                }
            } else {
                setUserLoggedIn(
                    phoneNumber = phoneNumber,
                    userName = userName,
                    expiresAt = accessTokenExpiresAt,
                    accessToken = accessToken
                )
                return
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to decode tokens or fetch auth user: ${e.localizedMessage}", e)
            setUserLoggedOut()
            return
        }
    }

    suspend fun getAccessToken(): String? {
        this._userAuthenticationInfo.expiresAt?.let { expiresAt ->
            if (expiresAt.isBefore(
                    ZonedDateTime.now().plusMinutes(1).withZoneSameInstant(ZoneId.of("UTC"))
                )
            ) {
                fetchAuthUser(forceRefresh = true)
            }
        }

        return if (this._userAuthenticationInfo.accessToken != null) {
            this._userAuthenticationInfo.accessToken
        } else {
            fetchAuthUser(forceRefresh = true)
            this._userAuthenticationInfo.accessToken
        }
    }

    suspend fun refreshToken(refreshToken: String): AuthOperationResult {
        try {
            CognitoIdentityProviderClient { region = AppConfiguration.awsRegion }.use { cognitoClient ->
                val initiateAuthRequest = InitiateAuthRequest {
                    authFlow = AuthFlowType.RefreshTokenAuth
                    authParameters = mapOf("REFRESH_TOKEN" to refreshToken)
                    clientId = AppConfiguration.cognitoClientId
                }

                val response = cognitoClient.initiateAuth(initiateAuthRequest)
                val authResult = response.authenticationResult

                if (authResult != null) {
                    val newAccessToken = authResult.accessToken
                    val newIdToken = authResult.idToken
                    val newRefreshToken = authResult.refreshToken

                    if (newAccessToken != null) {
                        this._userAuthenticationInfo = _userAuthenticationInfo.copy(accessToken = newAccessToken)
                        encryptedPreferencesManager.saveValue(
                            newAccessToken, EncryptedPreferenceKeys.AccessToken
                        )
                    } else {
                        this._userAuthenticationInfo = _userAuthenticationInfo.copy(accessToken = null)
                        encryptedPreferencesManager.deleteValue(EncryptedPreferenceKeys.AccessToken)
                    }

                    if (newIdToken != null) {
                        encryptedPreferencesManager.saveValue(
                            newIdToken, EncryptedPreferenceKeys.IdToken
                        )
                    } else {
                        encryptedPreferencesManager.deleteValue(EncryptedPreferenceKeys.IdToken)
                    }

                    if (newRefreshToken != null) {
                        encryptedPreferencesManager.saveValue(
                            newRefreshToken, EncryptedPreferenceKeys.RefreshToken
                        )
                    }
                    return AuthOperationResult.Ok
                } else {
                    Log.e(TAG, "Refresh token failed: AuthenticationResult is null")
                    return AuthOperationResult.Error(
                        title = context.getString(R.string.str_operation_failed),
                        description = context.getString(R.string.str_failed_to_refresh_the_token_null_auth_result)
                    )
                }
            }
        } catch (e: NotAuthorizedException) {
            Log.e(TAG, "Refresh token failed - Not Authorized: ${e.message}", e)
            return AuthOperationResult.Error(
                title = context.getString(R.string.str_session_expired),
                description = context.getString(R.string.str_your_session_has_expired_please_sign_in_again)
            )
        } catch (e: InvalidParameterException) {
            Log.e(TAG, "Refresh token failed - Invalid Parameter: ${e.message}", e)
            return AuthOperationResult.Error(
                title = context.getString(R.string.str_session_expired),
                description = context.getString(R.string.str_failed_to_refresh_the_token_due_to_an_invalid_parameter)
            )
        } catch (e: TooManyRequestsException) {
            Log.e(TAG, "Refresh token failed - Too Many Requests: ${e.message}", e)
            return AuthOperationResult.Error(
                title = context.getString(R.string.str_session_expired),
                description = context.getString(R.string.str_too_many_requests_please_try_again_later)
            )
        } catch (e: Exception) {
            Log.e(TAG, "Refresh token failed: ${e.localizedMessage}", e)
            return AuthOperationResult.Error(
                title = context.getString(R.string.str_session_expired),
                description = context.getString(R.string.str_an_unexpected_error_occurred_while_refreshing_the_token)
            )
        }
    }

    suspend fun signOut(): SignOutResult {
        val accessToken = encryptedPreferencesManager.getValue(EncryptedPreferenceKeys.AccessToken)
        if (accessToken == null) {
            this.setUserLoggedOut()
            Log.e(TAG, "Sign out failed - Access token not found")
            return SignOutResult.SignOutSucceed
        }
        try {
            CognitoIdentityProviderClient { region = AppConfiguration.awsRegion }.use { cognitoClient ->
                val globalSignOutRequest = GlobalSignOutRequest {
                    this.accessToken = accessToken
                }
                cognitoClient.globalSignOut(globalSignOutRequest)
                this.setUserLoggedOut()
                return SignOutResult.SignOutSucceed
            }
        } catch (e: NotAuthorizedException) {
            this.setUserLoggedOut()
            Log.e(TAG, "Global sign out failed - Not Authorized: ${e.message}", e)
            return SignOutResult.SignOutSucceed
        } catch (e: InvalidParameterException) {
            this.setUserLoggedOut()
            Log.e(TAG, "Global sign out failed - Invalid Parameter: ${e.message}", e)
            return SignOutResult.SignOutError(
                context.getString(R.string.str_sign_out_failed),
                context.getString(R.string.str_an_internal_error_occurred_invalid_parameter)
            )
        } catch (e: TooManyRequestsException) {
            this.setUserLoggedOut()
            Log.e(TAG, "Global sign out failed - Too Many Requests: ${e.message}", e)
            return SignOutResult.SignOutError(
                context.getString(R.string.str_sign_out_failed), context.getString(R.string.str_too_many_requests_please_try_again_later)
            )
        } catch (e: Exception) { // Generic catch for other AWS or network exceptions
            this.setUserLoggedOut()
            Log.e(TAG, "Global sign out failed: ${e.localizedMessage}", e)
            return SignOutResult.SignOutError(context.getString(R.string.str_sign_out_failed),
                context.getString(
                    R.string.str_an_unexpected_error_occurred
                ))
        }
    }

    suspend fun isUserRegistered(phoneNumber: String): UserRegisteredResult {
        try {
            CognitoIdentityProviderClient { region = AppConfiguration.awsRegion }.use { cognitoClient ->
                Log.i(TAG, "Initiating the authentication process")
                val initRequest = InitiateAuthRequest {
                    authFlow = AuthFlowType.CustomAuth
                    authParameters = mapOf("USERNAME" to phoneNumber)
                    clientId = AppConfiguration.cognitoClientId
                }
                cognitoClient.initiateAuth(initRequest)
                return UserRegisteredResult.UserRegistered(true)
            }
        } catch (_: UserNotFoundException) {
            Log.i(TAG, "User not found")
            return UserRegisteredResult.UserRegistered(false)
        } catch (e: Exception) {
            Log.e(TAG, "Error during user registration check: ${e.localizedMessage}")
            return UserRegisteredResult.UserRegisteredError(
                context.getString(R.string.str_user_registration_check_failed), context.getString(
                    R.string.str_an_unexpected_error_occurred))
        }
    }

    suspend fun signIn(phoneNumber: String): SignInResult {
        Log.i(TAG, "Signing in the user - starting the authorization code flow")
        val authorizationCodeTransactionResult = startAuthorizationCodeFlow(phoneNumber, AuthorizationCodeFlow.SIGNIN)
        Log.i(TAG, "User signing - authorization code transaction finished")

        when (authorizationCodeTransactionResult) {
            is AuthorizationCodeTransactionResult.Ok -> {
                try {
                    CognitoIdentityProviderClient { region = AppConfiguration.awsRegion }.use { cognitoClient ->
                        Log.i(TAG, "Initiating the authentication process")

                        val initRequest = InitiateAuthRequest {
                            authFlow = AuthFlowType.CustomAuth
                            authParameters = mapOf("USERNAME" to phoneNumber)
                            clientId = AppConfiguration.cognitoClientId
                        }
                        val initResponse = cognitoClient.initiateAuth(initRequest)

                        Log.i(TAG, "Responding to the challenge request")

                        val answer = SignInAnswer(
                            transactionId = authorizationCodeTransactionResult.authorizationCodeTransactionResponse.transactionId,
                            flowType = AuthorizationCodeFlow.SIGNIN
                        )

                        val challengeRequest = RespondToAuthChallengeRequest {
                            challengeName = ChallengeNameType.CustomChallenge
                            challengeResponses = mapOf(
                                "USERNAME" to phoneNumber,
                                "ANSWER" to Json.encodeToString(answer)
                            )
                            clientId = AppConfiguration.cognitoClientId
                            session = initResponse.session
                        }
                        val finalResponse = cognitoClient.respondToAuthChallenge(challengeRequest)

                        Log.i(TAG, "Response received")

                        val authResult = finalResponse.authenticationResult
                        if (authResult != null) {
                            val accessToken = authResult.accessToken
                            val idToken = authResult.idToken
                            val refreshToken = authResult.refreshToken

                            if (accessToken != null && idToken != null && refreshToken != null) {
                                Log.i(TAG, "User authenticated")

                                encryptedPreferencesManager.saveValue(
                                    accessToken, EncryptedPreferenceKeys.AccessToken
                                )
                                encryptedPreferencesManager.saveValue(
                                    idToken, EncryptedPreferenceKeys.IdToken
                                )
                                encryptedPreferencesManager.saveValue(
                                    refreshToken, EncryptedPreferenceKeys.RefreshToken
                                )

                                this.fetchAuthUser()

                                Log.i(TAG, "Sign in succeed")
                                return SignInResult.SignInCompleted
                            } else {
                                Log.e(TAG, "Sign in failed")
                                return SignInResult.SignInError(
                                    context.getString(R.string.str_sign_in_failed),
                                    context.getString(R.string.str_some_of_the_required_tokens_not_received)
                                )
                            }
                        } else {
                            Log.e(TAG, "Sign in failed")
                            return SignInResult.SignInError(
                                context.getString(R.string.str_sign_in_failed),
                                context.getString(R.string.str_no_authentication_result_received)
                            )
                        }
                    }
                } catch (_: NotAuthorizedException) {
                    Log.e(TAG, "Sign in failed - Invalid credentials or challenge answer")
                    return SignInResult.SignInError(
                        context.getString(R.string.str_sign_in_failed),
                        context.getString(R.string.str_invalid_credentials_or_challenge_answer)
                    )
                } catch (_: CodeMismatchException) {
                    Log.e(TAG, "Sign in failed - Wrong verification code")
                    return SignInResult.SignInError(
                        context.getString(R.string.str_sign_in_failed),
                        context.getString(R.string.str_wrong_verification_code)
                    )
                } catch (_: ExpiredCodeException) {
                    Log.e(TAG, "Sign in failed - Challenge expired")
                    return SignInResult.SignInError(
                        context.getString(R.string.str_sign_in_failed),
                        context.getString(R.string.str_challenge_expired)
                    )
                } catch (_: TooManyRequestsException) {
                    Log.e(TAG, "Sign in failed - Rate limit exceeded")
                    return SignInResult.SignInError(
                        context.getString(R.string.str_sign_in_failed),
                        context.getString(R.string.str_rate_limit_exceeded)
                    )
                } catch (e: Exception) {
                    Log.e(TAG, "Sign in failed: ${e.localizedMessage}")
                    return SignInResult.SignInError(
                        context.getString(R.string.str_sign_in_failed),
                        context.getString(R.string.str_failed_to_sign_in_the_user)
                    )
                }
            }

            is AuthorizationCodeTransactionResult.Error -> {
                Log.e(
                    TAG,
                    "Sign in failed - ${authorizationCodeTransactionResult.title} - ${authorizationCodeTransactionResult.description}"
                )
                return SignInResult.SignInError(
                    authorizationCodeTransactionResult.title,
                    authorizationCodeTransactionResult.description
                )
            }

            is AuthorizationCodeTransactionResult.UnsupportedFlow -> {
                Log.e(TAG, "Unsupported flow")
                return SignInResult.SignInError(
                    authorizationCodeTransactionResult.title,
                    authorizationCodeTransactionResult.description
                )
            }
        }
    }

    suspend fun signUp(phoneNumber: String): SignUpResult {
        Log.i(TAG, "User sign up - starting the authorization code flow")
        val authorizationCodeTransactionResult = startAuthorizationCodeFlow(phoneNumber, AuthorizationCodeFlow.SIGNUP)
        Log.i(TAG, "User sign up - authorization code transaction finished")

        when (authorizationCodeTransactionResult) {
            is AuthorizationCodeTransactionResult.Ok -> {
                try {
                    Log.i(TAG, "Starting the user sign up request")
                    CognitoIdentityProviderClient { region = AppConfiguration.awsRegion }.use { cognitoClient ->
                        val signUpRequest = SignUpRequest {
                            clientId = AppConfiguration.cognitoClientId
                            clientMetadata =
                                mapOf("transactionId" to authorizationCodeTransactionResult.authorizationCodeTransactionResponse.transactionId)
                            password = "TempPassword123!"
                            userAttributes = listOf(
                                AttributeType {
                                    name = "phone_number"
                                    value = phoneNumber
                                })
                            username = phoneNumber
                        }

                        val response = cognitoClient.signUp(signUpRequest)
                        return if (response.userConfirmed) {
                            Log.i(TAG, "Sign up completed")
                            SignUpResult.SignUpCompleted
                        } else {
                            Log.e(TAG, "Sign up failed - User not confirmed")
                            SignUpResult.SignUpError(context.getString(R.string.str_sign_in_failed),
                                context.getString(
                                    R.string.str_user_not_confirmed
                                ))
                        }
                    }
                } catch (_: UsernameExistsException) {
                    Log.i(TAG, "User already exists")
                    return SignUpResult.UserAlreadyExists
                } catch (_: InvalidParameterException) {
                    Log.e(TAG, "Sign up failed - Invalid phone number format")
                    return SignUpResult.SignUpError(context.getString(R.string.str_sign_in_failed),
                        context.getString(
                            R.string.str_invalid_phone_number_format
                        ))
                } catch (_: TooManyRequestsException) {
                    Log.e(TAG, "Sign up failed - Rate limit exceeded")
                    return SignUpResult.SignUpError(context.getString(R.string.str_sign_in_failed), context.getString(R.string.str_rate_limit_exceeded))
                } catch (_: Exception) {
                    Log.e(TAG, "Sign up failed - Failed to sign up the user")
                    return SignUpResult.SignUpError(context.getString(R.string.str_sign_in_failed),
                        context.getString(
                            R.string.str_failed_to_sign_up_the_user
                        ))
                }
            }

            is AuthorizationCodeTransactionResult.Error -> {
                Log.e(
                    TAG,
                    "Sign up failed - ${authorizationCodeTransactionResult.title} - ${authorizationCodeTransactionResult.description}"
                )
                return SignUpResult.SignUpError(
                    authorizationCodeTransactionResult.title,
                    authorizationCodeTransactionResult.description
                )
            }

            is AuthorizationCodeTransactionResult.UnsupportedFlow -> {
                Log.e(TAG, "Unsupported flow")
                return SignUpResult.SignUpError(
                    authorizationCodeTransactionResult.title,
                    authorizationCodeTransactionResult.description
                )
            }
        }
    }

    suspend fun startAuthorizationCodeFlow(
        phoneNumber: String,
        authorizationCodeFlow: AuthorizationCodeFlow
    ): AuthorizationCodeTransactionResult {
        Log.i(TAG, "Starting authorization transaction and the authorization code flow")

        when (val authorizationCodeResult = callAuthorizationCodeTransactionAPI(phoneNumber, authorizationCodeFlow)) {
            is AuthorizationCodeTransactionResult.Ok -> {
                Log.i(TAG, "Authorization Code Transaction API call succeeded")
                Log.i(
                    TAG,
                    "TransactionId: ${authorizationCodeResult.authorizationCodeTransactionResponse.transactionId}"
                )
                val authorizationCodeStateRequest = AuthorizationCodeStateRequest(
                    phoneNumber,
                    authorizationCodeResult.authorizationCodeTransactionResponse.transactionId,
                    authorizationCodeFlow
                )
                when (val result = requestAuthorizationCode(
                    authorizationCodeStateRequest = authorizationCodeStateRequest,
                    baseUrl = authorizationCodeResult.authorizationCodeTransactionResponse.baseUrl,
                    clientId = authorizationCodeResult.authorizationCodeTransactionResponse.clientId
                )) {
                    is AuthorizationCodeFlowResult.Ok -> {
                        Log.i(TAG, "Authorization Code Flow API call succeeded")
                        return AuthorizationCodeTransactionResult.Ok(authorizationCodeResult.authorizationCodeTransactionResponse)
                    }

                    is AuthorizationCodeFlowResult.Error -> {
                        Log.e(TAG, "Authorization Code Flow API call failed")
                        return AuthorizationCodeTransactionResult.Error(
                            result.title,
                            result.description
                        )
                    }
                }
            }

            is AuthorizationCodeTransactionResult.Error -> {
                Log.e(TAG, "Authorization Code Transaction API call failed")
                return authorizationCodeResult
            }

            is AuthorizationCodeTransactionResult.UnsupportedFlow -> {
                Log.e(TAG, "Unsupported flow")
                return authorizationCodeResult
            }
        }
    }

    private suspend fun callAuthorizationCodeTransactionAPI(phoneNumber: String, flowType: AuthorizationCodeFlow): AuthorizationCodeTransactionResult {
        val request =
            AuthorizationCodeTransactionRequest(phoneNumber = phoneNumber, flowType)

        Log.i(TAG, "Calling the Authorization Code Transaction API")
        try {
            val response =
                authenticationRetrofitService.retrofitService.callAuthorizationCodeTransactionAPI(request)

            if (response.isSuccessful && response.code() == 201) {
                Log.i(TAG, "Authorization Code Transaction API call succeeded")
                val body = response.body()
                if (body != null) {
                    Log.i(TAG, "Response received")

                    return AuthorizationCodeTransactionResult.Ok(body)
                } else {
                    Log.e(TAG, "Response body is null")
                    return AuthorizationCodeTransactionResult.Error(
                        context.getString(R.string.str_api_call_succeeded_but_response_body_was_null),
                        ""
                    )
                }
            } else if (response.code() == 412) {
                Log.e(TAG, "Authorization Code Transaction API call failed - Unsupported flow")
                return AuthorizationCodeTransactionResult.UnsupportedFlow(context.getString(R.string.str_unsupported_flow),
                    context.getString(
                        R.string.str_the_flow_is_not_supported_by_the_carrier))
            } else {
                Log.e(TAG, "Authorization Code Transaction API call failed")
                val statusCode = response.code()
                val errorBody = response.errorBody()?.string() ?: "Unknown error"
                return AuthorizationCodeTransactionResult.Error(
                    context.getString(R.string.str_api_call_failed_with_status),
                    "$statusCode : $errorBody"
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "API call failed: ${e.localizedMessage}", e)
            return AuthorizationCodeTransactionResult.Error(
                context.getString(R.string.str_api_call_failed, e.localizedMessage),
                ""
            )
        }
    }

    private suspend fun requestAuthorizationCode(
        authorizationCodeStateRequest: AuthorizationCodeStateRequest,
        baseUrl: String,
        clientId: String
    ): AuthorizationCodeFlowResult {
        Log.i(TAG, "Starting the request to ask the authorization code")

        val callback = "${AppConfiguration.authorizationCodeBaseUrl}authorizationcodecallback"

        val scope = when (authorizationCodeStateRequest.authorizationCodeFlow) {
            AuthorizationCodeFlow.SIGNUP -> "dpv:FraudPreventionAndDetection#number-verification-verify-read"
            AuthorizationCodeFlow.SIGNIN -> "dpv:FraudPreventionAndDetection#number-verification-verify-read"
            AuthorizationCodeFlow.USER_REGISTRATION -> "dpv:FraudPreventionAndDetection#kyc-match:match"
            AuthorizationCodeFlow.RIDE_SHARING -> "dpv:FraudPreventionAndDetection#number-verification-verify-read"
        }

        val authUrlBase = "${baseUrl}/authorize"

        val stateJson = Json.encodeToString(authorizationCodeStateRequest)
        val encodedState = Base64.encodeToString(
            stateJson.toByteArray(), Base64.NO_WRAP or Base64.URL_SAFE
        )

        val authUrl = buildString {
            append(authUrlBase)
            append("?response_type=code")
            append("&client_id=$clientId")
            append("&scope=${URLEncoder.encode(scope, "UTF-8")}")
            append("&redirect_uri=${URLEncoder.encode(callback, "UTF-8")}")
            append("&state=$encodedState")
        }

        val initialRequest = Request.Builder()
            .url(authUrl)
            .header("accept", "application/json")
            .build()

        when (val result = networkManager.makeCellularRequest(context, initialRequest)) {
            is CellularRequestResult.Completed -> {
                Log.i(TAG, "First cellular request completed")
                return firstRequestProcessing(result)
            }

            is CellularRequestResult.Error -> {
                Log.e(TAG, "First cellular request failed")
                return AuthorizationCodeFlowResult.Error(context.getString(R.string.str_cellular_request_failed), result.message)
            }

            is CellularRequestResult.CellularNetworkNotAvailable -> {
                Log.e(TAG, "Cellular network not available to the first call")
                return AuthorizationCodeFlowResult.Error(
                    context.getString(R.string.str_cellular_network_not_available), result.message
                )
            }

            is CellularRequestResult.CellularNetworkLost -> {
                Log.e(TAG, "Cellular network was lost on the first call")
                return AuthorizationCodeFlowResult.Error(
                    context.getString(R.string.str_cellular_network_was_lost),
                    result.message
                )
            }

            is CellularRequestResult.PermissionDeniedForNetworkState -> {
                Log.e(TAG, "Permission denied for network state on the first call")
                return AuthorizationCodeFlowResult.Error(
                    context.getString(R.string.str_permission_denied_for_network_state), result.message
                )
            }
        }
    }

    private suspend fun firstRequestProcessing(
        result: CellularRequestResult.Completed): AuthorizationCodeFlowResult = result.response.use { response ->
        Log.i(TAG, "Processing the first request")
        if (response.isRedirect) {
            Log.i(TAG, "Redirecting the first request")
            val location = response.header("Location")
            if (location != null) {
                return followRedirectRequest(location)
            } else {
                Log.e(TAG, "Redirect response received without a Location header.")
                return AuthorizationCodeFlowResult.Error(
                    context.getString(R.string.str_redirect_response_received_without_a_location_header), ""
                )
            }
        } else if (response.isSuccessful) {
            Log.i(TAG, "There is no need to redirect. Request completed")
            return AuthorizationCodeFlowResult.Ok
        } else {
            Log.e(TAG, "Request failed with status ${response.code}")
            return AuthorizationCodeFlowResult.Error(
                context.getString(R.string.str_request_failed_with_status, response.code),
                ""
            )
        }
    }

    private suspend fun followRedirectRequest(
        location: String
    ): AuthorizationCodeFlowResult {
        Log.i(TAG, "Following the redirect")
        val redirectRequest = Request.Builder()
            .url(location)
            .build()
        when (val redirectResult =
            networkManager.makeCellularRequest(context, redirectRequest)) {
            is CellularRequestResult.Completed -> {
                Log.i(TAG, "Redirect request completed")
                redirectResult.response.use { redirectResponse ->
                    if (redirectResponse.isSuccessful) {
                        Log.i(TAG, "Redirect request completed successfully")
                        return AuthorizationCodeFlowResult.Ok
                    } else if (redirectResponse.isRedirect) {
                        Log.i(TAG, "Second redirect response received")
                        val redirectLocation = redirectResponse.header("Location")
                        return followRedirectRequest(redirectLocation!!)
                    } else {
                        Log.e(TAG, "Second request failed with status ${redirectResponse.code}")
                        return AuthorizationCodeFlowResult.Error(
                            context.getString(
                                R.string.str_second_request_failed_with_status,
                                redirectResponse.code
                            ), ""
                        )
                    }
                }
            }

            is CellularRequestResult.Error -> {
                Log.e(TAG, "Cellular request failed - ${redirectResult.message}")
                return AuthorizationCodeFlowResult.Error(
                    context.getString(R.string.str_cellular_request_failed), redirectResult.message
                )
            }

            is CellularRequestResult.CellularNetworkNotAvailable -> {
                Log.e(TAG, "Cellular network not available - ${redirectResult.message}")
                return AuthorizationCodeFlowResult.Error(
                    context.getString(R.string.str_cellular_network_not_available), redirectResult.message
                )
            }

            is CellularRequestResult.CellularNetworkLost -> {
                Log.e(TAG, "Cellular network was lost - ${redirectResult.message}")
                return AuthorizationCodeFlowResult.Error(
                    context.getString(R.string.str_cellular_network_was_lost), redirectResult.message
                )
            }

            is CellularRequestResult.PermissionDeniedForNetworkState -> {
                Log.e(TAG, "Permission denied for network state - ${redirectResult.message}")
                return AuthorizationCodeFlowResult.Error(
                    context.getString(R.string.str_permission_denied_for_network_state), redirectResult.message
                )
            }
        }
    }

    private fun setUserLoggedIn(
        phoneNumber: String, userName: String, expiresAt: ZonedDateTime, accessToken: String
    ) {
        this._userAuthenticationInfo = UserAuthenticationInfo(
            isLoggedIn = true,
            phoneNumber = phoneNumber,
            userName = userName,
            expiresAt = expiresAt,
            accessToken = accessToken
        )
        this._isLogged.value = true
    }

    fun setUserLoggedOut() {
        if (this._isLogged.value) {
            this._isLogged.value = false
            this.clearUserAuthenticationInfo()
        }
    }

    private fun clearUserAuthenticationInfo() {
        this.encryptedPreferencesManager.clearEncryptedPreferenceKeys()
        this._userAuthenticationInfo = UserAuthenticationInfo()
    }
    
}

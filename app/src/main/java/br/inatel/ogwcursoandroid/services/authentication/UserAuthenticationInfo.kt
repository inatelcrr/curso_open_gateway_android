package br.inatel.ogwcursoandroid.services.authentication

import java.time.ZonedDateTime

data class UserAuthenticationInfo(
    val isLoggedIn: Boolean = false,
    val phoneNumber: String? = null,
    val userName: String? = null,
    val accessToken: String? = null,
    val expiresAt: ZonedDateTime? = null,
)
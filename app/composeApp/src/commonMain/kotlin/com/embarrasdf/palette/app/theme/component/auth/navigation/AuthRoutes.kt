package com.embarrasdf.palette.app.theme.component.auth.navigation

import com.embarrasdf.palette.navigation.NavGraphRoute
import com.embarrasdf.palette.navigation.NavKey
import com.embarrasdf.palette.navigation.toPathSegment
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

sealed interface AuthRoute : NavKey

@Serializable
@SerialName("theme-auth")
data object AuthGraph : AuthRoute, NavGraphRoute {
    override val pathSegment = "auth".toPathSegment()
}

@Serializable
@SerialName("theme-auth-catalog")
data object AuthCatalogRoute : AuthRoute {
    override val pathSegment = "catalog".toPathSegment()
}

@Serializable
@SerialName("authButtonStyles")
data object AuthButtonStylesRoute : AuthRoute {
    override val pathSegment = "auth-button".toPathSegment()
}

package com.embarrasdf.palette.app.theme.semantic.animation.navigation

import com.embarrasdf.palette.navigation.NavGraphRoute
import com.embarrasdf.palette.navigation.NavKey
import com.embarrasdf.palette.navigation.toPathSegment
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

sealed interface AnimationRoute : NavKey

@Serializable
@SerialName("animation")
data object AnimationGraph : AnimationRoute, NavGraphRoute {
    override val pathSegment = "animation".toPathSegment()
}

@Serializable
@SerialName("animation-catalog")
data object AnimationCatalogRoute : AnimationRoute {
    override val pathSegment = "catalog".toPathSegment()
}

@Serializable
@SerialName("animation-duration")
data object DurationRoute : AnimationRoute {
    override val pathSegment = "duration".toPathSegment()
}

@Serializable
@SerialName("animation-easing")
data object EasingRoute : AnimationRoute {
    override val pathSegment = "easing".toPathSegment()
}

@Serializable
@SerialName("animation-finite")
data object FiniteRoute : AnimationRoute {
    override val pathSegment = "finite".toPathSegment()
}

@Serializable
@SerialName("animation-infinite")
data object InfiniteRoute : AnimationRoute {
    override val pathSegment = "infinite".toPathSegment()
}

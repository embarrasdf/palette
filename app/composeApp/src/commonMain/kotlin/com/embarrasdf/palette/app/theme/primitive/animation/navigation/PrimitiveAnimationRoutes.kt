package com.embarrasdf.palette.app.theme.primitive.animation.navigation

import com.embarrasdf.palette.navigation.NavGraphRoute
import com.embarrasdf.palette.navigation.NavKey
import com.embarrasdf.palette.navigation.toPathSegment
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

sealed interface PrimitiveAnimationRoute : NavKey

@Serializable
@SerialName("theme-primitive-animation")
data object PrimitiveAnimationGraph : PrimitiveAnimationRoute, NavGraphRoute {
    override val pathSegment = "animation".toPathSegment()
}

@Serializable
@SerialName("theme-primitive-animation-catalog")
data object PrimitiveAnimationCatalogRoute : PrimitiveAnimationRoute {
    override val pathSegment = "catalog".toPathSegment()
}

@Serializable
@SerialName("theme-primitive-duration")
data object PrimitiveDurationRoute : PrimitiveAnimationRoute {
    override val pathSegment = "duration".toPathSegment()
}

@Serializable
@SerialName("theme-primitive-easing")
data object PrimitiveEasingRoute : PrimitiveAnimationRoute {
    override val pathSegment = "easing".toPathSegment()
}

@Serializable
@SerialName("theme-primitive-spring")
data object PrimitiveSpringRoute : PrimitiveAnimationRoute {
    override val pathSegment = "spring".toPathSegment()
}

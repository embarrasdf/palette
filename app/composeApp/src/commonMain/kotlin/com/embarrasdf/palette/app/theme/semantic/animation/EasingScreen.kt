package com.embarrasdf.palette.app.theme.semantic.animation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.embarrasdf.palette.app.demo.DemoTopBar
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.enumControl
import com.embarrasdf.palette.components.demo.subject.AnimationDemoSubject
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import com.embarrasdf.palette.theme.components.layout.Scaffold
import com.embarrasdf.palette.theme.control.ThemeController
import com.embarrasdf.palette.theme.control.ThemeState
import com.embarrasdf.palette.theme.control.rememberThemeController
import com.embarrasdf.palette.theme.primitive.EasingPrimitiveToken
import com.embarrasdf.palette.theme.semantic.animation.AnimationSpec
import com.embarrasdf.palette.theme.semantic.animation.duration.DurationToken
import com.embarrasdf.palette.theme.semantic.animation.easing.EasingScheme
import com.embarrasdf.palette.theme.semantic.animation.easing.EasingToken
import com.embarrasdf.palette.theme.semantic.animation.easing.EasingValue
import com.embarrasdf.palette.theme.semantic.animation.easing.copy
import com.embarrasdf.palette.theme.semantic.animation.easing.primitiveToken
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

/** Edits the semantic easing roles: which primitive curve each role selects. */
@Composable
fun EasingScreen(
    themeController: ThemeController,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = rememberEasingScreenState(themeState = themeController)
    val control = rememberEasingScreenControl(state = state, themeController = themeController)

    Scaffold(
        topBar = {
            DemoTopBar(
                title = "Easing",
                onNavigateUp = onNavigateUp,
                onThemeClick = {},
                actions = {},
            )
        },
        modifier = modifier,
    ) { paddingValues ->
        Demo(
            controls = control.controls,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            AnimationDemoSubject(
                subject = AnimationDemoSubject.Ball,
                spec = AnimationSpec.Tween(
                    duration = DurationToken.ExtraLong,
                    easing = EasingValue.Preset(token = state.subject),
                ),
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
fun rememberEasingScreenState(themeState: ThemeState): EasingScreenState {
    return rememberSaveable(
        themeState,
        saver = easingScreenStateSaver(themeState),
    ) {
        EasingScreenState(themeState = themeState)
    }
}

@Stable
class EasingScreenState(
    val themeState: ThemeState,
    subjectInitial: EasingToken = EasingToken.Standard,
) {
    var subject by mutableStateOf(subjectInitial)

    val easingScheme: EasingScheme
        get() = themeState.semantic.animation.easing
}

private const val SubjectKey = "subject"

fun easingScreenStateSaver(themeState: ThemeState) = mapSaverSafe(
    save = { state -> mapOf(SubjectKey to state.subject.name) },
    restore = { map ->
        EasingScreenState(
            themeState = themeState,
            subjectInitial = (map[SubjectKey] as? String)
                ?.let { EasingToken.valueOf(it) }
                ?: EasingToken.Standard,
        )
    },
)

@Composable
fun rememberEasingScreenControl(
    state: EasingScreenState,
    themeController: ThemeController,
): EasingScreenControl {
    return remember(state, themeController) {
        EasingScreenControl(state = state, themeController = themeController)
    }
}

@Stable
class EasingScreenControl(
    val state: EasingScreenState,
    val themeController: ThemeController,
) {
    private val subjectControl = enumControl(
        name = "Token",
        values = { EasingToken.entries },
        selectedValue = { state.subject },
        onValueChange = { state.subject = it },
    )

    private val primitiveControl = enumControl(
        name = "Primitive",
        values = { EasingPrimitiveToken.entries },
        selectedValue = { state.subject.primitiveToken(state.easingScheme) },
        onValueChange = { primitiveToken ->
            themeController.updateSemantic {
                it.copy(
                    animation = it.animation.copy(
                        easing = it.animation.easing.copy(
                            token = state.subject,
                            easingPrimitiveToken = primitiveToken,
                        ),
                    ),
                )
            }
        },
    )

    val controls: PersistentList<Control> = persistentListOf(
        subjectControl,
        primitiveControl,
    )
}

@Preview
@Composable
private fun Preview() {
    PaletteTheme {
        EasingScreen(
            themeController = rememberThemeController(),
            onNavigateUp = {},
        )
    }
}

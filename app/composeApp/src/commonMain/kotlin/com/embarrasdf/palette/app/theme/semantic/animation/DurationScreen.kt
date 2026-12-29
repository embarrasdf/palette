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
import com.embarrasdf.palette.theme.primitive.DurationPrimitiveToken
import com.embarrasdf.palette.theme.semantic.animation.AnimationSpec
import com.embarrasdf.palette.theme.semantic.animation.duration.DurationScheme
import com.embarrasdf.palette.theme.semantic.animation.duration.DurationToken
import com.embarrasdf.palette.theme.semantic.animation.duration.copy
import com.embarrasdf.palette.theme.semantic.animation.duration.primitiveToken
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

/** Edits the semantic duration scale: which primitive ramp step each magnitude selects. */
@Composable
fun DurationScreen(
    themeController: ThemeController,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = rememberDurationScreenState(themeState = themeController)
    val control = rememberDurationScreenControl(state = state, themeController = themeController)

    Scaffold(
        topBar = {
            DemoTopBar(
                title = "Duration",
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
                spec = AnimationSpec.Tween(duration = state.subject),
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
fun rememberDurationScreenState(themeState: ThemeState): DurationScreenState {
    return rememberSaveable(
        themeState,
        saver = durationScreenStateSaver(themeState),
    ) {
        DurationScreenState(themeState = themeState)
    }
}

@Stable
class DurationScreenState(
    val themeState: ThemeState,
    subjectInitial: DurationToken = DurationToken.Medium,
) {
    var subject by mutableStateOf(subjectInitial)

    val durationScheme: DurationScheme
        get() = themeState.semantic.animation.duration
}

private const val SubjectKey = "subject"

fun durationScreenStateSaver(themeState: ThemeState) = mapSaverSafe(
    save = { state -> mapOf(SubjectKey to state.subject.name) },
    restore = { map ->
        DurationScreenState(
            themeState = themeState,
            subjectInitial = (map[SubjectKey] as? String)
                ?.let { DurationToken.valueOf(it) }
                ?: DurationToken.Medium,
        )
    },
)

@Composable
fun rememberDurationScreenControl(
    state: DurationScreenState,
    themeController: ThemeController,
): DurationScreenControl {
    return remember(state, themeController) {
        DurationScreenControl(state = state, themeController = themeController)
    }
}

@Stable
class DurationScreenControl(
    val state: DurationScreenState,
    val themeController: ThemeController,
) {
    private val subjectControl = enumControl(
        name = "Token",
        values = { DurationToken.entries },
        selectedValue = { state.subject },
        onValueChange = { state.subject = it },
    )

    private val primitiveControl = enumControl(
        name = "Primitive",
        values = { DurationPrimitiveToken.entries },
        selectedValue = { state.subject.primitiveToken(state.durationScheme) },
        onValueChange = { primitiveToken ->
            themeController.updateSemantic {
                it.copy(
                    animation = it.animation.copy(
                        duration = it.animation.duration.copy(
                            token = state.subject,
                            durationPrimitiveToken = primitiveToken,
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
        DurationScreen(
            themeController = rememberThemeController(),
            onNavigateUp = {},
        )
    }
}

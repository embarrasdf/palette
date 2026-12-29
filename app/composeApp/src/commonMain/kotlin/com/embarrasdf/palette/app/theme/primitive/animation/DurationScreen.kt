package com.embarrasdf.palette.app.theme.primitive.animation

import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.embarrasdf.palette.app.demo.DemoTopBar
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.enumControl
import com.embarrasdf.palette.components.demo.subject.AnimationDemoSubject
import com.embarrasdf.palette.theme.components.demo.Demo
import com.embarrasdf.palette.theme.components.layout.Scaffold
import com.embarrasdf.palette.theme.control.ThemeController
import com.embarrasdf.palette.theme.control.ThemeState
import com.embarrasdf.palette.theme.primitive.DurationPrimitiveToken
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

@Composable
fun DurationScreen(
    themeController: ThemeController,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = remember(themeController) { DurationScreenState(themeState = themeController) }
    val control = remember(state, themeController) {
        DurationScreenControl(state = state, themeController = themeController)
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            DemoTopBar(
                title = "Duration",
                onNavigateUp = onNavigateUp,
                onThemeClick = {},
                actions = {},
            )
        },
    ) { paddingValues ->
        Demo(
            controls = control.controls,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            AnimationDemoSubject(
                subject = AnimationDemoSubject.Ball,
                spec = tween(durationMillis = state.active),
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

/**
 * The editable millisecond value per ramp step, seeded from the current theme durations. The demo
 * plays the raw value directly: which step a role such as "medium" selects is a semantic choice.
 */
@Stable
class DurationScreenState(themeState: ThemeState) {
    var token by mutableStateOf(DurationPrimitiveToken.Duration300)
        internal set

    val durations = mutableStateMapOf<DurationPrimitiveToken, Int>().apply {
        putAll(themeState.primitive.duration)
    }

    val active: Int
        get() = durations.getValue(token)
}

@Stable
class DurationScreenControl(
    val state: DurationScreenState,
    val themeController: ThemeController,
) {
    private fun set(millis: Int) {
        state.durations[state.token] = millis
        themeController.updatePrimitive {
            it.copy(duration = it.duration + (state.token to millis))
        }
    }

    private val tokenControl = enumControl(
        name = "Token",
        values = { DurationPrimitiveToken.entries },
        selectedValue = { state.token },
        onValueChange = { state.token = it },
    )

    private val millisControl = Control.Slider(
        name = "Duration (ms)",
        value = { state.active.toFloat() },
        onValueChange = { set(it.toInt()) },
        valueRange = { 0f..3000f },
        stepIncrement = 50f,
    )

    val controls: PersistentList<Control> = persistentListOf(
        tokenControl,
        millisControl,
    )
}

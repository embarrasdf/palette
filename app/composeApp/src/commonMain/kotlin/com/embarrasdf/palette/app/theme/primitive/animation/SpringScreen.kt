package com.embarrasdf.palette.app.theme.primitive.animation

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
import com.embarrasdf.palette.theme.primitive.DampingRatioPrimitiveToken
import com.embarrasdf.palette.theme.primitive.StiffnessPrimitiveToken
import com.embarrasdf.palette.theme.semantic.animation.AnimationSpec
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

/**
 * Edits the two spring primitives — damping ratio and stiffness — against a live spring that selects
 * the chosen token of each.
 */
@Composable
fun SpringScreen(
    themeController: ThemeController,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = remember(themeController) { SpringScreenState(themeState = themeController) }
    val control = remember(state, themeController) {
        SpringScreenControl(state = state, themeController = themeController)
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            DemoTopBar(
                title = "Spring",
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
                spec = AnimationSpec.Spring(
                    dampingRatio = state.dampingRatioToken,
                    stiffness = state.stiffnessToken,
                ),
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

/** The editable value per damping-ratio and stiffness token, seeded from the current theme. */
@Stable
class SpringScreenState(themeState: ThemeState) {
    var dampingRatioToken by mutableStateOf(DampingRatioPrimitiveToken.MediumBouncy)
        internal set
    var stiffnessToken by mutableStateOf(StiffnessPrimitiveToken.Low)
        internal set

    val dampingRatios = mutableStateMapOf<DampingRatioPrimitiveToken, Float>().apply {
        putAll(themeState.primitive.dampingRatio)
    }
    val stiffnesses = mutableStateMapOf<StiffnessPrimitiveToken, Float>().apply {
        putAll(themeState.primitive.stiffness)
    }
}

@Stable
class SpringScreenControl(
    val state: SpringScreenState,
    val themeController: ThemeController,
) {
    private fun setDampingRatio(value: Float) {
        val token = state.dampingRatioToken
        state.dampingRatios[token] = value
        themeController.updatePrimitive {
            it.copy(dampingRatio = it.dampingRatio + (token to value))
        }
    }

    private fun setStiffness(value: Float) {
        val token = state.stiffnessToken
        state.stiffnesses[token] = value
        themeController.updatePrimitive {
            it.copy(stiffness = it.stiffness + (token to value))
        }
    }

    private val dampingRatioColumn = Control.ControlColumn(
        name = "Damping ratio",
        expandedInitial = true,
        controls = {
            persistentListOf(
                enumControl(
                    name = "Token",
                    values = { DampingRatioPrimitiveToken.entries },
                    selectedValue = { state.dampingRatioToken },
                    onValueChange = { state.dampingRatioToken = it },
                ),
                Control.Slider(
                    name = "Value",
                    value = { state.dampingRatios.getValue(state.dampingRatioToken) },
                    onValueChange = { setDampingRatio(it) },
                    valueRange = { 0.1f..1f },
                ),
            )
        },
    )

    private val stiffnessColumn = Control.ControlColumn(
        name = "Stiffness",
        expandedInitial = true,
        controls = {
            persistentListOf(
                enumControl(
                    name = "Token",
                    values = { StiffnessPrimitiveToken.entries },
                    selectedValue = { state.stiffnessToken },
                    onValueChange = { state.stiffnessToken = it },
                ),
                Control.Slider(
                    name = "Value",
                    value = { state.stiffnesses.getValue(state.stiffnessToken) },
                    onValueChange = { setStiffness(it) },
                    valueRange = { 50f..10000f },
                ),
            )
        },
    )

    val controls: PersistentList<Control> = persistentListOf(
        dampingRatioColumn,
        stiffnessColumn,
    )
}

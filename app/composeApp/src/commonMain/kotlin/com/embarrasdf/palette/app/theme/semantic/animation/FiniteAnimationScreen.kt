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
import com.embarrasdf.palette.app.demo.DemoTopBar
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.enumControl
import com.embarrasdf.palette.components.demo.subject.AnimationDemoSubject
import com.embarrasdf.palette.components.demo.subject.AnimationDemoSubjectControl
import com.embarrasdf.palette.components.demo.subject.AnimationDemoSubjectState
import com.embarrasdf.palette.components.demo.subject.AnimationDemoSubjectStateSaver
import com.embarrasdf.palette.components.demo.subject.FiniteAnimationSpecControl
import com.embarrasdf.palette.components.demo.subject.FiniteAnimationSpecState
import com.embarrasdf.palette.components.demo.subject.FiniteAnimationSpecStateSaver
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.components.demo.Demo
import com.embarrasdf.palette.theme.components.layout.Scaffold
import com.embarrasdf.palette.theme.control.ThemeController
import com.embarrasdf.palette.theme.control.ThemeState
import com.embarrasdf.palette.theme.semantic.animation.finite.FiniteAnimationToken
import com.embarrasdf.palette.theme.semantic.animation.finite.copy
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

@Composable
fun FiniteAnimationScreen(
    themeController: ThemeController,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = rememberFiniteAnimationScreenState(themeState = themeController)
    val control = rememberFiniteAnimationScreenControl(state = state, themeController = themeController)

    Scaffold(
        modifier = modifier,
        topBar = {
            DemoTopBar(
                title = "Finite",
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
                subject = state.demoSubjectState.subject,
                spec = state.activeSpecState.spec,
                modifier = Modifier.fillMaxSize(),
                holdMillis = state.demoSubjectState.holdMillis,
            )
        }
    }
}

@Composable
fun rememberFiniteAnimationScreenState(themeState: ThemeState): FiniteAnimationScreenState {
    return rememberSaveable(
        themeState,
        saver = finiteAnimationScreenStateSaver(themeState),
    ) {
        val finite = themeState.semantic.animation.finite
        FiniteAnimationScreenState(
            themeState = themeState,
            defaultState = FiniteAnimationSpecState.from(finite.default),
            fastState = FiniteAnimationSpecState.from(finite.fast),
            slowState = FiniteAnimationSpecState.from(finite.slow),
            tokenInitial = FiniteAnimationToken.Default,
            demoSubjectState = AnimationDemoSubjectState(),
        )
    }
}

@Stable
class FiniteAnimationScreenState(
    val themeState: ThemeState,
    val defaultState: FiniteAnimationSpecState,
    val fastState: FiniteAnimationSpecState,
    val slowState: FiniteAnimationSpecState,
    tokenInitial: FiniteAnimationToken,
    val demoSubjectState: AnimationDemoSubjectState,
) {
    var token by mutableStateOf(tokenInitial)
        internal set

    fun specState(token: FiniteAnimationToken): FiniteAnimationSpecState = when (token) {
        FiniteAnimationToken.Default -> defaultState
        FiniteAnimationToken.Fast -> fastState
        FiniteAnimationToken.Slow -> slowState
    }

    val activeSpecState: FiniteAnimationSpecState
        get() = specState(token)
}

private const val DefaultKey = "default"
private const val FastKey = "fast"
private const val SlowKey = "slow"
private const val TokenKey = "token"
private const val DemoSubjectKey = "demoSubject"

fun finiteAnimationScreenStateSaver(themeState: ThemeState) = mapSaverSafe(
    save = { state ->
        mapOf(
            DefaultKey to save(value = state.defaultState, saver = FiniteAnimationSpecStateSaver, scope = this),
            FastKey to save(value = state.fastState, saver = FiniteAnimationSpecStateSaver, scope = this),
            SlowKey to save(value = state.slowState, saver = FiniteAnimationSpecStateSaver, scope = this),
            TokenKey to state.token,
            DemoSubjectKey to save(
                value = state.demoSubjectState,
                saver = AnimationDemoSubjectStateSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        FiniteAnimationScreenState(
            themeState = themeState,
            defaultState = map.requireRestore(key = DefaultKey, saver = FiniteAnimationSpecStateSaver),
            fastState = map.requireRestore(key = FastKey, saver = FiniteAnimationSpecStateSaver),
            slowState = map.requireRestore(key = SlowKey, saver = FiniteAnimationSpecStateSaver),
            tokenInitial = map[TokenKey] as FiniteAnimationToken,
            demoSubjectState = map.requireRestore(key = DemoSubjectKey, saver = AnimationDemoSubjectStateSaver),
        )
    },
)

@Composable
fun rememberFiniteAnimationScreenControl(
    state: FiniteAnimationScreenState,
    themeController: ThemeController,
): FiniteAnimationScreenControl {
    return remember(state, themeController) {
        FiniteAnimationScreenControl(state = state, themeController = themeController)
    }
}

@Stable
class FiniteAnimationScreenControl(
    val state: FiniteAnimationScreenState,
    val themeController: ThemeController,
) {
    private fun specControl(token: FiniteAnimationToken): FiniteAnimationSpecControl {
        val specState = state.specState(token)
        return FiniteAnimationSpecControl(
            state = specState,
            onChanged = {
                themeController.updateSemantic {
                    it.copy(
                        animation = it.animation.copy(
                            finite = it.animation.finite.copy(token = token, spec = specState.spec),
                        ),
                    )
                }
            },
        )
    }

    private val specControls: Map<FiniteAnimationToken, FiniteAnimationSpecControl> =
        FiniteAnimationToken.entries.associateWith { specControl(it) }

    val tokenControl = enumControl(
        name = "Token",
        values = { FiniteAnimationToken.entries },
        selectedValue = { state.token },
        onValueChange = { state.token = it },
    )

    private val demoSubjectControl = AnimationDemoSubjectControl(state.demoSubjectState)

    private val demoControl = Control.ControlColumn(
        name = "Demo Control",
        expandedInitial = false,
        controls = { demoSubjectControl.controls },
    )

    val controls: PersistentList<Control>
        get() = buildList {
            add(tokenControl)
            addAll(specControls.getValue(state.token).controls)
            add(demoControl)
        }.toPersistentList()
}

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
import com.embarrasdf.palette.components.demo.subject.InfiniteAnimationDemoSubject
import com.embarrasdf.palette.components.demo.subject.InfiniteAnimationSpecControl
import com.embarrasdf.palette.components.demo.subject.InfiniteAnimationSpecState
import com.embarrasdf.palette.components.demo.subject.InfiniteAnimationSpecStateSaver
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.components.demo.Demo
import com.embarrasdf.palette.theme.components.layout.Scaffold
import com.embarrasdf.palette.theme.control.ThemeController
import com.embarrasdf.palette.theme.control.ThemeState
import com.embarrasdf.palette.theme.semantic.animation.infinite.InfiniteAnimationToken
import com.embarrasdf.palette.theme.semantic.animation.infinite.copy
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

@Composable
fun InfiniteAnimationScreen(
    themeController: ThemeController,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = rememberInfiniteAnimationScreenState(themeState = themeController)
    val control = rememberInfiniteAnimationScreenControl(state = state, themeController = themeController)

    Scaffold(
        modifier = modifier,
        topBar = {
            DemoTopBar(
                title = "Infinite",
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
            InfiniteAnimationDemoSubject(
                subject = state.subject,
                spec = state.activeSpecState.spec,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
fun rememberInfiniteAnimationScreenState(themeState: ThemeState): InfiniteAnimationScreenState {
    return rememberSaveable(
        themeState,
        saver = infiniteAnimationScreenStateSaver(themeState),
    ) {
        val infinite = themeState.semantic.animation.infinite
        InfiniteAnimationScreenState(
            themeState = themeState,
            defaultState = InfiniteAnimationSpecState.from(infinite.default),
            fastState = InfiniteAnimationSpecState.from(infinite.fast),
            slowState = InfiniteAnimationSpecState.from(infinite.slow),
            tokenInitial = InfiniteAnimationToken.Default,
            subjectInitial = AnimationDemoSubject.Scale,
        )
    }
}

@Stable
class InfiniteAnimationScreenState(
    val themeState: ThemeState,
    val defaultState: InfiniteAnimationSpecState,
    val fastState: InfiniteAnimationSpecState,
    val slowState: InfiniteAnimationSpecState,
    tokenInitial: InfiniteAnimationToken,
    subjectInitial: AnimationDemoSubject,
) {
    var token by mutableStateOf(tokenInitial)
        internal set
    var subject by mutableStateOf(subjectInitial)
        internal set

    fun specState(token: InfiniteAnimationToken): InfiniteAnimationSpecState = when (token) {
        InfiniteAnimationToken.Default -> defaultState
        InfiniteAnimationToken.Fast -> fastState
        InfiniteAnimationToken.Slow -> slowState
    }

    val activeSpecState: InfiniteAnimationSpecState
        get() = specState(token)
}

private const val DefaultKey = "default"
private const val FastKey = "fast"
private const val SlowKey = "slow"
private const val TokenKey = "token"
private const val SubjectKey = "subject"

fun infiniteAnimationScreenStateSaver(themeState: ThemeState) = mapSaverSafe(
    save = { state ->
        mapOf(
            DefaultKey to save(value = state.defaultState, saver = InfiniteAnimationSpecStateSaver, scope = this),
            FastKey to save(value = state.fastState, saver = InfiniteAnimationSpecStateSaver, scope = this),
            SlowKey to save(value = state.slowState, saver = InfiniteAnimationSpecStateSaver, scope = this),
            TokenKey to state.token,
            SubjectKey to state.subject,
        )
    },
    restore = { map ->
        InfiniteAnimationScreenState(
            themeState = themeState,
            defaultState = map.requireRestore(key = DefaultKey, saver = InfiniteAnimationSpecStateSaver),
            fastState = map.requireRestore(key = FastKey, saver = InfiniteAnimationSpecStateSaver),
            slowState = map.requireRestore(key = SlowKey, saver = InfiniteAnimationSpecStateSaver),
            tokenInitial = map[TokenKey] as InfiniteAnimationToken,
            subjectInitial = map[SubjectKey] as AnimationDemoSubject,
        )
    },
)

@Composable
fun rememberInfiniteAnimationScreenControl(
    state: InfiniteAnimationScreenState,
    themeController: ThemeController,
): InfiniteAnimationScreenControl {
    return remember(state, themeController) {
        InfiniteAnimationScreenControl(state = state, themeController = themeController)
    }
}

@Stable
class InfiniteAnimationScreenControl(
    val state: InfiniteAnimationScreenState,
    val themeController: ThemeController,
) {
    private fun specControl(token: InfiniteAnimationToken): InfiniteAnimationSpecControl {
        val specState = state.specState(token)
        return InfiniteAnimationSpecControl(
            state = specState,
            onChanged = {
                themeController.updateSemantic {
                    it.copy(
                        animation = it.animation.copy(
                            infinite = it.animation.infinite.copy(token = token, spec = specState.spec),
                        ),
                    )
                }
            },
        )
    }

    private val specControls: Map<InfiniteAnimationToken, InfiniteAnimationSpecControl> =
        InfiniteAnimationToken.entries.associateWith { specControl(it) }

    val tokenControl = enumControl(
        name = "Token",
        values = { InfiniteAnimationToken.entries },
        selectedValue = { state.token },
        onValueChange = { state.token = it },
    )

    private val subjectControl = enumControl(
        name = "Subject",
        values = { AnimationDemoSubject.entries },
        selectedValue = { state.subject },
        onValueChange = { state.subject = it },
    )

    private val demoControl = Control.ControlColumn(
        name = "Demo Control",
        expandedInitial = false,
        controls = { persistentListOf(subjectControl) },
    )

    val controls: PersistentList<Control>
        get() = buildList {
            add(tokenControl)
            addAll(specControls.getValue(state.token).controls)
            add(demoControl)
        }.toPersistentList()
}

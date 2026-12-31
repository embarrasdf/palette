package com.embarrasdf.palette.theme.components.demo

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.DemoControlsBuilder
import com.embarrasdf.palette.components.demo.control.rememberDemoControls

/**
 * A demo of one component: its state, the controls that edit the state, and the content that renders it.
 *
 * Call it to show the demo on its own. To show it inside another demo, nest its state in the parent's, add its
 * controls with [group] or [include], and render it with [Embed].
 */
@Stable
class DemoDefinition<S : Any> internal constructor(
    val name: String,
    internal val rememberState: @Composable () -> S,
    internal val controls: DemoControlsBuilder.(state: S) -> Unit,
    internal val content: @Composable DemoScope.(state: S, modifier: Modifier) -> Unit,
) {
    @Composable
    operator fun invoke(
        modifier: Modifier = Modifier,
        state: S = rememberState(),
    ) {
        Demo(
            controls = rememberDemoControls { this@DemoDefinition.controls(this, state) },
            modifier = modifier.fillMaxSize(),
        ) {
            content(state, Modifier)
        }
    }
}

fun <S : Any> demo(
    name: String,
    rememberState: @Composable () -> S,
    controls: DemoControlsBuilder.(state: S) -> Unit,
    content: @Composable DemoScope.(state: S, modifier: Modifier) -> Unit,
): DemoDefinition<S> = DemoDefinition(
    name = name,
    rememberState = rememberState,
    controls = controls,
    content = content,
)

/** Renders [demo]'s content inside another demo. */
@Composable
fun <S : Any> DemoScope.Embed(
    demo: DemoDefinition<S>,
    state: S,
    modifier: Modifier = Modifier,
) {
    demo.content(this, state, modifier)
}

/** Adds [demo]'s controls directly to this list. */
fun <S : Any> DemoControlsBuilder.include(
    demo: DemoDefinition<S>,
    state: S,
) {
    demo.controls(this, state)
}

/** Adds [demo]'s controls in a column named after it. */
fun <S : Any> DemoControlsBuilder.group(
    demo: DemoDefinition<S>,
    state: S,
    name: String = demo.name,
    expanded: Boolean = false,
) {
    group(name = name, expanded = expanded) { include(demo, state) }
}

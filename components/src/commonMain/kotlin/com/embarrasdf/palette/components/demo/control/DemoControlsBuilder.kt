package com.embarrasdf.palette.components.demo.control

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlin.enums.enumEntries
import kotlin.jvm.JvmName
import kotlin.math.roundToInt
import kotlin.reflect.KMutableProperty0
import kotlin.reflect.KProperty0

/**
 * Builds a list of [Control]s bound to state properties, such as `slider(state::spacing)`. A control is named after
 * its property unless given a name.
 *
 * The block runs again when state it reads directly changes, so it can use `if` and `when` to choose which controls
 * to show. Changing a bound value doesn't run it again.
 */
@DemoControlsDsl
class DemoControlsBuilder internal constructor() {
    private val controls = persistentListOf<Control>().builder()

    internal fun build(): PersistentList<Control> = controls.build()

    /** Adds a control that has no function here, or whose value isn't a single property. */
    fun add(control: Control) {
        controls.add(control)
    }

    @JvmName("sliderFloat")
    fun slider(
        property: KMutableProperty0<Float>,
        range: ClosedFloatingPointRange<Float> = 0f..1f,
        name: String = property.label,
        stepIncrement: Float? = null,
    ) = add(
        Control.Slider(
            name = name,
            value = { property.get() },
            onValueChange = { property.set(it) },
            valueRange = { range },
            stepIncrement = stepIncrement,
        ),
    )

    @JvmName("sliderInt")
    fun slider(
        property: KMutableProperty0<Int>,
        range: IntRange,
        name: String = property.label,
        stepIncrement: Int? = null,
    ) = add(
        Control.Slider(
            name = name,
            value = { property.get().toFloat() },
            onValueChange = { property.set(it.roundToInt()) },
            valueRange = { range.first.toFloat()..range.last.toFloat() },
            stepIncrement = stepIncrement?.toFloat(),
        ),
    )

    @JvmName("sliderDp")
    fun slider(
        property: KMutableProperty0<Dp>,
        range: ClosedRange<Dp>,
        name: String = property.label,
    ) = add(
        Control.Slider(
            name = name,
            value = { property.get().value },
            onValueChange = { property.set(it.dp) },
            valueRange = { range.start.value..range.endInclusive.value },
        ),
    )

    fun toggle(
        property: KMutableProperty0<Boolean>,
        name: String = property.label,
    ) = add(
        Control.Toggle(
            name = name,
            value = { property.get() },
            onValueChange = { property.set(it) },
        ),
    )

    inline fun <reified E : Enum<E>> dropdown(
        property: KMutableProperty0<E>,
        name: String = property.label,
    ) = add(
        enumControl(
            name = name,
            values = { enumEntries<E>() },
            selectedValue = { property.get() },
            onValueChange = { property.set(it) },
        ),
    )

    fun color(
        property: KMutableProperty0<Color>,
        name: String = property.label,
    ) = add(
        Control.Color(
            name = name,
            color = { property.get() },
            onColorChange = { property.set(it) },
        ),
    )

    fun padding(
        property: KMutableProperty0<PaddingValues>,
        name: String = property.label,
    ) = add(
        paddingValuesControls(
            name = name,
            value = { property.get() },
            onValueChange = { property.set(it) },
        ),
    )

    fun textField(
        property: KProperty0<TextFieldState>,
        name: String = property.label,
    ) = add(Control.TextField(name = name, textFieldState = property.get()))

    /** A list whose items can be added, removed and edited with the control that [itemControl] creates. */
    fun <T> list(
        property: KMutableProperty0<List<T>>,
        newItem: () -> T,
        name: String = property.label,
        addButtonText: String = "Add",
        itemControl: @Composable (item: T, onChange: (T) -> Unit) -> Control,
    ) = add(
        Control.DynamicList(
            name = name,
            items = { property.get() },
            onItemsChange = { property.set(it) },
            newItemDefault = newItem,
            createControl = itemControl,
            addButtonText = addButtonText,
        ),
    )

    /** An indented column of controls under a header that expands and collapses it. */
    fun group(
        name: String,
        expanded: Boolean = false,
        block: DemoControlsBuilder.() -> Unit,
    ) = add(
        Control.ControlColumn(
            name = name,
            expandedInitial = expanded,
            controls = { buildDemoControls(block) },
        ),
    )
}

@DslMarker
annotation class DemoControlsDsl

fun buildDemoControls(block: DemoControlsBuilder.() -> Unit): PersistentList<Control> =
    DemoControlsBuilder().apply(block).build()

/** The controls that [block] builds, built again only when state it reads directly changes. */
@Composable
fun rememberDemoControls(block: DemoControlsBuilder.() -> Unit): PersistentList<Control> {
    val currentBlock by rememberUpdatedState(block)
    val controls by remember { derivedStateOf { buildDemoControls(currentBlock) } }
    return controls
}

/** The property's name in sentence case: `rangeStart` is "Range start". */
@PublishedApi
internal val KProperty0<*>.label: String
    get() = buildString {
        for (char in name) {
            when {
                isEmpty() -> append(char.uppercase())
                char.isUpperCase() -> append(' ').append(char.lowercase())
                else -> append(char)
            }
        }
    }

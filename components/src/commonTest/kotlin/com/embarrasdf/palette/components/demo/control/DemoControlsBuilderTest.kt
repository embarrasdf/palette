package com.embarrasdf.palette.components.demo.control

import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.demo.state.DemoState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class DemoControlsBuilderTest {

    private enum class Mode { First, Second }

    private class TestState : DemoState() {
        var trackHeight by saveable(4.dp)
        var steps by saveable(1)
        var mode by saveable(Mode.First)
    }

    private val state = TestState()

    @Test
    fun namesControlAfterProperty() {
        val control = buildDemoControls { slider(property = state::trackHeight, range = 0.dp..16.dp) }.single()

        assertEquals("Track height", assertIs<Control.Slider>(control).name())
    }

    @Test
    fun sliderReadsAndWritesDp() {
        val control = buildDemoControls { slider(property = state::trackHeight, range = 0.dp..16.dp) }.single()

        val slider = assertIs<Control.Slider>(control)
        assertEquals(4f, slider.value())
        assertEquals(0f..16f, slider.valueRange())
        slider.onValueChange(12f)
        assertEquals(12.dp, state.trackHeight)
    }

    @Test
    fun sliderRoundsInt() {
        val control = buildDemoControls { slider(property = state::steps, range = 0..9) }.single()

        assertIs<Control.Slider>(control).onValueChange(2.6f)

        assertEquals(3, state.steps)
    }

    @Test
    fun dropdownReadsAndWritesEnum() {
        val control = buildDemoControls { dropdown(state::mode) }.single()

        val dropdown = assertIs<Control.Dropdown<*>>(control)
        assertEquals(listOf("First", "Second"), dropdown.values().map { it.name })
        dropdown.onValueChange(1)
        assertEquals(Mode.Second, state.mode)
        assertEquals(1, dropdown.selectedIndex())
    }

    @Test
    fun groupFollowsStateReadInItsBlock() {
        val control = buildDemoControls {
            group("Steps") {
                dropdown(state::mode)
                if (state.mode == Mode.Second) slider(property = state::steps, range = 0..9)
            }
        }.single()

        val column = assertIs<Control.ControlColumn>(control)
        assertEquals(1, column.controls().size)
        state.mode = Mode.Second
        assertEquals(2, column.controls().size)
    }
}

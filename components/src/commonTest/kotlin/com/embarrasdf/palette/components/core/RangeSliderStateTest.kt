package com.embarrasdf.palette.components.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RangeSliderStateTest {

    private fun state() = RangeSliderState(activeRange = 0.25f..0.75f).apply {
        updateDimensions(newThumbWidth = 20f, newTotalWidth = 220)
    }

    @Test
    fun draggingStartThumbFirstDoesNotCrash() {
        val state = state()

        state.initStartDrag()
        state.startDraggableState.dispatchRawDelta(-10f)

        assertTrue(state.activeRangeStart < 0.25f)
        assertEquals(0.75f, state.activeRangeEnd)
    }

    @Test
    fun startThumbStopsAtEndThumb() {
        val state = state()

        state.initStartDrag()
        state.startDraggableState.dispatchRawDelta(1_000f)

        assertEquals(0.75f, state.activeRangeStart)
        assertEquals(0.75f, state.activeRangeEnd)
    }

    @Test
    fun endThumbStopsAtStartThumb() {
        val state = state()

        state.initEndDrag()
        state.endDraggableState.dispatchRawDelta(-1_000f)

        assertEquals(0.25f, state.activeRangeStart)
        assertEquals(0.25f, state.activeRangeEnd)
    }

    @Test
    fun endThumbStopsAtStartThumbMovedByCaller() {
        val state = state()
        state.activeRangeStart = 0.5f

        state.initEndDrag()
        state.endDraggableState.dispatchRawDelta(-1_000f)

        assertEquals(0.5f, state.activeRangeEnd)
    }
}

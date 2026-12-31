package com.embarrasdf.palette.components.demo.geometry

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.demo.util.saveAndRestore
import kotlin.test.Test
import kotlin.test.assertEquals

class CircleDemoStateTest {

    @Test
    fun restoresEveryProperty() {
        val state = CircleDemoState(colorInitial = Color.Red).apply {
            color = Color.Blue
            drawStyle = CircleDrawStyle.Stroke
            strokeWidth = 8.dp
        }

        val restored = CircleDemoStateSaver.saveAndRestore(state)

        assertEquals(Color.Blue, restored.color)
        assertEquals(CircleDrawStyle.Stroke, restored.drawStyle)
        assertEquals(8.dp, restored.strokeWidth)
    }
}

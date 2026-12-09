package com.embarrasdf.palette.components.demo.core

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.core.Toggle
import com.embarrasdf.palette.components.core.copy
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.persistentListOf

@Composable
fun ToggleDemo(modifier: Modifier = Modifier) {
    var value by remember { mutableStateOf(false) }
    var enabled by remember { mutableStateOf(true) }
    var contained by remember { mutableStateOf(false) }

    val controls = persistentListOf(
        Control.Toggle(
            name = "Value",
            value = { value },
            onValueChange = { value = it },
        ),
        Control.Toggle(
            name = "Enabled",
            value = { enabled },
            onValueChange = { enabled = it },
        ),
        Control.ControlColumn(
            name = "Style",
            indent = true,
            expandedInitial = true,
            controls = {
                persistentListOf(
                    Control.Toggle(
                        name = "Container",
                        value = { contained },
                        onValueChange = { contained = it },
                    ),
                )
            },
        ),
    )

    val style = PaletteTheme.component.core.toggle
    val containerStyle = PaletteTheme.component.core.button.secondary
    val textStyle = PaletteTheme.component.core.text.headline.copy(color = PaletteTheme.semantic.color.onSurface)
    Demo(
        controls = controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        Toggle(
            value = value,
            onValueChange = { value = it },
            style = style.copy(container = if (contained) containerStyle else null),
            enabled = enabled,
            modifier = Modifier.align(Alignment.Center),
        ) { isOn ->
            Text(text = if (isOn) "On" else "Off", style = textStyle)
        }
    }
}

@Preview
@Composable
private fun ToggleDemoPreview() {
    PaletteTheme {
        ToggleDemo()
    }
}

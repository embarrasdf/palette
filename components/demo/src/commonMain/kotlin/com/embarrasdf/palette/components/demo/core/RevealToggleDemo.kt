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
import com.embarrasdf.palette.components.core.RevealToggle
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.persistentListOf

@Composable
fun RevealToggleDemo(modifier: Modifier = Modifier) {
    var revealed by remember { mutableStateOf(false) }
    var enabled by remember { mutableStateOf(true) }

    val controls = persistentListOf(
        Control.Toggle(
            name = "Revealed",
            value = { revealed },
            onValueChange = { revealed = it },
        ),
        Control.Toggle(
            name = "Enabled",
            value = { enabled },
            onValueChange = { enabled = it },
        ),
    )

    Demo(
        controls = controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        RevealToggle(
            revealed = revealed,
            onRevealedChange = { revealed = it },
            style = PaletteTheme.component.core.revealToggle,
            enabled = enabled,
            modifier = Modifier.align(Alignment.Center),
        )
    }
}

@Preview
@Composable
private fun RevealToggleDemoPreview() {
    PaletteTheme {
        RevealToggleDemo()
    }
}

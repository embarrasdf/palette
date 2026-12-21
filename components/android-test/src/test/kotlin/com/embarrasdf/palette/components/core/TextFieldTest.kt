package com.embarrasdf.palette.components.core

import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.testing.PaparazziTestRule
import com.embarrasdf.palette.theme.PaletteTheme
import com.google.testing.junit.testparameterinjector.TestParameter
import com.google.testing.junit.testparameterinjector.TestParameterInjector
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(TestParameterInjector::class)
class TextFieldTest {

    @get:Rule
    val paparazzi = PaparazziTestRule

    @Test
    fun textField(
        @TestParameter edgeContent: Boolean,
        @TestParameter isEnabled: Boolean,
    ) {
        paparazzi.snapshot {
            PaletteTheme {
                val labelStyle = PaletteTheme.component.core.text.labelSmall
                fun label(text: String): (@Composable () -> Unit)? = if (edgeContent) {
                    { Text(text = text, style = labelStyle) }
                } else {
                    null
                }
                Surface(style = PaletteTheme.component.core.surface.default) {
                    TextField(
                        state = rememberTextFieldState(initialText = "Text"),
                        style = PaletteTheme.component.core.textField,
                        enabled = isEnabled,
                        modifier = Modifier.width(240.dp),
                        leading = label("Leading"),
                        trailing = label("Trailing"),
                        top = label("Top"),
                        bottom = label("Bottom"),
                    )
                }
            }
        }
    }
}

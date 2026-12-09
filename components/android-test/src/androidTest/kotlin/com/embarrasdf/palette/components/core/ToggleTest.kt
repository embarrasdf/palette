package com.embarrasdf.palette.components.core

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import com.embarrasdf.palette.theme.PaletteTheme
import org.junit.Rule
import org.junit.Test

class ToggleTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun toggleReportsItsStateAndRole() {
        rule.setContent {
            var value by remember { mutableStateOf(false) }
            PaletteTheme {
                Toggle(value = value, onValueChange = { value = it }) { isOn ->
                    Text(if (isOn) "On" else "Off")
                }
            }
        }

        val toggle = rule.onNode(isToggleable())
        toggle.assertIsOff().assert(hasRole(Role.Switch))
        toggle.performClick()
        toggle.assertIsOn()
    }

    @Test
    fun toggleButtonReportsItsStateAndRole() {
        rule.setContent {
            var value by remember { mutableStateOf(false) }
            PaletteTheme {
                ToggleButton(
                    value = value,
                    onValueChange = { value = it },
                    style = PaletteTheme.component.core.toggleButton,
                ) { isOn ->
                    Text(if (isOn) "On" else "Off")
                }
            }
        }

        val toggleButton = rule.onNode(isToggleable())
        toggleButton.assertIsOff().assert(hasRole(Role.Switch))
        toggleButton.performClick()
        toggleButton.assertIsOn()
    }

    @Test
    fun checkboxReportsItsCheckedStateAndRole() {
        rule.setContent {
            var isChecked by remember { mutableStateOf(false) }
            PaletteTheme {
                Checkbox(
                    isChecked = isChecked,
                    onCheckedChange = { isChecked = it },
                    style = PaletteTheme.component.core.checkbox,
                )
            }
        }

        val checkbox = rule.onNode(isToggleable())
        checkbox.assertIsOff().assert(hasRole(Role.Checkbox))
        checkbox.performClick()
        checkbox.assertIsOn()
    }

    private fun hasRole(role: Role) = SemanticsMatcher.expectValue(SemanticsProperties.Role, role)
}

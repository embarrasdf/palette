package com.embarrasdf.palette.components.core

import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.SecureTextFieldShowPasswordContentDescription
import com.embarrasdf.palette.theme.PaletteTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SecureTextFieldTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun revealToggleSwitchesBetweenShowAndHide() {
        rule.setContent {
            var revealed by remember { mutableStateOf(false) }
            PaletteTheme {
                SecureTextField(
                    state = TextFieldState("hunter2"),
                    textObfuscationMode = TextObfuscationMode.Hidden,
                    revealed = revealed,
                    onRevealedChange = { revealed = it },
                )
            }
        }

        val toggle = rule.onNodeWithContentDescription(SecureTextFieldShowPasswordContentDescription)
        assertEquals("•••••••", layoutText())
        toggle.assertIsOff()
        toggle.performClick()
        assertEquals("hunter2", layoutText())
        toggle.assertIsOn()
        toggle.performClick()
        assertEquals("•••••••", layoutText())
        toggle.assertIsOff()
    }

    // Regression: showing or hiding the toggle must not recreate the inner text field, which would
    // reset its focus tracking and stop drawing the cursor while the field is still focused.
    @Test
    fun cursorStaysVisibleWhenRevealToggleIsShown() {
        var showToggle by mutableStateOf(false)
        rule.mainClock.autoAdvance = false
        rule.setContent {
            SecureTextField(
                state = TextFieldState("ab"),
                style = SecureTextFieldStyle(textFieldStyle = TextFieldStyle(cursorBrush = SolidColor(Color.Red))),
                textObfuscationMode = TextObfuscationMode.Hidden,
                onRevealedChange = if (showToggle) ({}) else null,
                modifier = Modifier.width(200.dp),
            )
        }
        val textField = rule.onNode(hasSetTextAction())
        textField.performClick()
        rule.mainClock.advanceTimeBy(CursorSettleMillis)
        assertTrue("Cursor not drawn before showing the toggle", redPixelCount() > 0)

        showToggle = true
        rule.mainClock.advanceTimeBy(CursorSettleMillis)
        textField.assertIsFocused()
        assertTrue("Cursor not drawn after showing the toggle", redPixelCount() > 0)
    }

    @Test
    fun edgeContentOnTheTogglesEdgeSitsBesideTheToggle() {
        rule.setContent {
            PaletteTheme {
                SecureTextField(
                    state = TextFieldState("hunter2"),
                    onRevealedChange = {},
                    trailing = { Text(text = "Trailing") },
                )
            }
        }

        rule.onNodeWithText("Trailing").assertExists()
        rule.onNodeWithContentDescription(SecureTextFieldShowPasswordContentDescription).assertExists()
    }

    @Test
    fun revealToggleHasMinimumTouchTarget() {
        rule.setContent {
            PaletteTheme {
                SecureTextField(
                    state = TextFieldState("hunter2"),
                    style = PaletteTheme.component.core.secureTextField,
                    onRevealedChange = {},
                )
            }
        }

        rule.onNodeWithContentDescription(SecureTextFieldShowPasswordContentDescription)
            .assertWidthIsAtLeast(48.dp)
            .assertHeightIsAtLeast(48.dp)
    }

    @Test
    fun secureTextFieldDefaultsToPasswordContentType() {
        rule.setContent {
            PaletteTheme {
                SecureTextField(state = TextFieldState())
            }
        }

        rule.onNode(hasSetTextAction()).assert(hasContentType(ContentType.Password))
    }

    @Test
    fun secureTextFieldContentTypeOverridesPassword() {
        rule.setContent {
            PaletteTheme {
                SecureTextField(
                    state = TextFieldState(),
                    contentType = ContentType.NewPassword,
                )
            }
        }

        rule.onNode(hasSetTextAction()).assert(hasContentType(ContentType.NewPassword))
    }

    @Test
    fun textFieldContentType() {
        rule.setContent {
            PaletteTheme {
                TextField(
                    state = TextFieldState(),
                    contentType = ContentType.Username,
                )
            }
        }

        rule.onNode(hasSetTextAction()).assert(hasContentType(ContentType.Username))
    }

    // EditableText semantics always hold the raw text; obfuscation only applies to the laid out text.
    private fun layoutText(): String {
        val node = rule.onNode(hasSetTextAction()).fetchSemanticsNode()
        val results = mutableListOf<TextLayoutResult>()
        node.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(results)
        return results.first().layoutInput.text.text
    }

    private fun redPixelCount(): Int {
        val pixels = rule.onNode(hasSetTextAction()).captureToImage().toPixelMap()
        var count = 0
        for (x in 0 until pixels.width) {
            for (y in 0 until pixels.height) {
                val color = pixels[x, y]
                if (color.red > 0.8f && color.green < 0.2f && color.blue < 0.2f) count++
            }
        }
        return count
    }

    private fun hasContentType(contentType: ContentType) =
        SemanticsMatcher.expectValue(SemanticsProperties.ContentType, contentType)
}

private const val CursorSettleMillis = 100L

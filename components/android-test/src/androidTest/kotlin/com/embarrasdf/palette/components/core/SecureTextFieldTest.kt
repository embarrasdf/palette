package com.embarrasdf.palette.components.core

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.TextLayoutResult
import com.embarrasdf.palette.components.SecureTextFieldHidePasswordContentDescription
import com.embarrasdf.palette.components.SecureTextFieldShowPasswordContentDescription
import com.embarrasdf.palette.theme.PaletteTheme
import org.junit.Assert.assertEquals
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

        assertEquals("•••••••", layoutText())
        rule.onNodeWithContentDescription(SecureTextFieldShowPasswordContentDescription).performClick()
        assertEquals("hunter2", layoutText())
        rule.onNodeWithContentDescription(SecureTextFieldHidePasswordContentDescription).performClick()
        assertEquals("•••••••", layoutText())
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

    private fun hasContentType(contentType: ContentType) =
        SemanticsMatcher.expectValue(SemanticsProperties.ContentType, contentType)
}

package com.embarrasdf.palette.components.demo.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.sp
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.enumControl
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.theme.primitive.FontFamily
import com.embarrasdf.palette.theme.primitive.FontStyle
import com.embarrasdf.palette.theme.primitive.FontWeight
import com.embarrasdf.palette.theme.primitive.toComposeFontFamily
import com.embarrasdf.palette.theme.primitive.toComposeFontStyle
import com.embarrasdf.palette.theme.primitive.toComposeFontWeight
import com.embarrasdf.palette.theme.primitive.toFontFamily
import com.embarrasdf.palette.theme.primitive.toFontStyle
import com.embarrasdf.palette.theme.primitive.toFontWeight
import kotlinx.collections.immutable.persistentListOf
import androidx.compose.ui.text.TextStyle as ComposeTextStyle

val ComposeTextStyleDemoDefault = ComposeTextStyle(
    fontSize = 52.sp,
)

@Composable
fun rememberComposeTextStyleDemoState(composeTextStyleInitial: ComposeTextStyle = ComposeTextStyleDemoDefault) =
    rememberSaveable(saver = ComposeTextStyleDemoStateSaver) {
        ComposeTextStyleDemoState(
            composeTextStyleInitial = composeTextStyleInitial,
        )
    }

@Stable
class ComposeTextStyleDemoState(
    composeTextStyleInitial: ComposeTextStyle = ComposeTextStyleDemoDefault,
) {
    var fontFamily by mutableStateOf(composeTextStyleInitial.fontFamily?.toFontFamily())
        internal set

    var fontWeight by mutableStateOf(composeTextStyleInitial.fontWeight?.toFontWeight())
        internal set

    var fontStyle by mutableStateOf(composeTextStyleInitial.fontStyle?.toFontStyle())
        internal set

    var fontSize by mutableStateOf(composeTextStyleInitial.fontSize.value.takeIf { it.isFinite() })
        internal set

    var lineHeight by mutableStateOf(composeTextStyleInitial.lineHeight.value.takeIf { it.isFinite() })
        internal set

    var letterSpacing by mutableStateOf(composeTextStyleInitial.letterSpacing.value.takeIf { it.isFinite() })
        internal set

    val composeTextStyle by derivedStateOf {
        ComposeTextStyle(
            fontFamily = fontFamily?.toComposeFontFamily(),
            fontWeight = fontWeight?.toComposeFontWeight(),
            fontStyle = fontStyle?.toComposeFontStyle(),
            fontSize = fontSize?.let { TextUnit(value = it, type = TextUnitType.Sp) } ?: TextUnit.Unspecified,
            lineHeight = lineHeight?.let { TextUnit(value = it, type = TextUnitType.Sp) } ?: TextUnit.Unspecified,
            letterSpacing = letterSpacing?.let { TextUnit(value = it, type = TextUnitType.Sp) } ?: TextUnit.Unspecified,
        )
    }
}

private const val FontFamilyKey = "fontFamily"
private const val FontWeightKey = "fontWeight"
private const val FontStyleKey = "fontStyle"
private const val FontSizeKey = "fontSize"
private const val LineHeightKey = "lineHeight"
private const val LetterSpacingKey = "letterSpacing"

val ComposeTextStyleDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            FontFamilyKey to value.fontFamily?.name,
            FontWeightKey to value.fontWeight?.name,
            FontStyleKey to value.fontStyle?.name,
            FontSizeKey to value.fontSize,
            LineHeightKey to value.lineHeight,
            LetterSpacingKey to value.letterSpacing,
        )
    },
    restore = { map ->
        ComposeTextStyleDemoState().apply {
            fontFamily = (map[FontFamilyKey] as? String)?.let { FontFamily.valueOf(it) }
            fontWeight = (map[FontWeightKey] as? String)?.let { FontWeight.valueOf(it) }
            fontStyle = (map[FontStyleKey] as? String)?.let { FontStyle.valueOf(it) }
            fontSize = map[FontSizeKey] as? Float
            lineHeight = map[LineHeightKey] as? Float
            letterSpacing = map[LetterSpacingKey] as? Float
        }
    },
)

@Composable
fun rememberComposeTextStyleDemoControl(state: ComposeTextStyleDemoState) = remember(state) {
    ComposeTextStyleDemoControl(state = state)
}

@Stable
class ComposeTextStyleDemoControl(
    private val state: ComposeTextStyleDemoState,
) {
    val fontFamilyControl = enumControl(
        name = "Font family",
        values = { FontFamily.entries },
        selectedValue = { state.fontFamily ?: FontFamily.Default },
        onValueChange = { state.fontFamily = it },
    )

    val fontWeightControl = enumControl(
        name = "Font weight",
        values = { FontWeight.entries },
        selectedValue = { state.fontWeight ?: FontWeight.Normal },
        onValueChange = { state.fontWeight = it },
    )

    val fontStyleControl = enumControl(
        name = "Font style",
        values = { FontStyle.entries },
        selectedValue = { state.fontStyle ?: FontStyle.Normal },
        onValueChange = { state.fontStyle = it },
    )

    val fontSizeControl = Control.Slider(
        name = "Font size",
        value = { state.fontSize ?: 16f },
        onValueChange = { state.fontSize = it },
        valueRange = { 8f..200f },
    )

    val lineHeightControl = Control.Slider(
        name = "Line height",
        value = { state.lineHeight ?: 24f },
        onValueChange = { state.lineHeight = it },
        valueRange = { 8f..200f },
    )

    val letterSpacingControl = Control.Slider(
        name = "Letter spacing",
        value = { state.letterSpacing ?: 0f },
        onValueChange = { state.letterSpacing = it },
        // Text fields crash when the spacing is wider than a character at the smallest font size.
        valueRange = { -4f..10f },
    )

    val controls = persistentListOf(
        fontFamilyControl,
        fontWeightControl,
        fontStyleControl,
        fontSizeControl,
        lineHeightControl,
        letterSpacingControl,
    )

    fun updateTextStyle(style: ComposeTextStyle) {
        with(style) {
            state.fontFamily = fontFamily?.toFontFamily()
            state.fontWeight = fontWeight?.toFontWeight()
            state.fontStyle = fontStyle?.toFontStyle()
            state.fontSize = fontSize.value.takeIf { it.isFinite() }
            state.lineHeight = lineHeight.value.takeIf { it.isFinite() }
            state.letterSpacing = letterSpacing.value.takeIf { it.isFinite() }
        }
    }
}

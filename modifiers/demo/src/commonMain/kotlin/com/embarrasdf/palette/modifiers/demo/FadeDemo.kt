package com.embarrasdf.palette.modifiers.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.util.ColorSaver
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.modifiers.FadeSide
import com.embarrasdf.palette.modifiers.bottomFade
import com.embarrasdf.palette.modifiers.fade
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import com.embarrasdf.palette.theme.semantic.spacing.PaletteSpacing
import kotlinx.collections.immutable.persistentListOf

@Composable
fun FadeDemo(
    modifier: Modifier = Modifier,
    state: FadeDemoState = rememberFadeDemoState(),
    control: FadeDemoControl = rememberFadeDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        SideEffect(this@Demo.maxWidth) {
            control.onSizeChanged(this@Demo.maxWidth)
        }
        Column(
            modifier = Modifier
                .bottomFade(
                    length = state.fadeLength,
                    borderColor = state.borderColor.takeIf { state.showBorder },
                )
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(PaletteSpacing.medium),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f),
            ) {
                listOf(
                    FadeSide.Left to Alignment.TopStart,
                    FadeSide.Top to Alignment.TopEnd,
                    FadeSide.Right to Alignment.BottomEnd,
                    FadeSide.Bottom to Alignment.BottomStart,
                ).map { (fadeSide, alignment) ->
                    Box(
                        modifier = Modifier
                            .padding(state.width / 8)
                            .size(state.width / 4)
                            .fade(
                                side = fadeSide,
                                length = state.fadeLength,
                                borderColor = state.borderColor.takeIf { state.showBorder },
                            )
                            .background(PaletteTheme.semantic.color.primary)
                            .align(alignment),
                    )
                }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f),
            ) {
                listOf(
                    FadeSide.Left + FadeSide.Top to Alignment.TopStart,
                    FadeSide.Top + FadeSide.Right to Alignment.TopEnd,
                    FadeSide.Right + FadeSide.Bottom to Alignment.BottomEnd,
                    FadeSide.Left + FadeSide.Bottom to Alignment.BottomStart,
                ).map { (fadeSides, alignment) ->
                    Box(
                        modifier = Modifier
                            .padding(state.width / 8)
                            .size(state.width / 4)
                            .fade(
                                sides = fadeSides,
                                length = state.fadeLength,
                                borderColor = state.borderColor.takeIf { state.showBorder },
                            )
                            .background(PaletteTheme.semantic.color.primary)
                            .align(alignment),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .background(PaletteTheme.semantic.color.primary),
            )
        }
    }
}

@Composable
fun rememberFadeDemoState(borderColor: Color = Color.Red) = rememberSaveable(saver = FadeDemoStateSaver) {
    FadeDemoState(
        borderColor = borderColor,
    )
}

@Stable
class FadeDemoState(
    val borderColor: Color,
    fadeLengthInitial: Dp = 20.dp,
    showBorderInitial: Boolean = false,
    widthInitial: Dp = 0.dp,
) {
    var fadeLength by mutableStateOf(fadeLengthInitial)
        internal set
    var showBorder by mutableStateOf(showBorderInitial)
        internal set
    var width by mutableStateOf(widthInitial)
        internal set
}

private const val FadeLengthKey = "fadeLength"
private const val ShowBorderKey = "showBorder"
private const val BorderColorKey = "borderColor"
private const val WidthKey = "width"

private const val FadeLengthWidthDivisor = 4f

val FadeDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            FadeLengthKey to value.fadeLength.value,
            ShowBorderKey to value.showBorder,
            BorderColorKey to save(value = value.borderColor, saver = ColorSaver, scope = this),
            WidthKey to value.width.value,
        )
    },
    restore = { map ->
        FadeDemoState(
            fadeLengthInitial = (map[FadeLengthKey] as? Float)?.dp ?: 20.dp,
            showBorderInitial = map[ShowBorderKey] as? Boolean ?: false,
            widthInitial = (map[WidthKey] as? Float)?.dp ?: 0.dp,
            borderColor = map.requireRestore(key = BorderColorKey, saver = ColorSaver),
        )
    },
)

@Composable
fun rememberFadeDemoControl(state: FadeDemoState) = remember(state) {
    FadeDemoControl(state)
}

@Stable
class FadeDemoControl(
    val state: FadeDemoState,
) {
    val fadeLength = Control.Slider(
        name = "Fade length",
        value = { state.fadeLength.value },
        onValueChange = { state.fadeLength = it.dp },
        valueRange = { 0f..500f },
    )

    val showBorder = Control.Toggle(
        name = "Show border",
        value = { state.showBorder },
        onValueChange = { state.showBorder = it },
    )

    val controls = persistentListOf(
        fadeLength,
        showBorder,
    )

    fun onSizeChanged(width: Dp) {
        if (width > 0.dp) {
            fadeLength.onValueChange(width.value / FadeLengthWidthDivisor)
        }
        state.width = width
    }
}

@Preview
@Composable
private fun FadeDemoPreview() {
    PaletteTheme {
        FadeDemo()
    }
}

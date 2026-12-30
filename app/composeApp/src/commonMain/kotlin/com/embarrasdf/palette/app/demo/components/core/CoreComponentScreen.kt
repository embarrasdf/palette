package com.embarrasdf.palette.app.demo.components.core

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.embarrasdf.palette.app.demo.DemoTopBar
import com.embarrasdf.palette.app.demo.components.core.navigation.CoreComponent
import com.embarrasdf.palette.components.demo.core.ButtonDemo
import com.embarrasdf.palette.components.demo.core.CheckboxDemo
import com.embarrasdf.palette.components.demo.core.ChevronButtonDemo
import com.embarrasdf.palette.components.demo.core.ChevronIconDemo
import com.embarrasdf.palette.components.demo.core.DividerDemo
import com.embarrasdf.palette.components.demo.core.IconDemo
import com.embarrasdf.palette.components.demo.core.IndeterminateProgressIndicatorDemo
import com.embarrasdf.palette.components.demo.core.RevealToggleDemo
import com.embarrasdf.palette.components.demo.core.SecureTextFieldDemo
import com.embarrasdf.palette.components.demo.core.SliderDemo
import com.embarrasdf.palette.components.demo.core.SurfaceDemo
import com.embarrasdf.palette.components.demo.core.TextDemo
import com.embarrasdf.palette.components.demo.core.TextFieldDemo
import com.embarrasdf.palette.components.demo.core.ToggleButtonDemo
import com.embarrasdf.palette.components.demo.core.ToggleDemo
import com.embarrasdf.palette.theme.components.layout.Scaffold

// One branch per component, with nothing to split.
@Suppress("CyclomaticComplexMethod")
@Composable
fun CoreComponentScreen(
    component: CoreComponent,
    onNavigateUp: () -> Unit,
    onThemeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = {
            DemoTopBar(
                title = component.title,
                onNavigateUp = onNavigateUp,
                onThemeClick = onThemeClick,
            )
        },
        modifier = modifier,
    ) { innerPadding ->
        val demoModifier = Modifier
            .padding(innerPadding)
            .consumeWindowInsets(innerPadding)
        when (component) {
            CoreComponent.Button -> ButtonDemo(
                modifier = demoModifier,
            )
            CoreComponent.Checkbox -> CheckboxDemo(
                modifier = demoModifier,
            )
            CoreComponent.ChevronButton -> ChevronButtonDemo(
                modifier = demoModifier,
            )
            CoreComponent.ChevronIcon -> ChevronIconDemo(
                modifier = demoModifier,
            )
            CoreComponent.Divider -> DividerDemo(
                modifier = demoModifier,
            )
            CoreComponent.Icon -> IconDemo(
                modifier = demoModifier,
            )
            CoreComponent.IndeterminateProgressIndicator -> IndeterminateProgressIndicatorDemo(
                modifier = demoModifier,
            )
            CoreComponent.RevealToggle -> RevealToggleDemo(
                modifier = demoModifier,
            )
            CoreComponent.SecureTextField -> SecureTextFieldDemo(
                modifier = demoModifier,
            )
            CoreComponent.Slider -> SliderDemo(
                modifier = demoModifier,
            )
            CoreComponent.Surface -> SurfaceDemo(
                modifier = demoModifier,
            )
            CoreComponent.Text -> TextDemo(
                modifier = demoModifier,
            )
            CoreComponent.TextField -> TextFieldDemo(
                modifier = demoModifier,
            )
            CoreComponent.Toggle -> ToggleDemo(
                modifier = demoModifier,
            )
            CoreComponent.ToggleButton -> ToggleButtonDemo(
                modifier = demoModifier,
            )
        }
    }
}

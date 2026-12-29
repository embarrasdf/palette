package com.embarrasdf.palette.app.demo.components.core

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
        when (component) {
            CoreComponent.Button -> ButtonDemo(
                modifier = Modifier.padding(innerPadding),
            )
            CoreComponent.Checkbox -> CheckboxDemo(
                modifier = Modifier.padding(innerPadding),
            )
            CoreComponent.ChevronButton -> ChevronButtonDemo(
                modifier = Modifier.padding(innerPadding),
            )
            CoreComponent.ChevronIcon -> ChevronIconDemo(
                modifier = Modifier.padding(innerPadding),
            )
            CoreComponent.Divider -> DividerDemo(
                modifier = Modifier.padding(innerPadding),
            )
            CoreComponent.Icon -> IconDemo(
                modifier = Modifier.padding(innerPadding),
            )
            CoreComponent.IndeterminateProgressIndicator -> IndeterminateProgressIndicatorDemo(
                modifier = Modifier.padding(innerPadding),
            )
            CoreComponent.RevealToggle -> RevealToggleDemo(
                modifier = Modifier.padding(innerPadding),
            )
            CoreComponent.SecureTextField -> SecureTextFieldDemo(
                modifier = Modifier.padding(innerPadding),
            )
            CoreComponent.Slider -> SliderDemo(
                modifier = Modifier.padding(innerPadding),
            )
            CoreComponent.Surface -> SurfaceDemo(
                modifier = Modifier.padding(innerPadding),
            )
            CoreComponent.Text -> TextDemo(
                modifier = Modifier.padding(innerPadding),
            )
            CoreComponent.TextField -> TextFieldDemo(
                modifier = Modifier.padding(innerPadding),
            )
            CoreComponent.Toggle -> ToggleDemo(
                modifier = Modifier.padding(innerPadding),
            )
            CoreComponent.ToggleButton -> ToggleButtonDemo(
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}

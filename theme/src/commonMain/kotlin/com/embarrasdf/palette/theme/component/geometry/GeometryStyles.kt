package com.embarrasdf.palette.theme.component.geometry

import androidx.compose.runtime.Composable
import com.embarrasdf.palette.components.geometry.CartesianGridStyle
import com.embarrasdf.palette.components.geometry.CurveStitchShapeStyle
import com.embarrasdf.palette.components.geometry.CurveStitchStarStyle
import com.embarrasdf.palette.components.geometry.CurveStitchStyle
import com.embarrasdf.palette.components.geometry.GridLineStyle
import com.embarrasdf.palette.components.geometry.GridSphereStyle
import com.embarrasdf.palette.components.geometry.GridStyle
import com.embarrasdf.palette.components.geometry.PolarGridStyle
import com.embarrasdf.palette.components.geometry.SphereStyle
import com.embarrasdf.palette.theme.PaletteTheme

object GeometryStyles {
    val grid: GridStyle
        @Composable get() = GridStyle(lineStyle = gridLine)

    val cartesianGrid: CartesianGridStyle
        @Composable get() = CartesianGridStyle(lineStyle = gridLine)

    val polarGrid: PolarGridStyle
        @Composable get() = PolarGridStyle(lineStyle = gridLine)

    val sphere: SphereStyle
        @Composable get() = SphereStyle.Grid(gridSphereStyle = gridSphere)

    val gridSphere: GridSphereStyle
        @Composable get() = GridSphereStyle(strokeColor = PaletteTheme.semantic.color.primary)

    val curveStitch: CurveStitchStyle
        @Composable get() = CurveStitchStyle(color = PaletteTheme.semantic.color.primary)

    val curveStitchStar: CurveStitchStarStyle
        @Composable get() = CurveStitchStarStyle(color = PaletteTheme.semantic.color.primary)

    val curveStitchShape: CurveStitchShapeStyle
        @Composable get() = CurveStitchShapeStyle(color = PaletteTheme.semantic.color.primary)

    private val gridLine: GridLineStyle
        @Composable get() = GridLineStyle(color = PaletteTheme.semantic.color.primary)
}

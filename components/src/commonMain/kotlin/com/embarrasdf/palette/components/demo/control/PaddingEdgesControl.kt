package com.embarrasdf.palette.components.demo.control

import androidx.compose.foundation.layout.PaddingValues
import com.embarrasdf.palette.components.layout.Edge
import com.embarrasdf.palette.components.util.only
import kotlinx.collections.immutable.toPersistentList

/**
 * A column with a toggle for whether each edge of a [PaddingValues] is applied. Apply the selected edges with
 * [PaddingValues.only]. Pass only the [edges] that can have padding, so that every toggle does something.
 */
fun paddingEdgesControls(
    name: String,
    value: () -> Set<Edge>,
    onValueChange: (Set<Edge>) -> Unit,
    edges: List<Edge> = Edge.entries,
    expandedInitial: Boolean = false,
): Control = Control.ControlColumn(
    name = name,
    indent = true,
    expandedInitial = expandedInitial,
    controls = {
        edges.map { edge ->
            Control.Toggle(
                name = edge.name,
                value = { edge in value() },
                onValueChange = { applied -> onValueChange(if (applied) value() + edge else value() - edge) },
            )
        }.toPersistentList()
    },
)

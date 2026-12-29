@file:OptIn(ExperimentalTime::class)

package com.embarrasdf.palette.formats.demo.datetime

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.enumControl
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.formats.datetime.DateTimeFormatValue
import com.embarrasdf.palette.formats.datetime.toFormat
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.toLocalDateTime
import kotlin.enums.EnumEntries
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@Composable
fun DateTimeFormatDemo(
    modifier: Modifier = Modifier,
    state: DateTimeFormatDemoState<DateTimeFormatValue> = rememberDateTimeFormatDemoState(
        formatInitial = DateTimeFormatValue.YMDContinental,
    ),
    control: DateTimeFormatDemoControl<DateTimeFormatValue> = rememberDateTimeFormatDemoControl(
        entries = DateTimeFormatValue.entries,
        state = state,
    ),
) {
    DateTimeFormatDemo(
        initial = state.token,
        entries = DateTimeFormatValue.entries,
        format = { _, localDateTime, token -> localDateTime.format(token.toFormat()) },
        modifier = modifier,
        state = state,
        control = control,
    )
}

@Composable
fun <T : Enum<T>> DateTimeFormatDemo(
    initial: T,
    entries: EnumEntries<T>,
    format: (Instant, LocalDateTime, T) -> String,
    modifier: Modifier = Modifier,
    state: DateTimeFormatDemoState<T> = rememberDateTimeFormatDemoState(
        formatInitial = initial,
    ),
    control: DateTimeFormatDemoControl<T> = rememberDateTimeFormatDemoControl(
        entries = entries,
        state = state,
    ),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        DateTimeFormatDemo(
            state = state,
            format = format,
            modifier = Modifier
                .align(Alignment.Center),
        )
    }
}

@Composable
fun <T> DemoScope.DateTimeFormatDemo(
    state: DateTimeFormatDemoState<T>,
    format: (Instant, LocalDateTime, T) -> String,
    modifier: Modifier = Modifier,
) {
    val formatted by state.time
        .map { format(it.first, it.second, state.token) }
        .collectAsStateWithLifecycle("")
    Text(
        text = formatted,
        style = PaletteTheme.component.core.text.headline,
        modifier = modifier,
    )
}

@Composable
fun <T> rememberDateTimeFormatDemoState(
    formatInitial: T,
    timeZoneInitial: TimeZone = TimeZone.currentSystemDefault(),
): DateTimeFormatDemoState<T> = rememberSaveable(
    formatInitial,
    timeZoneInitial,
    saver = dateTimeFormatDemoStateSaver(),
) {
    DateTimeFormatDemoState(
        timeZoneInitial = timeZoneInitial,
        tokenInitial = formatInitial,
    )
}

@Stable
class DateTimeFormatDemoState<T>(
    tokenInitial: T,
    timeZoneInitial: TimeZone = TimeZone.currentSystemDefault(),
) {
    val availableTimeZoneIds = setOf(TimeZone.currentSystemDefault().id, "UTC", "EST", "PST8PDT").toPersistentList()

    var timeZone by mutableStateOf(timeZoneInitial)
        internal set

    var token by mutableStateOf(tokenInitial)
        internal set

    val time: Flow<Pair<Instant, LocalDateTime>> = flow {
        while (true) {
            val now = Clock.System.now()
            emit(now to now.toLocalDateTime(timeZone))
            delay(1.seconds)
        }
    }
}

private const val TimeZoneKey = "timeZone"
private const val TokenKey = "token"

fun <T> dateTimeFormatDemoStateSaver() = mapSaverSafe(
    save = { value ->
        mapOf(
            TimeZoneKey to value.timeZone.id,
            TokenKey to value.token,
        )
    },
    restore = { map ->
        DateTimeFormatDemoState(
            timeZoneInitial = TimeZone.of(map[TimeZoneKey] as String),
            tokenInitial = map[TokenKey] as T,
        )
    },
)

@Composable
fun <T : Enum<T>> rememberDateTimeFormatDemoControl(
    entries: EnumEntries<T>,
    state: DateTimeFormatDemoState<T>,
    onValueChange: (T) -> Unit = { state.token = it },
): DateTimeFormatDemoControl<T> = remember(state) {
    DateTimeFormatDemoControl(
        entries = entries,
        state = state,
        onValueChange = onValueChange,
    )
}

@Stable
class DateTimeFormatDemoControl<T : Enum<T>>(
    val entries: EnumEntries<T>,
    val state: DateTimeFormatDemoState<T>,
    val onValueChange: (T) -> Unit,
) {
    val controls = persistentListOf<Control>(
        enumControl(
            name = "Format",
            values = { entries },
            selectedValue = { state.token },
            onValueChange = onValueChange,
        ),
        Control.Dropdown(
            name = "Time zone",
            values = {
                state.availableTimeZoneIds
                    .map { Control.Dropdown.DropdownItem(name = it, value = it) }
                    .toPersistentList()
            },
            selectedIndex = { state.availableTimeZoneIds.indexOf(state.timeZone.id) },
            onValueChange = { index ->
                state.timeZone = TimeZone.of(state.availableTimeZoneIds[index])
            },
        ),
    )
}

@Preview
@Composable
private fun DateTimeFormatDemoPreview() {
    PaletteTheme {
        DateTimeFormatDemo()
    }
}

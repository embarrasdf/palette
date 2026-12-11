package com.embarrasdf.palette.app.theme.semantic.typography

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import com.embarrasdf.palette.theme.control.ThemeController
import com.embarrasdf.palette.theme.primitive.font.FontFile
import com.embarrasdf.palette.theme.primitive.font.FontImportResult
import io.github.vinceglb.filekit.dialogs.FileKitMode
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import io.github.vinceglb.filekit.name
import io.github.vinceglb.filekit.readBytes
import kotlinx.coroutines.launch

private val FontFileExtensions = setOf("ttf", "otf")

/**
 * Returns a function that opens a file picker for `.ttf`/`.otf` files and imports the chosen files
 * into [themeController].
 */
@Composable
fun rememberFontImportLauncher(
    themeController: ThemeController,
    onResult: (FontImportResult) -> Unit,
): () -> Unit {
    val scope = rememberCoroutineScope()
    val currentOnResult by rememberUpdatedState(onResult)
    val launcher = rememberFilePickerLauncher(
        type = FileKitType.File(FontFileExtensions),
        mode = FileKitMode.Multiple(),
    ) { files ->
        if (files.isNullOrEmpty()) return@rememberFilePickerLauncher
        scope.launch {
            val fontFiles = files.map { FontFile(name = it.name, bytes = it.readBytes()) }
            currentOnResult(themeController.importFonts(fontFiles))
        }
    }
    return remember(launcher) { { launcher.launch() } }
}

fun FontImportResult.toStatusMessage(): String = buildList {
    if (fontFamilies.isNotEmpty()) {
        add("Imported ${fontFamilies.joinToString { it.name }}")
    }
    failures.forEach { add("Skipped ${it.fileName}: ${it.reason}") }
}.joinToString(separator = "\n")

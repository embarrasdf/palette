package com.embarrasdf.palette.theme.primitive.font

/**
 * Metadata read from a TrueType/OpenType font file, enough to group files into families and register
 * each one with the right weight and style.
 */
internal data class FontFileMetadata(
    val familyName: String,
    val subfamilyName: String?,
    val weight: Int,
    val isItalic: Boolean,
    /** The range of the `wght` axis if this is a variable font with a weight axis, otherwise null. */
    val weightAxis: IntRange?,
)

/**
 * Parses the subset of the sfnt container (https://learn.microsoft.com/typography/opentype/spec/otff)
 * needed for [FontFileMetadata]. Supports TrueType (`.ttf`) and CFF-flavored OpenType (`.otf`).
 * Font collections (`.ttc`) and compressed web fonts (`.woff`, `.woff2`) are rejected.
 */
internal fun parseFontFileMetadata(bytes: ByteArray): FontFileMetadata {
    val reader = ByteReader(bytes)
    when (val tag = reader.u32(0)) {
        SfntVersionTrueType, SfntVersionOpenType, SfntVersionApple -> Unit
        TagTtcf -> throw FontFormatException("Font collections (.ttc) are not supported")
        TagWoff, TagWoff2 -> throw FontFormatException("WOFF fonts are not supported, use .ttf or .otf")
        else -> throw FontFormatException("Not a TrueType or OpenType font (tag 0x${tag.toString(16)})")
    }
    val tables = readTableDirectory(reader)
    val names = tables["name"]?.let { readNames(reader, it) }.orEmpty()
    val os2 = tables["OS/2"]
    val head = tables["head"]

    val familyName = names[NameIdTypographicFamily] ?: names[NameIdFamily]
        ?: throw FontFormatException("Font has no family name")
    val subfamilyName = names[NameIdTypographicSubfamily] ?: names[NameIdSubfamily]

    val weight = os2?.let { reader.u16(it.offset + Os2WeightClassOffset) }
        ?.takeIf { it in 1..1000 }
        ?: DefaultWeight
    val isItalic = when {
        os2 != null && os2.length > Os2FsSelectionOffset + 1 -> {
            reader.u16(os2.offset + Os2FsSelectionOffset) and (FsSelectionItalic or FsSelectionOblique) != 0
        }
        head != null -> reader.u16(head.offset + HeadMacStyleOffset) and MacStyleItalic != 0
        else -> false
    }
    val weightAxis = tables["fvar"]?.let { readWeightAxis(reader, it) }

    return FontFileMetadata(
        familyName = familyName,
        subfamilyName = subfamilyName,
        weight = weight,
        isItalic = isItalic,
        weightAxis = weightAxis,
    )
}

class FontFormatException(message: String) : IllegalArgumentException(message)

private class TableRecord(val offset: Int, val length: Int)

private fun readTableDirectory(reader: ByteReader): Map<String, TableRecord> {
    val numTables = reader.u16(4)
    return (0 until numTables).associate { index ->
        val recordOffset = TableDirectoryOffset + index * TableRecordSize
        val tag = reader.tag(recordOffset)
        val offset = reader.u32(recordOffset + 8).toInt()
        val length = reader.u32(recordOffset + 12).toInt()
        reader.requireRange(offset, length)
        tag to TableRecord(offset = offset, length = length)
    }
}

/** Returns the best available string for each name ID, preferring English Windows/Unicode records. */
private fun readNames(
    reader: ByteReader,
    table: TableRecord,
): Map<Int, String> {
    val count = reader.u16(table.offset + 2)
    val storageOffset = table.offset + reader.u16(table.offset + 4)
    val candidates = mutableMapOf<Int, Pair<Int, String>>()
    for (index in 0 until count) {
        val record = table.offset + 6 + index * NameRecordSize
        val platformId = reader.u16(record)
        val encodingId = reader.u16(record + 2)
        val languageId = reader.u16(record + 4)
        val nameId = reader.u16(record + 6)
        if (nameId !in RelevantNameIds) continue
        val length = reader.u16(record + 8)
        val offset = storageOffset + reader.u16(record + 10)
        val (priority, value) = when {
            platformId == PlatformWindows && (encodingId == 1 || encodingId == 10) -> {
                val priority = if (languageId == LanguageEnglishUs) 0 else 2
                priority to reader.utf16be(offset, length)
            }
            platformId == PlatformUnicode -> 1 to reader.utf16be(offset, length)
            platformId == PlatformMacintosh && encodingId == 0 -> 3 to reader.latin1(offset, length)
            else -> continue
        }
        val existing = candidates[nameId]
        if (value.isNotBlank() && (existing == null || priority < existing.first)) {
            candidates[nameId] = priority to value.trim()
        }
    }
    return candidates.mapValues { it.value.second }
}

private fun readWeightAxis(
    reader: ByteReader,
    table: TableRecord,
): IntRange? {
    val axesOffset = table.offset + reader.u16(table.offset + 4)
    val axisCount = reader.u16(table.offset + 8)
    val axisSize = reader.u16(table.offset + 10)
    for (index in 0 until axisCount) {
        val axis = axesOffset + index * axisSize
        if (reader.tag(axis) == "wght") {
            val min = reader.fixed(axis + 4).toInt()
            val max = reader.fixed(axis + 12).toInt()
            return min..max
        }
    }
    return null
}

private class ByteReader(private val bytes: ByteArray) {
    fun requireRange(
        offset: Int,
        length: Int,
    ) {
        if (offset < 0 || length < 0 || offset + length > bytes.size) {
            throw FontFormatException("Font file is truncated or corrupt")
        }
    }

    fun u8(offset: Int): Int {
        requireRange(offset, 1)
        return bytes[offset].toInt() and 0xFF
    }

    fun u16(offset: Int): Int = (u8(offset) shl 8) or u8(offset + 1)

    fun u32(offset: Int): Long = (u16(offset).toLong() shl 16) or u16(offset + 2).toLong()

    /** 16.16 signed fixed-point. */
    fun fixed(offset: Int): Double = u32(offset).toInt() / 65536.0

    fun tag(offset: Int): String = latin1(offset, 4)

    fun latin1(
        offset: Int,
        length: Int,
    ): String {
        requireRange(offset, length)
        return CharArray(length) { (bytes[offset + it].toInt() and 0xFF).toChar() }.concatToString()
    }

    fun utf16be(
        offset: Int,
        length: Int,
    ): String {
        requireRange(offset, length)
        return CharArray(length / 2) { u16(offset + it * 2).toChar() }.concatToString()
    }
}

private const val SfntVersionTrueType = 0x00010000L
private const val SfntVersionOpenType = 0x4F54544FL // 'OTTO'
private const val SfntVersionApple = 0x74727565L // 'true'
private const val TagTtcf = 0x74746366L
private const val TagWoff = 0x774F4646L
private const val TagWoff2 = 0x774F4632L

private const val TableDirectoryOffset = 12
private const val TableRecordSize = 16
private const val NameRecordSize = 12

private const val PlatformUnicode = 0
private const val PlatformMacintosh = 1
private const val PlatformWindows = 3
private const val LanguageEnglishUs = 0x0409

private const val NameIdFamily = 1
private const val NameIdSubfamily = 2
private const val NameIdTypographicFamily = 16
private const val NameIdTypographicSubfamily = 17
private val RelevantNameIds = setOf(NameIdFamily, NameIdSubfamily, NameIdTypographicFamily, NameIdTypographicSubfamily)

private const val Os2WeightClassOffset = 4
private const val Os2FsSelectionOffset = 62
private const val FsSelectionItalic = 1
private const val FsSelectionOblique = 1 shl 9
private const val HeadMacStyleOffset = 44
private const val MacStyleItalic = 1 shl 1

private const val DefaultWeight = 400

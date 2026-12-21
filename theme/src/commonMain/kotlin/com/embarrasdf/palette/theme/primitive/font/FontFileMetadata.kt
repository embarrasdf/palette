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

class FontFormatException(message: String) : IllegalArgumentException(message)

/**
 * Parses the subset of the sfnt container (https://learn.microsoft.com/typography/opentype/spec/otff)
 * needed for [FontFileMetadata]. Supports TrueType (`.ttf`) and CFF-flavored OpenType (`.otf`).
 * Font collections (`.ttc`) and compressed web fonts (`.woff`, `.woff2`) are rejected.
 */
internal fun parseFontFileMetadata(bytes: ByteArray): FontFileMetadata {
    val reader = ByteReader(bytes)
    unsupportedFormatReason(sfntVersion = reader.u32(0))?.let { throw FontFormatException(it) }

    val tables = readTableDirectory(reader)
    val names = tables[TableName]?.let { readNames(reader = reader, table = it) }.orEmpty()
    val familyName = names[NameId.TypographicFamily] ?: names[NameId.Family]
        ?: throw FontFormatException("Font has no family name")

    return FontFileMetadata(
        familyName = familyName,
        subfamilyName = names[NameId.TypographicSubfamily] ?: names[NameId.Subfamily],
        weight = tables[TableOs2]?.let { readWeightClass(reader = reader, os2 = it) } ?: DefaultWeight,
        isItalic = readIsItalic(reader = reader, os2 = tables[TableOs2], head = tables[TableHead]),
        weightAxis = tables[TableFvar]?.let { readWeightAxis(reader = reader, fvar = it) },
    )
}

private fun unsupportedFormatReason(sfntVersion: Long): String? = when (sfntVersion) {
    SfntVersionTrueType, SfntVersionOpenType, SfntVersionApple -> null
    TagTtcf -> "Font collections (.ttc) are not supported"
    TagWoff, TagWoff2 -> "WOFF fonts are not supported, use .ttf or .otf"
    else -> "Not a TrueType or OpenType font"
}

private class TableRecord(val offset: Int, val length: Int)

// https://learn.microsoft.com/typography/opentype/spec/otff#table-directory
private fun readTableDirectory(reader: ByteReader): Map<String, TableRecord> {
    val numTables = reader.u16(TableDirectoryNumTablesOffset)
    return (0 until numTables).associate { index ->
        val record = TableDirectorySize + index * TableRecordSize
        val offset = reader.u32(record + TableRecordOffsetOffset).toInt()
        val length = reader.u32(record + TableRecordLengthOffset).toInt()
        reader.requireRange(offset = offset, length = length)
        reader.tag(record) to TableRecord(offset = offset, length = length)
    }
}

private class NameCandidate(val nameId: Int, val priority: Int, val value: String)

/**
 * Returns the best available string for each relevant name ID, preferring English Windows records.
 * https://learn.microsoft.com/typography/opentype/spec/name
 */
private fun readNames(
    reader: ByteReader,
    table: TableRecord,
): Map<Int, String> {
    val count = reader.u16(table.offset + NameCountOffset)
    val storageOffset = table.offset + reader.u16(table.offset + NameStorageOffsetOffset)
    return (0 until count)
        .mapNotNull { index ->
            readNameRecord(
                reader = reader,
                record = table.offset + NameRecordsOffset + index * NameRecordSize,
                storageOffset = storageOffset,
            )
        }
        .filter { it.value.isNotBlank() }
        .groupBy { it.nameId }
        .mapValues { (_, candidates) -> candidates.minBy { it.priority }.value.trim() }
}

private fun readNameRecord(
    reader: ByteReader,
    record: Int,
    storageOffset: Int,
): NameCandidate? {
    val nameId = reader.u16(record + NameRecordNameIdOffset)
    if (nameId !in NameId.Relevant) return null
    val platformId = reader.u16(record + NameRecordPlatformIdOffset)
    val encodingId = reader.u16(record + NameRecordEncodingIdOffset)
    val languageId = reader.u16(record + NameRecordLanguageIdOffset)
    val length = reader.u16(record + NameRecordLengthOffset)
    val offset = storageOffset + reader.u16(record + NameRecordStringOffsetOffset)
    val (priority, value) = when {
        platformId == PlatformWindows && encodingId in WindowsUnicodeEncodings -> {
            val priority = if (languageId == LanguageEnglishUs) PriorityWindowsEnglish else PriorityWindowsOther
            priority to reader.utf16be(offset = offset, length = length)
        }
        platformId == PlatformUnicode -> PriorityUnicode to reader.utf16be(offset = offset, length = length)
        platformId == PlatformMacintosh && encodingId == EncodingMacRoman -> {
            PriorityMacintosh to reader.latin1(offset = offset, length = length)
        }
        else -> return null
    }
    return NameCandidate(nameId = nameId, priority = priority, value = value)
}

// https://learn.microsoft.com/typography/opentype/spec/os2
private fun readWeightClass(
    reader: ByteReader,
    os2: TableRecord,
): Int? = reader.u16(os2.offset + Os2WeightClassOffset).takeIf { it in ValidWeights }

private fun readIsItalic(
    reader: ByteReader,
    os2: TableRecord?,
    head: TableRecord?,
): Boolean = when {
    os2 != null && os2.length >= Os2FsSelectionOffset + Short.SIZE_BYTES -> {
        reader.u16(os2.offset + Os2FsSelectionOffset) and (FsSelectionItalic or FsSelectionOblique) != 0
    }
    head != null -> reader.u16(head.offset + HeadMacStyleOffset) and MacStyleItalic != 0
    else -> false
}

// https://learn.microsoft.com/typography/opentype/spec/fvar
private fun readWeightAxis(
    reader: ByteReader,
    fvar: TableRecord,
): IntRange? {
    val axesOffset = fvar.offset + reader.u16(fvar.offset + FvarAxesArrayOffsetOffset)
    val axisCount = reader.u16(fvar.offset + FvarAxisCountOffset)
    val axisSize = reader.u16(fvar.offset + FvarAxisSizeOffset)
    return (0 until axisCount)
        .map { index -> axesOffset + index * axisSize }
        .firstOrNull { axis -> reader.tag(axis) == AxisTagWeight }
        ?.let { axis ->
            val min = reader.fixed(axis + AxisMinValueOffset).toInt()
            val max = reader.fixed(axis + AxisMaxValueOffset).toInt()
            min..max
        }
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

    fun u16(offset: Int): Int {
        requireRange(offset = offset, length = Short.SIZE_BYTES)
        return (bytes[offset].toUnsignedInt() shl Byte.SIZE_BITS) or bytes[offset + 1].toUnsignedInt()
    }

    fun u32(offset: Int): Long = (u16(offset).toLong() shl Short.SIZE_BITS) or u16(offset + Short.SIZE_BYTES).toLong()

    /** 16.16 signed fixed-point. */
    fun fixed(offset: Int): Double = u32(offset).toInt() / FixedPointOne

    fun tag(offset: Int): String = latin1(offset = offset, length = Int.SIZE_BYTES)

    fun latin1(
        offset: Int,
        length: Int,
    ): String {
        requireRange(offset = offset, length = length)
        return CharArray(length) { bytes[offset + it].toUnsignedInt().toChar() }.concatToString()
    }

    fun utf16be(
        offset: Int,
        length: Int,
    ): String {
        requireRange(offset = offset, length = length)
        return CharArray(length / Char.SIZE_BYTES) { u16(offset + it * Char.SIZE_BYTES).toChar() }.concatToString()
    }

    private fun Byte.toUnsignedInt(): Int = toUByte().toInt()
}

private object NameId {
    const val Family = 1
    const val Subfamily = 2
    const val TypographicFamily = 16
    const val TypographicSubfamily = 17
    val Relevant = setOf(Family, Subfamily, TypographicFamily, TypographicSubfamily)
}

private const val SfntVersionTrueType = 0x00010000L
private const val SfntVersionOpenType = 0x4F54544FL // 'OTTO'
private const val SfntVersionApple = 0x74727565L // 'true'
private const val TagTtcf = 0x74746366L
private const val TagWoff = 0x774F4646L
private const val TagWoff2 = 0x774F4632L

private const val TableName = "name"
private const val TableOs2 = "OS/2"
private const val TableHead = "head"
private const val TableFvar = "fvar"

private const val TableDirectoryNumTablesOffset = 4
private const val TableDirectorySize = 12
private const val TableRecordSize = 16
private const val TableRecordOffsetOffset = 8
private const val TableRecordLengthOffset = 12

private const val NameCountOffset = 2
private const val NameStorageOffsetOffset = 4
private const val NameRecordsOffset = 6
private const val NameRecordSize = 12
private const val NameRecordPlatformIdOffset = 0
private const val NameRecordEncodingIdOffset = 2
private const val NameRecordLanguageIdOffset = 4
private const val NameRecordNameIdOffset = 6
private const val NameRecordLengthOffset = 8
private const val NameRecordStringOffsetOffset = 10

private const val PlatformUnicode = 0
private const val PlatformMacintosh = 1
private const val PlatformWindows = 3
private const val EncodingMacRoman = 0
private const val EncodingWindowsUnicodeBmp = 1
private const val EncodingWindowsUnicodeFull = 10
private val WindowsUnicodeEncodings = setOf(EncodingWindowsUnicodeBmp, EncodingWindowsUnicodeFull)
private const val LanguageEnglishUs = 0x0409

// Lower wins when a name appears in several records.
private const val PriorityWindowsEnglish = 0
private const val PriorityUnicode = 1
private const val PriorityWindowsOther = 2
private const val PriorityMacintosh = 3

private const val Os2WeightClassOffset = 4
private const val Os2FsSelectionOffset = 62
private const val FsSelectionItalic = 1
private const val FsSelectionOblique = 1 shl 9
private const val HeadMacStyleOffset = 44
private const val MacStyleItalic = 1 shl 1

private const val FvarAxesArrayOffsetOffset = 4
private const val FvarAxisCountOffset = 8
private const val FvarAxisSizeOffset = 10
private const val AxisTagWeight = "wght"
private const val AxisMinValueOffset = 4
private const val AxisMaxValueOffset = 12

private const val FixedPointOne = 65536.0
private const val DefaultWeight = 400
private val ValidWeights = 1..1000

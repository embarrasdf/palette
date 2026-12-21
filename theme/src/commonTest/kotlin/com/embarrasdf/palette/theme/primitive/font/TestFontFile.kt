package com.embarrasdf.palette.theme.primitive.font

/** Builds a minimal sfnt font file containing only the tables the metadata parser reads. */
internal fun testFontBytes(
    family: String,
    subfamily: String = "Regular",
    typographicFamily: String? = null,
    weight: Int = 400,
    italic: Boolean = false,
    weightAxis: IntRange? = null,
    sfntVersion: Int = 0x00010000,
): ByteArray {
    // The spec requires table records sorted by tag.
    val tables = buildList {
        add("name" to nameTable(family, subfamily, typographicFamily))
        add("OS/2" to os2Table(weight, italic))
        if (weightAxis != null) add("fvar" to fvarTable(weightAxis))
    }.sortedBy { it.first }
    val out = Bytes()
    out.u32(sfntVersion)
    out.u16(tables.size)
    out.u16(0)
    out.u16(0)
    out.u16(0)
    var offset = 12 + tables.size * 16
    for ((tag, data) in tables) {
        out.tag(tag)
        out.u32(0)
        out.u32(offset)
        out.u32(data.size)
        offset += data.size
    }
    tables.forEach { (_, data) -> out.append(data) }
    return out.toByteArray()
}

private fun nameTable(
    family: String,
    subfamily: String,
    typographicFamily: String?,
): ByteArray {
    val names = buildList {
        // A Mac Roman record that should lose to the Windows English record.
        add(Triple(1, 1, "MacName"))
        add(Triple(3, 1, family))
        add(Triple(3, 2, subfamily))
        if (typographicFamily != null) add(Triple(3, 16, typographicFamily))
    }
    val storage = Bytes()
    val records = Bytes()
    for ((platform, nameId, value) in names) {
        val encoded = if (platform == 3) {
            Bytes().apply { value.forEach { u16(it.code) } }.toByteArray()
        } else {
            value.encodeToByteArray()
        }
        records.u16(platform)
        records.u16(if (platform == 3) 1 else 0)
        records.u16(if (platform == 3) 0x0409 else 0)
        records.u16(nameId)
        records.u16(encoded.size)
        records.u16(storage.size)
        storage.append(encoded)
    }
    return Bytes().apply {
        u16(0)
        u16(names.size)
        u16(6 + names.size * 12)
        append(records.toByteArray())
        append(storage.toByteArray())
    }.toByteArray()
}

private fun os2Table(
    weight: Int,
    italic: Boolean,
): ByteArray = Bytes().apply {
    u16(4) // version
    u16(0) // xAvgCharWidth
    u16(weight)
    repeat(28) { u16(0) } // fields up to fsSelection at offset 62
    u16(if (italic) 1 else 0x40)
    repeat(16) { u16(0) }
}.toByteArray()

private fun fvarTable(weightAxis: IntRange): ByteArray = Bytes().apply {
    u16(1)
    u16(0)
    u16(16) // axesArrayOffset
    u16(2)
    u16(1) // axisCount
    u16(20) // axisSize
    u16(0) // instanceCount
    u16(0) // instanceSize
    tag("wght")
    u32(weightAxis.first shl 16)
    u32(400 shl 16)
    u32(weightAxis.last shl 16)
    u16(0)
    u16(256)
}.toByteArray()

private class Bytes {
    private val list = mutableListOf<Byte>()
    val size: Int get() = list.size

    fun u16(value: Int) {
        list += (value shr 8).toByte()
        list += value.toByte()
    }

    fun u32(value: Int) {
        u16(value ushr 16)
        u16(value and 0xFFFF)
    }

    fun tag(value: String) = value.forEach { list += it.code.toByte() }

    fun append(value: ByteArray) = value.forEach { list += it }

    fun toByteArray(): ByteArray = list.toByteArray()
}

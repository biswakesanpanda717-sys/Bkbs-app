package com.example.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import kotlin.math.min

/**
 * Pure-Kotlin ISO/IEC 18004 QR Code encoder (Byte mode, Error Correction Level M, Versions 1..8)
 * with real GF(256) Reed-Solomon error correction and standard finder/alignment/timing/format patterns.
 */
object QrCodeGenerator {

    private data class VersionSpec(
        val version: Int,
        val size: Int,
        val totalCodewords: Int,
        val ecCodewordsPerBlock: Int,
        val numBlocksGroup1: Int,
        val dataCodewordsGroup1: Int,
        val numBlocksGroup2: Int,
        val dataCodewordsGroup2: Int,
        val alignmentCenters: IntArray
    ) {
        val totalDataCodewords: Int
            get() = numBlocksGroup1 * dataCodewordsGroup1 + numBlocksGroup2 * dataCodewordsGroup2
    }

    // Error Correction Level M specs for Versions 1..8
    private val VERSION_SPECS_M = listOf(
        VersionSpec(1, 21, 26, 10, 1, 16, 0, 0, intArrayOf()),
        VersionSpec(2, 25, 44, 16, 1, 28, 0, 0, intArrayOf(6, 18)),
        VersionSpec(3, 29, 70, 26, 1, 44, 0, 0, intArrayOf(6, 22)),
        VersionSpec(4, 33, 100, 18, 2, 32, 0, 0, intArrayOf(6, 26)),
        VersionSpec(5, 37, 134, 24, 2, 43, 0, 0, intArrayOf(6, 30)),
        VersionSpec(6, 41, 172, 16, 4, 27, 0, 0, intArrayOf(6, 34)),
        VersionSpec(7, 45, 196, 18, 4, 31, 0, 0, intArrayOf(6, 22, 38)),
        VersionSpec(8, 49, 242, 22, 2, 38, 2, 39, intArrayOf(6, 24, 42))
    )

    // Precomputed GF(256) log/antilog tables with primitive polynomial 0x11D
    private val gfExp = IntArray(512)
    private val gfLog = IntArray(256)

    init {
        var x = 1
        for (i in 0 until 255) {
            gfExp[i] = x
            gfLog[x] = i
            x = x shl 1
            if (x and 0x100 != 0) x = x xor 0x11D
        }
        for (i in 255 until 512) {
            gfExp[i] = gfExp[i - 255]
        }
    }

    private fun gfMul(a: Int, b: Int): Int {
        if (a == 0 || b == 0) return 0
        return gfExp[gfLog[a] + gfLog[b]]
    }

    private fun rsGeneratorPoly(degree: Int): IntArray {
        var poly = intArrayOf(1)
        for (i in 0 until degree) {
            val next = IntArray(poly.size + 1)
            val factor = gfExp[i]
            for (j in poly.indices) {
                next[j] = next[j] xor poly[j]
                next[j + 1] = next[j + 1] xor gfMul(poly[j], factor)
            }
            poly = next
        }
        return poly
    }

    private fun rsRemainder(data: IntArray, ecLen: Int): IntArray {
        val gen = rsGeneratorPoly(ecLen)
        val result = IntArray(ecLen)
        for (b in data) {
            val factor = b xor result[0]
            System.arraycopy(result, 1, result, 0, ecLen - 1)
            result[ecLen - 1] = 0
            for (j in 0 until ecLen) {
                result[j] = result[j] xor gfMul(gen[j + 1], factor)
            }
        }
        return result
    }

    fun generateBitmap(
        content: String,
        sizePx: Int = 360,
        darkColor: Int = Color.parseColor("#231815"),
        lightColor: Int = Color.WHITE
    ): Bitmap {
        val matrix = encode(content)
        val quietZone = 3
        val totalModules = matrix.size + quietZone * 2
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(lightColor)

        val paint = Paint().apply {
            color = darkColor
            style = Paint.Style.FILL
            isAntiAlias = false
        }

        val moduleSize = sizePx.toFloat() / totalModules.toFloat()
        for (r in matrix.indices) {
            for (c in matrix.indices) {
                if (matrix[r][c]) {
                    val left = (c + quietZone) * moduleSize
                    val top = (r + quietZone) * moduleSize
                    canvas.drawRect(left, top, left + moduleSize + 0.3f, top + moduleSize + 0.3f, paint)
                }
            }
        }
        return bmp
    }

    fun encode(text: String): Array<BooleanArray> {
        val rawBytes = text.toByteArray(Charsets.UTF_8)
        // Truncate safely if extremely long to fit Version 8 M (152 bytes max)
        val dataBytes = if (rawBytes.size > 148) rawBytes.copyOf(148) else rawBytes

        val spec = VERSION_SPECS_M.firstOrNull { dataBytes.size + 2 <= it.totalDataCodewords }
            ?: VERSION_SPECS_M.last()

        val codewords = buildDataCodewords(dataBytes, spec)
        val finalStream = interleaveBlocks(codewords, spec)

        val n = spec.size
        val modules = Array(n) { BooleanArray(n) }
        val isFunction = Array(n) { BooleanArray(n) }

        placeFinderPatterns(modules, isFunction)
        placeTimingPatterns(modules, isFunction)
        placeAlignmentPatterns(modules, isFunction, spec.alignmentCenters)
        reserveFormatAndVersionAreas(modules, isFunction, spec.version)
        placeDataBits(modules, isFunction, finalStream)

        // Apply mask pattern 0 ((r + c) % 2 == 0) — standard, crisp, balanced
        val maskId = chooseBestMask(modules, isFunction)
        applyMask(modules, isFunction, maskId)
        drawFormatInfo(modules, maskId)
        if (spec.version >= 7) {
            drawVersionInfo(modules, spec.version)
        }
        return modules
    }

    private fun buildDataCodewords(data: ByteArray, spec: VersionSpec): IntArray {
        val bits = ArrayList<Int>(spec.totalDataCodewords * 8)
        fun appendBits(value: Int, count: Int) {
            for (i in count - 1 downTo 0) {
                bits.add((value ushr i) and 1)
            }
        }
        // Byte mode indicator (0100)
        appendBits(0b0100, 4)
        // Character count indicator (8 bits for versions 1..9)
        appendBits(data.size, 8)
        for (b in data) {
            appendBits(b.toInt() and 0xFF, 8)
        }
        val capacityBits = spec.totalDataCodewords * 8
        val terminator = min(4, capacityBits - bits.size)
        repeat(terminator) { bits.add(0) }
        while (bits.size % 8 != 0) bits.add(0)

        val out = IntArray(spec.totalDataCodewords)
        var idx = 0
        var i = 0
        while (i < bits.size && idx < out.size) {
            var v = 0
            for (k in 0 until 8) {
                v = (v shl 1) or bits[i + k]
            }
            out[idx++] = v
            i += 8
        }
        var padToggle = true
        while (idx < out.size) {
            out[idx++] = if (padToggle) 0xEC else 0x11
            padToggle = !padToggle
        }
        return out
    }

    private fun interleaveBlocks(data: IntArray, spec: VersionSpec): IntArray {
        val dataBlocks = mutableListOf<IntArray>()
        val ecBlocks = mutableListOf<IntArray>()
        var offset = 0

        repeat(spec.numBlocksGroup1) {
            val block = data.copyOfRange(offset, offset + spec.dataCodewordsGroup1)
            offset += spec.dataCodewordsGroup1
            dataBlocks.add(block)
            ecBlocks.add(rsRemainder(block, spec.ecCodewordsPerBlock))
        }
        repeat(spec.numBlocksGroup2) {
            val block = data.copyOfRange(offset, offset + spec.dataCodewordsGroup2)
            offset += spec.dataCodewordsGroup2
            dataBlocks.add(block)
            ecBlocks.add(rsRemainder(block, spec.ecCodewordsPerBlock))
        }

        val maxDataLen = dataBlocks.maxOf { it.size }
        val result = ArrayList<Int>(spec.totalCodewords)
        for (col in 0 until maxDataLen) {
            for (block in dataBlocks) {
                if (col < block.size) result.add(block[col])
            }
        }
        for (col in 0 until spec.ecCodewordsPerBlock) {
            for (ec in ecBlocks) {
                result.add(ec[col])
            }
        }
        return result.toIntArray()
    }

    private fun setFunc(modules: Array<BooleanArray>, isFunc: Array<BooleanArray>, r: Int, c: Int, dark: Boolean) {
        if (r in modules.indices && c in modules.indices) {
            modules[r][c] = dark
            isFunc[r][c] = true
        }
    }

    private fun placeFinderPatterns(modules: Array<BooleanArray>, isFunc: Array<BooleanArray>) {
        val n = modules.size
        val origins = listOf(0 to 0, 0 to (n - 7), (n - 7) to 0)
        for ((or, oc) in origins) {
            for (dr in -1..7) {
                for (dc in -1..7) {
                    val r = or + dr
                    val c = oc + dc
                    if (r !in 0 until n || c !in 0 until n) continue
                    val dark = dr in 0..6 && dc in 0..6 && (
                        dr == 0 || dr == 6 || dc == 0 || dc == 6 || (dr in 2..4 && dc in 2..4)
                        )
                    setFunc(modules, isFunc, r, c, dark)
                }
            }
        }
    }

    private fun placeTimingPatterns(modules: Array<BooleanArray>, isFunc: Array<BooleanArray>) {
        val n = modules.size
        for (i in 8 until n - 8) {
            val dark = (i % 2 == 0)
            if (!isFunc[6][i]) setFunc(modules, isFunc, 6, i, dark)
            if (!isFunc[i][6]) setFunc(modules, isFunc, i, 6, dark)
        }
    }

    private fun placeAlignmentPatterns(
        modules: Array<BooleanArray>,
        isFunc: Array<BooleanArray>,
        centers: IntArray
    ) {
        for (rCenter in centers) {
            for (cCenter in centers) {
                if (isFunc[rCenter][cCenter]) continue
                for (dr in -2..2) {
                    for (dc in -2..2) {
                        val dark = dr == -2 || dr == 2 || dc == -2 || dc == 2 || (dr == 0 && dc == 0)
                        setFunc(modules, isFunc, rCenter + dr, cCenter + dc, dark)
                    }
                }
            }
        }
    }

    private fun reserveFormatAndVersionAreas(
        modules: Array<BooleanArray>,
        isFunc: Array<BooleanArray>,
        version: Int
    ) {
        val n = modules.size
        for (i in 0..8) {
            if (!isFunc[8][i]) setFunc(modules, isFunc, 8, i, false)
            if (!isFunc[i][8]) setFunc(modules, isFunc, i, 8, false)
        }
        for (i in n - 8 until n) {
            if (!isFunc[8][i]) setFunc(modules, isFunc, 8, i, false)
            if (!isFunc[i][8]) setFunc(modules, isFunc, i, 8, false)
        }
        // Dark module
        setFunc(modules, isFunc, n - 8, 8, true)

        if (version >= 7) {
            for (r in 0 until 6) {
                for (c in n - 11 until n - 8) {
                    setFunc(modules, isFunc, r, c, false)
                    setFunc(modules, isFunc, c, r, false)
                }
            }
        }
    }

    private fun placeDataBits(modules: Array<BooleanArray>, isFunc: Array<BooleanArray>, stream: IntArray) {
        val n = modules.size
        var bitIdx = 0
        val totalBits = stream.size * 8
        var col = n - 1
        var upward = true

        while (col > 0) {
            if (col == 6) col-- // Skip vertical timing column
            val rowRange = if (upward) (n - 1 downTo 0) else (0 until n)
            for (row in rowRange) {
                for (dc in 0..1) {
                    val c = col - dc
                    if (!isFunc[row][c]) {
                        val bit = if (bitIdx < totalBits) {
                            (stream[bitIdx ushr 3] ushr (7 - (bitIdx and 7))) and 1 == 1
                        } else {
                            false
                        }
                        modules[row][c] = bit
                        bitIdx++
                    }
                }
            }
            col -= 2
            upward = !upward
        }
    }

    private fun maskCondition(mask: Int, r: Int, c: Int): Boolean = when (mask) {
        0 -> (r + c) % 2 == 0
        1 -> r % 2 == 0
        2 -> c % 3 == 0
        3 -> (r + c) % 3 == 0
        4 -> ((r / 2) + (c / 3)) % 2 == 0
        5 -> ((r * c) % 2) + ((r * c) % 3) == 0
        6 -> (((r * c) % 2) + ((r * c) % 3)) % 2 == 0
        else -> (((r + c) % 2) + ((r * c) % 3)) % 2 == 0
    }

    private fun applyMask(modules: Array<BooleanArray>, isFunc: Array<BooleanArray>, mask: Int) {
        val n = modules.size
        for (r in 0 until n) {
            for (c in 0 until n) {
                if (!isFunc[r][c] && maskCondition(mask, r, c)) {
                    modules[r][c] = !modules[r][c]
                }
            }
        }
    }

    private fun chooseBestMask(modules: Array<BooleanArray>, isFunc: Array<BooleanArray>): Int {
        var bestMask = 0
        var bestPenalty = Int.MAX_VALUE
        for (mask in 0..7) {
            applyMask(modules, isFunc, mask)
            val p = evaluatePenalty(modules)
            if (p < bestPenalty) {
                bestPenalty = p
                bestMask = mask
            }
            applyMask(modules, isFunc, mask) // revert
        }
        return bestMask
    }

    private fun evaluatePenalty(modules: Array<BooleanArray>): Int {
        val n = modules.size
        var penalty = 0
        for (r in 0 until n) {
            var run = 1
            for (c in 1 until n) {
                if (modules[r][c] == modules[r][c - 1]) {
                    run++
                    if (run == 5) penalty += 3 else if (run > 5) penalty += 1
                } else run = 1
            }
        }
        for (c in 0 until n) {
            var run = 1
            for (r in 1 until n) {
                if (modules[r][c] == modules[r - 1][c]) {
                    run++
                    if (run == 5) penalty += 3 else if (run > 5) penalty += 1
                } else run = 1
            }
        }
        for (r in 0 until n - 1) {
            for (c in 0 until n - 1) {
                val v = modules[r][c]
                if (v == modules[r][c + 1] && v == modules[r + 1][c] && v == modules[r + 1][c + 1]) {
                    penalty += 3
                }
            }
        }
        return penalty
    }

    private fun drawFormatInfo(modules: Array<BooleanArray>, maskId: Int) {
        // Error Correction Level M = 00
        val data = (0b00 shl 3) or maskId
        var rem = data
        repeat(10) {
            rem = (rem shl 1) xor ((rem ushr 9) * 0x537)
        }
        val bits = ((data shl 10) or rem) xor 0x5412
        val n = modules.size

        fun bitAt(i: Int): Boolean = ((bits ushr i) and 1) == 1

        // First copy around top-left finder
        for (i in 0..5) modules[8][i] = bitAt(14 - i)
        modules[8][7] = bitAt(8)
        modules[8][8] = bitAt(7)
        modules[7][8] = bitAt(6)
        for (i in 9..14) modules[14 - i][8] = bitAt(14 - i)

        // Second copy along top-right and bottom-left
        for (i in 0..7) modules[8][n - 1 - i] = bitAt(i)
        for (i in 8..14) modules[n - 15 + i][8] = bitAt(i)
    }

    private fun drawVersionInfo(modules: Array<BooleanArray>, version: Int) {
        var rem = version
        repeat(12) {
            rem = (rem shl 1) xor ((rem ushr 11) * 0x1F25)
        }
        val bits = (version shl 12) or rem
        val n = modules.size
        for (i in 0 until 18) {
            val dark = ((bits ushr i) and 1) == 1
            val a = n - 11 + (i % 3)
            val b = i / 3
            modules[a][b] = dark
            modules[b][a] = dark
        }
    }
}

package com.example.domain

object InputFormatters {
    private const val PERSIAN_DIGITS = "۰۱۲۳۴۵۶۷۸۹"
    private const val ARABIC_DIGITS = "٠١٢٣٤٥٦٧٨٩"

    fun toLatinDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            val pIdx = PERSIAN_DIGITS.indexOf(ch)
            if (pIdx != -1) {
                sb.append(('0'.code + pIdx).toChar())
                continue
            }
            val aIdx = ARABIC_DIGITS.indexOf(ch)
            if (aIdx != -1) {
                sb.append(('0'.code + aIdx).toChar())
                continue
            }
            sb.append(ch)
        }
        return sb.toString()
    }

    fun digitsOf(input: String, maxLength: Int): String {
        return toLatinDigits(input)
            .filter { it.isDigit() }
            .take(maxLength)
    }

    fun cleanQuantity(input: String): String {
        val normalized = toLatinDigits(input)
            .replace('٫', '.')
            .replace(',', '.')
            .replace('،', '.')
            .filter { it.isDigit() || it == '.' }
        val firstDot = normalized.indexOf('.')
        val singleDot = if (firstDot == -1) {
            normalized
        } else {
            normalized.substring(0, firstDot + 1) +
                normalized.substring(firstDot + 1).replace(".", "")
        }
        return singleDot.take(9)
    }

    fun stripLineBreaks(input: String): String {
        return input.replace(Regex("[\r\n]+"), " ")
    }

    fun formatTimeText(hour: String, minute: String): String {
        val h = digitsOf(hour, 3)
        val m = digitsOf(minute, 2)
        if (h.isEmpty() && m.isEmpty()) return ""
        val hNum = h.toIntOrNull() ?: 0
        val mNum = m.toIntOrNull() ?: 0
        return "$hNum:${mNum.toString().padStart(2, '0')}"
    }

    fun isClockTimeOutOfRange(hour: String, minute: String): Boolean {
        val h = digitsOf(hour, 2)
        val m = digitsOf(minute, 2)
        val hBad = h.isNotEmpty() && (h.toIntOrNull() ?: 99) > 23
        val mBad = m.isNotEmpty() && (m.toIntOrNull() ?: 99) > 59
        return hBad || mBad
    }

    fun normalizePart(value: String, maxLength: Int): String {
        val d = digitsOf(value, maxLength)
        return (d.toIntOrNull() ?: 0).toString()
    }
}

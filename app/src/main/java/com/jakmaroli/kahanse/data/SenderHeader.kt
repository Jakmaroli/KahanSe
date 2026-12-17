package com.jakmaroli.kahanse.data

enum class SenderType(val label: String) {
    PROMOTIONAL("Promotional"),
    SERVICE("Service"),
    TRANSACTIONAL("Transactional"),
    GOVERNMENT("Government"),
    UNKNOWN("Unknown")
}

data class ParsedSender(
    val raw: String,
    val brand: String?,
    val type: SenderType,
    val isPhoneNumber: Boolean
)

object SenderHeader {

    fun parse(rawInput: String): ParsedSender {
        val raw = rawInput.trim().uppercase()

        if (isPhoneNumber(raw)) {
            return ParsedSender(raw, null, SenderType.UNKNOWN, true)
        }

        val parts = raw.split("-").filter { it.isNotBlank() }

        return when (parts.size) {
            // JD-HDFCBK-S  →  circle, brand, type
            3 -> ParsedSender(raw, parts[1], typeFrom(parts[2]), false)
            // JD-HDFCBK  →  circle, brand, no suffix
            2 -> ParsedSender(raw, parts[1], SenderType.UNKNOWN, false)
            // HDFCBK  →  brand only
            1 -> ParsedSender(raw, parts[0], SenderType.UNKNOWN, false)
            else -> ParsedSender(raw, null, SenderType.UNKNOWN, false)
        }
    }

    private fun isPhoneNumber(raw: String): Boolean {
        val digits = raw.removePrefix("+").filter { it.isDigit() }
        return digits.length >= 10 && raw.all { it.isDigit() || it == '+' || it == ' ' }
    }

    private fun typeFrom(suffix: String): SenderType = when (suffix) {
        "P" -> SenderType.PROMOTIONAL
        "S" -> SenderType.SERVICE
        "T" -> SenderType.TRANSACTIONAL
        "G" -> SenderType.GOVERNMENT
        else -> SenderType.UNKNOWN
    }
}

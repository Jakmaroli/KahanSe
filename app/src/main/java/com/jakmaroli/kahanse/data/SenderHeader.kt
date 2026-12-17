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
    val isPhoneNumber: Boolean = false,
    val isShortcode: Boolean = false
)

object SenderHeader {

    fun parse(rawInput: String): ParsedSender {
        val raw = rawInput.trim().uppercase()
        val digitsOnly = raw.all { it.isDigit() || it == '+' || it == ' ' }

        if (digitsOnly) {
            val d = raw.filter { it.isDigit() }.removePrefix("91")
            return if (d.length == 10) {
                ParsedSender(raw, null, SenderType.UNKNOWN, isPhoneNumber = true)
            } else {
                ParsedSender(raw, null, SenderType.UNKNOWN, isShortcode = true)
            }
        }

        val parts = raw.split("-").filter { it.isNotBlank() }
        val brandPart = if (parts.size >= 2) parts[1] else parts.getOrNull(0)
        val type = if (parts.size >= 3) typeFrom(parts[2]) else SenderType.UNKNOWN
        val numericBrand = brandPart?.all { it.isDigit() } == true

        return ParsedSender(
            raw = raw,
            brand = if (numericBrand) null else brandPart,
            type = type,
            isShortcode = numericBrand
        )
    }

    private fun typeFrom(suffix: String): SenderType = when (suffix) {
        "P" -> SenderType.PROMOTIONAL
        "S" -> SenderType.SERVICE
        "T" -> SenderType.TRANSACTIONAL
        "G" -> SenderType.GOVERNMENT
        else -> SenderType.UNKNOWN
    }
}

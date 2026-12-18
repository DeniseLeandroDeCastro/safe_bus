package br.com.denisecastro.safebus.feature.utils

object PhoneNumberUtils {

    fun normalize(phone: String): String? {
        val cleaned = phone.trim()
            .replace(Regex("[\\s().-]"), "")

        val nationalNumber = when {
            cleaned.startsWith("+55") ->
                cleaned.removePrefix("+55")

            cleaned.startsWith("55") && cleaned.length == 13 ->
                cleaned.removePrefix("55")

            else -> cleaned
        }

        if (!nationalNumber.matches(Regex("[1-9][0-9]9[0-9]{8}"))) {
            return null
        }

        return "+55$nationalNumber"
    }

    fun isValid(phone: String): Boolean {
        return normalize(phone) != null
    }
    fun format(phone: String): String {
        val normalized = normalize(phone) ?: return phone

        val digits = normalized.removePrefix("+55")

        val ddd = digits.substring(0, 2)
        val prefix = digits.substring(2, 3)
        val firstPart = digits.substring(3, 7)
        val secondPart = digits.substring(7, 11)

        return "($ddd) $prefix $firstPart-$secondPart"
    }
}

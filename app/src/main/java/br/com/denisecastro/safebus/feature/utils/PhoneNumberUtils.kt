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
}

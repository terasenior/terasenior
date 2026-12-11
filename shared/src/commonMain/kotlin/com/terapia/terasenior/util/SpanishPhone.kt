package com.terapia.terasenior.util

/** Validación de formato de un teléfono fijo o móvil español opcional. */
object SpanishPhone {
    fun isValid(value: String): Boolean {
        val input = value.trim()
        if (input.isEmpty()) return true
        if (input.any { it !in '0'..'9' && it != '+' && it != ' ' && it != '-' && it != '(' && it != ')' }) return false
        val compact = input.filterNot { it == ' ' || it == '-' || it == '(' || it == ')' }
        val national = when {
            compact.startsWith("+34") -> compact.drop(3)
            compact.startsWith("0034") -> compact.drop(4)
            else -> compact
        }
        return Regex("(?:6[0-9]{8}|7[1-4][0-9]{7}|[89][1-8][0-9]{7})").matches(national)
    }
}

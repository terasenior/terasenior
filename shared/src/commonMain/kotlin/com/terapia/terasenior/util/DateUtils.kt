package com.terapia.terasenior.util

import kotlinx.datetime.LocalDate

/**
 * Utilidad para el manejo y conversión de fechas en el proyecto Terasenior.
 * Soporta conversión entre formato de usuario (DD-MM-AAAA) y formato de DB (YYYY-MM-DD).
 */
object DateUtils {

    /** Acepta una fecha opcional, comprobando formato y calendario. */
    fun isValidUserDate(value: String): Boolean {
        val date = value.trim()
        if (date.isEmpty()) return true
        if (!Regex("\\d{2}-\\d{2}-\\d{4}").matches(date)) return false
        val iso = "${date.substring(6, 10)}-${date.substring(3, 5)}-${date.substring(0, 2)}"
        return runCatching { LocalDate.parse(iso) }.isSuccess && date.substring(6, 10) != "0000"
    }

    fun toUserDateTime(dbDate: String): String {
        val date = dbDate.take(10)
        return toUserFormat(date) + dbDate.drop(10).take(6).replace('T', ' ')
    }

    /**
     * Convierte una fecha de formato YYYY-MM-DD (DB) a DD-MM-AAAA (Usuario).
     */
    fun toUserFormat(dbDate: String?): String {
        if (dbDate.isNullOrBlank()) return ""
        val parts = dbDate.split("-")
        if (parts.size != 3) return dbDate
        // Si el formato es YYYY-MM-DD
        if (parts[0].length == 4) {
            return "${parts[2]}-${parts[1]}-${parts[0]}"
        }
        return dbDate
    }

    /**
     * Convierte una fecha de formato DD-MM-AAAA (Usuario) a YYYY-MM-DD (DB).
     */
    fun toDbFormat(userDate: String?): String? {
        if (userDate.isNullOrBlank()) return null
        val normalizedDate = userDate.trim()
        val parts = normalizedDate.split("-").map { it.trim() }
        if (parts.size != 3) return normalizedDate
        // Si el primer segmento tiene 4 dígitos, ya está en formato DB
        if (parts[0].length == 4) return parts.joinToString("-")
        return "${parts[2]}-${parts[1]}-${parts[0]}"
    }
}

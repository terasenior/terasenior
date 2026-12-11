package com.terapia.terasenior.ui.patient

import com.terapia.terasenior.domain.model.patient.Patient
import com.terapia.terasenior.util.DateUtils
import com.terapia.terasenior.util.SpanishPhone
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class NpsReportContent(
    val center: String = "",
    val patientName: String = "",
    val birthDate: String = "",
    val address: String = "",
    val city: String? = null,
    val province: String? = null,
    val postalCode: String? = null,
    val phone: String = "",
    val assessmentDate: String = "",
    val arrivalDate: String = "",
    val interventionDate: String = "",
    val frequency: String = "",
    val prescribedSessions: String = "",
    val completedSessions: String = "",
    val punctuality: List<String> = emptyList(),
    val appearance: List<String> = emptyList(),
    val communication: List<String> = emptyList(),
    val attention: List<String> = emptyList(),
    val motivation: List<String> = emptyList(),
    val mood: List<String> = emptyList(),
    val integration: List<String> = emptyList(),
    val observations: String = "",
    val evolution: String = "",
    val recommendations: String = "",
    val signatureName: String = "",
    val reportDate: String = ""
)

@Serializable
internal data class NpsReportRecord(
    val id: String? = null,
    @SerialName("patient_id") val patientId: String,
    @SerialName("author_id") val authorId: String,
    @SerialName("author_name") val authorName: String,
    @SerialName("report_date") val reportDate: String,
    val content: NpsReportContent,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
internal data class NpsReportCreate(
    @SerialName("patient_id") val patientId: String,
    @SerialName("author_id") val authorId: String,
    @SerialName("author_name") val authorName: String,
    @SerialName("report_date") val reportDate: String,
    val content: NpsReportContent
)

internal fun initialNpsContent(patient: Patient, author: String, centerName: String = "") = NpsReportContent(
    center = centerName,
    patientName = patient.fullName,
    birthDate = DateUtils.toUserFormat(patient.birthDate),
    address = patient.address.orEmpty(),
    city = patient.city.orEmpty(),
    province = patient.province.orEmpty(),
    postalCode = patient.postalCode.orEmpty(),
    phone = patient.phone.orEmpty(),
    arrivalDate = DateUtils.toUserFormat(patient.admissionDate),
    signatureName = author
)

internal fun npsValidationError(content: NpsReportContent): String? = when {
    content.patientName.isBlank() -> "Indica el nombre de la persona."
    !SpanishPhone.isValid(content.phone) -> "Indica un teléfono fijo o móvil español válido de 9 cifras."
    content.reportDate.isBlank() || !DateUtils.isValidUserDate(content.reportDate) -> "Indica una fecha de informe válida en formato DD-MM-AAAA."
    listOf(content.birthDate, content.assessmentDate, content.arrivalDate, content.interventionDate).any { !DateUtils.isValidUserDate(it) } -> "Revisa las fechas: usa el formato DD-MM-AAAA."
    listOf(content.prescribedSessions, content.completedSessions).any { it.isNotBlank() && (it.any { c -> !c.isDigit() } || it.length > 6) } -> "El número de sesiones debe ser un número entero positivo o cero."
    content.signatureName.isBlank() -> "Indica el nombre de quien firma el informe."
    else -> null
}

internal fun npsPrintText(content: NpsReportContent): String {
    fun shown(s: String) = s.trim().ifBlank { "No consta" }
    fun selected(items: List<String>) = items.joinToString("; ").ifBlank { "No consta" }
    return buildString {
        appendLine("INFORME PARA NEUROPSICOLOGÍA")
        appendLine("Centro: ${shown(content.center)}")
        appendLine()
        appendLine("DATOS DE LA PERSONA")
        appendLine("Nombre y apellidos: ${shown(content.patientName)}")
        appendLine("Fecha de nacimiento: ${shown(content.birthDate)}")
        appendLine("Domicilio: ${shown(content.address)}")
        content.city?.let { appendLine("Población: ${shown(it)}") }
        content.province?.let { appendLine("Provincia: ${shown(it)}") }
        content.postalCode?.let { appendLine("Código postal: ${shown(it)}") }
        appendLine("Teléfono: ${shown(content.phone)}")
        appendLine("Fecha de valoración CEDEC: ${shown(content.assessmentDate)}")
        appendLine("Fecha de llegada al servicio: ${shown(content.arrivalDate)}")
        appendLine("Fecha de inicio de intervención: ${shown(content.interventionDate)}")
        appendLine()
        appendLine("PLAN TERAPÉUTICO")
        appendLine("Frecuencia de sesiones: ${shown(content.frequency)}")
        appendLine("Sesiones pautadas: ${shown(content.prescribedSessions)}")
        appendLine("Sesiones realizadas: ${shown(content.completedSessions)}")
        appendLine("Puntualidad: ${selected(content.punctuality)}")
        appendLine("Aspecto general: ${selected(content.appearance)}")
        appendLine("Comunicación: ${selected(content.communication)}")
        appendLine("Atención: ${selected(content.attention)}")
        appendLine("Motivación: ${selected(content.motivation)}")
        appendLine("Estado de ánimo: ${selected(content.mood)}")
        appendLine("Integración: ${selected(content.integration)}")
        appendLine("Observaciones: ${shown(content.observations)}")
        appendLine()
        appendLine("EVOLUCIÓN")
        appendLine(shown(content.evolution))
        appendLine()
        appendLine("RECOMENDACIONES")
        appendLine(shown(content.recommendations))
        appendLine()
        appendLine("Profesional: ${shown(content.signatureName)}")
        appendLine("Fecha: ${shown(content.reportDate)}")
        appendLine("Firma: ____________________________________")
    }
}

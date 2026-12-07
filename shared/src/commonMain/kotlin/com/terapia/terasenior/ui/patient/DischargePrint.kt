package com.terapia.terasenior.ui.patient

import com.terapia.terasenior.domain.model.patient.Patient
import com.terapia.terasenior.domain.model.patient.PatientDischarge
import com.terapia.terasenior.util.DateUtils

internal expect fun dischargePrintingAvailable(): Boolean
internal expect fun printDischargeText(text: String)

internal fun printDischargeReport(patient: Patient, discharge: PatientDischarge) {
    fun value(text: String?) = text?.takeIf { it.isNotBlank() } ?: "No consta"
    val report = buildString {
        appendLine("INFORME DE ALTA")
        appendLine("Fecha: ${DateUtils.toUserFormat(discharge.dischargeDate)}")
        appendLine()
        appendLine("DATOS DE LA PERSONA USUARIA")
        appendLine("Nombre y apellidos: ${patient.fullName}")
        appendLine("Fecha de nacimiento: ${value(DateUtils.toUserFormat(patient.birthDate))}")
        appendLine("Domicilio: ${value(listOfNotNull(patient.address, patient.postalCode, patient.city, patient.province).filter { it.isNotBlank() }.joinToString(", "))}")
        appendLine("Teléfono: ${value(patient.phone)}")
        appendLine("Fecha valoración CEDEC: ${value(DateUtils.toUserFormat(discharge.assessmentDate))}")
        appendLine("Fecha llegada al servicio: ${value(DateUtils.toUserFormat(discharge.serviceArrivalDate))}")
        appendLine("Fecha de inicio de intervención: ${value(DateUtils.toUserFormat(discharge.interventionStartDate))}")
        appendLine()
        appendLine("TEMPORALIDAD DEL PROGRAMA DE ESTIMULACIÓN")
        appendLine(value(discharge.programDuration))
        appendLine()
        appendLine("SEGUIMIENTO DEL PROGRAMA DE ESTIMULACIÓN")
        appendLine(value(discharge.programFollowUp))
        appendLine()
        appendLine("MOTIVO DEL ALTA")
        appendLine(discharge.dischargeReason)
        appendLine()
        appendLine("OBSERVACIONES")
        appendLine(value(discharge.observations))
        appendLine()
        appendLine("Profesional: ${value(discharge.authorName)}")
        appendLine("Firma: ____________________________________")
        if (discharge.isVoluntary) {
            appendLine()
            appendLine("DECLARACIÓN DE ALTA VOLUNTARIA")
            appendLine("Declarante: ${value(discharge.voluntaryDeclarantName)}")
            appendLine("DNI/NIE: ${value(discharge.voluntaryDeclarantDocumentId)}")
            appendLine("Relación con la persona beneficiaria: ${value(discharge.voluntaryDeclarantRelationship)}")
            appendLine("Fecha de declaración: ${value(DateUtils.toUserFormat(discharge.voluntaryDeclarationDate))}")
            appendLine("Firma: ____________________________________")
        }
    }
    printDischargeText(report)
}

package com.terapia.terasenior.ui.patient

import com.terapia.terasenior.domain.model.patient.Patient
import com.terapia.terasenior.domain.model.patient.PatientStatus
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

class NpsReportTest {
    @Test
    fun prefillAndPrintPreserveTheReportSnapshot() {
        val patient = Patient(id = "p", entityId = "e", firstName = "Ana", lastName = "Ejemplo", preferredName = null,
            birthDate = "1940-02-29", admissionDate = "2026-03-04", status = PatientStatus.ACTIVE, createdAt = "")
        val report = initialNpsContent(patient, "Profesional").copy(reportDate = "05-03-2026", punctuality = listOf("Buena"), evolution = "Mejora")
        assertNull(npsValidationError(report))
        val text = npsPrintText(report)
        assertTrue(text.contains("Ana Ejemplo"))
        assertTrue(text.contains("29-02-1940"))
        assertTrue(text.contains("04-03-2026"))
        assertTrue(text.contains("Puntualidad: Buena"))
        assertTrue(text.contains("Mejora"))
        val updatedPatient = patient.copy(firstName = "Otra")
        assertTrue(initialNpsContent(updatedPatient, "Profesional").patientName.startsWith("Otra"))
        assertTrue(npsPrintText(report).contains("Ana Ejemplo"))
    }

    @Test
    fun rejectsInvalidDatesAndSessionCounts() {
        val valid = NpsReportContent(patientName = "Ana", signatureName = "Profesional", reportDate = "01-01-2026")
        assertNull(npsValidationError(valid))
        assertNotNull(npsValidationError(valid.copy(reportDate = "31-02-2026")))
        assertNotNull(npsValidationError(valid.copy(interventionDate = "2026-01-01")))
        assertNotNull(npsValidationError(valid.copy(prescribedSessions = "-1")))
        assertNotNull(npsValidationError(valid.copy(signatureName = "")))
    }

    @Test
    fun storedContentRoundTripsWithoutLosingObservations() {
        val content = NpsReportContent(patientName = "Ana", reportDate = "01-01-2026", signatureName = "Profesional",
            communication = listOf("Habla cuando se le dice", "No respeta el turno"), recommendations = "Continuar la intervención")
        val payload = NpsReportCreate(patientId = "patient", authorId = "author", authorName = "Profesional", reportDate = "2026-01-01", content = content)
        val encoded = Json.encodeToString(payload)
        assertTrue(!encoded.contains("\"id\":"))
        assertTrue(!encoded.contains("\"created_at\":"))
        val restored = Json.decodeFromString<NpsReportCreate>(encoded)
        assertTrue(restored.content.communication == content.communication)
        assertTrue(npsPrintText(restored.content).contains("Continuar la intervención"))
    }
}

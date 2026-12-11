package com.terapia.terasenior.ui.patient

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.terapia.terasenior.domain.model.patient.Patient
import com.terapia.terasenior.domain.model.patient.TherapeuticProfile
import com.terapia.terasenior.domain.model.patient.PatientAssessment
import com.terapia.terasenior.domain.model.patient.Consent
import com.terapia.terasenior.domain.model.patient.PatientDischarge
import com.terapia.terasenior.domain.model.patient.OccupationalHistory
import com.terapia.terasenior.domain.model.patient.OccupationalFollowUp
import com.terapia.terasenior.domain.model.patient.ManualActivityLog
import com.terapia.terasenior.domain.model.results.ActivityResult
import com.terapia.terasenior.domain.model.therapy.PatientSessionHistory
import com.terapia.terasenior.domain.model.admin.UserProfile
import com.terapia.terasenior.domain.repository.admin.UserProfileRepository
import com.terapia.terasenior.domain.repository.patient.PatientRepository
import com.terapia.terasenior.domain.repository.results.ResultsRepository
import com.terapia.terasenior.domain.repository.therapy.TherapySessionRepository
import com.terapia.terasenior.domain.usecase.patient.UpdatePatientUseCase
import com.terapia.terasenior.domain.usecase.patient.UpdateTherapeuticProfileUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

sealed interface PatientDetailUiState {
    data object Loading : PatientDetailUiState
    data class Success(
        val patient: Patient,
        val therapeuticProfile: TherapeuticProfile?,
        val assessments: List<PatientAssessment> = emptyList(),
        val consents: List<Consent> = emptyList(),
        val discharges: List<PatientDischarge> = emptyList(),
        val occupationalHistory: OccupationalHistory? = null,
        val occupationalFollowUps: List<OccupationalFollowUp> = emptyList(),
        val manualActivityLogs: List<ManualActivityLog> = emptyList(),
        val sessionsHistory: List<PatientSessionHistory> = emptyList(),
        val treatedBy: List<UserProfile> = emptyList(), // Terapeutas que lo han atendido
        val entityProfessionals: List<UserProfile> = emptyList(), // Para el traspaso
        val rawResults: List<ActivityResult> = emptyList(),
        val historyPage: Int = 1,
        val historyPageSize: Int = 10,
        val isUpdating: Boolean = false
    ) : PatientDetailUiState
    data class Error(val message: String) : PatientDetailUiState
}

class PatientDetailViewModel(
    private val patientId: String,
    private val repository: PatientRepository,
    private val resultsRepository: ResultsRepository,
    private val therapyRepository: TherapySessionRepository,
    private val userRepository: UserProfileRepository,
    private val updatePatientUseCase: UpdatePatientUseCase,
    private val updateTherapeuticProfileUseCase: UpdateTherapeuticProfileUseCase,
    private val currentProfessionalId: String,
    private val currentProfessionalName: String,
    private val currentProfessionalRole: String
) : ViewModel() {

    internal val reportAuthorId: String get() = currentProfessionalId
    internal val reportAuthorName: String get() = currentProfessionalName

    private val _uiState = MutableStateFlow<PatientDetailUiState>(PatientDetailUiState.Loading)
    val uiState: StateFlow<PatientDetailUiState> = _uiState.asStateFlow()

    init {
        loadPatientData()
    }

    fun loadPatientData() {
        viewModelScope.launch {
            _uiState.value = PatientDetailUiState.Loading
            
            repository.logAccess(patientId, "ACCESS_DETAIL")

            val patientResult = repository.getPatientById(patientId)
            val profileResult = repository.getTherapeuticProfile(patientId)
            val assessmentsResult = repository.getPatientAssessments(patientId)
            val consentsResult = repository.getConsents(patientId)
            val dischargesResult = repository.getPatientDischarges(patientId)
            val occupationalHistoryResult = repository.getOccupationalHistory(patientId)
            val occupationalFollowUpsResult = repository.getOccupationalFollowUps(patientId)
            val manualActivityLogsResult = repository.getManualActivityLogs(patientId)
            val resultsResult = resultsRepository.getPatientResults(patientId).first()
            val sessionsResult = therapyRepository.getPatientSessions(patientId).first()

            patientResult.onSuccess { patient ->
                if (patient != null) {
                    val allResults = resultsResult.getOrDefault(emptyList())
                    val allSessions = sessionsResult.getOrDefault(emptyList())
                    
                    // Obtener lista única de terapeutas de las sesiones
                    val treatedByIds = allSessions.map { it.therapistId }.distinct()
                    val treatedBy = mutableListOf<UserProfile>()
                    treatedByIds.forEach { tid ->
                        userRepository.getUserProfileById(tid).onSuccess { prof -> 
                            if (prof != null) treatedBy.add(prof)
                        }
                    }

                    // Cargar profesionales de la misma entidad para traspaso
                    val entityProfs = userRepository.getUserProfiles(patient.entityId).getOrDefault(emptyList())

                    // Mapear resultados a sus sesiones
                    val history = allSessions.map { session ->
                        val sessionResults = allResults.filter { it.sessionId == session.id }
                        PatientSessionHistory(
                            session = session,
                            results = sessionResults,
                            groupedByCategory = groupResultsByCategory(sessionResults)
                        )
                    }

                    _uiState.value = PatientDetailUiState.Success(
                        patient = patient,
                        therapeuticProfile = profileResult.getOrNull(),
                        assessments = assessmentsResult.getOrDefault(emptyList()).sortedByDescending { it.createdAt },
                        consents = consentsResult.getOrDefault(emptyList()),
                        discharges = dischargesResult.getOrDefault(emptyList()).sortedByDescending { it.dischargeDate },
                        occupationalHistory = occupationalHistoryResult.getOrNull(),
                        occupationalFollowUps = occupationalFollowUpsResult.getOrDefault(emptyList()).sortedByDescending { it.followUpDate },
                        manualActivityLogs = manualActivityLogsResult.getOrDefault(emptyList()).sortedByDescending { it.activityDate },
                        sessionsHistory = history,
                        treatedBy = treatedBy,
                        entityProfessionals = entityProfs,
                        rawResults = allResults
                    )
                } else {
                    _uiState.value = PatientDetailUiState.Error("Paciente no encontrado")
                }
            }.onFailure { e ->
                _uiState.value = PatientDetailUiState.Error(e.message ?: "Error desconocido")
            }
        }
    }

    private fun groupResultsByCategory(results: List<ActivityResult>): Map<String, List<ActivityResult>> {
        return results.groupBy { result ->
            when {
                result.activityType.startsWith("orientation") -> "Orientación"
                result.activityType.startsWith("attention") || result.activityType == "number_search" -> "Atención"
                result.activityType.startsWith("memory") -> "Memoria"
                result.activityType.startsWith("language") -> "Lenguaje"
                result.activityType.startsWith("executive") || result.activityType.startsWith("calculation") -> "FF.EE. / Cálculo"
                result.activityType.startsWith("perception") -> "Percepción"
                result.activityType.startsWith("literacy") -> "Lectoescritura"
                else -> "Otros"
            }
        }
    }

    fun updatePatient(patient: Patient) {
        viewModelScope.launch {
            setUpdating(true)
            updatePatientUseCase(patient)
                .onSuccess { loadPatientData() }
                .onFailure { setUpdating(false) }
        }
    }

    fun updateClinicalProfile(profile: TherapeuticProfile) {
        viewModelScope.launch {
            setUpdating(true)
            updateTherapeuticProfileUseCase(profile)
                .onSuccess { loadPatientData() }
                .onFailure { setUpdating(false) }
        }
    }

    fun saveAssessment(assessment: PatientAssessment) {
        viewModelScope.launch {
            setUpdating(true)
            val now = assessment.copy(
                patientId = patientId,
                authorId = if (assessment.id.isBlank()) currentProfessionalId else assessment.authorId,
                authorName = if (assessment.id.isBlank()) currentProfessionalName else assessment.authorName,
                authorRole = if (assessment.id.isBlank()) currentProfessionalRole else assessment.authorRole,
                updatedByName = currentProfessionalName,
                updatedByRole = currentProfessionalRole
            )
            val result = if (assessment.id.isBlank()) repository.createPatientAssessment(now) else repository.updatePatientAssessment(now)
            result.onSuccess { loadPatientData() }.onFailure { setUpdating(false) }
        }
    }

    fun discontinueAssessment(assessment: PatientAssessment) {
        saveAssessment(assessment.copy(
            status = "DISCONTINUED",
            discontinuedByName = currentProfessionalName
        ))
    }

    fun saveDischarge(discharge: PatientDischarge) {
        viewModelScope.launch {
            setUpdating(true)
            val saved = discharge.copy(
                patientId = patientId,
                authorId = currentProfessionalId,
                authorName = currentProfessionalName,
                authorRole = currentProfessionalRole
            )
            repository.createPatientDischarge(saved)
                .onSuccess { loadPatientData() }
                .onFailure { setUpdating(false) }
        }
    }

    fun saveOccupationalHistory(history: OccupationalHistory) {
        viewModelScope.launch {
            setUpdating(true)
            repository.saveOccupationalHistory(history.copy(
                patientId = patientId,
                authorId = currentProfessionalId,
                authorName = currentProfessionalName,
                authorRole = currentProfessionalRole
            )).onSuccess { loadPatientData() }.onFailure { setUpdating(false) }
        }
    }

    fun saveOccupationalFollowUp(followUp: OccupationalFollowUp) {
        viewModelScope.launch {
            setUpdating(true)
            repository.createOccupationalFollowUp(followUp.copy(
                patientId = patientId,
                authorId = currentProfessionalId,
                authorName = currentProfessionalName,
                authorRole = currentProfessionalRole,
                signatureName = followUp.signatureName?.ifBlank { currentProfessionalName } ?: currentProfessionalName
            )).onSuccess { loadPatientData() }.onFailure { setUpdating(false) }
        }
    }

    fun saveManualActivityLog(log: ManualActivityLog) {
        viewModelScope.launch {
            setUpdating(true)
            repository.createManualActivityLog(log.copy(
                patientId = patientId,
                authorId = currentProfessionalId,
                authorName = currentProfessionalName,
                authorRole = currentProfessionalRole
            )).onSuccess { loadPatientData() }.onFailure { setUpdating(false) }
        }
    }

    fun setHistoryPage(page: Int) {
        val current = _uiState.value
        if (current is PatientDetailUiState.Success) {
            _uiState.value = current.copy(historyPage = page)
        }
    }

    fun transferPatient(newTherapistId: String) {
        val state = _uiState.value
        if (state is PatientDetailUiState.Success) {
            viewModelScope.launch {
                setUpdating(true)
                val updatedPatient = state.patient.copy(assignedTherapistId = newTherapistId)
                updatePatientUseCase(updatedPatient).onSuccess {
                    loadPatientData()
                }.onFailure { setUpdating(false) }
            }
        }
    }

    private fun setUpdating(updating: Boolean) {
        val current = _uiState.value
        if (current is PatientDetailUiState.Success) {
            _uiState.value = current.copy(isUpdating = updating)
        }
    }
}

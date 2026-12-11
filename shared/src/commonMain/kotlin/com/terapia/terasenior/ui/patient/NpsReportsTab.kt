package com.terapia.terasenior.ui.patient

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.terapia.terasenior.domain.model.patient.Patient
import com.terapia.terasenior.data.repository.admin.SupabaseEntityRepository
import com.terapia.terasenior.supabase
import com.terapia.terasenior.ui.components.DateInputField
import com.terapia.terasenior.ui.components.SpanishPhoneField
import com.terapia.terasenior.ui.components.LocalTeraseniorLayout
import com.terapia.terasenior.util.DateUtils
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.launch

@Composable
internal fun NpsReportsTab(patient: Patient, authorId: String, authorName: String) {
    var reports by remember(patient.id) { mutableStateOf<List<NpsReportRecord>>(emptyList()) }
    var loading by remember(patient.id) { mutableStateOf(true) }
    var loadError by remember(patient.id) { mutableStateOf(false) }
    var showEditor by remember { mutableStateOf(false) }
    var preview by remember { mutableStateOf<NpsReportRecord?>(null) }
    var saving by remember { mutableStateOf(false) }
    var saveError by remember { mutableStateOf<String?>(null) }
    var centerName by remember(patient.entityId) { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val scroll = rememberScrollState()

    suspend fun refresh() {
        loading = true
        val result = runCatching {
            supabase.postgrest["patient_nps_reports"].select { filter { eq("patient_id", patient.id) } }
                .decodeList<NpsReportRecord>().sortedWith(compareByDescending<NpsReportRecord> { it.reportDate }.thenByDescending { it.createdAt })
        }
        result.onSuccess { reports = it; loadError = false }.onFailure { loadError = true }
        loading = false
    }
    LaunchedEffect(patient.id) { refresh() }
    LaunchedEffect(patient.entityId) {
        centerName = SupabaseEntityRepository().getEntityById(patient.entityId).getOrNull()?.name.orEmpty()
    }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) {
                Text("Informes para neuropsicología", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Informes guardados de esta persona", style = MaterialTheme.typography.bodySmall)
            }
            Button(onClick = { saveError = null; showEditor = true }, enabled = !saving) {
                Icon(Icons.Default.Add, null); Spacer(Modifier.width(6.dp)); Text("Nuevo informe")
            }
        }
        when {
            loading -> CircularProgressIndicator()
            loadError -> {
                Text("No se han podido cargar los informes. Comprueba la conexión e inténtalo de nuevo.", color = MaterialTheme.colorScheme.error)
                TextButton(onClick = { scope.launch { refresh() } }) { Text("Volver a intentar") }
            }
            reports.isEmpty() -> Text("Todavía no hay informes guardados.")
            else -> Row(Modifier.weight(1f).fillMaxWidth()) {
                Column(Modifier.weight(1f).fillMaxHeight().verticalScroll(scroll), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    reports.forEach { report ->
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp)) {
                                Text("Informe · ${DateUtils.toUserFormat(report.reportDate)}", fontWeight = FontWeight.Bold)
                                Text("Profesional: ${report.content.signatureName}", style = MaterialTheme.typography.bodySmall)
                                Row {
                                    TextButton(onClick = { preview = report }) { Text("Ver informe") }
                                    if (dischargePrintingAvailable()) TextButton(onClick = { printDischargeText(npsPrintText(report.content)) }) {
                                        Icon(Icons.Default.Print, null); Spacer(Modifier.width(6.dp)); Text("Imprimir")
                                    }
                                }
                            }
                        }
                    }
                }
                NpsVerticalScrollBar(scroll)
            }
        }
    }
    if (showEditor) {
        NpsReportEditor(patient, authorName, centerName, saving, saveError,
            onDismiss = { if (!saving) showEditor = false },
            onSave = { content ->
                saveError = null
                saving = true
                scope.launch {
                    val result = runCatching {
                        val record = NpsReportCreate(patientId = patient.id, authorId = authorId, authorName = authorName,
                            reportDate = requireNotNull(DateUtils.toDbFormat(content.reportDate)), content = content)
                        supabase.postgrest["patient_nps_reports"].insert(record)
                    }
                    saving = false
                    result.onSuccess {
                        showEditor = false
                        preview = NpsReportRecord(patientId = patient.id, authorId = authorId, authorName = authorName,
                            reportDate = requireNotNull(DateUtils.toDbFormat(content.reportDate)), content = content)
                        refresh()
                    }
                        .onFailure { saveError = "No se ha podido guardar el informe. Comprueba la conexión y vuelve a intentarlo." }
                }
            })
    }
    preview?.let { record ->
        AlertDialog(onDismissRequest = { preview = null }, title = { Text("Informe para neuropsicología") },
            text = {
                val previewScroll = rememberScrollState()
                Row(Modifier.fillMaxWidth().heightIn(max = 500.dp)) {
                    Text(npsPrintText(record.content), Modifier.weight(1f).verticalScroll(previewScroll))
                    NpsVerticalScrollBar(previewScroll)
                }
            },
            confirmButton = { if (dischargePrintingAvailable()) TextButton(onClick = { printDischargeText(npsPrintText(record.content)) }) { Text("Imprimir") } },
            dismissButton = { TextButton(onClick = { preview = null }) { Text("Cerrar") } })
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun NpsReportEditor(patient: Patient, authorName: String, centerName: String, saving: Boolean, saveError: String?, onDismiss: () -> Unit, onSave: (NpsReportContent) -> Unit) {
    var data by remember(patient.id) { mutableStateOf(initialNpsContent(patient, authorName, centerName)) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var provinceExpanded by remember { mutableStateOf(false) }
    val scroll = rememberScrollState()
    val layout = LocalTeraseniorLayout.current
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth(if (layout.isCompactWidth) 0.96f else 0.78f).widthIn(max = 1000.dp)
                .fillMaxHeight(if (layout.isCompactHeight) 0.94f else 0.88f).heightIn(max = 860.dp)) {
            Column(Modifier.padding(if (layout.isCompactHeight) 16.dp else 24.dp)) {
                Text("Nuevo informe para neuropsicología", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Completa los apartados necesarios. Las fechas se escriben en formato DD-MM-AAAA.", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(12.dp))
                Row(Modifier.weight(1f).fillMaxWidth()) {
                    Column(Modifier.weight(1f).fillMaxHeight().verticalScroll(scroll), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Datos de la persona", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        NpsField("Centro", data.center) { data = data.copy(center = it) }
                        NpsField("Nombre y apellidos *", data.patientName) { data = data.copy(patientName = it) }
                        DateInputField("Fecha de nacimiento", data.birthDate) { data = data.copy(birthDate = it) }
                        NpsField("Domicilio", data.address) { data = data.copy(address = it) }
                        NpsField("Población", data.city.orEmpty()) { data = data.copy(city = it) }
                        ExposedDropdownMenuBox(expanded = provinceExpanded, onExpandedChange = { provinceExpanded = it }) {
                            OutlinedTextField(value = data.province.orEmpty(), onValueChange = {}, readOnly = true,
                                label = { Text("Provincia") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = provinceExpanded) },
                                modifier = Modifier.fillMaxWidth().menuAnchor())
                            ExposedDropdownMenu(expanded = provinceExpanded, onDismissRequest = { provinceExpanded = false }) {
                                DropdownMenuItem(text = { Text("Sin seleccionar") }, onClick = { data = data.copy(province = ""); provinceExpanded = false })
                                patientProvinces.forEach { name -> DropdownMenuItem(text = { Text(name) }, onClick = { data = data.copy(province = name); provinceExpanded = false }) }
                            }
                        }
                        NpsField("Código postal", data.postalCode.orEmpty()) { data = data.copy(postalCode = it) }
                        SpanishPhoneField("Teléfono fijo o móvil", data.phone) { data = data.copy(phone = it) }
                        DateInputField("Fecha de valoración CEDEC", data.assessmentDate) { data = data.copy(assessmentDate = it) }
                        DateInputField("Fecha de llegada al servicio", data.arrivalDate) { data = data.copy(arrivalDate = it) }
                        DateInputField("Fecha de inicio de intervención", data.interventionDate) { data = data.copy(interventionDate = it) }
                        HorizontalDivider()
                        Text("Plan terapéutico", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        NpsField("Frecuencia de sesiones", data.frequency) { data = data.copy(frequency = it) }
                        NpsField("Número de sesiones pautadas", data.prescribedSessions) { data = data.copy(prescribedSessions = it) }
                        NpsField("Número de sesiones realizadas", data.completedSessions) { data = data.copy(completedSessions = it) }
                        Text("Selecciona las opciones que correspondan; puedes dejar apartados sin valorar.", style = MaterialTheme.typography.bodySmall)
                        NpsChoices("Puntualidad", listOf("Necesita acompañamiento", "Viene cuando quiere", "A veces llega tarde", "Buena"), data.punctuality) { data = data.copy(punctuality = it) }
                        NpsChoices("Aspecto general", listOf("Descuidado", "Un poco descuidado", "Arreglado", "Bien arreglado"), data.appearance) { data = data.copy(appearance = it) }
                        NpsChoices("Comunicación", listOf("Habla cuando se le dice", "No respeta el turno", "Monopoliza la conversación", "Espontaneidad y respeto del turno"), data.communication) { data = data.copy(communication = it) }
                        NpsChoices("Atención", listOf("Se distrae", "Hay que repetir las cosas varias veces", "Se asegura de lo que ha de hacer", "Está pendiente"), data.attention) { data = data.copy(attention = it) }
                        NpsChoices("Motivación", listOf("Indiferente", "Poco motivado", "Motivado", "Buena"), data.motivation) { data = data.copy(motivation = it) }
                        NpsChoices("Estado de ánimo", listOf("Apático", "Irritable", "Ansioso", "Alegre"), data.mood) { data = data.copy(mood = it) }
                        NpsChoices("Integración", listOf("Aislado", "Habla superficialmente con compañeros", "Se alía con compañeros", "Comunicación fácil"), data.integration) { data = data.copy(integration = it) }
                        NpsField("Observaciones", data.observations, 3) { data = data.copy(observations = it) }
                        NpsField("Evolución", data.evolution, 4) { data = data.copy(evolution = it) }
                        NpsField("Recomendaciones", data.recommendations, 4) { data = data.copy(recommendations = it) }
                        NpsField("Profesional que firma *", data.signatureName) { data = data.copy(signatureName = it) }
                        DateInputField("Fecha del informe *", data.reportDate) { data = data.copy(reportDate = it) }
                        validationError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        saveError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    }
                    NpsVerticalScrollBar(scroll)
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss, enabled = !saving) { Text("Cancelar") }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = { validationError = npsValidationError(data); if (validationError == null) onSave(data) }, enabled = !saving) {
                        Text(if (saving) "Guardando…" else "Guardar informe")
                    }
                }
                if (validationError != null || saveError != null) Text(validationError ?: saveError.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun NpsField(label: String, value: String, minLines: Int = 1, onChange: (String) -> Unit) {
    OutlinedTextField(value = value, onValueChange = onChange, label = { Text(label) }, modifier = Modifier.fillMaxWidth(), minLines = minLines, singleLine = minLines == 1)
}

@Composable
private fun NpsChoices(label: String, options: List<String>, selected: List<String>, onChange: (List<String>) -> Unit) {
    Column {
        Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        options.forEach { option ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = option in selected, onCheckedChange = { checked -> onChange(if (checked) selected + option else selected - option) })
                Text(option)
            }
        }
    }
}

@Composable
private fun NpsVerticalScrollBar(scroll: ScrollState) {
    if (scroll.maxValue <= 0) return
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    Spacer(Modifier.width(8.dp))
    BoxWithConstraints(Modifier.width(28.dp).fillMaxHeight()) {
        val height = with(density) { maxHeight.toPx() }
        val thumb = (height * scroll.viewportSize.toFloat() / (scroll.viewportSize + scroll.maxValue)).coerceIn(minOf(with(density) { 40.dp.toPx() }, height), height)
        val travel = (height - thumb).coerceAtLeast(0f)
        val offset = travel * scroll.value / scroll.maxValue
        Box(Modifier.align(Alignment.Center).width(6.dp).fillMaxHeight().clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.surfaceVariant))
        Box(Modifier.align(Alignment.TopCenter).offset(y = with(density) { offset.toDp() }).width(12.dp).height(with(density) { thumb.toDp() })
            .clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.primary).pointerInput(scroll.maxValue, travel) {
                detectDragGestures { change, drag -> change.consume(); if (travel > 0) scope.launch { scroll.scrollBy(drag.y * scroll.maxValue / travel) } }
            })
    }
}

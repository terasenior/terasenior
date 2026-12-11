package com.terapia.terasenior.treatment.ui

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.terapia.terasenior.ui.components.accessibility.SpeechManager
import com.terapia.terasenior.ui.components.LocalTeraseniorLayout
import com.terapia.terasenior.treatment.repository.RealisticExerciseImageCatalog
import org.jetbrains.compose.resources.painterResource
import terasenior.shared.generated.resources.Res
import terasenior.shared.generated.resources.realistic_apple
import terasenior.shared.generated.resources.realistic_banana
import terasenior.shared.generated.resources.realistic_book
import terasenior.shared.generated.resources.realistic_bus
import terasenior.shared.generated.resources.realistic_cat
import terasenior.shared.generated.resources.realistic_chair
import terasenior.shared.generated.resources.realistic_clock
import terasenior.shared.generated.resources.realistic_cup
import terasenior.shared.generated.resources.realistic_dog
import terasenior.shared.generated.resources.realistic_hand
import terasenior.shared.generated.resources.realistic_phone
import terasenior.shared.generated.resources.realistic_week_calendar
import terasenior.shared.generated.resources.realistic_seasons
import terasenior.shared.generated.resources.realistic_seasons_landscape
import terasenior.shared.generated.resources.realistic_daily_calendar
import terasenior.shared.generated.resources.realistic_after_lunch
import terasenior.shared.generated.resources.realistic_dinner_night
import terasenior.shared.generated.resources.realistic_sunrise
import terasenior.shared.generated.resources.realistic_early_morning
import terasenior.shared.generated.resources.realistic_year_calendar
import terasenior.shared.generated.resources.realistic_year_months_landscape
import terasenior.shared.generated.resources.realistic_appointment_calendar
import terasenior.shared.generated.resources.realistic_emotions
import terasenior.shared.generated.resources.realistic_home_community
import terasenior.shared.generated.resources.memory_use_tools
import terasenior.shared.generated.resources.memory_use_01
import terasenior.shared.generated.resources.memory_use_02
import terasenior.shared.generated.resources.memory_use_03
import terasenior.shared.generated.resources.memory_use_04
import terasenior.shared.generated.resources.memory_use_05
import terasenior.shared.generated.resources.memory_use_06
import terasenior.shared.generated.resources.memory_use_07
import terasenior.shared.generated.resources.memory_use_08
import terasenior.shared.generated.resources.memory_use_09
import terasenior.shared.generated.resources.memory_use_10
import terasenior.shared.generated.resources.memory_use_11
import terasenior.shared.generated.resources.memory_use_12
import terasenior.shared.generated.resources.memory_use_13
import terasenior.shared.generated.resources.memory_use_14
import terasenior.shared.generated.resources.memory_use_15
import terasenior.shared.generated.resources.memory_use_16
import terasenior.shared.generated.resources.memory_use_17
import terasenior.shared.generated.resources.memory_use_18
import terasenior.shared.generated.resources.memory_use_19
import terasenior.shared.generated.resources.memory_use_20
import terasenior.shared.generated.resources.memory_use_21
import terasenior.shared.generated.resources.memory_use_22
import terasenior.shared.generated.resources.memory_use_23
import terasenior.shared.generated.resources.memory_use_24
import terasenior.shared.generated.resources.memory_use_25
import terasenior.shared.generated.resources.memory_use_26
import terasenior.shared.generated.resources.memory_use_27
import terasenior.shared.generated.resources.memory_use_28
import terasenior.shared.generated.resources.memory_use_29
import terasenior.shared.generated.resources.memory_use_30
import terasenior.shared.generated.resources.memory_use_31
import terasenior.shared.generated.resources.memory_use_32
import terasenior.shared.generated.resources.memory_use_33
import terasenior.shared.generated.resources.memory_use_34
import terasenior.shared.generated.resources.memory_use_35
import terasenior.shared.generated.resources.memory_use_36
import terasenior.shared.generated.resources.memory_use_37
import terasenior.shared.generated.resources.memory_use_38
import terasenior.shared.generated.resources.memory_use_39
import terasenior.shared.generated.resources.memory_use_40
import terasenior.shared.generated.resources.memory_use_41
import terasenior.shared.generated.resources.memory_use_42
import terasenior.shared.generated.resources.memory_use_43
import terasenior.shared.generated.resources.memory_use_44
import terasenior.shared.generated.resources.memory_use_45
import terasenior.shared.generated.resources.memory_use_46
import terasenior.shared.generated.resources.memory_use_47
import terasenior.shared.generated.resources.memory_use_48
import terasenior.shared.generated.resources.memory_use_49
import terasenior.shared.generated.resources.memory_use_50

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrientationGame(
    viewModel: OrientationViewModel,
    patientId: String?,
    professionalId: String?,
    appointmentId: String?,
    onBack: () -> Unit,
    onCompleted: () -> Boolean
) {
    val state by viewModel.uiState.collectAsState()
    val layout = LocalTeraseniorLayout.current
    val compactHeight = layout.isCompactHeight
    val speechManager = remember { SpeechManager() }
    val isExecutiveExercise = state.currentType.startsWith("guided_executive_")
    val isLiteracyExercise = state.currentType.startsWith("guided_literacy_")
    val isPerceptionExercise = state.currentType.startsWith("guided_perception_")
    val isLanguageExercise = state.currentType.startsWith("guided_language_")
    val isAttentionExercise = state.currentType.startsWith("guided_attention_")
    val isMemoryExercise = state.currentType.startsWith("guided_memory_")
    val isOrientationExercise = state.currentType.startsWith("guided_orientation_")
    val isSeasonExercise = state.currentType.startsWith("guided_orientation_season_")
    var completionDispatched by remember(state.currentType, state.startTimeMs) { mutableStateOf(false) }
    var navigationStatus by remember(state.currentType, state.startTimeMs) { mutableStateOf("pendiente") }

    LaunchedEffect(state.questionText) {
        if (state.questionText.isNotEmpty()) {
            speechManager.speak(state.questionText)
        }
    }

    SideEffect {
        if (state.isCompleted && !completionDispatched) {
            completionDispatched = true
            navigationStatus = try {
                if (onCompleted()) "avance aceptado" else "avance rechazado"
            } catch (error: Throwable) {
                "error: ${error.message ?: "excepción sin detalle"}"
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { speechManager.stop() }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = (if (compactHeight) {
                Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            } else {
                Modifier.fillMaxSize()
            }).padding(if (compactHeight) 12.dp else 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Barra de Navegación Profesional
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = MaterialTheme.colorScheme.error)
                }
                Text(
                    when {
                        isExecutiveExercise -> "Funciones Ejecutivas"
                        isLiteracyExercise -> "Lectoescritura"
                        isPerceptionExercise -> "Percepción"
                        isLanguageExercise -> "Lenguaje"
                        isAttentionExercise -> "Atención"
                        isMemoryExercise -> "Memoria"
                        isOrientationExercise -> "Orientación"
                        else -> "Orientación de Realidad"
                    },
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                IconButton(onClick = { speechManager.speak(state.questionText) }) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Repetir")
                }
            }

            Spacer(modifier = Modifier.height(if (compactHeight) 12.dp else 48.dp))

            // Pregunta (v1.3.39: Ajuste de altura para visibilidad de botones)
            Card(
                modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp).padding(horizontal = 16.dp),
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Box(modifier = Modifier.fillMaxWidth().padding(if (compactHeight) 16.dp else 24.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = if (state.questionText.isBlank()) "Cargando..." else state.questionText,
                        textAlign = TextAlign.Center,
                        style = (if (compactHeight) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium).copy(fontWeight = FontWeight.Black),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(if (compactHeight) 12.dp else 24.dp))

            state.imageUrl?.let { imageUrl ->
                val isLandscapeImage = imageUrl == RealisticExerciseImageCatalog.memoryUseTools || imageUrl == RealisticExerciseImageCatalog.seasonsLandscape ||
                    imageUrl == RealisticExerciseImageCatalog.yearMonthsLandscape
                val landscapeAspectRatio = when (imageUrl) {
                    RealisticExerciseImageCatalog.memoryUseTools -> 2f
                    RealisticExerciseImageCatalog.seasonsLandscape -> 1672f / 940f
                    RealisticExerciseImageCatalog.yearMonthsLandscape -> 2172f / 724f
                    else -> 1f
                }
                val landscapeMaxWidth = when (imageUrl) {
                    RealisticExerciseImageCatalog.memoryUseTools -> if (compactHeight) 320.dp else 460.dp
                    RealisticExerciseImageCatalog.seasonsLandscape -> if (compactHeight) 320.dp else 500.dp
                    else -> 620.dp
                }
                Card(
                    modifier = if (isLandscapeImage) {
                        Modifier
                            .widthIn(max = landscapeMaxWidth)
                            .fillMaxWidth()
                            .aspectRatio(landscapeAspectRatio)
                    } else {
                        Modifier.size(if (compactHeight) 150.dp else 210.dp)
                    },
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Image(
                        painter = painterResource(realisticPainterFor(imageUrl)),
                        contentDescription = "Imagen de apoyo para la actividad",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = if (isLandscapeImage) ContentScale.Fit else ContentScale.Crop
                    )
                }
                Text(
                    text = RealisticExerciseImageCatalog.supportText(imageUrl),
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Opciones (v1.3.39: Rejilla optimizada y siempre visible)
            Box(
                modifier = (if (compactHeight) {
                    Modifier.fillMaxWidth().height(232.dp)
                } else {
                    Modifier.fillMaxWidth().weight(1f)
                }).widthIn(max = 800.dp)
            ) {
                if (state.options.isEmpty() && !state.isCompleted) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (!state.isCompleted) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(if (isSeasonExercise) 10.dp else 16.dp),
                        contentPadding = PaddingValues(if (isSeasonExercise) 10.dp else 16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(state.options) { option ->
                            val isCorrect = state.isCorrect == true && option == state.correctAnswer
                            val isError = state.isCorrect == false && option != state.correctAnswer

                            Button(
                                onClick = { viewModel.onOptionSelected(option, patientId, professionalId, appointmentId) },
                                modifier = Modifier.height(if (compactHeight || isSeasonExercise) 72.dp else 80.dp).fillMaxWidth(),
                                shape = RoundedCornerShape(24.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = when {
                                        isCorrect -> Color(0xFF4CAF50)
                                        isError -> Color(0xFFF44336)
                                        else -> MaterialTheme.colorScheme.secondaryContainer
                                    },
                                    contentColor = when {
                                        isCorrect || isError -> Color.White
                                        else -> MaterialTheme.colorScheme.onSecondaryContainer
                                    }
                                )
                            ) {
                                Text(option, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }

            // Feedback de Éxito
            AnimatedVisibility(visible = state.isCompleted) {
                Card(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 500.dp).padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFC8E6C9)),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Text(
                        text = if (isExecutiveExercise) "¡Excelente! Has completado la actividad." else "¡Excelente! Has completado la orientación de hoy.",
                        modifier = Modifier.padding(20.dp).fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        color = Color(0xFF1B5E20),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(if (compactHeight) 12.dp else 32.dp))
        }
    }
}

private fun realisticPainterFor(imageUrl: String) = when (imageUrl) {
    RealisticExerciseImageCatalog.memoryUseImages[0] -> Res.drawable.memory_use_01
    RealisticExerciseImageCatalog.memoryUseImages[1] -> Res.drawable.memory_use_02
    RealisticExerciseImageCatalog.memoryUseImages[2] -> Res.drawable.memory_use_03
    RealisticExerciseImageCatalog.memoryUseImages[3] -> Res.drawable.memory_use_04
    RealisticExerciseImageCatalog.memoryUseImages[4] -> Res.drawable.memory_use_05
    RealisticExerciseImageCatalog.memoryUseImages[5] -> Res.drawable.memory_use_06
    RealisticExerciseImageCatalog.memoryUseImages[6] -> Res.drawable.memory_use_07
    RealisticExerciseImageCatalog.memoryUseImages[7] -> Res.drawable.memory_use_08
    RealisticExerciseImageCatalog.memoryUseImages[8] -> Res.drawable.memory_use_09
    RealisticExerciseImageCatalog.memoryUseImages[9] -> Res.drawable.memory_use_10
    RealisticExerciseImageCatalog.memoryUseImages[10] -> Res.drawable.memory_use_11
    RealisticExerciseImageCatalog.memoryUseImages[11] -> Res.drawable.memory_use_12
    RealisticExerciseImageCatalog.memoryUseImages[12] -> Res.drawable.memory_use_13
    RealisticExerciseImageCatalog.memoryUseImages[13] -> Res.drawable.memory_use_14
    RealisticExerciseImageCatalog.memoryUseImages[14] -> Res.drawable.memory_use_15
    RealisticExerciseImageCatalog.memoryUseImages[15] -> Res.drawable.memory_use_16
    RealisticExerciseImageCatalog.memoryUseImages[16] -> Res.drawable.memory_use_17
    RealisticExerciseImageCatalog.memoryUseImages[17] -> Res.drawable.memory_use_18
    RealisticExerciseImageCatalog.memoryUseImages[18] -> Res.drawable.memory_use_19
    RealisticExerciseImageCatalog.memoryUseImages[19] -> Res.drawable.memory_use_20
    RealisticExerciseImageCatalog.memoryUseImages[20] -> Res.drawable.memory_use_21
    RealisticExerciseImageCatalog.memoryUseImages[21] -> Res.drawable.memory_use_22
    RealisticExerciseImageCatalog.memoryUseImages[22] -> Res.drawable.memory_use_23
    RealisticExerciseImageCatalog.memoryUseImages[23] -> Res.drawable.memory_use_24
    RealisticExerciseImageCatalog.memoryUseImages[24] -> Res.drawable.memory_use_25
    RealisticExerciseImageCatalog.memoryUseImages[25] -> Res.drawable.memory_use_26
    RealisticExerciseImageCatalog.memoryUseImages[26] -> Res.drawable.memory_use_27
    RealisticExerciseImageCatalog.memoryUseImages[27] -> Res.drawable.memory_use_28
    RealisticExerciseImageCatalog.memoryUseImages[28] -> Res.drawable.memory_use_29
    RealisticExerciseImageCatalog.memoryUseImages[29] -> Res.drawable.memory_use_30
    RealisticExerciseImageCatalog.memoryUseImages[30] -> Res.drawable.memory_use_31
    RealisticExerciseImageCatalog.memoryUseImages[31] -> Res.drawable.memory_use_32
    RealisticExerciseImageCatalog.memoryUseImages[32] -> Res.drawable.memory_use_33
    RealisticExerciseImageCatalog.memoryUseImages[33] -> Res.drawable.memory_use_34
    RealisticExerciseImageCatalog.memoryUseImages[34] -> Res.drawable.memory_use_35
    RealisticExerciseImageCatalog.memoryUseImages[35] -> Res.drawable.memory_use_36
    RealisticExerciseImageCatalog.memoryUseImages[36] -> Res.drawable.memory_use_37
    RealisticExerciseImageCatalog.memoryUseImages[37] -> Res.drawable.memory_use_38
    RealisticExerciseImageCatalog.memoryUseImages[38] -> Res.drawable.memory_use_39
    RealisticExerciseImageCatalog.memoryUseImages[39] -> Res.drawable.memory_use_40
    RealisticExerciseImageCatalog.memoryUseImages[40] -> Res.drawable.memory_use_41
    RealisticExerciseImageCatalog.memoryUseImages[41] -> Res.drawable.memory_use_42
    RealisticExerciseImageCatalog.memoryUseImages[42] -> Res.drawable.memory_use_43
    RealisticExerciseImageCatalog.memoryUseImages[43] -> Res.drawable.memory_use_44
    RealisticExerciseImageCatalog.memoryUseImages[44] -> Res.drawable.memory_use_45
    RealisticExerciseImageCatalog.memoryUseImages[45] -> Res.drawable.memory_use_46
    RealisticExerciseImageCatalog.memoryUseImages[46] -> Res.drawable.memory_use_47
    RealisticExerciseImageCatalog.memoryUseImages[47] -> Res.drawable.memory_use_48
    RealisticExerciseImageCatalog.memoryUseImages[48] -> Res.drawable.memory_use_49
    RealisticExerciseImageCatalog.memoryUseImages[49] -> Res.drawable.memory_use_50
    RealisticExerciseImageCatalog.memoryUseTools -> Res.drawable.memory_use_tools
    RealisticExerciseImageCatalog.apple -> Res.drawable.realistic_apple
    RealisticExerciseImageCatalog.banana -> Res.drawable.realistic_banana
    RealisticExerciseImageCatalog.dog -> Res.drawable.realistic_dog
    RealisticExerciseImageCatalog.cat -> Res.drawable.realistic_cat
    RealisticExerciseImageCatalog.clock -> Res.drawable.realistic_clock
    RealisticExerciseImageCatalog.cup -> Res.drawable.realistic_cup
    RealisticExerciseImageCatalog.chair -> Res.drawable.realistic_chair
    RealisticExerciseImageCatalog.phone -> Res.drawable.realistic_phone
    RealisticExerciseImageCatalog.book -> Res.drawable.realistic_book
    RealisticExerciseImageCatalog.bus -> Res.drawable.realistic_bus
    RealisticExerciseImageCatalog.hand -> Res.drawable.realistic_hand
    RealisticExerciseImageCatalog.weekCalendar -> Res.drawable.realistic_week_calendar
    RealisticExerciseImageCatalog.seasons -> Res.drawable.realistic_seasons
    RealisticExerciseImageCatalog.seasonsLandscape -> Res.drawable.realistic_seasons_landscape
    RealisticExerciseImageCatalog.dailyCalendar -> Res.drawable.realistic_daily_calendar
    RealisticExerciseImageCatalog.afterLunch -> Res.drawable.realistic_after_lunch
    RealisticExerciseImageCatalog.dinnerNight -> Res.drawable.realistic_dinner_night
    RealisticExerciseImageCatalog.sunrise -> Res.drawable.realistic_sunrise
    RealisticExerciseImageCatalog.earlyMorning -> Res.drawable.realistic_early_morning
    RealisticExerciseImageCatalog.yearMonthsLandscape -> Res.drawable.realistic_year_months_landscape
    RealisticExerciseImageCatalog.appointmentCalendar -> Res.drawable.realistic_appointment_calendar
    RealisticExerciseImageCatalog.emotions -> Res.drawable.realistic_emotions
    RealisticExerciseImageCatalog.homeCommunity -> Res.drawable.realistic_home_community
    else -> Res.drawable.realistic_book
}

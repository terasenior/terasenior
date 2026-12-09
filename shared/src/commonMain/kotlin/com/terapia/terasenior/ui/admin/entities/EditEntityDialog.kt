package com.terapia.terasenior.ui.admin.entities

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.terapia.terasenior.domain.model.admin.Entity
import com.terapia.terasenior.ui.components.DateInputField
import com.terapia.terasenior.util.DateUtils

@Composable
fun EditEntityDialog(
    entity: Entity,
    onDismiss: () -> Unit,
    onConfirm: (Entity) -> Unit
) {
    var name by remember { mutableStateOf(entity.name) }
    var cif by remember { mutableStateOf(entity.cif) }
    var address by remember { mutableStateOf(entity.address ?: "") }
    var logoUrl by remember { mutableStateOf(entity.logoUrl ?: "") }
    var status by remember { mutableStateOf(entity.status) }
    var licenseExpiry by remember { mutableStateOf(DateUtils.toUserFormat(entity.licenseExpiresAt?.take(10))) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar Centro", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre del Centro") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = cif,
                    onValueChange = { cif = it },
                    label = { Text("CIF") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = logoUrl,
                    onValueChange = { logoUrl = it },
                    label = { Text("URL del Logo") },
                    placeholder = { Text("https://...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    supportingText = {
                        Text("Nota: Si el logo no aparece, puede ser por bloqueo de seguridad del servidor externo. Se recomienda subirlo a un servidor compatible (CORS).", fontSize = 10.sp)
                    }
                )

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Dirección") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                DateInputField("Vencimiento de licencia", licenseExpiry) { licenseExpiry = it }
                if (!DateUtils.isValidUserDate(licenseExpiry)) {
                    Text("Indica una fecha válida en formato DD-MM-AAAA.", color = MaterialTheme.colorScheme.error)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = status == "ACTIVE",
                        onClick = { status = "ACTIVE" },
                        label = { Text("ACTIVO") }
                    )
                    FilterChip(
                        selected = status == "INACTIVE",
                        onClick = { status = "INACTIVE" },
                        label = { Text("INACTIVO") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    )
                }

                if (status == "INACTIVE") {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "⚠️ Advertencia: Al desactivar esta entidad, se desactivará automáticamente el acceso a todos los usuarios vinculados.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    // Preserve the original timestamp when the displayed date was not edited.
                    val finalExpiry = if (licenseExpiry == DateUtils.toUserFormat(entity.licenseExpiresAt?.take(10))) {
                        entity.licenseExpiresAt
                    } else {
                        DateUtils.toDbFormat(licenseExpiry)
                    }
                    val finalLogo = if (logoUrl.isBlank()) null else logoUrl
                    onConfirm(entity.copy(
                        name = name, 
                        cif = cif, 
                        address = address, 
                        status = status,
                        licenseExpiresAt = finalExpiry,
                        logoUrl = finalLogo
                    ))
                },
                enabled = name.isNotBlank() && cif.isNotBlank() && DateUtils.isValidUserDate(licenseExpiry)
            ) {
                Text("Guardar Cambios")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        },
        shape = RoundedCornerShape(24.dp)
    )
}

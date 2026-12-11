package com.terapia.terasenior.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.terapia.terasenior.util.SpanishPhone

@Composable
fun SpanishPhoneField(label: String, value: String, onChange: (String) -> Unit) {
    val valid = SpanishPhone.isValid(value)
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        placeholder = { Text("Ej.: 612 345 678 o 924 123 456") },
        modifier = Modifier.widthIn(max = 400.dp).fillMaxWidth(),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        isError = !valid,
        supportingText = {
            Text(if (valid) "Fijo o móvil español: 9 cifras; prefijo +34 opcional."
                else "Introduce un fijo o móvil español válido de 9 cifras.",
                color = if (valid) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error)
        }
    )
}

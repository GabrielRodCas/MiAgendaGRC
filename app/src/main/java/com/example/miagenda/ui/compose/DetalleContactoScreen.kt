package com.example.miagenda.ui.compose

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.miagenda.Contacto
import com.example.miagenda.ui.theme.MiAgendaTheme

@Composable
fun DetalleContactoScreen(
    contacto: Contacto,
    onGuardar: (Contacto) -> Unit,
    onBorrar: (Contacto) -> Unit,
    modifier: Modifier = Modifier
) {
    // rememberSaveable guarda el estado al girar la pantalla
    var nombre by rememberSaveable(contacto.id) { mutableStateOf(contacto.nombre) }
    var telefono by rememberSaveable(contacto.id) { mutableStateOf(contacto.telefono) }
    var email by rememberSaveable(contacto.id) { mutableStateOf(contacto.email ?: "") }

    Column(
        modifier = modifier
            .padding(16.dp)
            .fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = telefono,
            onValueChange = { telefono = it },
            label = { Text("Teléfono") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = {
                    onGuardar(
                        contacto.copy(
                            nombre = nombre,
                            telefono = telefono,
                            email = if (email.isBlank()) null else email
                        )
                    )
                },
                enabled = nombre.isNotBlank(),
                modifier = Modifier.weight(1f)
            ) {
                Text("Guardar")
            }

            OutlinedButton(
                onClick = { onBorrar(contacto) },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Borrar")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DetalleContactoPreview() {
    MiAgendaTheme {
        DetalleContactoScreen(
            contacto = Contacto(id = "1", nombre = "Ana Pérez", telefono = "600111222", email = "ana@email.com"),
            onGuardar = {},
            onBorrar = {}
        )
    }
}
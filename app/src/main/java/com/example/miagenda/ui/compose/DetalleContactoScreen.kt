package com.example.miagenda.ui.compose

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.miagenda.Contacto
import com.example.miagenda.ui.theme.MiAgendaTheme
import java.text.SimpleDateFormat
import java.util.Locale
import androidx.compose.runtime.remember

@Composable
fun DetalleContactoScreen(
    contacto: Contacto,
    onEditar: (Contacto) -> Unit,
    onBorrar: (Contacto) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val formatoFecha = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val emailValido = if (contacto.email.isNullOrEmpty() || contacto.email == "Sin email") null else contacto.email

    // Envolvemos todo en un Box para asegurar que el scroll funciona bien en horizontal
    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Nombre (Grande y en negrita)
            Text(
                text = contacto.nombre,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Teléfono
            Text(text = "Teléfono: ${contacto.telefono}", style = MaterialTheme.typography.bodyLarge)

            // Email
            Text(
                text = if (emailValido != null) "Email: $emailValido" else "Sin email",
                style = MaterialTheme.typography.bodyLarge
            )

            // Categoría
            Text(text = "Categoría: ${contacto.categoria}", style = MaterialTheme.typography.bodyLarge)

            // Notas
            Text(
                text = if (!contacto.notas.isNullOrEmpty()) "Notas: ${contacto.notas}" else "Sin notas",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )

            // Cumpleaños (si tiene)
            if (contacto.cumpleanos != null) {
                Text(
                    text = "🎂 Cumpleaños: ${formatoFecha.format(contacto.cumpleanos)}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Botón Llamar
            Button(
                onClick = {
                    val intentLlamar = Intent(Intent.ACTION_DIAL).apply {
                        data = Uri.parse("tel:${contacto.telefono}")
                    }
                    context.startActivity(intentLlamar)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Llamar")
            }

            // Botón Correo
            Button(
                onClick = {
                    val intentCorreo = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:$emailValido")
                    }
                    context.startActivity(intentCorreo)
                },
                enabled = emailValido != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Enviar Correo")
            }

            // Botón Editar
            Button(
                onClick = { onEditar(contacto) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Editar Contacto")
            }

            // Botón Eliminar (Rojo)
            Button(
                onClick = { onBorrar(contacto) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)), // Rojo oscuro
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Eliminar Contacto", color = Color.White)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DetalleContactoPreview() {
    MiAgendaTheme {
        DetalleContactoScreen(
            contacto = Contacto(
                id = "1",
                nombre = "pepe",
                telefono = "644343534",
                email = "pep@gmail.com",
                categoria = "Familia",
                notas = ""
            ),
            onEditar = {},
            onBorrar = {}
        )
    }
}
package com.example.miagenda.ui.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.miagenda.Contacto
import com.example.miagenda.ui.theme.MiAgendaTheme

@Composable
fun ContactoItem(
    contacto: Contacto,
    onClick: (Contacto) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp) // Mínimo para accesibilidad
            .clickable { onClick(contacto) }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar circular con la inicial
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = contacto.nombre.take(1).uppercase(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Nombre y teléfono
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = contacto.nombre,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = contacto.telefono,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )
            if (!contacto.email.isNullOrEmpty()) {
                Text(
                    text = contacto.email,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Estrella de favorito (opcional)
        if (contacto.favorito) {
            Text(
                text = "★",
                color = Color(0xFFFFC107),
                style = MaterialTheme.typography.titleLarge
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ContactoItemPreview() {
    MiAgendaTheme {
        ContactoItem(
            contacto = Contacto(
                id = "1",
                nombre = "Ana Pérez",
                telefono = "600 111 222",
                email = "ana@email.com",
                favorito = true
            ),
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ContactoItemNombreLargoPreview() {
    MiAgendaTheme {
        ContactoItem(
            contacto = Contacto(
                id = "2",
                nombre = "Alejandro Maximiliano de la Concha y Fernández",
                telefono = "600 333 444",
                email = "alejandro.maximiliano@email.com",
                favorito = false
            ),
            onClick = {}
        )
    }
}
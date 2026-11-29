package com.example.miagenda.ui.compose

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.miagenda.Contacto
import com.example.miagenda.ui.theme.MiAgendaTheme

@Composable
fun ContactosScreen(
    contactos: List<Contacto>,
    onContactoClick: (Contacto) -> Unit,
    onEditarClick: (Contacto) -> Unit,
    onLongClick: (Contacto) -> Unit,
    modifier: Modifier = Modifier
) {
    if (contactos.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = "Aún no tienes contactos")
        }
    } else {
        LazyColumn(modifier = modifier.fillMaxSize()) {
            items(contactos, key = { it.id }) { contacto ->
                ContactoItem(
                    contacto = contacto,
                    onClick = onContactoClick,
                    onEditarClick = onEditarClick,
                    onLongClick = onLongClick
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ContactosScreenPreview() {
    MiAgendaTheme {
        ContactosScreen(
            contactos = listOf(
                Contacto(id = "1", nombre = "Ana Pérez", telefono = "600 111 222", email = "ana@email.com"),
                Contacto(id = "2", nombre = "Carlos Ruiz", telefono = "600 333 444", favorito = true)
            ),
            onContactoClick = {},
            onEditarClick = {},
            onLongClick = {}
        )
    }
}
package com.example.miagenda

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.miagenda.ui.compose.ContactosScreen
import com.example.miagenda.ui.theme.MiAgendaTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ContactosScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun conContactos_muestraNombres() {
        val lista = listOf(
            Contacto(id = "1", nombre = "Ana Pérez", telefono = "600111222"),
            Contacto(id = "2", nombre = "Carlos Ruiz", telefono = "600333444")
        )

        composeRule.setContent {
            MiAgendaTheme {
                ContactosScreen(contactos = lista, onContactoClick = {})
            }
        }

        // TODO 8.2: Comprobar que los nombres se muestran
        composeRule.onNodeWithText("Ana Pérez").assertIsDisplayed()
        composeRule.onNodeWithText("Carlos Ruiz").assertIsDisplayed()
    }

    @Test
    fun listaVacia_muestraMensaje() {
        composeRule.setContent {
            MiAgendaTheme {
                ContactosScreen(contactos = emptyList(), onContactoClick = {})
            }
        }

        // TODO 8.3: Comprobar el mensaje de lista vacía
        composeRule.onNodeWithText("Aún no tienes contactos").assertIsDisplayed()
    }

    @Test
    fun clicEnContacto_invocaCallback() {
        val contactoPrueba = Contacto(id = "1", nombre = "Ana Pérez", telefono = "600111222")
        var contactoRecibido: Contacto? = null

        composeRule.setContent {
            MiAgendaTheme {
                ContactosScreen(
                    contactos = listOf(contactoPrueba),
                    onContactoClick = { contactoRecibido = it }
                )
            }
        }

        // TODO 8.4: Hacer clic y comprobar el callback
        composeRule.onNodeWithText("Ana Pérez").performClick()
        assertEquals(contactoPrueba, contactoRecibido)
    }
}
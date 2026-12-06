package com.example.miagenda

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AgendaRepositoryTest {

    @Test
    fun crearContacto_guardaEnBaseDeDatos() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = SqliteAgendaRepository(context)

        val nuevoContacto = Contacto(id = "", nombre = "Test", telefono = "123456789")

        // Insertar (fíjate que es onok con k minúscula, como en tu repositorio)
        repo.guardar(nuevoContacto, onok = {
            // Si llega aquí, se guardó bien
        }, onError = {
            assertTrue("Falló al guardar: $it", false)
        })

        // Comprobar que existe
        repo.obtenerTodos(onok = { lista ->
            assertTrue(lista.any { it.nombre == "Test" })
        }, onError = {
            assertTrue("Falló al obtener: $it", false)
        })
    }

    @Test
    fun eliminarContacto_loBorraDeLaBaseDeDatos() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = SqliteAgendaRepository(context)

        // Creamos uno para borrarlo
        val nuevoContacto = Contacto(id = "", nombre = "Borrar", telefono = "987654321")
        repo.guardar(nuevoContacto, onok = {}, onError = {})

        repo.obtenerTodos(onok = { lista ->
            val contactoABorrar = lista.find { it.nombre == "Borrar" }
            if (contactoABorrar != null) {
                repo.eliminar(contactoABorrar.id, onok = {
                    // Comprobamos que ya no está
                    repo.obtenerTodos(onok = { listaActualizada ->
                        assertTrue(listaActualizada.none { it.nombre == "Borrar" })
                    }, onError = {})
                }, onError = {})
            }
        }, onError = {})
    }
}
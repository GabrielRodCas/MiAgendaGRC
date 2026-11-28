package com.example.miagenda

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.example.miagenda.ui.compose.DetalleContactoScreen
import com.example.miagenda.ui.theme.MiAgendaTheme
import java.util.Date

class ContactoDetalleActivity : AppCompatActivity() {

    private lateinit var contactoId: String
    private var nombre: String = ""
    private var telefono: String = ""
    private var email: String? = null
    private var categoria: String = "Otros"
    private var notas: String = ""
    private var favorito: Boolean = false
    private var cumpleanos: Date? = null
    private var origen: String = "Local"

    // Estado de Compose para reflejar el contacto actual
    private var contactoState by mutableStateOf<Contacto?>(null)

    private val formLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            nombre = data?.getStringExtra("nombre") ?: nombre
            telefono = data?.getStringExtra("telefono") ?: telefono
            email = data?.getStringExtra("email")
            favorito = data?.getBooleanExtra("favorito", favorito) ?: favorito
            categoria = data?.getStringExtra("categoria") ?: categoria
            notas = data?.getStringExtra("notas") ?: notas

            val cumpleanosMillis = data?.getLongExtra("cumpleanos", -1L) ?: -1L
            cumpleanos = if (cumpleanosMillis != -1L) Date(cumpleanosMillis) else null

            val destinoNuevo = data?.getStringExtra("destino") ?: "Local"

            if (origen != destinoNuevo) {
                // Cambió de ubicación
                val repoAnterior: AgendaRepository = if (origen == "Nube") ApiAgendaRepository() else SqliteAgendaRepository(this)
                repoAnterior.eliminar(contactoId, onOk = {}, onError = {})

                val nuevoContactoCambio = Contacto(
                    id = "", nombre = nombre, telefono = telefono, email = email,
                    favorito = favorito, categoria = categoria, notas = notas, cumpleanos = cumpleanos
                )
                val repoNuevo: AgendaRepository = if (destinoNuevo == "Nube") ApiAgendaRepository() else SqliteAgendaRepository(this)
                repoNuevo.guardar(nuevoContactoCambio, onOk = {
                    origen = destinoNuevo
                    actualizarEstado()
                }, onError = { error -> Log.e("DB_Error", error) })
            } else {
                // Se mantiene en la misma ubicación
                val contactoActualizado = Contacto(
                    id = contactoId, nombre = nombre, telefono = telefono, email = email,
                    favorito = favorito, categoria = categoria, notas = notas, cumpleanos = cumpleanos
                )
                val repoMismo: AgendaRepository = if (destinoNuevo == "Nube") ApiAgendaRepository() else SqliteAgendaRepository(this)
                repoMismo.guardar(contactoActualizado, onOk = {
                    actualizarEstado()
                }, onError = { error -> Log.e("DB_Error", error) })
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_contacto_detalle)

        contactoId = intent.getStringExtra("id") ?: ""
        nombre = intent.getStringExtra("nombre") ?: ""
        telefono = intent.getStringExtra("telefono") ?: ""
        email = intent.getStringExtra("email")
        categoria = intent.getStringExtra("categoria") ?: "Otros"
        notas = intent.getStringExtra("notas") ?: ""
        favorito = intent.getBooleanExtra("favorito", false)
        origen = intent.getStringExtra("origen") ?: "Local"
        val cumpleanosMillis = intent.getLongExtra("cumpleanos", -1L)
        cumpleanos = if (cumpleanosMillis != -1L) Date(cumpleanosMillis) else null

        actualizarEstado()

        val composeView = findViewById<ComposeView>(R.id.composeDetalle)
        composeView.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        composeView.setContent {
            MiAgendaTheme {
                contactoState?.let { contacto ->
                    DetalleContactoScreen(
                        contacto = contacto,
                        onGuardar = { c ->
                            val repo: AgendaRepository = if (origen == "Nube") ApiAgendaRepository() else SqliteAgendaRepository(this)
                            repo.guardar(c, onOk = {
                                nombre = c.nombre
                                telefono = c.telefono
                                email = c.email
                                actualizarEstado()
                            }, onError = { error -> Log.e("DB_Error", error) })
                        },
                        onBorrar = { c ->
                            val repo: AgendaRepository = if (origen == "Nube") ApiAgendaRepository() else SqliteAgendaRepository(this)
                            repo.eliminar(c.id, onOk = { finish() }, onError = { error -> Log.e("DB_Error", error) })
                        }
                    )
                }
            }
        }
    }

    private fun actualizarEstado() {
        contactoState = Contacto(
            id = contactoId,
            nombre = nombre,
            telefono = telefono,
            email = email,
            categoria = categoria,
            notas = notas,
            favorito = favorito,
            cumpleanos = cumpleanos,
            origen = origen
        )
    }
}
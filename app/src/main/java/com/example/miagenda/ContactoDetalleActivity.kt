package com.example.miagenda

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import java.util.Date

class ContactoDetalleActivity : AppCompatActivity() {

    private lateinit var contactoId: String
    private lateinit var tvNombre: TextView
    private lateinit var tvTelefono: TextView
    private lateinit var tvEmail: TextView
    private lateinit var tvCategoria: TextView
    private lateinit var tvNotas: TextView
    private lateinit var tvCumpleanos: TextView

    private var nombre: String = ""
    private var telefono: String = ""
    private var email: String? = null
    private var categoria: String = "Otros"
    private var notas: String = ""
    private var favorito: Boolean = false
    private var cumpleanos: Date? = null

    // Lanzador para recibir los datos editados del formulario sin cerrar el detalle bruscamente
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

            val origenAnterior = intent.getStringExtra("origen") ?: "Local"
            val destinoNuevo = data?.getStringExtra("destino") ?: "Local"

            if (origenAnterior != destinoNuevo) {
                // CAMBIÓ DE UBICACIÓN (ej. de Local a Nube o viceversa):
                // 1. Borramos el antiguo de su ubicación original
                val repoAnterior: AgendaRepository = if (origenAnterior == "Nube") ApiAgendaRepository() else SqliteAgendaRepository(this)
                repoAnterior.eliminar(contactoId, onOk = {}, onError = {})

                // 2. Guardamos como nuevo contacto (id = "") en la nueva ubicación
                val nuevoContactoCambio = Contacto(
                    id = "",
                    nombre = nombre,
                    telefono = telefono,
                    email = email,
                    favorito = favorito,
                    categoria = categoria,
                    notas = notas,
                    cumpleanos = cumpleanos
                )
                val repoNuevo: AgendaRepository = if (destinoNuevo == "Nube") ApiAgendaRepository() else SqliteAgendaRepository(this)
                repoNuevo.guardar(nuevoContactoCambio, onOk = {
                    // Actualizamos el origen de la pantalla actual
                    intent.putExtra("origen", destinoNuevo)
                    actualizarVistas()
                }, onError = { error ->
                    Log.e("DB_Error", error)
                })
            } else {
                // SE MANTIENE EN LA MISMA UBICACIÓN: Actualizamos el registro
                val contactoActualizado = Contacto(
                    id = contactoId,
                    nombre = nombre,
                    telefono = telefono,
                    email = email,
                    favorito = favorito,
                    categoria = categoria,
                    notas = notas,
                    cumpleanos = cumpleanos
                )
                val repoMismo: AgendaRepository = if (destinoNuevo == "Nube") ApiAgendaRepository() else SqliteAgendaRepository(this)
                repoMismo.guardar(
                    contactoActualizado,
                    onOk = {
                        actualizarVistas()
                    },
                    onError = { error ->
                        Log.e("DB_Error", error)
                    }
                )
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_contacto_detalle)

        tvNombre = findViewById(R.id.tvDetalleNombre)
        tvTelefono = findViewById(R.id.tvDetalleTelefono)
        tvEmail = findViewById(R.id.tvDetalleEmail)
        tvCategoria = findViewById(R.id.tvDetalleCategoria)
        tvNotas = findViewById(R.id.tvDetalleNotas)
        tvCumpleanos = findViewById(R.id.tvDetalleCumpleanos)

        val btnLlamar = findViewById<Button>(R.id.btnLlamar)
        val btnCorreo = findViewById<Button>(R.id.btnCorreo)
        val btnEditar = findViewById<Button>(R.id.btnEditar)
        val btnEliminar = findViewById<Button>(R.id.btnEliminar)
        val cumpleanosMillis = intent.getLongExtra("cumpleanos", -1L)

        // Recogemos los datos pasados por el Intent inicial
        contactoId = intent.getStringExtra("id") ?: ""
        nombre = intent.getStringExtra("nombre") ?: ""
        telefono = intent.getStringExtra("telefono") ?: ""
        email = intent.getStringExtra("email")
        categoria = intent.getStringExtra("categoria") ?: "Otros"
        notas = intent.getStringExtra("notas") ?: ""
        favorito = intent.getBooleanExtra("favorito", false)
        cumpleanos = if (cumpleanosMillis != -1L) Date(cumpleanosMillis) else null

        actualizarVistas()

        btnLlamar.setOnClickListener {
            val intentLlamar = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:$telefono")
            }
            startActivity(intentLlamar)
        }

        btnCorreo.setOnClickListener {
            val emailValido = if (email.isNullOrEmpty() || email == "Sin email") null else email
            if (emailValido != null) {
                val intentCorreo = Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("mailto:$emailValido")
                }
                startActivity(intentCorreo)
            }
        }

        btnEditar.setOnClickListener {
            val intentForm = Intent(this, ContactoFormActivity::class.java).apply {
                putExtra("id", contactoId)
                putExtra("nombre", nombre)
                putExtra("telefono", telefono)
                putExtra("email", email)
                putExtra("categoria", categoria)
                putExtra("notas", notas)
                putExtra("favorito", favorito)
                putExtra("origen", intent.getStringExtra("origen") ?: "Local")
                cumpleanos?.let { putExtra("cumpleanos", it.time) }
            }
            formLauncher.launch(intentForm)
        }

        btnEliminar.setOnClickListener {
            android.app.AlertDialog.Builder(this)
                .setTitle("Eliminar contacto")
                .setMessage("¿Estás seguro de que deseas eliminar a $nombre? Esta acción no se puede deshacer.")
                .setPositiveButton("Eliminar") { _, _ ->
                    val origenDetalle = intent.getStringExtra("origen") ?: "Local"
                    val repoEliminar: AgendaRepository = if (origenDetalle == "Nube") ApiAgendaRepository() else SqliteAgendaRepository(this)

                    repoEliminar.eliminar(
                        contactoId,
                        onOk = {
                            finish()
                        },
                        onError = { error ->
                            Log.e("DB_Error", error)
                        }
                    )
                }
                .setNegativeButton("Cancelar") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
        }
    }

    private fun actualizarVistas() {
        val emailValido = if (email.isNullOrEmpty() || email == "Sin email") null else email

        tvNombre.text = nombre
        tvTelefono.text = "Teléfono: $telefono"
        tvEmail.text = if (emailValido != null) "Email: $emailValido" else "Sin email"
        tvCategoria.text = "Categoría: $categoria"
        tvNotas.text = if (notas.isNotEmpty()) "Notas: $notas" else "Sin notas"

        val formatoFecha = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
        if (cumpleanos != null) {
            tvCumpleanos.text = "🎂 Cumpleaños: ${formatoFecha.format(cumpleanos!!)}"
            tvCumpleanos.visibility = android.view.View.VISIBLE
        } else {
            tvCumpleanos.visibility = android.view.View.GONE
        }

        val btnCorreo = findViewById<Button>(R.id.btnCorreo)
        if (emailValido == null) {
            btnCorreo.isEnabled = false
            btnCorreo.alpha = 0.5f
        } else {
            btnCorreo.isEnabled = true
            btnCorreo.alpha = 1.0f
        }
    }
}
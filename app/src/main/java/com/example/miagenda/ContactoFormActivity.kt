package com.example.miagenda

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity
import android.app.DatePickerDialog
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class ContactoFormActivity : AppCompatActivity() {

    private lateinit var spinnerCategoria: Spinner
    private var fechaCumpleanosSeleccionada: Date? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_contacto_form)

        val etNombre = findViewById<EditText>(R.id.etNombre)
        val etTelefono = findViewById<EditText>(R.id.etTelefono)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etNotas = findViewById<EditText>(R.id.etNotas)
        spinnerCategoria = findViewById<Spinner>(R.id.spinnerCategoria)
        val cbFavorito = findViewById<CheckBox>(R.id.cbFavorito)
        val btnGuardar = findViewById<Button>(R.id.btnGuardar)
        val btnCancelar = findViewById<Button>(R.id.btnCancelar)
        val etCumpleanos = findViewById<EditText>(R.id.etCumpleanos)
        val formatoFecha = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val radioGroupDestino = findViewById<android.widget.RadioGroup>(R.id.radioGroupDestino)
        val rbNube = findViewById<android.widget.RadioButton>(R.id.rbNube)
        val rbLocal = findViewById<android.widget.RadioButton>(R.id.rbLocal)

        // Configurar adaptador para el Spinner de categorías
        val categorias = arrayOf("Familia", "Amigos", "Trabajo", "Otros")
        val adapterSpinner = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categorias)
        spinnerCategoria.adapter = adapterSpinner

        etCumpleanos.setOnClickListener {
            val calendario = Calendar.getInstance()
            fechaCumpleanosSeleccionada?.let { calendario.time = it }

            val anio = calendario.get(Calendar.YEAR)
            val mes = calendario.get(Calendar.MONTH)
            val dia = calendario.get(Calendar.DAY_OF_MONTH)

            DatePickerDialog(this, { _, year, month, dayOfMonth ->
                val calSeleccionada = Calendar.getInstance().apply {
                    set(year, month, dayOfMonth, 0, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                fechaCumpleanosSeleccionada = calSeleccionada.time
                etCumpleanos.setText(formatoFecha.format(fechaCumpleanosSeleccionada!!))
            }, anio, mes, dia).show()
        }



        val nombreRecibido = intent.getStringExtra("nombre")

        if (nombreRecibido != null) {
            setTitle("Editar Contacto")
            etNombre.setText(nombreRecibido)
            etTelefono.setText(intent.getStringExtra("telefono"))
            val emailRecibido = intent.getStringExtra("email") ?: ""
            if (emailRecibido == "Sin email") {
                etEmail.setText("")
            } else {
                etEmail.setText(emailRecibido)
            }
            etNotas.setText(intent.getStringExtra("notas") ?: "")
            cbFavorito.isChecked = intent.getBooleanExtra("favorito", false)
            val origenRecibido = intent.getStringExtra("origen") ?: "Local"
            if (origenRecibido == "Nube") {
                rbNube.isChecked = true
            } else {
                rbLocal.isChecked = true
            }

            val cumpleanosMillis = intent.getLongExtra("cumpleanos", -1L)
            if (cumpleanosMillis != -1L) {
                fechaCumpleanosSeleccionada = Date(cumpleanosMillis)
                etCumpleanos.setText(formatoFecha.format(fechaCumpleanosSeleccionada!!))
            }

            // Seleccionar la categoría previa en el Spinner si existe
            val categoriaRecibida = intent.getStringExtra("categoria") ?: "Otros"
            val posicion = categorias.indexOf(categoriaRecibida)
            if (posicion >= 0) {
                spinnerCategoria.setSelection(posicion)
            }
        } else {
            setTitle("Nuevo Contacto")
        }

        btnGuardar.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val telefono = etTelefono.text.toString().trim()
            val emailStr = etEmail.text.toString().trim()
            val notas = etNotas.text.toString().trim()
            val categoria = spinnerCategoria.selectedItem.toString()
            val esFavorito = cbFavorito.isChecked


            var hayError = false

            if (nombre.isEmpty()) {
                etNombre.error = "El nombre no puede estar vacío"
                hayError = true
            }

            if (!esTelefonoValido(telefono)) {
                etTelefono.error = "El teléfono debe tener 9 dígitos numéricos"
                hayError = true
            }

            if (emailStr.isNotEmpty() && !android.util.Patterns.EMAIL_ADDRESS.matcher(emailStr).matches()) {
                etEmail.error = "El formato del correo electrónico no es válido"
                hayError = true
            }

            if (!hayError) {
                val emailFinal = if (emailStr.isEmpty()) null else emailStr
                val cumpleanosMillisFinal = fechaCumpleanosSeleccionada?.time ?: -1L
                val destinoSeleccionado = if (rbNube.isChecked) "Nube" else "Local"

                val intentResultado = Intent().apply {
                    putExtra("nombre", nombre)
                    putExtra("telefono", telefono)
                    putExtra("email", emailFinal)
                    putExtra("favorito", esFavorito)
                    putExtra("categoria", categoria)
                    putExtra("notas", notas)
                    putExtra("cumpleanos", cumpleanosMillisFinal)
                    putExtra("destino", destinoSeleccionado)
                }
                setResult(Activity.RESULT_OK, intentResultado)
                finish()
            }
        }

        btnCancelar.setOnClickListener {
            setResult(Activity.RESULT_CANCELED)
            finish()
        }
    }

    private fun esTelefonoValido(telefono: String): Boolean {
        return telefono.length == 9 && telefono.all { it.isDigit() }
    }
}
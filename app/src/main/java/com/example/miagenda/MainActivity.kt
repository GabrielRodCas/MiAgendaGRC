package com.example.miagenda

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import java.util.Date

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ContactoAdapter
    private lateinit var tvContador: TextView
    private lateinit var tvUltimoContacto: TextView
    private lateinit var switchFavoritos: Switch
    private lateinit var etBuscar: EditText
    private lateinit var tvContactosMostrados: TextView
    private var contactoEnEdicion: Contacto? = null // Bandera para saber si editamos o creamos
    private lateinit var tvContadorCategorias: TextView
    private var estaOrdenado = false
    private lateinit var sqliteRepo: SqliteAgendaRepository
    private lateinit var apiRepo: ApiAgendaRepository
    private var filtroOrigenActual = "todos" // "todos", "local", "nube"


    // Lanzador para recibir datos de ContactoFormActivity de forma moderna (RF7)
    private val formLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            val nombre = data?.getStringExtra("nombre") ?: ""
            val telefono = data?.getStringExtra("telefono") ?: ""
            val email = data?.getStringExtra("email")
            val favorito = data?.getBooleanExtra("favorito", false) ?: false
            val categoria = data?.getStringExtra("categoria") ?: "Otros"
            val notas = data?.getStringExtra("notas") ?: ""
            val cumpleanosMillis = data?.getLongExtra("cumpleanos", -1L) ?: -1L
            val cumpleanos = if (cumpleanosMillis != -1L) Date(cumpleanosMillis) else null

            val origenAnterior = contactoEnEdicion?.origen ?: "Local"
            val destinoNuevo = data?.getStringExtra("destino") ?: "Local"

            if (contactoEnEdicion != null) {
                if (origenAnterior != destinoNuevo) {
                    // CAMBIÓ DE UBICACIÓN (ej. de Local a Nube o viceversa)
                    // 1. Borramos el antiguo de su ubicación original
                    val repoAnterior: AgendaRepository = if (origenAnterior == "Nube") apiRepo else sqliteRepo
                    repoAnterior.eliminar(contactoEnEdicion!!.id, onOk = {}, onError = {})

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
                    val repoNuevo: AgendaRepository = if (destinoNuevo == "Nube") apiRepo else sqliteRepo
                    repoNuevo.guardar(nuevoContactoCambio, onOk = {
                        contactoEnEdicion = null
                        actualizarUI()
                    }, onError = { error ->
                        Toast.makeText(this, error, Toast.LENGTH_LONG).show()
                    })
                } else {
                    // SE MANTIENE EN LA MISMA UBICACIÓN: Actualizamos el registro
                    val contactoModificado = Contacto(
                        id = contactoEnEdicion!!.id,
                        nombre = nombre,
                        telefono = telefono,
                        email = email,
                        favorito = favorito,
                        categoria = categoria,
                        notas = notas,
                        cumpleanos = cumpleanos
                    )
                    val repoMismo: AgendaRepository = if (destinoNuevo == "Nube") apiRepo else sqliteRepo
                    repoMismo.guardar(contactoModificado, onOk = {
                        contactoEnEdicion = null
                        actualizarUI()
                    }, onError = { error ->
                        Toast.makeText(this, error, Toast.LENGTH_LONG).show()
                    })
                }
            } else {
                // CREACIÓN DE UN CONTACTO NUEVO
                val nuevoContacto = Contacto(
                    id = "",
                    nombre = nombre,
                    telefono = telefono,
                    email = email,
                    favorito = favorito,
                    categoria = categoria,
                    notas = notas,
                    cumpleanos = cumpleanos
                )
                val repoDestino: AgendaRepository = if (destinoNuevo == "Nube") apiRepo else sqliteRepo
                repoDestino.guardar(nuevoContacto, onOk = {
                    guardarUltimoContactoEnPreferencias(nombre)
                    cargarUltimoContactoDePreferencias()
                    contactoEnEdicion = null
                    actualizarUI()
                }, onError = { error ->
                    Toast.makeText(this, error, Toast.LENGTH_LONG).show()
                })
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        Log.d("CicloDeVida", "MainActivity - onCreate")

        tvContador = findViewById(R.id.tvContador)
        tvUltimoContacto = findViewById(R.id.tvUltimoContacto)
        switchFavoritos = findViewById(R.id.switchFavoritos)
        recyclerView = findViewById(R.id.recyclerView)
        etBuscar = findViewById(R.id.etBuscar)
        tvContactosMostrados = findViewById(R.id.tvContactosMostrados)
        tvContadorCategorias = findViewById(R.id.tvContadorCategorias)
        val btnAnadir = findViewById<Button>(R.id.btnAnadir)
        val btnOrdenar = findViewById<Button>(R.id.btnOrdenar)
        val btnAjustes = findViewById<Button>(R.id.btnAjustes)
        btnAjustes.setOnClickListener {
            val intent = Intent(this, AjustesActivity::class.java)
            startActivity(intent)
        }

        sqliteRepo = SqliteAgendaRepository(this)
        apiRepo = ApiAgendaRepository()

        val btnFiltrarOrigen = findViewById<Button>(R.id.btnFiltrarOrigen)
        btnFiltrarOrigen.setOnClickListener {
            when (filtroOrigenActual) {
                "todos" -> {
                    filtroOrigenActual = "local"
                    btnFiltrarOrigen.text = "Filtro: Local"
                }
                "local" -> {
                    filtroOrigenActual = "nube"
                    btnFiltrarOrigen.text = "Filtro: Nube"
                }
                else -> {
                    filtroOrigenActual = "todos"
                    btnFiltrarOrigen.text = "Filtro: Todos"
                }
            }
            actualizarUI()
        }


        etBuscar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                actualizarUI() // Lee automáticamente lo que hay en etBuscar
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        btnOrdenar.setOnClickListener {
            estaOrdenado = !estaOrdenado // Cambiamos el estado (true/false)
            if (estaOrdenado) {
                btnOrdenar.text = "Ordenar por DB"
            } else {
                btnOrdenar.text = "Ordenar A-Z"
            }
            actualizarUI()
        }

        // Configuración inicial del RecyclerView con lista vacía temporal
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = ContactoAdapter(
            listaContactos = emptyList(),
            onContactoClick = { contacto ->
                // 1. Clic normal: Abre la pantalla de Detalle (ContactoDetalleActivity)
                val intent = Intent(this, ContactoDetalleActivity::class.java).apply {
                    putExtra("id", contacto.id)
                    putExtra("nombre", contacto.nombre)
                    putExtra("telefono", contacto.telefono)
                    putExtra("email", contacto.email)
                    putExtra("categoria", contacto.categoria)
                    putExtra("notas", contacto.notas)
                    putExtra("favorito", contacto.favorito)
                    putExtra("origen", contacto.origen)
                    contacto.cumpleanos?.let { putExtra("cumpleanos", it.time) }
                }
                startActivity(intent)
            },
            onEditarClick = { contacto ->
                // 2. Clic en los tres puntos: Abre el formulario en modo edición
                contactoEnEdicion = contacto
                val intent = Intent(this, ContactoFormActivity::class.java).apply {
                    putExtra("nombre", contacto.nombre)
                    putExtra("telefono", contacto.telefono)
                    putExtra("email", contacto.email)
                    putExtra("favorito", contacto.favorito)
                    putExtra("categoria", contacto.categoria)
                    putExtra("notas", contacto.notas)
                    putExtra("origen", contacto.origen)
                    contacto.cumpleanos?.let { putExtra("cumpleanos", it.time) }
                }
                formLauncher.launch(intent)
            },
            onContactoLongClick = { contacto ->
                // 3. Pulsación larga: Diálogo para eliminar (según el enunciado)
                androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Eliminar contacto")
                    .setMessage("¿Estás seguro de que deseas eliminar a ${contacto.nombre}?")
                    .setPositiveButton("Eliminar") { _, _ ->
                        val repoEliminar: AgendaRepository = if (contacto.origen == "Nube") apiRepo else sqliteRepo
                        repoEliminar.eliminar(
                            contacto.id,
                            onOk = { actualizarUI() },
                            onError = { error ->
                                Log.e("DB_Error", error)
                                Toast.makeText(this, error, Toast.LENGTH_LONG).show()
                            }
                        )
                    }
                    .setNegativeButton("Cancelar", null)
                    .show()
            }
        )
        recyclerView.adapter = adapter

        // Botón para abrir el formulario (Intent explícito en modo creación)
        btnAnadir.setOnClickListener {
            contactoEnEdicion = null // Aseguramos que es un contacto nuevo
            val intent = Intent(this, ContactoFormActivity::class.java)
            formLauncher.launch(intent)
        }

        // Listener del interruptor de favoritos
        switchFavoritos.setOnCheckedChangeListener { _, _ ->
            actualizarUI()
        }

        // Restaurar estado del interruptor al girar la pantalla si se guardó (RF9)
        if (savedInstanceState != null) {
            switchFavoritos.isChecked = savedInstanceState.getBoolean("ESTADO_SWITCH", false)
        }

        // Cargar datos iniciales de SharedPreferences para el último contacto y refrescar la UI de la BD
        cargarUltimoContactoDePreferencias()
        actualizarUI()
    }

    // Guardar el estado del switch al girar la pantalla (RF9)
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean("ESTADO_SWITCH", switchFavoritos.isChecked)
    }

    private fun actualizarUI() {
        val textoBusqueda = etBuscar.text.toString().trim()

        obtenerListaPorFiltro { listaTotalBd ->
            tvContador.text = "Total contactos: ${listaTotalBd.size}"

            val conteoPorCategoria = listaTotalBd.groupingBy { it.categoria }.eachCount()
            val textoCategorias = if (conteoPorCategoria.isNotEmpty()) {
                conteoPorCategoria.entries.joinToString(" | ") { "${it.key}: ${it.value}" }
            } else {
                "Sin categorías"
            }
            tvContadorCategorias.text = "Categorías: $textoCategorias"

            val listaResultado = if (textoBusqueda.isNotEmpty()) {
                listaTotalBd.filter { it.nombre.contains(textoBusqueda, ignoreCase = true) }
            } else {
                listaTotalBd
            }

            val listaBase = if (switchFavoritos.isChecked) {
                listaResultado.filter { it.favorito }
            } else {
                listaResultado
            }

            val listaFinal = if (estaOrdenado) {
                listaBase.sortedBy { it.nombre.lowercase() }
            } else {
                listaBase
            }

            adapter.actualizarLista(listaFinal)
            tvContactosMostrados.text = "Contactos mostrados: ${listaFinal.size}"
        }
    }

    private fun guardarUltimoContactoEnPreferencias(nombre: String) {
        val prefs = getSharedPreferences("AgendaPrefs", MODE_PRIVATE)
        prefs.edit().putString("ULTIMO_NOMBRE", nombre).apply()
    }

    private fun cargarUltimoContactoDePreferencias() {
        val prefs = getSharedPreferences("AgendaPrefs", MODE_PRIVATE)
        val ultimo = prefs.getString("ULTIMO_NOMBRE", "Ninguno")
        tvUltimoContacto.text = "Último añadido: $ultimo"
    }

    private fun obtenerListaPorFiltro(onResultado: (List<Contacto>) -> Unit) {
        when (filtroOrigenActual) {
            "local" -> {
                sqliteRepo.obtenerTodos(
                    onok = { lista ->
                        lista.forEach { it.origen = "Local" }
                        val listaOrdenada = lista.sortedBy { it.creadoEn } // 👈 ORDENAR LOCAL
                        onResultado(listaOrdenada)
                    },
                    onError = { onResultado(emptyList()) }
                )
            }
            "nube" -> {
                apiRepo.obtenerTodos(
                    onok = { lista ->
                        lista.forEach { it.origen = "Nube" }
                        val listaOrdenada = lista.sortedBy { it.creadoEn } // 👈 ORDENAR NUBE
                        onResultado(listaOrdenada)
                    },
                    onError = { onResultado(emptyList()) }
                )
            }
            else -> { // "todos"
                sqliteRepo.obtenerTodos(
                    onok = { listaLocal ->
                        listaLocal.forEach { it.origen = "Local" }
                        apiRepo.obtenerTodos(
                            onok = { listaNube ->
                                listaNube.forEach { it.origen = "Nube" }
                                val listaUnificada = (listaLocal + listaNube).sortedBy { it.creadoEn } // 👈 ORDENAR TODOS
                                onResultado(listaUnificada)
                            },
                            onError = { onResultado(listaLocal) }
                        )
                    },
                    onError = { onResultado(emptyList()) }
                )
            }
        }
    }

    // Métodos para registrar el ciclo de vida en Logcat (RF9)
    override fun onStart() {
        super.onStart()
        Log.d("CicloDeVida", "MainActivity - onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d("CicloDeVida", "MainActivity - onResume")
        cargarUltimoContactoDePreferencias()
        actualizarUI() // Recarga los datos al volver a primer plano
    }

    override fun onPause() {
        super.onPause()
        Log.d("CicloDeVida", "MainActivity - onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d("CicloDeVida", "MainActivity - onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("CicloDeVida", "MainActivity - onDestroy")
    }
}
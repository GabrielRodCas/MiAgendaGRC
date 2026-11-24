package com.example.miagenda

import android.os.Bundle
import android.widget.Switch
import androidx.appcompat.app.AppCompatActivity

class AjustesActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ajustes)

        val switchOrden = findViewById<Switch>(R.id.switchOrdenDefecto)
        val switchConfirmar = findViewById<Switch>(R.id.switchConfirmarEliminar)
        val switchNube = findViewById<Switch>(R.id.switchUsarNube) // El switch para la Pista C

        // Usamos el mismo nombre de archivo de preferencias que ya tenías
        val prefs = getSharedPreferences("AgendaAjustes", MODE_PRIVATE)

        // Cargar estado guardado
        switchOrden.isChecked = prefs.getBoolean("orden_alfabetico", false)
        switchConfirmar.isChecked = prefs.getBoolean("confirmar_eliminar", true)
        switchNube.isChecked = prefs.getBoolean("usar_nube", false) // Por defecto en local (false)

        // Guardar al cambiar orden alfabético
        switchOrden.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("orden_alfabetico", isChecked).apply()
        }

        // Guardar al cambiar confirmación de eliminar
        switchConfirmar.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("confirmar_eliminar", isChecked).apply()
        }

        // Guardar al cambiar entre SQLite y AWS (Pista C)
        switchNube.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("usar_nube", isChecked).apply()

            // ¡Importante! Forzamos a que el RepositoryProvider olvide la instancia anterior
            // para que la próxima vez que cargue contactos use el repositorio correcto (Local o Nube)
            RepositoryProvider.reiniciarInstancia()
        }
    }
}
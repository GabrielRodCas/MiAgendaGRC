package com.example.miagenda

import android.content.Context

object RepositoryProvider {
    private var instancia: AgendaRepository? = null

    fun get(context: Context): AgendaRepository {
        return instancia ?: crear(context.applicationContext).also { instancia = it }
    }

    private fun crear(context: Context): AgendaRepository {
        // CORREGIDO: Usamos "AgendaAjustes" para que coincida con AjustesActivity
        val prefs = context.getSharedPreferences("AgendaAjustes", Context.MODE_PRIVATE)
        val usarNube = prefs.getBoolean("usar_nube", false) // Por defecto usa SQLite (false)

        return if (usarNube) {
            ApiAgendaRepository() // Pista B: AWS (Nube)
        } else {
            SqliteAgendaRepository(context) // Pista A: SQLite (Local)
        }
    }

    // Método auxiliar para forzar que se recargue el repositorio si el usuario cambia el ajuste
    fun reiniciarInstancia() {
        instancia = null
    }
}
package com.example.miagenda

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import java.util.Date

class SqliteAgendaRepository(context: Context) : AgendaRepository {

    private val dbHelper = AgendaDbHelper(context)

    override fun obtenerTodos(onok: (List<Contacto>) -> Unit, onError: (String) -> Unit) {
        try {
            val db = dbHelper.readableDatabase
            val cursor = db.rawQuery("SELECT * FROM ${AgendaDbHelper.TABLE_NAME}", null)
            val lista = cursor.use { parsearContactos(it) }
            onok(lista)
        } catch (e: Exception) {
            onError(e.message ?: "Error al obtener los contactos")
        }
    }

    override fun buscar(texto: String, onok: (List<Contacto>) -> Unit, onError: (String) -> Unit) {
        try {
            val db = dbHelper.readableDatabase
            val query = "SELECT * FROM ${AgendaDbHelper.TABLE_NAME} WHERE ${AgendaDbHelper.COLUMN_NOMBRE} LIKE ?"
            val args = arrayOf("%$texto%")
            val cursor = db.rawQuery(query, args)
            val lista = cursor.use { parsearContactos(it) }
            onok(lista)
        } catch (e: Exception) {
            onError(e.message ?: "Error al buscar contactos")
        }
    }

    override fun obtenerPorId(id: String, onok: (Contacto?) -> Unit, onError: (String) -> Unit) {
        try {
            val db = dbHelper.readableDatabase
            val query = "SELECT * FROM ${AgendaDbHelper.TABLE_NAME} WHERE ${AgendaDbHelper.COLUMN_ID} = ?"
            val cursor = db.rawQuery(query, arrayOf(id))
            val contacto = cursor.use {
                if (it.moveToFirst()) parsearContactoUnico(it) else null
            }
            onok(contacto)
        } catch (e: Exception) {
            onError(e.message ?: "Error al obtener el contacto")
        }
    }

    override fun guardar(contacto: Contacto, onok: () -> Unit, onError: (String) -> Unit) {
        try {
            val db = dbHelper.writableDatabase
            val values = ContentValues().apply {
                put(AgendaDbHelper.COLUMN_NOMBRE, contacto.nombre)
                put(AgendaDbHelper.COLUMN_TELEFONO, contacto.telefono)
                put(AgendaDbHelper.COLUMN_EMAIL, contacto.email)
                put(AgendaDbHelper.COLUMN_CATEGORIA, contacto.categoria)
                put(AgendaDbHelper.COLUMN_FAVORITO, if (contacto.favorito) 1 else 0)
                put(AgendaDbHelper.COLUMN_NOTAS, contacto.notas)

                // --- CORREGIDO: Guardamos el cumpleaños en milisegundos (o null si no tiene) ---
                put(AgendaDbHelper.COLUMN_CUMPLEANOS, contacto.cumpleanos?.time)
            }

            if (contacto.id.isEmpty()) {
                db.insert(AgendaDbHelper.TABLE_NAME, null, values)
            } else {
                db.update(
                    AgendaDbHelper.TABLE_NAME,
                    values,
                    "${AgendaDbHelper.COLUMN_ID} = ?",
                    arrayOf(contacto.id)
                )
            }
            onok()
        } catch (e: Exception) {
            onError(e.message ?: "Error al guardar el contacto")
        }
    }

    override fun eliminar(id: String, onok: () -> Unit, onError: (String) -> Unit) {
        try {
            val db = dbHelper.writableDatabase
            db.delete(
                AgendaDbHelper.TABLE_NAME,
                "${AgendaDbHelper.COLUMN_ID} = ?",
                arrayOf(id)
            )
            onok()
        } catch (e: Exception) {
            onError(e.message ?: "Error al eliminar el contacto")
        }
    }

    private fun parsearContactos(cursor: Cursor): List<Contacto> {
        val lista = mutableListOf<Contacto>()
        while (cursor.moveToNext()) {
            lista.add(parsearContactoUnico(cursor))
        }
        return lista
    }

    private fun parsearContactoUnico(cursor: Cursor): Contacto {
        // --- CORREGIDO: Leemos el cumpleaños de la BD y lo convertimos de vuelta a Date ---
        val cumpleanosIndex = cursor.getColumnIndexOrThrow(AgendaDbHelper.COLUMN_CUMPLEANOS)
        val cumpleanosMillis = if (!cursor.isNull(cumpleanosIndex)) cursor.getLong(cumpleanosIndex) else -1L
        val cumpleanosDate = if (cumpleanosMillis != -1L) Date(cumpleanosMillis) else null

        val creadoEnIndex = cursor.getColumnIndex(AgendaDbHelper.COLUMN_CREADO_EN)
        val idNum = try { cursor.getInt(cursor.getColumnIndexOrThrow(AgendaDbHelper.COLUMN_ID)).toLong() } catch (e: Exception) { 0L }
        val creadoEnVal = if (creadoEnIndex != -1 && !cursor.isNull(creadoEnIndex)) {
            cursor.getLong(creadoEnIndex)
        } else {
            idNum
        }

        return Contacto(
            id = cursor.getInt(cursor.getColumnIndexOrThrow(AgendaDbHelper.COLUMN_ID)).toString(),
            nombre = cursor.getString(cursor.getColumnIndexOrThrow(AgendaDbHelper.COLUMN_NOMBRE)),
            telefono = cursor.getString(cursor.getColumnIndexOrThrow(AgendaDbHelper.COLUMN_TELEFONO)),
            email = cursor.getString(cursor.getColumnIndexOrThrow(AgendaDbHelper.COLUMN_EMAIL)),
            categoria = cursor.getString(cursor.getColumnIndexOrThrow(AgendaDbHelper.COLUMN_CATEGORIA)) ?: "Otros",
            favorito = cursor.getInt(cursor.getColumnIndexOrThrow(AgendaDbHelper.COLUMN_FAVORITO)) == 1,
            notas = cursor.getString(cursor.getColumnIndexOrThrow(AgendaDbHelper.COLUMN_NOTAS)),
            cumpleanos = cumpleanosDate,
            creadoEn = creadoEnVal

        )
    }
}
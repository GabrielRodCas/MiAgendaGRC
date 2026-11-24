package com.example.miagenda

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class AgendaDbHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "agenda.db"
        private const val DATABASE_VERSION = 3 // Constante de versión obligatoria

        // Definición de la tabla y columnas basadas en el modelo Contacto
        const val TABLE_NAME = "contactos"
        const val COLUMN_ID = "id"
        const val COLUMN_NOMBRE = "nombre"
        const val COLUMN_TELEFONO = "telefono"
        const val COLUMN_EMAIL = "email"
        const val COLUMN_CATEGORIA = "categoria"
        const val COLUMN_FAVORITO = "favorito"
        const val COLUMN_NOTAS = "notas"
        const val COLUMN_CUMPLEANOS = "cumpleanos"
        const val COLUMN_CREADO_EN = "creado_en"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTableQuery = ("CREATE TABLE $TABLE_NAME ("
                + "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "$COLUMN_NOMBRE TEXT NOT NULL, "
                + "$COLUMN_TELEFONO TEXT NOT NULL, "
                + "$COLUMN_EMAIL TEXT, "
                + "$COLUMN_CATEGORIA TEXT, "
                + "$COLUMN_FAVORITO INTEGER, "
                + "$COLUMN_NOTAS TEXT, "
                + "$COLUMN_CUMPLEANOS INTEGER, "
                + "$COLUMN_CREADO_EN INTEGER)")
        db?.execSQL(createTableQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            try {
                db?.execSQL("ALTER TABLE $TABLE_NAME ADD COLUMN $COLUMN_CUMPLEANOS INTEGER")
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        if (oldVersion < 3) {
            try {
                db?.execSQL("ALTER TABLE $TABLE_NAME ADD COLUMN $COLUMN_CREADO_EN INTEGER")
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onDowngrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        try {
            db?.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
            onCreate(db)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
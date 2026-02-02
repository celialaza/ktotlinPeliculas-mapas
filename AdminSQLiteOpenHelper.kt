package com.example.ud9cp1



import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class AdminSQLiteOpenHelper(context: Context) : SQLiteOpenHelper(
    context, DATABASE_NAME, null, DATABASE_VERSION
) {

    companion object {
        private const val DATABASE_VERSION = 1
        private const val DATABASE_NAME = "peliculas.db"
        const val TABLE_PELICULAS = "t_peliculas"

        // Columnas
        const val COLUMN_ID = "id"
        const val COLUMN_TITULO = "titulo"
        const val COLUMN_DESCRIPCION = "descripcion"
        const val COLUMN_IMAGEN = "imagen"
        const val COLUMN_DURACION = "duracion"
        const val COLUMN_ANIO = "anio"
        const val COLUMN_PAIS = "pais"
        const val COLUMN_URI = "uri"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        // Creación de la tabla
        val createTableQuery = "CREATE TABLE $TABLE_PELICULAS (" +
                "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "$COLUMN_TITULO TEXT NOT NULL," +
                "$COLUMN_DESCRIPCION TEXT," +
                "$COLUMN_IMAGEN INTEGER," +
                "$COLUMN_DURACION INTEGER," +
                "$COLUMN_ANIO INTEGER," +
                "$COLUMN_PAIS TEXT,"+
                "$COLUMN_URI TEXT)"

        db?.execSQL(createTableQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_PELICULAS")
        onCreate(db)
    }
}

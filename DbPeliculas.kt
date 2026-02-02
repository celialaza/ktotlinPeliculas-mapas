package com.example.ud9cp1

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase

class DbPeliculas(context: Context) {

    private val dbHelper: AdminSQLiteOpenHelper = AdminSQLiteOpenHelper(context)
    private val db: SQLiteDatabase = dbHelper.writableDatabase

    // Obtienetodas las películas de la BBDD
    fun verPeliculas(): MutableList<Pelicula> {
        val listaPeliculas = mutableListOf<Pelicula>()

        val cursor: Cursor = db.query(
            AdminSQLiteOpenHelper.TABLE_PELICULAS,
            null,
            null,
            null,
            null,
            null,
            null
        )

        while (cursor.moveToNext()) {
            val pelicula = Pelicula(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(AdminSQLiteOpenHelper.COLUMN_ID)),
                titulo = cursor.getString(cursor.getColumnIndexOrThrow(AdminSQLiteOpenHelper.COLUMN_TITULO)),
                descripcion = cursor.getString(cursor.getColumnIndexOrThrow(AdminSQLiteOpenHelper.COLUMN_DESCRIPCION)),
                imagen = cursor.getInt(cursor.getColumnIndexOrThrow(AdminSQLiteOpenHelper.COLUMN_IMAGEN)),
                duracion = cursor.getInt(cursor.getColumnIndexOrThrow(AdminSQLiteOpenHelper.COLUMN_DURACION)),
                anio = cursor.getInt(cursor.getColumnIndexOrThrow(AdminSQLiteOpenHelper.COLUMN_ANIO)),
                pais = cursor.getString(cursor.getColumnIndexOrThrow(AdminSQLiteOpenHelper.COLUMN_PAIS)),
                uri = cursor.getString(cursor.getColumnIndexOrThrow(AdminSQLiteOpenHelper.COLUMN_URI)) ?: ""
            )
            listaPeliculas.add(pelicula)
        }
        cursor.close()
        return listaPeliculas
    }

    // Inserta una película
    fun insertarPelicula(pelicula: Pelicula): Long {
        val values = ContentValues().apply {
            // El ID se genera automáticamente
            put(AdminSQLiteOpenHelper.COLUMN_TITULO, pelicula.titulo)
            put(AdminSQLiteOpenHelper.COLUMN_DESCRIPCION, pelicula.descripcion)
            put(AdminSQLiteOpenHelper.COLUMN_IMAGEN, pelicula.imagen)
            put(AdminSQLiteOpenHelper.COLUMN_DURACION, pelicula.duracion)
            put(AdminSQLiteOpenHelper.COLUMN_ANIO, pelicula.anio)
            put(AdminSQLiteOpenHelper.COLUMN_PAIS, pelicula.pais)
        }
        return db.insert(AdminSQLiteOpenHelper.TABLE_PELICULAS, null, values)
    }

    // Edita el título de una película
    fun editarPelicula(id: Int, nuevoTitulo: String): Int {
        val values = ContentValues().apply {
            put(AdminSQLiteOpenHelper.COLUMN_TITULO, nuevoTitulo)
        }

        val whereClause = "${AdminSQLiteOpenHelper.COLUMN_ID} = ?"
        val whereArgs = arrayOf(id.toString())

        return db.update(AdminSQLiteOpenHelper.TABLE_PELICULAS, values, whereClause, whereArgs)
    }

    // Elimina una película
    fun eliminarPelicula(id: Int): Int {
        val whereClause = "${AdminSQLiteOpenHelper.COLUMN_ID} = ?"
        val whereArgs = arrayOf(id.toString())

        return db.delete(AdminSQLiteOpenHelper.TABLE_PELICULAS, whereClause, whereArgs)
    }

    // Limpia toda la tabla
    fun limpiarPeliculas() {
        db.delete(AdminSQLiteOpenHelper.TABLE_PELICULAS, null, null)
    }

    // Guarda la ruda de la foto cuando se hace
    fun actualizarUriFoto(id: Int, nuevaUri: String): Int {
        val values = ContentValues().apply {
            put(AdminSQLiteOpenHelper.COLUMN_URI, nuevaUri)
        }
        val whereClause = "${AdminSQLiteOpenHelper.COLUMN_ID} = ?"
        val whereArgs = arrayOf(id.toString())
        return db.update(AdminSQLiteOpenHelper.TABLE_PELICULAS, values, whereClause, whereArgs)
    }
}
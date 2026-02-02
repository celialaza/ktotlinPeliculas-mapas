package com.example.ud9cp1

import java.io.Serializable

class Pelicula(
    val id: Int,
    val titulo: String,
    val descripcion: String,
    val imagen: Int,
    val duracion:Int,
    val anio:Int,
    val pais:String,
    var uri: String = ""): Serializable {
}
package com.example.ud9cp1

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class MapsActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var mMap: GoogleMap
    private var peliculaId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_maps)

        // Recuperar ID de la película del Intent
        peliculaId = intent.getIntExtra("ID_PELICULA", -1)
        val nombrePelicula = intent.getStringExtra("NOMBRE_PELICULA") ?: "Mapa"

        // Cambiar título de la Activity
        title = "Cines: $nombrePelicula"

        // Iniciar el fragmento del mapa
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap

        // Obtener los cines asociados a esta película
        val cines = PeliculaProvider.getCinesPorPelicula(peliculaId)

        if (cines.isNotEmpty()) {
            for (cine in cines) {
                val posicion = LatLng(cine.latitud, cine.longitud)
                // Añadir marcador
                mMap.addMarker(MarkerOptions().position(posicion).title(cine.nombre))
            }

            // Mover la cámara al primer cine
            val primerCine = LatLng(cines[0].latitud, cines[0].longitud)
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(primerCine, 6f))
        }
    }
}
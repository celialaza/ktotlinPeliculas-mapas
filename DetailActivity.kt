package com.example.ud9cp1

import android.os.Build
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.ud9cp1.databinding.ActivityDetailBinding

class DetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.root)

        // Recupera los datos de la película
        val pelicula = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra("PELICULA_KEY", Pelicula::class.java)
        } else {
            intent.getSerializableExtra("PELICULA_KEY") as? Pelicula
        }

        // Rellena las vistas
        if (pelicula != null) {
            binding.ivImagen.setImageResource(pelicula.imagen)
            binding.tvTitulo.text = pelicula.titulo
            binding.tvDescripcion.text = pelicula.descripcion
            binding.tvAnio.text = "Año: " + pelicula.anio.toString()
            binding.tvDuracion.text = "Duración: ${pelicula.duracion} min"
            binding.tvPais.text=pelicula.pais
        }

        binding.btnVolver.setOnClickListener {
            finish()

        }
    }
}
package com.example.ud9cp1

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.ud9cp1.databinding.ActivityEditBinding

class EditActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditBinding
    private var position: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding =ActivityEditBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.root)


        // Recupera datos pasados
        val currentTitle = intent.getStringExtra("TITULO_ACTUAL")
        val imageId = intent.getIntExtra("IMAGEN_ID", 0)
        position = intent.getIntExtra("PELICULA_POS", -1)

        // Pone el título actual en el EditText
        binding.nuevoNombre.setText(currentTitle)


        if (imageId != 0) {
            binding.ivEditImagen.setImageResource(imageId)
        }


        binding.btnGuardar.setOnClickListener {
            val nuevoTitulo = binding.nuevoNombre.text.toString()

            val resultIntent = Intent()
            resultIntent.putExtra("NUEVO_TITULO", nuevoTitulo)
            resultIntent.putExtra("PELICULA_POS", position)
            setResult(Activity.RESULT_OK, resultIntent)
            finish()

        }

        binding.btnCancelar.setOnClickListener {
            finish()
        }
    }}
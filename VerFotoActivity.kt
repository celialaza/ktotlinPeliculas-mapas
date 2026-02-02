package com.example.ud9cp1


import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import coil.load
import com.example.ud9cp1.databinding.ActivityVerFotoBinding


class VerFotoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVerFotoBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityVerFotoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        title = "Foto de la Película"


        val uriString = intent.getStringExtra("URI_FOTO")

        if (!uriString.isNullOrEmpty()) {
            val uri = Uri.parse(uriString)


            binding.ivFotoDetalle.load(uri) {
                crossfade(true)
                placeholder(android.R.drawable.ic_menu_gallery)
                error(android.R.drawable.stat_notify_error)
            }
        } else {
            Toast.makeText(this, "Error: No se ha podido cargar la imagen", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
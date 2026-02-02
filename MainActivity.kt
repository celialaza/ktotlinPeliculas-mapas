package com.example.ud9cp1

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.ud9cp1.databinding.ActivityMainBinding
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity(), SearchView.OnQueryTextListener {
    private lateinit var binding: ActivityMainBinding

    private lateinit var listaPeliculasMostradas: MutableList<Pelicula>
    private lateinit var listaPeliculasCompleta: MutableList<Pelicula>

    private lateinit var adapter: PeliculaAdapter
    private lateinit var layoutManager: RecyclerView.LayoutManager
    private lateinit var editLauncher: ActivityResultLauncher<Intent>

    private lateinit var dbPeliculas: DbPeliculas

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.title = "Películas"

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // --- Lógica de la Base de Datos ---
        dbPeliculas = DbPeliculas(this)
        listaPeliculasMostradas = dbPeliculas.verPeliculas()
        listaPeliculasCompleta = mutableListOf()
        listaPeliculasCompleta.addAll(listaPeliculasMostradas)

        if (listaPeliculasMostradas.isEmpty()) {
            display("Cargando películas por primera vez...")
            val peliculasProvider = PeliculaProvider.cargarLista
            peliculasProvider.forEach { pelicula ->
                dbPeliculas.insertarPelicula(pelicula)
            }
            listaPeliculasMostradas.addAll(dbPeliculas.verPeliculas())
            listaPeliculasCompleta.addAll(listaPeliculasMostradas)
        }

        layoutManager = LinearLayoutManager(this)
        binding.rvPeliculas.layoutManager = layoutManager
        adapter = PeliculaAdapter(listaPeliculasMostradas) { pelicula ->
            onItemSelected(pelicula)
        }
        binding.rvPeliculas.adapter = adapter
        binding.rvPeliculas.setHasFixedSize(true)

        binding.swipeRefresh.setOnRefreshListener {
            recargarListaDesdeBBDD() // Usamos la función auxiliar
            binding.swipeRefresh.isRefreshing = false
        }

        editLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val data = result.data
                val updatedTitle = data?.getStringExtra("NUEVO_TITULO")
                val position = data?.getIntExtra("PELICULA_POS", -1)

                if (position != null && position != -1 && !updatedTitle.isNullOrEmpty()) {
                    val peliculaAntigua = listaPeliculasMostradas[position]
                    val peliculaActualizada = Pelicula(
                        id = peliculaAntigua.id,
                        titulo = updatedTitle,
                        descripcion = peliculaAntigua.descripcion,
                        imagen = peliculaAntigua.imagen,
                        duracion = peliculaAntigua.duracion,
                        anio = peliculaAntigua.anio,
                        pais = peliculaAntigua.pais,
                        uri = peliculaAntigua.uri // Mantenemos la URI si la tuviera
                    )

                    dbPeliculas.editarPelicula(peliculaActualizada.id, peliculaActualizada.titulo)
                    listaPeliculasMostradas[position] = peliculaActualizada

                    val indexEnCompleta = listaPeliculasCompleta.indexOfFirst { it.id == peliculaActualizada.id }
                    if (indexEnCompleta != -1) {
                        listaPeliculasCompleta[indexEnCompleta] = peliculaActualizada
                    }

                    adapter.notifyItemChanged(position)
                    display("Película actualizada: $updatedTitle")
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        recargarListaDesdeBBDD()
    }

    private fun recargarListaDesdeBBDD() {
        listaPeliculasMostradas.clear()
        listaPeliculasCompleta.clear()

        val nuevosDatos = dbPeliculas.verPeliculas()

        listaPeliculasMostradas.addAll(nuevosDatos)
        listaPeliculasCompleta.addAll(nuevosDatos)

        adapter.notifyDataSetChanged()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu, menu)

        val searchItem = menu?.findItem(R.id.app_bar_search)
        val searchView = searchItem?.actionView as? SearchView

        searchView?.setOnQueryTextListener(this)

        return true
    }

    private fun onItemSelected(pelicula: Pelicula) {
        val intent = Intent(this, MapsActivity::class.java)
        intent.putExtra("ID_PELICULA", pelicula.id)
        intent.putExtra("NOMBRE_PELICULA", pelicula.titulo)
        startActivity(intent)
    }

    private fun display(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
    }

    override fun onContextItemSelected(item: MenuItem): Boolean {
        // Obtenemos la película de la lista ACTUALIZADA
        val peliculaAfectada: Pelicula = listaPeliculasMostradas[item.groupId]

        when (item.itemId) {
            0 -> { // Eliminar
                val alert = AlertDialog.Builder(this).setTitle("Eliminar ${peliculaAfectada.titulo}")
                    .setMessage("Estás seguro de que quieres eliminar ${peliculaAfectada.titulo}?")
                    .setNeutralButton("Cerrar", null).setPositiveButton("Aceptar") { _, _ ->
                        dbPeliculas.eliminarPelicula(peliculaAfectada.id)
                        display("Se ha eliminado ${peliculaAfectada.titulo}")
                        listaPeliculasMostradas.removeAt(item.groupId)
                        listaPeliculasCompleta.remove(peliculaAfectada)
                        adapter.notifyItemRemoved(item.groupId)
                    }.create()
                alert.show()
            }
            1 -> { // Editar
                val intent = Intent(this, EditActivity::class.java)
                intent.putExtra("TITULO_ACTUAL", peliculaAfectada.titulo)
                intent.putExtra("PELICULA_POS", item.groupId)
                intent.putExtra("IMAGEN_ID", peliculaAfectada.imagen)
                editLauncher.launch(intent)
            }
            2 -> { // Detalle
                val intent = Intent(this, DetailActivity::class.java)
                intent.putExtra("PELICULA_KEY", peliculaAfectada) // Asegúrate que Pelicula sea Serializable o Parcelable
                startActivity(intent)
            }
            3 -> { // Hacer foto
                val intent = Intent(this, FotoActivity::class.java)
                intent.putExtra("ID_PELICULA", peliculaAfectada.id)
                startActivity(intent)
            }

            4 -> { // Ver foto
                if (peliculaAfectada.uri.isNotEmpty()) {
                    val intent = Intent(this, VerFotoActivity::class.java)
                    intent.putExtra("URI_FOTO", peliculaAfectada.uri)
                    startActivity(intent)
                } else {
                    Toast.makeText(this, "No hay foto para esta película", Toast.LENGTH_SHORT)
                        .show()
                }
            }
        }
        return super.onContextItemSelected(item)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.limpiar) {
            val alert = AlertDialog.Builder(this)
                .setTitle("Limpiar lista")
                .setMessage("¿Estás seguro de que quieres eliminar la lista completa?")
                .setNeutralButton("Cerrar", null)
                .setPositiveButton("Aceptar") { _, _ ->
                    dbPeliculas.limpiarPeliculas()
                    listaPeliculasMostradas.clear()
                    listaPeliculasCompleta.clear()
                    adapter.notifyDataSetChanged()
                    display("Lista limpiada")
                }
                .create()
            alert.show()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onQueryTextSubmit(query: String?): Boolean {
        return false
    }

    override fun onQueryTextChange(newText: String?): Boolean {
        filtrarLista(newText)
        return true
    }

    private fun filtrarLista(query: String?) {
        val queryEnMinusculas = query?.lowercase() ?: ""
        val listaFiltrada = if (queryEnMinusculas.isEmpty()) {
            listaPeliculasCompleta
        } else {
            listaPeliculasCompleta.filter {
                it.titulo.lowercase().contains(queryEnMinusculas)
            }
        }
        listaPeliculasMostradas.clear()
        listaPeliculasMostradas.addAll(listaFiltrada)
        adapter.notifyDataSetChanged()
    }
}
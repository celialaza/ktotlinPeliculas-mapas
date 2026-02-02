package com.example.ud9cp1

import android.view.ContextMenu
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.example.ud9cp1.databinding.ItemPeliculasBinding

class PeliculaViewHolder (view: View): RecyclerView.ViewHolder(view), View.OnCreateContextMenuListener {
    private val binding= ItemPeliculasBinding.bind(view)
    private lateinit var pelicula: Pelicula

    fun render(item: Pelicula, onClickListener: (Pelicula)->Unit){
        pelicula=item
        binding.tvPeliculaTitulo.text=item.titulo

        binding.ivPelicula.setImageResource(item.imagen)
        itemView.setOnClickListener{
            onClickListener(item)
        }
        itemView.setOnCreateContextMenuListener(this)
    }
    override fun onCreateContextMenu(
        p0: ContextMenu?,
        p1: View,
        p2: ContextMenu.ContextMenuInfo?
    ){
        p0!!.setHeaderTitle(pelicula.titulo)
        p0.add(this.adapterPosition,0,0,"Eliminar")
        p0.add(this.adapterPosition,1,1,"Editar")
        p0.add(this.adapterPosition, 2, 2, "Detalle")
        p0.add(this.adapterPosition, 3, 3, "Hacer foto")
        p0.add(this.adapterPosition, 4, 4, "Ver foto")

    }
}
package com.diego.pokeapp

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.diego.pokeapp.databinding.ItemPokemonBinding
import com.squareup.picasso.Picasso
class PokemonAdapter(private var pokemonList: List<PokemonDetail>) :
    RecyclerView.Adapter<PokemonAdapter.PokemonViewHolder>() {


    //este ViewHolder guarda la referencia a la vista del ítem
    class PokemonViewHolder(val binding: ItemPokemonBinding) : RecyclerView.ViewHolder(binding.root)


    // este metodo se llama cuando se necesita crear un nuevo ViewHolder
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PokemonViewHolder {
        val binding = ItemPokemonBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PokemonViewHolder(binding)
    }


    override fun onBindViewHolder(holder: PokemonViewHolder, position: Int) {
        //obtengo el pokemon en la posición actual de la lista
        val pokemon = pokemonList[position]

        //asigno el nombre del pokemon al TextView correspondiente
        holder.binding.tvPokemonName.text = pokemon.name

        //asigno el ID del pokemon al TextView, formateado como string
        holder.binding.tvPokemonId.text = "ID: ${pokemon.id}"

        //convierto la lista de tipos a un string separado por comas (ej: "fire, flying")
        val tipos = pokemon.typeList.joinToString(", ") { it.typeInfo.typeName }
        holder.binding.tvPokemonTypes.text = "Tipos: $tipos"

        //uso Picasso para cargar la imagen desde la URL y mostrarla en el ImageView
        Picasso.get().load(pokemon.images.photo).into(holder.binding.ivPokemonImage)
    }

    //devuelve el número de elementos de la lista
    override fun getItemCount(): Int = pokemonList.size


    //metodo para actualizar la lista desde el Activity
    fun updateData(newList: List<PokemonDetail>) {
        //remplazo la lista antigua por la nueva
        this.pokemonList = newList
        //notifico al RecyclerView que los datos cambiaron para que se redibuje
        //este metodo des de la clase Recyclerview.Adapter
        notifyDataSetChanged()
    }
}

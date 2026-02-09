package com.diego.pokeapp

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import com.diego.pokeapp.databinding.ActivityMainBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

//en esta clase controlo toda la lógica de la app
class MainActivity : AppCompatActivity() {

    //declaro estas variables como lateinit porque las inicializaré después en el onCreate
    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: PokemonAdapter

    //uso mutableListOf porque esta lista irá cambiando según las búsquedas del usuario
    private val pokemonList = mutableListOf<PokemonDetail>()

    //este metodo se ejecuta cuando la actividad se crea
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

       //inicializamos el recycler view y la barra de busqueda
        initRecyclerView()
        initSearchBar()
    }


    //configuro el RecyclerView para mostrar la lista de Pokémon
    private fun initRecyclerView() {
        //creo una instancia del adapter pasándole la lista vacía inicialmente
        adapter = PokemonAdapter(pokemonList)
        //configuro el layout manager para que muestre los ítems en una lista vertical
        binding.rvPokemonList.layoutManager = LinearLayoutManager(this)
        //asigno el adapter al RecyclerView para que pueda mostrar los datos
        binding.rvPokemonList.adapter = adapter
    }

    //configuración de la barra de búsqueda
    //aquí configuro la lógica cuando el usuario escribe y envía una búsqueda
    private fun initSearchBar() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            //utilizo esta interfaz de android de la clase SearchView
            //este metodo se ejecuta cuando el usuario pulsa el botón de buscar
            override fun onQueryTextSubmit(query: String?): Boolean {
                //verifico que la query no esté vacía antes de buscar
                if (!query.isNullOrEmpty()) {
                    buscarPokemon(query.lowercase()) //mi api en este caso requiere minúsculas
                }
                //devuelvo true para indicar que he manejado el evento
                return true
            }
            //este metodo se llama mientras el usuario escribe o borra un caracter
            override fun onQueryTextChange(newText: String?): Boolean = false
        })
    }

    //configuración de Retrofit
    //este metodo crea y configura la instancia de Retrofit para hacer llamadas a la API
    private fun getRetrofit(): Retrofit {
        return Retrofit.Builder()
            //defino la URL base de la PokeAPI
            .baseUrl("https://pokeapi.co/api/v2/")
            //añado el converter de Gson para convertir JSON a objetos Kotlin automáticamente
            .addConverterFactory(GsonConverterFactory.create())
            //construyo y retorno la instancia de Retrofit lista para usar
            .build()
    }

    //lógica de la API con Corrutinas
    //este metodo busca pokemons, primero por tipo y si no encuentra, por nombre individual
    private fun buscarPokemon(query: String) {
        //preparo el texto de búsqueda: lo paso a minusculas yquito espacios al principio y al final
        val textoBusqueda = query.lowercase().trim()

        //uso CoroutineScope con Dispatchers.IO para hacer la llamada en un hilo separado
        CoroutineScope(Dispatchers.IO).launch {
            //creo el servicio de Retrofit para hacer las llamadas a la API
            val service = getRetrofit().create(PokeApiService::class.java)
            //inicializo una lista temporal para guardar los resultados que encuentre
            val resultados = mutableListOf<PokemonDetail>()


            //primero intento buscar si el texto es un tipo de Pokémon (fire, water, grass, etc.)
            val respuestaTipo = service.getPokemonByType(textoBusqueda)

            //si la respuesta fue exitosa y tiene datos, proceso la lista de Pokémon de ese tipo
            if (respuestaTipo.isSuccessful && respuestaTipo.body() != null) {
                //si funciona, pedimos los detalles de los primeros 10
                //utilizo esta lambda para añadir cada item a la lista de resultados
                respuestaTipo.body()!!.pokemonList.take(10).forEach { item ->
                    val pokemonTipo = service.getPokemon(item.pokemonSummary.name).body()
                    //si el pokemon no es nulo, lo añado a la lista de resultados
                    if (pokemonTipo != null) resultados.add(pokemonTipo)
                }
            } else {

                //si no encontró el tipo, intento buscar un Pokémon por su nombre exacto
                val pokemonNombre = service.getPokemon(textoBusqueda)
                if (pokemonNombre.isSuccessful && pokemonNombre.body() != null) {
                    //si lo encuentro, lo añado directamente a los resultados
                    resultados.add(pokemonNombre.body()!!)
                }
            }

            //como las corrutinas corren en otro hilo, vuelvo al hilo principal para actualizar la vista
            runOnUiThread {
                //verifico si encontramos algo para mostrar
                if (resultados.isNotEmpty()) {
                    //actualizo el adapter con los nuevos datos encontrados
                    adapter.updateData(resultados)
                } else {
                    /*
                    utilizo toast para mostrar un mensaje que aparece y desaparece solo
                    no requiere de ninguna acción del usuario
                    pertenece a la calse android.widget.toast
                     */

                    //si no encuentro nada, muestro un texto para informar al usuario
                    Toast.makeText(this@MainActivity, "No se encontró nada", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}

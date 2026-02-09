package com.diego.pokeapp

import com.google.gson.annotations.SerializedName


//esta clase la uso para guardar toda la información de un pokemon cuando hago la petición a la API
data class PokemonDetail(
    //aquí guardo el nombre del pokemon que me viene en el JSON
    @SerializedName("name") val name: String,

    ///////////////////////////////////////////////////////////////////
    //el ID es el número de la pokedex, por ejemplo Pikachu es el 25
    @SerializedName("id") val id: Int,

    ///////////////////////////////////////////////////////////////////
    //aquí meto todas las imágenes del pokemon, aunque luego solo uso una
    @SerializedName("sprites") val images: Sprites,

    ///////////////////////////////////////////////////////////////////
    //esta lista me guarda los tipos del pokemon (fuego, agua, etc.)
    //algunos tienen 1 tipo y otros 2, por eso es una lista
    @SerializedName("types") val typeList: List<TypeSlot>
)
///////////////////////////////////////////////////////////////////
//esta clase la hice para sacar solo la imagen que me interesa del pokemon
data class Sprites(
    //me quedo con la imagen frontal por defecto
    @SerializedName("front_default") val photo: String
)

///////////////////////////////////////////////////////////////////
//esta clase es como un envoltorio para acceder al tipo del pokemon
//la API lo estructura así y no hay más remedio que hacerlo
data class TypeSlot(
    //dentro de esta propiedad es donde está la info real del tipo
    @SerializedName("type") val typeInfo: TypeInfo
)

///////////////////////////////////////////////////////////////////
//aquí ya tengo la info del tipo que me interesa
data class TypeInfo(
    //el nombre del tipo en texto: fire, water, grass ...
    @SerializedName("name") val typeName: String
)
///////////////////////////////////////////////////////////////////
//esta clase la uso cuando busco pokemons filtrando por tipo
data class TypeResponse(
    //me devuelve una lista con todos los pokemons que tienen ese tipo
    //no puedo acceder directamente a los nombres, hay que ir bajando niveles
    @SerializedName("pokemon") val pokemonList: List<TypePokemonEntry>
)

///////////////////////////////////////////////////////////////////
//otro nivel de anidación más para acceder al tipo
data class TypePokemonEntry(
    //aquí dentro está el resumen del pokemon con su nombre
    @SerializedName("pokemon") val pokemonSummary: PokemonSummary
)

///////////////////////////////////////////////////////////////////
//esta clase solo tiene el nombre del pokemon
data class PokemonSummary(
    // Guardo el nombre porque luego lo necesito para hacer otra llamada a la API
    // y conseguir los datos completos (foto, tipos, etc.)
    @SerializedName("name") val name: String
)

/*
 * aclaración estructura json:
 *
 * la api de pokemon me devuelve los datos en formato JSON.
 * Uso la librería Gson para convertir ese JSON en objetos Kotlin que puedo usar.
 *
 * gson crea un objeto PokemonDetail en el que yo indico los atributos:
 * - name = "pikachu"
 * - id = 25
 * - images.photo = "https://..."
 * - typeList[0].typeInfo.typeName = "electric"
 *
 * para acceder al tipo de Pikachu tendría que hacer:
 * pokemonDetail.typeList[0].typeInfo.typeName
 *
 * es un poco lío porque la api tiene varios niveles de anidación
 */
package com.diego.pokeapp

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

/*
 * esta clase implementa la interfaz que define los endpoints de la PokeAPI
 * aquí declaro los metodos que Retrofit usará para hacer las llamadas HTTP a la API
 */
interface PokeApiService {
    @GET("pokemon/{name}")
    suspend fun getPokemon(@Path("name") pokemonName: String): Response<PokemonDetail>

    @GET("type/{typeName}")
    suspend fun getPokemonByType(@Path("typeName") typeName: String): Response<TypeResponse>
}


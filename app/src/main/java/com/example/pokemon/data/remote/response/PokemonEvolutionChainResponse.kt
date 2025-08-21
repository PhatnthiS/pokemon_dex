package com.example.pokemon.data.remote.response

import com.google.gson.annotations.SerializedName

data class PokemonEvolutionChainResponse(
    val chain: Chain
)

data class Chain(
    @SerializedName("evolves_to") val evolvesTo: List<Evolution>,
    val species: PokemonCommonInfo
)

data class Evolution(
    @SerializedName("evolves_to") val evolvesTo:  List<Evolution>,
    val species: PokemonCommonInfo
)




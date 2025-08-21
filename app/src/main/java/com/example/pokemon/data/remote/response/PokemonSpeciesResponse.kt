package com.example.pokemon.data.remote.response

import com.google.gson.annotations.SerializedName

data class PokemonSpeciesResponse(
    val names: List<Names>,
    @SerializedName("flavor_text_entries") val flavorText: List<FlavorText>,
    val habitat: Habitat?,
    @SerializedName("evolution_chain") val evolutionChain : EvolutionChain
)

data class Names(
    val name: String,
    val language: PokemonCommonInfo
)

data class FlavorText(
    @SerializedName("flavor_text") val text: String,
    val language: PokemonCommonInfo
)

data class Habitat(
    val name: String,
)

data class EvolutionChain(
    val url: String,
)


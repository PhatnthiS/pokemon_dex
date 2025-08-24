package com.example.pokemon.domain.model


data class PokemonSpecies(
    val name: List<PokemonName>,
    val flavorText: List<PokemonFlavorText>,
    val habitat:String?,
    val evolutionChainUrl:String,
    val varieties: List<PokemonVarieties>
)
package com.example.pokemon.domain.model

data class PokemonSprites(
    val dreamWorld: PokemonImageUrl,
    val home: PokemonImageUrl,
    val official: PokemonImageUrl,
)

data class PokemonImageUrl(
    val imageUrl: String?,
)
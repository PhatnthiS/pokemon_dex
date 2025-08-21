package com.example.pokemon.domain.model

data class PokemonEvolutionChain(
    val stage1: PokemonCommonInfo,
    val stage2: PokemonCommonInfo?,
    val stage3: PokemonCommonInfo?
)
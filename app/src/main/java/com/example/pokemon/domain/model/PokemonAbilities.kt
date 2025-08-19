package com.example.pokemon.domain.model

data class PokemonAbilities(
    val effectEntries: List<PokemonEffectEntry>,
    val flavorText: List<PokemonFlavorText>
)
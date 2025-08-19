package com.example.pokemon.domain.model

data class PokemonAbilityDetails(
    val name: String,
    val effectEntries: List<PokemonEffectEntry>,
    val flavorText: List<PokemonFlavorText>
)
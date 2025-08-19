package com.example.pokemon.domain.model

data class PokemonDetail(
    val name: String,
    val sprites: PokemonSprites,
    val height: Int,
    val weight: Int,
    val species: PokemonCommonInfo,
    val types: List<PokemonTypeSlot>,
    val stats: List<PokemonStat>,
    val exp: Int,
    val abilities: List<PokemonAbility>
)
package com.example.pokemon.data.remote.response

import com.google.gson.annotations.SerializedName

data class PokemonAbilitiesResponse(
    val name: String,
    @SerializedName("effect_entries") val effectEntries: List<EffectEntry>,
    @SerializedName("flavor_text_entries") val flavorText: List<FlavorText>,
)

data class EffectEntry(
    val effect: String,
    val language: PokemonCommonInfo,
    @SerializedName("short_effect") val shortEffect: String,
)
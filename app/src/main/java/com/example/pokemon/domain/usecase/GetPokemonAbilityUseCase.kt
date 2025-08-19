package com.example.pokemon.domain.usecase

import com.example.pokemon.data.repository.PokemonRepository
import com.example.pokemon.domain.model.PokemonAbilityDetails

class GetPokemonAbilityUseCase(private val repository: PokemonRepository) {
    suspend operator fun invoke(id: String): PokemonAbilityDetails {
        return repository.getPokemonAbilities(id)
    }
}
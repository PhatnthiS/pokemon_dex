package com.example.pokemon.domain.usecase

import com.example.pokemon.data.repository.PokemonRepository
import com.example.pokemon.domain.model.PokemonAbilities

class GetPokemonAbilityUseCase(private val repository: PokemonRepository) {
    suspend operator fun invoke(id: String): PokemonAbilities {
        return repository.getPokemonAbilities(id)
    }
}
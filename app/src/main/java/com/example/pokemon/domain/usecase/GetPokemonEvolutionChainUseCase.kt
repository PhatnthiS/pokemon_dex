package com.example.pokemon.domain.usecase

import com.example.pokemon.data.repository.PokemonRepository
import com.example.pokemon.domain.model.PokemonEvolutionChain

class GetPokemonEvolutionChainUseCase(private val repository: PokemonRepository) {
    suspend operator fun invoke(id: String): PokemonEvolutionChain {
        return repository.getPokemonEvolutionChain(id)
    }
}
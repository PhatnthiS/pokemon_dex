package com.example.pokemon.ui.pokemondetail


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokemon.domain.usecase.GetPokemonAbilityUseCase
import com.example.pokemon.domain.usecase.GetPokemonDetailUseCase
import com.example.pokemon.domain.usecase.GetPokemonEvolutionChainUseCase
import com.example.pokemon.domain.usecase.GetPokemonSpeciesUseCase
import com.example.pokemon.utils.getIdFromUrl
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PokemonDetailViewModel(
    private val getPokemonDetailUseCase: GetPokemonDetailUseCase,
    private val getPokemonSpeciesUseCase: GetPokemonSpeciesUseCase,
    private val getPokemonAbilityUseCase: GetPokemonAbilityUseCase,
    private val getPokemonEvolutionChainUseCase: GetPokemonEvolutionChainUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<PokemonDetailUiState>(PokemonDetailUiState.Loading)
    val uiState: StateFlow<PokemonDetailUiState> = _uiState

    private val loadedPokemonIds = mutableSetOf<String>()
    fun loadPokemonDetail(id: String) {
        if (loadedPokemonIds.contains(id)) return
        loadedPokemonIds.add(id)

        viewModelScope.launch {
            _uiState.value = PokemonDetailUiState.Loading

            try {
                val detail = getPokemonDetailUseCase(id)
                val specie = getPokemonSpeciesUseCase(getIdFromUrl(detail.species.url))

                val abilityUrl = detail.abilities.map { it.ability.url }
                val ability = abilityUrl.map { url ->
                    async { getPokemonAbilityUseCase(getIdFromUrl(url)) }
                }.awaitAll()

                val evoChain = getPokemonEvolutionChainUseCase(getIdFromUrl(specie.evolutionChainUrl))

                _uiState.value = PokemonDetailUiState.Success(detail, specie, ability, evoChain)
            } catch (e: Exception) {

                showError(e.message)
            }
        }
    }

    private fun showError(message: String?) {
        _uiState.value = PokemonDetailUiState.Error(message ?: "Unknown error occurred")
    }
}

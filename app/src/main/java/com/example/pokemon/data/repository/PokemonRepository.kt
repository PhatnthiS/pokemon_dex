package com.example.pokemon.data.repository

import com.example.pokemon.data.remote.PokemonApiService
import com.example.pokemon.domain.model.Pokemon
import com.example.pokemon.domain.model.PokemonAbilityDetails
import com.example.pokemon.domain.model.PokemonAbility
import com.example.pokemon.domain.model.PokemonCommonInfo
import com.example.pokemon.domain.model.PokemonDetail
import com.example.pokemon.domain.model.PokemonEffectEntry
import com.example.pokemon.domain.model.PokemonEvolutionChain
import com.example.pokemon.domain.model.PokemonFlavorText
import com.example.pokemon.domain.model.PokemonImageUrl
import com.example.pokemon.domain.model.PokemonName
import com.example.pokemon.domain.model.PokemonSpecies
import com.example.pokemon.domain.model.PokemonSprites
import com.example.pokemon.domain.model.PokemonStat
import com.example.pokemon.domain.model.PokemonType
import com.example.pokemon.domain.model.PokemonTypeEnum
import com.example.pokemon.domain.model.PokemonTypeSlot
import com.example.pokemon.domain.model.PokemonVarieties
import com.example.pokemon.utils.baseHyphenNames
import com.example.pokemon.utils.getDisplayStat
import com.example.pokemon.utils.getIdFromUrl
import com.example.pokemon.utils.getSpriteBadgeUrl
import com.example.pokemon.utils.getSpriteUrl


class PokemonRepository(private val api: PokemonApiService) {

    suspend fun getPokemonList(): List<Pokemon> {
        val listResponse = api.getPokemonList()
        return listResponse.results.filter { pokemon ->
            !pokemon.name.contains("-") || pokemon.name in baseHyphenNames
        }.map { result ->
            val id = getIdFromUrl(result.url)
            Pokemon(
                id = id,
                name = result.name.replaceFirstChar { it.uppercase() },
                imageUrl = getSpriteUrl(id)
            )
        }
    }


    suspend fun getPokemonDetail(id: String): PokemonDetail {
        val detailResponse = api.getPokemonDetail(id)
        return PokemonDetail(
            name = detailResponse.name.replaceFirstChar { it.uppercase() },
            sprites = PokemonSprites(
                dreamWorld = PokemonImageUrl(detailResponse.sprites.otherSprites.dreamWorld.frontDefault),
                home = PokemonImageUrl(detailResponse.sprites.otherSprites.home.frontDefault),
                official = PokemonImageUrl(detailResponse.sprites.otherSprites.official.frontDefault)
            ),
            height = detailResponse.height,
            weight = detailResponse.weight,
            species = PokemonCommonInfo(
                name = detailResponse.species.name, url = detailResponse.species.url
            ),
            types = detailResponse.types.map {
                PokemonTypeSlot(
                    type = PokemonType(
                        typeEnum = PokemonTypeEnum.fromName(it.type.name),
                        url = getSpriteBadgeUrl(getIdFromUrl(it.type.url))
                    )
                )
            },
            stats = detailResponse.stats.map {
                PokemonStat(name = getDisplayStat(it.stat.name), value = it.baseStat)
            },
            exp = detailResponse.exp,
            abilities = detailResponse.abilities.map { ability ->
                PokemonAbility(
                    ability = PokemonCommonInfo(
                        name = ability.ability.name,
                        url = ability.ability.url
                    ),
                    isHidden = ability.isHidden
                )
            }
        )
    }

    suspend fun getPokemonSpecies(id: String): PokemonSpecies {
        val speciesResponse = api.getPokemonSpecies(id)
        return PokemonSpecies(
            name = speciesResponse.names.map { names ->
                PokemonName(
                    name = names.name,
                    language = PokemonCommonInfo(
                        name = names.language.name,
                        url = names.language.url
                    )
                )
            },
            flavorText = speciesResponse.flavorText.map { flavorText ->
                PokemonFlavorText(
                    text = flavorText.text,
                    language = PokemonCommonInfo(
                        name = flavorText.language.name,
                        url = flavorText.language.url
                    )
                )
            },
            habitat = speciesResponse.habitat?.name,
            evolutionChainUrl = speciesResponse.evolutionChain.url,
            varieties = speciesResponse.varieties.map { variety ->
                PokemonVarieties(
                    isDefault = variety.isDefault,
                    pokemon = PokemonCommonInfo(
                        name = variety.pokemon.name.split("-")
                            .joinToString("-") { name -> name.replaceFirstChar { it.uppercase() } },
                        url = variety.pokemon.url
                    )
                )
            },
        )
    }

    suspend fun getPokemonAbilities(id: String): PokemonAbilityDetails {
        val abilitiesResponse = api.getPokemonAbilities(id)
        return PokemonAbilityDetails(
            name = abilitiesResponse.name,
            effectEntries = abilitiesResponse.effectEntries.map { effectEntry ->
                PokemonEffectEntry(
                    effect = effectEntry.effect,
                    language = PokemonCommonInfo(
                        name = effectEntry.language.name,
                        url = effectEntry.language.url
                    ),
                    shortEffect = effectEntry.shortEffect
                )
            },
            flavorText = abilitiesResponse.flavorText.map { flavorText ->
                PokemonFlavorText(
                    text = flavorText.text,
                    language = PokemonCommonInfo(
                        name = flavorText.language.name,
                        url = flavorText.language.url
                    )
                )
            }


        )
    }

    suspend fun getPokemonEvolutionChain(id: String): PokemonEvolutionChain {
        val evoChainResponse = api.getPokemonEvolutionChain(id)
        return PokemonEvolutionChain(
            stage1 = PokemonCommonInfo(
                evoChainResponse.chain.species.name.replaceFirstChar { it.uppercase() },
                evoChainResponse.chain.species.url
            ),
            stage2 = evoChainResponse.chain.evolvesTo.firstOrNull()?.let { stage2 ->
                PokemonCommonInfo(
                    name = stage2.species.name.replaceFirstChar { it.uppercase() },
                    url = stage2.species.url
                )
            },
            stage3 = evoChainResponse.chain.evolvesTo.firstOrNull()?.let { stage2 ->
                stage2.evolvesTo.firstOrNull()?.let { stage3 ->
                    PokemonCommonInfo(
                        name = stage3.species.name.replaceFirstChar { it.uppercase() },
                        url = stage3.species.url
                    )
                }
            }
        )
    }
}

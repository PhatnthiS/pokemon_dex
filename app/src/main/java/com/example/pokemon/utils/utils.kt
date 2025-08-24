package com.example.pokemon.utils

import android.annotation.SuppressLint
import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavController
import com.example.pokemon.domain.model.PokemonEffectEntry
import com.example.pokemon.domain.model.PokemonFlavorText
import com.example.pokemon.domain.model.PokemonName
import com.lottiefiles.dotlottie.core.compose.ui.DotLottieAnimation
import com.lottiefiles.dotlottie.core.util.DotLottieSource


fun getSpriteUrl(id: String): String {
    return "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$id.png"
}

fun getIdFromUrl(url: String): String {
    return url.trimEnd('/').split("/").last()
}


fun getDisplayStat(statName: String): String {
    return mapOf(
        "hp" to "HP",
        "attack" to "ATK",
        "defense" to "DEF",
        "special-attack" to "SP. ATK",
        "special-defense" to "SP. DEF",
        "speed" to "SPD"
    )[statName] ?: statName
}

fun getSpriteBadgeUrl(id: String): String {
    return "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/types/generation-viii/sword-shield/$id.png"
}

fun getNameByLanguage(nameList: List<PokemonName>,isEnglish : Boolean): String {
    val language = if (isEnglish) "en" else "roomaji"
    val name = nameList
        .firstOrNull { it.language.name == language } ?: nameList.first()

    return name.name
}

fun getEnglishFlavorText(flavorTextList: List<PokemonFlavorText>): String {
    val text = flavorTextList
        .firstOrNull { it.language.name == "en" }
        ?: flavorTextList.firstOrNull()

    return text?.text?.replace("\n", " ") ?: ""
}

fun getEnglishEffectText(effectEntryList: List<PokemonEffectEntry>, shortVersion: Boolean): String {
    val effectEntry = effectEntryList
        .firstOrNull { it.language.name == "en" }
        ?: effectEntryList.firstOrNull()

    return if (shortVersion) {
        effectEntry?.shortEffect ?: ""
    } else {
        effectEntry?.effect ?: ""
    }
}

@SuppressLint("DefaultLocale")
fun decimeterToMeter(decimeters: Int): String {
    val meters = decimeters * 0.1
    return String.format("%.2f m", meters)
}

@SuppressLint("DefaultLocale")
fun hectogramToKg(hectograms: Int): String {
    val kg = hectograms * 0.1
    return String.format("%.1f kg", kg)
}

@Composable
fun PokemonLoading() {
    DotLottieAnimation(
        source = DotLottieSource.Asset("pokeball_loading.lottie"),
        autoplay = true,
        loop = true,
        speed = 3f,
        useFrameInterpolation = true,

        )
}

fun NavController.navigateSafely(safely: Boolean = true, navigate: NavController.() -> Unit) {
    val state = currentBackStackEntry?.lifecycle?.currentState ?: Lifecycle.State.RESUMED
    if (!safely || state == Lifecycle.State.RESUMED) {
        navigate()
    }
}

fun NavController.popBackStackSafely(
    safely: Boolean = true,
    destinationId: Int? = null,
    inclusive: Boolean = false
): Boolean {
    val state = currentBackStackEntry?.lifecycle?.currentState ?: Lifecycle.State.RESUMED
    return if (!safely || state == Lifecycle.State.RESUMED) {
        if (destinationId != null) {
            popBackStack(destinationId, inclusive)
        } else {
            popBackStack()
        }
    } else {
        false
    }
}

val baseHyphenNames = setOf(
    "ho-oh", "porygon-z", "jangmo-o", "hakamo-o", "kommo-o",
    "ting-lu", "chien-pao", "wo-chien", "chi-yu",
    "farfetch'd", "mr-mime", "mime-jr","mr-rime", "porygon-2", "type: null",
    "nidoran-f", "nidoran-m"
)


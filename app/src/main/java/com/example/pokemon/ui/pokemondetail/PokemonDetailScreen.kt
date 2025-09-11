package com.example.pokemon.ui.pokemondetail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.SvgDecoder
import com.example.pokemon.domain.model.PokemonAbility
import com.example.pokemon.domain.model.PokemonAbilityDetails
import com.example.pokemon.domain.model.PokemonCommonInfo
import com.example.pokemon.domain.model.PokemonDetail
import com.example.pokemon.domain.model.PokemonEvolutionChain
import com.example.pokemon.domain.model.PokemonName
import com.example.pokemon.domain.model.PokemonSpecies
import com.example.pokemon.domain.model.PokemonSprites
import com.example.pokemon.domain.model.PokemonTypeSlot
import com.example.pokemon.domain.model.PokemonVarieties
import com.example.pokemon.utils.PokemonLoading
import com.example.pokemon.utils.decimeterToMeter
import com.example.pokemon.utils.getEnglishEffectText
import com.example.pokemon.utils.getEnglishFlavorText
import com.example.pokemon.utils.getIdFromUrl
import com.example.pokemon.utils.getNameByLanguage
import com.example.pokemon.utils.getSpriteUrl
import com.example.pokemon.utils.hectogramToKg
import com.example.pokemon.utils.navigateSafely
import com.example.pokemon.utils.popBackStackSafely

@Composable
fun PokemonDetailScreen(
    navController: NavController,
    viewModel: PokemonDetailViewModel,
    pokemonId: String,
) {
    val uiState by viewModel.uiState.collectAsState()
    val infoPagerState = rememberPagerState(pageCount = { 3 })
    var showEnglishName by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(pokemonId) {
        viewModel.loadPokemonDetail(pokemonId)
    }

    when (uiState) {
        is PokemonDetailUiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                PokemonLoading()
            }
        }

        is PokemonDetailUiState.Error ->
            ErrorScreen(
                message = (uiState as PokemonDetailUiState.Error).message,
                onBackClick = { navController.popBackStackSafely() }
            )

        is PokemonDetailUiState.Success -> {
            val successState = uiState as PokemonDetailUiState.Success
            val pokemon = successState.detail
            val specie = successState.specie
            val ability = successState.ability
            val evolution = successState.evoChain

            val primaryColor = pokemon.types.first().type.typeEnum.color
            val secondaryColor = if (pokemon.types.size > 1) {
                pokemon.types.last().type.typeEnum.color
            } else {
                Color.White
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.linearGradient(
                            listOf(primaryColor, secondaryColor),
                            start = Offset.Zero,
                            end = Offset.Infinite

                        )
                    )
            ) {
                // Back button
                BackIconButton(onClick = { navController.popBackStackSafely() })

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 48.dp),
                    verticalArrangement = Arrangement.spacedBy((-48).dp)
                ) {
                    // Image

                    PokemonImage(pokemon.sprites, secondaryColor)

                    // Switch Button
                    SwitchNameButton(onClick = {
                        showEnglishName = !showEnglishName
                    }, modifier = Modifier.align(Alignment.End))

                    Box(modifier = Modifier.fillMaxSize()) {
                        Column {
                            // Name
                            PokemonNameBanner(
                                specie.name,
                                showEnglishName,
                                primaryColor,
                                secondaryColor,
                            )

                            // Rounded container content
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        color = Color.Transparent.copy(alpha = 0.1f),
                                        shape = RoundedCornerShape(24.dp)
                                    )
                                    .border(
                                        width = 5.dp,
                                        brush = Brush.verticalGradient(
                                            colors = listOf(primaryColor, Color.Transparent)
                                        ),
                                        shape = RoundedCornerShape(24.dp),
                                    )
                            ) {

                                // Column content
                                HorizontalPager(
                                    state = infoPagerState,
                                    modifier = Modifier.fillMaxSize()
                                ) { page ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .verticalScroll(rememberScrollState())
                                    ) {
                                        when (page) {
                                            0 -> {
                                                PokemonInfoPage(
                                                    pokemon = pokemon,
                                                    specie = specie,
                                                    primaryColor
                                                )
                                            }

                                            1 -> {
                                                PokemonAbilityPage(
                                                    pokemon.abilities,
                                                    ability,
                                                    primaryColor
                                                )
                                            }

                                            2 -> {
                                                PokemonEvolutionPage(
                                                    pokemon.name,
                                                    evolution,
                                                    specie.varieties.filter { !it.isDefault },
                                                    onPokemonClick = {
                                                        navController.navigateSafely { navigate("detail/$it") }
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    PagerIndicator(
                        infoPagerState,
                        3,
                        primaryColor,
                        primaryColor.copy(alpha = 0.3f)
                    )
                }
            }
        }
    }
}

@Composable
fun BackIconButton(
    onClick: () -> Unit,
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 48.dp)
            .size(48.dp)
            .background(
                color = Color.White.copy(alpha = 0.7f),
                shape = CircleShape
            )
            .zIndex(1f)
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
            contentDescription = "Back",
            tint = Color.Black
        )
    }
}

@Composable
fun PokemonImage(sprites: PokemonSprites, color: Color) {
    val imageUrl = listOfNotNull(
        sprites.official.imageUrl,
        sprites.home.imageUrl,
        sprites.dreamWorld.imageUrl
    )
    val imagePagerState = rememberPagerState(pageCount = { imageUrl.size })

    Column {
        HorizontalPager(
            state = imagePagerState,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = imageUrl[page],
                    contentDescription = "image",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .aspectRatio(1f),
                    imageLoader = ImageLoader.Builder(LocalContext.current)
                        .components { add(SvgDecoder.Factory()) }.build(),
                )
            }
        }
        PagerIndicator(
            imagePagerState,
            imagePagerState.pageCount,
            color,
            color.copy(alpha = 0.3f)
        )
    }
}

@Composable
fun SwitchNameButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .padding(end = 24.dp)
            .offset(y = (-16).dp)
    ) {
        Icon(
            imageVector = Icons.Default.Refresh,
            contentDescription = "Toggle Language",
            tint = Color(0xFF616161)
        )
    }
}

@Composable
fun PokemonNameBanner(
    name: List<PokemonName>,
    isEnglish: Boolean,
    primaryColor: Color,
    secondaryColor: Color
) {
    Box(
        modifier = Modifier
            .offset(y = 48.dp)
            .background(
                color = primaryColor,
                shape = RoundedCornerShape(
                    topStart = 0.dp,
                    topEnd = 48.dp,
                    bottomEnd = 48.dp,
                    bottomStart = 0.dp
                )
            )
            .zIndex(1f)
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Text(
            text = getNameByLanguage(name, isEnglish),
            style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.Bold,
                shadow = Shadow(
                    color = secondaryColor,
                    offset = Offset(2f, 2f),
                    blurRadius = 4f
                ),

                ),
            color = Color.White,
        )
    }
}

@Composable
fun PokemonInfoPage(
    pokemon: PokemonDetail,
    specie: PokemonSpecies,
    primaryColor: Color
) {

    Column(
        modifier = Modifier
            .padding(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = getEnglishFlavorText(specie.flavorText),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 48.dp)
            )

            // Type Info
            PokemonTypeInfo(pokemon.exp, pokemon.types)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Information
        PokemonInfoRow(
            height = pokemon.height,
            weight = pokemon.weight,
            habitat = specie.habitat,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "STAT",
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
            color = Color.White
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Stat
        pokemon.stats.forEach { stat ->
            StatRow(stat.name, stat.value, primaryColor)
        }

    }
}

@Composable
fun PokemonAbilityPage(
    abilities: List<PokemonAbility>,
    abilityDetails: List<PokemonAbilityDetails>,
    color: Color
) {
    var selectedAbility by remember { mutableStateOf(abilities.first().ability.name) }
    val selectedAbilityDetail =
        abilityDetails.find { it.name == selectedAbility } ?: abilityDetails.first()

    Column(
        modifier = Modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Abilities",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
        )
        AbilityInfo(
            abilities = abilities,
            selectedAbility = selectedAbility,
            abilityFlavorText = getEnglishFlavorText(selectedAbilityDetail.flavorText),
            abilityEffectEntry = getEnglishEffectText(
                selectedAbilityDetail.effectEntries,
                false
            ),
            color = color,
            onClick = { name ->
                selectedAbility = name
            }
        )
    }
}

@Composable
fun AbilityInfo(
    onClick: (String) -> Unit,
    abilities: List<PokemonAbility>,
    selectedAbility: String,
    abilityFlavorText: String,
    abilityEffectEntry: String,
    color: Color
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            abilities.forEach { (info, isHidden) ->
                val isSelected = info.name.equals(selectedAbility, ignoreCase = true)
                val backgroundColor = when {
                    isHidden -> Color.Black.copy(alpha = 0.2f)
                    else -> color.copy(alpha = 0.3f)
                }
                val border = when {
                    isSelected -> BorderStroke(2.dp, color)
                    else -> null
                }
                val textAlpha = if (isHidden) 0.5f else 1f

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(backgroundColor)
                        .then(
                            if (border != null) Modifier.border(
                                border,
                                RoundedCornerShape(16.dp)
                            ) else Modifier
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) {
                            onClick(info.name)
                        },
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (isHidden) "Hidden (Locked)" else "Ability",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = textAlpha)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = info.name.replaceFirstChar { it.uppercase() },
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = textAlpha)
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(color.copy(alpha = 0.3f))
                .border(
                    2.dp, color,
                    RoundedCornerShape(16.dp)
                )
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = abilityFlavorText,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White,
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Transparent)
                .border(2.dp, color,
                    RoundedCornerShape(16.dp)
                )
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = abilityEffectEntry,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
            )
        }
    }
}

@Composable
fun PokemonEvolutionPage(
    pokemon: String,
    evolution: PokemonEvolutionChain,
    varieties: List<PokemonVarieties>,
    onPokemonClick: (String) -> Unit,
) {
    val evoList = listOfNotNull(evolution.stage1, evolution.stage2, evolution.stage3)

    Column(
        modifier = Modifier
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Evolution Chain",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
        )
        if (evoList.size == 1) {
            Text(
                text = "This Pokémon has no evolution chain",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
            )
        } else {
            EvolutionChainRow(
                evoList = evoList,
                selected = pokemon,
                onSelect = onPokemonClick,
            )
        }
        Text(
            text = "Varieties",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
        )
        if (varieties.isEmpty()) {
            Text(
                text = "This Pokémon has no varieties",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
            )
        } else {
            VarietiesPreview(varieties)
        }
    }
}

@Composable
fun EvolutionChainRow(
    evoList: List<PokemonCommonInfo>,
    selected: String,
    onSelect: (String) -> Unit = {}
) {
    val stages =
        remember(evoList) { evoList.mapNotNull { list -> list.name.takeIf { it.isNotBlank() } } }

    Row {
        evoList.forEachIndexed { index, pokemon ->
            val isSelected = selected.equals(pokemon.name, ignoreCase = true)

            PreviewImage(pokemon.url, pokemon.name,
                onPokemonClick = {
                    if (!isSelected) {
                        onSelect(it)
                    }
                })

            if (index != stages.lastIndex) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                        .align(Alignment.CenterVertically),
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
fun VarietiesPreview(
    varieties: List<PokemonVarieties>,
) {
    val chunked = varieties.chunked(3)
    chunked.forEach { rowItems ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            rowItems.forEach { variety ->
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    PreviewImage(
                        url = variety.pokemon.url,
                        name = variety.pokemon.name.replace("-", " ")
                    )
                }
            }
        }
    }
}


@Composable
fun PreviewImage(
    url: String?,
    name: String,
    onPokemonClick: ((String) -> Unit)? = null,
) {
    val id = url?.let { getIdFromUrl(it) }
    val isClickable = onPokemonClick != null

    Column(
        modifier = Modifier.padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        AsyncImage(
            model = id?.let { getSpriteUrl(it) },
            contentDescription = "Preview",
            modifier = Modifier
                .size(80.dp)
                .clickable(
                    enabled = isClickable,
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) {
                    id?.let { onPokemonClick?.invoke(it) }
                },

            imageLoader = ImageLoader.Builder(LocalContext.current)
                .components { add(SvgDecoder.Factory()) }
                .build(),
        )
        Text(
            name,
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.align(Alignment.CenterHorizontally),
            textAlign = TextAlign.Center,
            color = Color.White,
        )
    }
}

@Composable
fun PagerIndicator(
    pagerState: PagerState,
    pageCount: Int,
    activeColor: Color = Color.Yellow,
    inactiveColor: Color = Color.Black
) {
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .zIndex(1f)
            .background(Color.Transparent)
    ) {
        repeat(pageCount) { index ->
            val color = if (pagerState.currentPage == index) activeColor else inactiveColor
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .padding(4.dp)
                    .background(color, shape = CircleShape)
            )
        }
    }

}

@Composable
fun PokemonTypeInfo(
    exp: Int,
    types: List<PokemonTypeSlot>
) {
    Column(
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = "Experience",
                tint = Color.Red
            )
            Text(
                text = exp.toString(),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White
            )
        }

        types.forEach { pokemonType ->
            Box(
                modifier = Modifier.clip(RoundedCornerShape(36.dp))
            ) {
                AsyncImage(
                    model = pokemonType.type.url,
                    contentDescription = pokemonType.type.typeEnum.displayName,
                    contentScale = ContentScale.FillHeight,
                    modifier = Modifier.fillMaxHeight()
                )
            }
        }
    }
}

@Composable
fun PokemonInfoRow(
    height: Int,
    weight: Int,
    habitat: String?,
    modifier: Modifier
) {
    Row(
        modifier = modifier
            .height(IntrinsicSize.Min),

        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,

        ) {
        InfoColumn(
            title = "Height",
            value = decimeterToMeter(height)
        )

        VerticalDivider(
            modifier = Modifier
                .fillMaxHeight()
                .width(2.dp),
            color = Color.LightGray
        )

        InfoColumn(
            title = "Weight",
            value = hectogramToKg(weight)
        )

        VerticalDivider(
            modifier = Modifier
                .fillMaxHeight()
                .width(2.dp),
            color = Color.LightGray
        )

        InfoColumn(
            title = "Habitat",
            value = habitat?.replaceFirstChar { it.uppercase() } ?: "-"
        )
    }
}

@Composable
fun InfoColumn(
    title: String,
    value: String,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            title,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Text(
            value,
            color = Color.White,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
fun StatRow(
    statName: String,
    statValue: Int,
    color: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = statName,
            color = Color.White,
            modifier = Modifier.width(60.dp)
        )
        Text(
            text = statValue.toString(),
            color = Color.White,
            modifier = Modifier.width(40.dp)
        )

        Box(
            modifier = Modifier
                .height(16.dp)
                .fillMaxWidth()
                .background(
                    Color.Transparent.copy(alpha = 0.1f),
                    RoundedCornerShape(8.dp)
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(statValue / 100f)
                    .background(
                        color,
                        RoundedCornerShape(8.dp)
                    )
            )
        }
    }
    Spacer(modifier = Modifier.height(8.dp))
}

@Composable
fun ErrorScreen(
    message: String,
    onBackClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    listOf(
                        Color(0xFFFFF8DC),
                        Color(0xFFC8E6C9),
                        Color(0xFFB3E5FC),
                    ),
                    start = Offset.Zero,
                    end = Offset.Infinite
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            Text(
                text = "Error !!",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.Black,
                textAlign = TextAlign.Center
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.Gray,
                textAlign = TextAlign.Center
            )

            Button(
                onClick = onBackClick,
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 8.dp,
                    pressedElevation = 2.dp
                ),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFD32F2F),
                    contentColor = Color.White
                )
            ) {
                Text("Back")
            }
        }
    }
}




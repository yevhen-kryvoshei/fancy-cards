package com.ninevastudios.fancycards.presentation.screen.tiles.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.ninevastudios.fancycards.data.CardWithBrand
import com.ninevastudios.fancycards.domain.getLogoRes
import com.ninevastudios.fancycards.presentation.navigation.Destination
import com.ninevastudios.fancycards.presentation.screen.carousel.components.LoadingView
import com.ninevastudios.fancycards.presentation.screen.details.CardDetailsScreen
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel
import fancycards.composeapp.generated.resources.Res
import fancycards.composeapp.generated.resources.label_all_cards
import fancycards.composeapp.generated.resources.label_no_cards
import fancycards.composeapp.generated.resources.label_no_cards_found
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
internal fun TilesScreen(
    paddingValues: PaddingValues,
    viewModel: MainViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var noCardsFoundState by remember { mutableStateOf(false) }
    noCardsFoundState = uiState.allCardsFiltered.isEmpty() && uiState.isSearchActive
    when {
        uiState.isLoadingData -> LoadingView()
        uiState.allCardsFiltered.isEmpty() && uiState.isSearchActive -> {
            NoCardsFoundView()
        }
        uiState.allUserCards.isNotEmpty() -> {
            viewModel.setToolbarTitle(Res.string.label_all_cards)
            var isFlipped by remember { mutableStateOf(false) }
            isFlipped = uiState.currentSelectedCard != null

            Box(
                modifier = Modifier
                    .fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.TopCenter
            ) {
                AnimatedContent(
                    targetState = isFlipped,
                    transitionSpec = {
                        if (isFlipped) {
                            scaleIn(animationSpec = tween(300))
                                .togetherWith(
                                    fadeOut(animationSpec = tween(100))
                                )
                        } else {
                            fadeIn(animationSpec = tween(300))
                                .togetherWith(
                                    scaleOut(animationSpec = tween(100))
                                )
                        }
                    }
                ) {
                    viewModel.toggleFullBrightness(it)
                    if (it) {
                        CardDetailsScreen(viewModel)
                    } else {
                        CardsList(viewModel) { card ->
                            viewModel.selectCard(card)
                        }
                    }
                }
            }
        }
        else -> {
            viewModel.setTobBarActionsForDestination(Destination.TilesScreen)
            NoCardsView()
        }
    }
}

@Composable
private fun CardsList(
    viewModel: MainViewModel,
    onCardClickedAction: (CardWithBrand) -> Unit
) {
    viewModel.setUiStateToCardsList()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val targetItemsList = with(uiState) {
        if (isSearchActive) allCardsFiltered else allUserCards
    }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 120.dp),
        contentPadding = PaddingValues(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(targetItemsList, key = { it.card.cardId }) { currentCard ->
            ListItem(
                selectedCard = currentCard,
                viewModel = viewModel
            ) { card ->
                onCardClickedAction.invoke(currentCard)
            }
        }
        item {
            Spacer(modifier = Modifier.fillMaxWidth().height(64.dp))
        }
    }
}

@Composable
private fun ListItem(
    selectedCard: CardWithBrand,
    viewModel: MainViewModel,
    onCardSelectedAction: (CardWithBrand) -> Unit,
) {
    val cardShape = RoundedCornerShape(12.dp)

    Column {
        val logoDrawable = selectedCard.brand.getLogoRes()
        val isCustomCard = selectedCard.brand.isCustom
        val targetBackground = if (logoDrawable != null) {
            Color(selectedCard.brand.accentColor)
        } else {
            Color.LightGray
        }
        Box(
            modifier = Modifier
                .padding(2.dp)
                .wrapContentSize(align = Alignment.Center)
                .aspectRatio(1f)
                .fillMaxSize(),
            contentAlignment = Alignment.TopEnd,
        ) {
            var targetPadding = 8.dp
            var targetPainter: Painter = rememberVectorPainter(Icons.Filled.Image)

            if (logoDrawable != null) {
                targetPainter = painterResource(logoDrawable)
                val intrinsicWidth = targetPainter.intrinsicSize.width
                val intrinsicHeight = targetPainter.intrinsicSize.height
                if (intrinsicWidth.div(intrinsicHeight) <= 2) {
                    targetPadding = 20.dp
                }
            }
            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .aspectRatio(1f),
                shape = cardShape,
                onClick = {
                    onCardSelectedAction(selectedCard)
                },
                colors = CardDefaults.cardColors().copy(
                    containerColor = targetBackground
                )
            ) {
                if (!isCustomCard) {
                    Image(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(targetPadding),
                        painter = targetPainter,
                        contentDescription = "Brand logo image",
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = selectedCard.brand.name,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                color = Color.DarkGray.copy(
                                    alpha = 0.75f
                                ),
                                fontWeight = FontWeight.SemiBold,
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            var isFavorite by remember { mutableStateOf(selectedCard.card.isFavorite) }
            FavoriteButton(isFavorite) { isFavorite ->
                viewModel.updateCard(
                    currentCard = selectedCard.copy(
                        card = selectedCard.card.copy(
                            isFavorite = isFavorite
                        )
                    ),
                    showUpdateMessage = false
                )
            }
        }
        Text(
            text = selectedCard.brand.name,
            textAlign = TextAlign.Start,
            style = MaterialTheme.typography.bodyLarge.copy(Color.DarkGray.copy(alpha = 0.8f)),
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.MiddleEllipsis
        )
        Text(
            text = selectedCard.card.number,
            textAlign = TextAlign.Start,
            style = MaterialTheme.typography.bodySmall.copy(Color.DarkGray.copy(alpha = 0.7f)),
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.MiddleEllipsis
        )
    }
}

@Composable
private fun FavoriteButton(
    isFavorite: Boolean,
    onFavoriteClickedAction: ((Boolean) -> Unit)? = null
) {
    var isFavoriteState by remember { mutableStateOf(isFavorite) }

    Row(
        modifier = Modifier
            .height(height = 48.dp)
            .fillMaxWidth()
            .padding(4.dp),
        horizontalArrangement = Arrangement.End
    ) {
        IconButton(
            modifier = Modifier
                .size(40.dp),
            onClick = {
                isFavoriteState = !isFavoriteState
                onFavoriteClickedAction?.invoke(isFavoriteState)
            }
        ) {
            val targetIcon =
                if (isFavoriteState) Icons.Default.Favorite else Icons.Default.FavoriteBorder
            Icon(
                imageVector = targetIcon,
                contentDescription = "",
                tint = Color.White
            )
        }
    }
}

@Composable
private fun NoCardsView() {
    Text(
        modifier = Modifier.fillMaxSize()
            .wrapContentHeight(align = Alignment.CenterVertically),
        text = stringResource(Res.string.label_no_cards),
        style = MaterialTheme.typography.headlineLarge.copy(
            color = Color.DarkGray.copy(
                alpha = 0.3f
            ),
            textAlign = TextAlign.Center
        ),
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun NoCardsFoundView() {
    Text(
        modifier = Modifier.fillMaxSize()
            .wrapContentHeight(align = Alignment.CenterVertically),
        text = stringResource(Res.string.label_no_cards_found),
        style = MaterialTheme.typography.headlineLarge.copy(
            color = Color.DarkGray.copy(
                alpha = 0.3f
            ),
            textAlign = TextAlign.Center
        ),
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.Center,
    )
}

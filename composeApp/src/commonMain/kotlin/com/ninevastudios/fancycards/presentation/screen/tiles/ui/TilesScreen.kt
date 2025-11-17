package com.ninevastudios.fancycards.presentation.screen.tiles.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.ninevastudios.fancycards.data.CardWithBrand
import com.ninevastudios.fancycards.domain.FancyBarcodePainterFactory
import com.ninevastudios.fancycards.presentation.navigation.Destination
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel
import qrgenerator.barcodepainter.BarcodeFormat
import qrgenerator.barcodepainter.rememberBarcodePainter

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
internal fun TilesScreen(
    paddingValues: PaddingValues,
    viewModel: MainViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var currentSelectedCard = uiState.currentSelectedCard
    var isFlipped by remember { mutableStateOf(currentSelectedCard != null) }

    if (uiState.allUserCards.isNotEmpty()) {
        val sortedItems = uiState.allUserCards
        Box(
            modifier = Modifier.fillMaxSize(),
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
                if (it) {
                    currentSelectedCard?.let { card ->
                        viewModel.setToolbarTitle(card.brand.name)
                        viewModel.setTobBarActionsForDestination(
                            destination = Destination.DetailsScreen,
                            currentCard = card
                        )
                        BackSide(selectedCard = card) {
                            isFlipped = false
                        }
                    }
                } else {
                    viewModel.setToolbarTitle("Available Cards")
                    viewModel.setTobBarActionsForDestination(Destination.TilesScreen)

                    LazyVerticalGrid(
                        modifier = Modifier.padding(paddingValues).animateContentSize(
                            animationSpec = tween(500)
                        ),
                        columns = GridCells.Adaptive(minSize = 120.dp),
                        contentPadding = PaddingValues(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(sortedItems, key = { it.card.cardId }) { currentCard ->
                            ListItem(currentCard, viewModel) { card, flipped ->
                                viewModel.selectCard(card)
                                isFlipped = true
                            }
                        }
                    }
                }

            }
        }
    } else {
        NoCardsView(paddingValues)
    }
}

@Composable
private fun ListItem(
    selectedCard: CardWithBrand,
    viewModel: MainViewModel,
    onCardSelectedAction: (CardWithBrand, Boolean) -> Unit,
) {
    val cardShape = RoundedCornerShape(12.dp)

    Column {
        Box(
            modifier = Modifier
                .wrapContentSize(align = Alignment.BottomCenter)
                .clip(cardShape)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .aspectRatio(1f),
                shape = cardShape,
                onClick = {
                    println("MY_LOG --- ListItem -- selectedCard: $selectedCard")
                    onCardSelectedAction(selectedCard, true)
                }
            ) {
                AsyncImage(
                    modifier = Modifier.fillMaxSize(),
                    model = ImageRequest.Builder(LocalPlatformContext.current)
                        .data(selectedCard.brand.smallLogoUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = "",
                    placeholder = rememberVectorPainter(Icons.Filled.Image),
                    error = rememberVectorPainter(Icons.Filled.Image),
                )
            }
            var isFavorite by remember { mutableStateOf(selectedCard.card.isFavorite) }
            FavoriteButton(isFavorite) { isFavorite ->
                viewModel.updateCard(
                    selectedCard.copy(
                        card = selectedCard.card.copy(isFavorite = isFavorite)
                    )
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
            modifier = Modifier.size(40.dp),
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
private fun BackSide(
    selectedCard: CardWithBrand,
    onClick: () -> Unit
) {
    val cardShape = RoundedCornerShape(20.dp)
    val barcodeText = selectedCard.card.number
    val painterFactory = FancyBarcodePainterFactory()
    val barcodePainter = rememberBarcodePainter(
        content = barcodeText,
        format = BarcodeFormat.Codabar,
        factory = painterFactory
    )
    Box(
        modifier = Modifier.fillMaxSize().background(
            Color(selectedCard.brand.accentColor).copy(alpha = 0.3f)
        ),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxSize(0.8f)
                .aspectRatio(0.66f)
                .shadow(elevation = 8.dp, shape = cardShape, clip = true),
            colors = CardDefaults.cardColors().copy(containerColor = Color.White),
        ) {
            Column(
                modifier = Modifier.clickable(
                    onClick = { onClick.invoke() }
                )
                    .fillMaxSize()
                    .scale(1.2f)
                    .rotate(270f),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Image(
                    alignment = Alignment.TopStart,
                    painter = barcodePainter,
                    contentDescription = "",
                    modifier = Modifier.fillMaxWidth().padding(24.dp)
                )
                Text(
                    fontSize = 24.sp,
                    text = "CN: $barcodeText",
                )
            }
        }
    }
}

@Composable
private fun NoCardsView(paddingValues: PaddingValues) {
    Box(
        modifier = Modifier.fillMaxSize().padding(paddingValues),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "No cards available",
            textAlign = TextAlign.Center
        )
    }
}

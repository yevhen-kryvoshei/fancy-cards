package com.ninevastudios.fancycards.presentation.screen.tiles.ui

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.animateBounds
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Card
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
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.ninevastudios.fancycards.data.CardWithBrand
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
internal fun TilesScreen(
    paddingValues: PaddingValues,
    onTitleChangedAction: (String) -> Unit,
    onCardSelectedAction: (CardWithBrand) -> Unit
) {
    onTitleChangedAction.invoke("Available Cards")
    val viewModel = koinViewModel<MainViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.allUserCards.isNotEmpty()) {
        val sortedItems = uiState.allUserCards
            .sortedByDescending({it.card.isFavorite})

        LazyVerticalGrid(
            modifier = Modifier.padding(paddingValues).animateContentSize(
                animationSpec = tween(500)
            ),
            columns = GridCells.Adaptive(minSize = 120.dp),
            contentPadding = PaddingValues(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(sortedItems, key = { it.card.cardId }) { card ->
                ListItem(card, viewModel) {
                    onCardSelectedAction.invoke(card)
                }
            }
        }
    } else {
        NoCardsView()
    }
}

@Composable
private fun ListItem(
    card: CardWithBrand,
    viewModel: MainViewModel,
    onCardSelectedAction: (CardWithBrand) -> Unit,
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
                onClick = { onCardSelectedAction.invoke(card) }
            ) {
                AsyncImage(
                    modifier = Modifier.fillMaxSize(),
                    model = ImageRequest.Builder(LocalPlatformContext.current)
                        .data(card.brand.smallLogoUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = "",
                    placeholder = rememberVectorPainter(Icons.Filled.Image),
                    error = rememberVectorPainter(Icons.Filled.Image),
                )
            }
            var isFavorite by remember { mutableStateOf(card.card.isFavorite) }
            FavoriteButton(isFavorite) { isFavorite ->
                viewModel.setCardFavoriteState(card.card.cardId, isFavorite)
            }
        }
        Text(
            text = card.brand.name,
            textAlign = TextAlign.Start,
            style = MaterialTheme.typography.bodyLarge.copy(Color.DarkGray.copy(alpha = 0.8f)),
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.MiddleEllipsis
        )
        Text(
            text = card.card.number,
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
private fun NoCardsView() {
    Box(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "No cards available",
            textAlign = TextAlign.Center
        )
    }
}

package com.ninevastudios.fancycards.presentation.screen.tiles.ui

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

private const val DEFAULT_ROW_SIZE = 3

@Composable
internal fun TilesScreen(
    paddingValues: PaddingValues,
    onTitleChangedAction: (String) -> Unit,
    onCardSelectedAction: (CardWithBrand) -> Unit
) {
    val viewModel = koinViewModel<MainViewModel>()
    onTitleChangedAction.invoke("Available Cards")

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var itemsInARow by remember { mutableStateOf(DEFAULT_ROW_SIZE) }

    if (uiState.allUserCards.isNotEmpty()) {
        val chunkedCardsList by remember {
            mutableStateOf(uiState.allUserCards.chunked(itemsInARow))
        }

        LazyColumn(
            modifier = Modifier
                .wrapContentSize(align = Alignment.TopCenter)
                .padding(paddingValues)
        ) {
            items(chunkedCardsList.size) { index ->
                ListRow(
                    itemsInARow,
                    chunkedCardsList[index],
                    onCardSelectedAction
                ) { cardId, isFavorite ->
                    viewModel.setCardFavoriteState(cardId, isFavorite)
                }
            }
        }
    } else {
        NoCardsView()
    }
}

@Composable
private fun ListRow(
    itemsInARow: Int,
    list: List<CardWithBrand>,
    onCardSelectedAction: (CardWithBrand) -> Unit,
    onFavoriteClickedAction: ((Long, Boolean) -> Unit)?
) {
    val additionalHorizontalPadding = 8.dp
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .padding(horizontal = additionalHorizontalPadding),
        horizontalArrangement = Arrangement.Start
    ) {
        repeat(list.size) { index ->
            ListItem(
                list[index],
                itemsInARow,
                additionalHorizontalPadding,
                onCardSelectedAction,
                onFavoriteClickedAction
            )
        }
    }
}

@Composable
private fun ListItem(
    card: CardWithBrand,
    itemsInARow: Int,
    additionalHorizontalPadding: Dp,
    onCardSelectedAction: (CardWithBrand) -> Unit,
    onFavoriteClickedAction: ((Long, Boolean) -> Unit)?
) {
    var isFavorite by remember { mutableStateOf(card.card.isFavorite) }
    val cardShape = RoundedCornerShape(12.dp)

    val width = LocalWindowInfo.current.containerSize.width
    val density = LocalDensity.current

    val widthPadding = 4.dp
    val resultSize =
        ((with(density) { width.toDp() }) - (widthPadding * 2) - (additionalHorizontalPadding * 2))
    Column(
        modifier = Modifier
            .width(resultSize / itemsInARow)
            .padding(horizontal = widthPadding)
            .padding(bottom = 8.dp)
    ) {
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
            FavoriteButton(isFavorite) { isFavorite ->
                onFavoriteClickedAction?.invoke(card.card.cardId, isFavorite)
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

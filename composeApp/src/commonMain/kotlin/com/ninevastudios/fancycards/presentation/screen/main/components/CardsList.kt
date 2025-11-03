package com.ninevastudios.fancycards.presentation.screen.main.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import com.ninevastudios.fancycards.data.CardWithBrand
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel

private const val MAX_PAGE_SIZE = 5

@Composable
internal fun CardsList(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val cardShape = RoundedCornerShape(8.dp)

    LazyColumn(
        modifier = Modifier.padding(all = 12.dp)
    ) {
        items(uiState.allUserCards.size) {
            val currentCard = uiState.allUserCards[it]
            var isFavorite by remember { mutableStateOf(currentCard.card.isFavorite) }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp)
                    .padding(vertical = 4.dp)
                    .shadow(
                        elevation = 4.dp,
                        shape = cardShape,
                        clip = true
                    ),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                onClick = {
                    println("MY_LOG_3 --- Card clicked")
                }
            ) {
                Row(
                    modifier = Modifier.fillMaxSize()
                        .padding(all = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start,
                ) {
                    CardImage(currentCard, cardShape)
                    CardText(currentCard)
                    FavoriteButton(isFavorite) { isFavorite ->
                        viewModel.setCardFavoriteState(currentCard.card.cardId, isFavorite)
                    }
                }
            }
        }
    }
    PageIndicator {}
}

@Composable
private fun PageIndicator(
    onBackClickedAction: (() -> Unit)? = null,
    onForwardClickedAction: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier.height(36.dp).padding(vertical = 4.dp)
    ) {
        IconButton(
            onClick = { onBackClickedAction },
            modifier = Modifier.size(24.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = ""
            )
        }
//        Row() instead of text
        Text(
            text = "1",
            modifier = Modifier.padding(horizontal = 16.dp),
            style = MaterialTheme.typography.bodyLarge.copy(color = Color.DarkGray),
            fontWeight = FontWeight.SemiBold
        )
        IconButton(
            onClick = { onForwardClickedAction },
            modifier = Modifier.size(24.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = ""
            )
        }
    }
}

@Composable
private fun CardImage(
    currentCard: CardWithBrand,
    cardShape: Shape
) {
    Card(
        modifier = Modifier
            .height(48.dp)
            .aspectRatio(1.6f)
            .clip(cardShape)
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalPlatformContext.current)
                .data(currentCard.brand.logoUri)
                .build(),
            contentDescription = "",
            contentScale = ContentScale.FillWidth,
        )
    }
}

@Composable
private fun CardText(
    currentCard: CardWithBrand,
) {
    Column(
        modifier = Modifier.fillMaxHeight().padding(start = 24.dp),
    ) {
        Text(
            text = currentCard.brand.name,
            style = MaterialTheme.typography.bodyLarge.copy(color = Color.DarkGray),
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = currentCard.card.number,
            style = MaterialTheme.typography.bodyMedium.copy(color = Color.DarkGray)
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
        modifier = Modifier.fillMaxSize().padding(end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End
    ) {
        IconButton(
            modifier = Modifier.size(24.dp).padding(.8.dp),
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
                tint = Color.Red.copy(alpha = 0.7f)
            )
        }
    }
}

private fun pagerUtil(allItemsList: List<CardWithBrand>): Map<Int, List<CardWithBrand>> {
    val result = mutableMapOf<Int, List<CardWithBrand>>()
    allItemsList.chunked(MAX_PAGE_SIZE).forEachIndexed { index, list ->
        result.put(index, list)
    }
    return result
}

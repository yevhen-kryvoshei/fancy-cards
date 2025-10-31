package com.ninevastudios.fancycards.presentation.screen.main.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel

@Composable
internal fun CardsList(viewModel: MainViewModel) {
    //List
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val rowShape = RoundedCornerShape(4.dp)
    val cardShape = RoundedCornerShape(8.dp)
    LazyColumn(
        modifier = Modifier.padding(all = 12.dp)
    ) {
        items(uiState.cards.size) {
            val currentCard = uiState.cards[it]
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
                    modifier = Modifier.fillMaxWidth()
                        .padding(all = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start,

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
                    Column(
                        modifier = Modifier.fillMaxSize()
                            .padding(start = 24.dp)
                    ) {
                        Text(
                            text = currentCard.brand.name,
                            style = MaterialTheme.typography.bodyLarge.copy(color = Color.DarkGray)
                        )
                        Text(
                            text = currentCard.card.number,
                            style = MaterialTheme.typography.bodyMedium.copy(color = Color.DarkGray)
                        )
                    }
                }
            }
        }
    }
    PageIndicator(viewModel)
    //Page indicator + Page selector
}

@Composable
private fun PageIndicator(
    viewModel: MainViewModel,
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
//        LazyRow()
        Text(
            text = "1",
            modifier = Modifier.padding(horizontal = 16.dp)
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
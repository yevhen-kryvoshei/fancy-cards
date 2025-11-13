package com.ninevastudios.fancycards.presentation.screen.carousel.components

import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ninevastudios.fancycards.data.CardWithBrand
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FancyCardsList(
    viewModel: MainViewModel,
    onCardSelectedAction: (CardWithBrand) -> Unit,
    onBrightnessChangeRequired: (Boolean) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.height(650.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (uiState.favoriteCards.isNotEmpty()) {
            var lastSelectedItemIndex by remember { mutableStateOf(uiState.currentFavoriteItem) }
            val pageCount = uiState.favoriteCards.size
            val pagerState =
                rememberPagerState(initialPage = 0) { pageCount }
            val isCountValid = pagerState.currentPage <= 0 || pagerState.currentPage >= pageCount
            val beyondViewportPageCount = if (isCountValid) pageCount else 0

            LaunchedEffect(pagerState, pageCount) {
                snapshotFlow { pagerState.currentPage }.collect { index ->
                    onCardSelectedAction(uiState.favoriteCards[pagerState.currentPage])
                    lastSelectedItemIndex = index
                }
            }

            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = beyondViewportPageCount,
                modifier = Modifier.fillMaxSize().wrapContentSize(Alignment.Center),
                pageSize = PageSize.Fixed(340.dp),
                snapPosition = SnapPosition.Center,
            ) { page ->
                FancyCard(
                    //TODO currently isVisible not working
                    isVisible = page == pagerState.currentPage,
                    viewModel = viewModel,
                    selectedCardIndex = page,
                    onBrightnessChangeRequired = onBrightnessChangeRequired
                )
            }
        } else {
            EmptyListView()
        }
    }
}

@Composable
private fun EmptyListView() {
    Text(
        modifier = Modifier.fillMaxSize()
            .wrapContentHeight(align = Alignment.CenterVertically),
        text = "No favorite cards",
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

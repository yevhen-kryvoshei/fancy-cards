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
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ninevastudios.fancycards.data.CardWithBrand
import com.ninevastudios.fancycards.presentation.navigation.Destination
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel
import fancycards.composeapp.generated.resources.Res
import fancycards.composeapp.generated.resources.label_favorites_cards
import fancycards.composeapp.generated.resources.label_no_favorite_cards
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FancyCardsList(
    viewModel: MainViewModel,
    onCardSelectedAction: (CardWithBrand) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    Column(
        modifier = Modifier.height(650.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when {
            uiState.isLoadingData -> LoadingView()
            uiState.favoriteCards.isNotEmpty() -> {
                viewModel.setTobBarActionsForDestination(Destination.CarouselScreen)

                val pageCount = uiState.favoriteCards.size
                val pagerState =
                    rememberPagerState(initialPage = 0) { pageCount }
                val isCountValid =
                    pagerState.currentPage <= 0 || pagerState.currentPage >= pageCount
                val beyondViewportPageCount = if (isCountValid) pageCount else 0

                LaunchedEffect(pagerState, pageCount) {
                    snapshotFlow { pagerState.currentPage }.collect { index ->
                        onCardSelectedAction(uiState.favoriteCards[pagerState.currentPage])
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
                        viewModel = viewModel,
                        selectedCardIndex = page,
                    )
                }
            }

            else -> EmptyListView(viewModel)
        }
    }
}

@Composable
private fun EmptyListView(
    viewModel: MainViewModel
) {
    viewModel.setTobBarActionsForDestination(Destination.CarouselScreen)
    viewModel.setToolbarTitle(Res.string.label_favorites_cards)
    Text(
        modifier = Modifier.fillMaxSize()
            .wrapContentHeight(align = Alignment.CenterVertically),
        text = stringResource(Res.string.label_no_favorite_cards),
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

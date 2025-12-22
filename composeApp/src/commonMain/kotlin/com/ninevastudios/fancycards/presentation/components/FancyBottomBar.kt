package com.ninevastudios.fancycards.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.ViewCozy
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.ViewCozy
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ninevastudios.fancycards.presentation.navigation.Destination
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel
import fancycards.composeapp.generated.resources.Res
import fancycards.composeapp.generated.resources.description_item_selected
import fancycards.composeapp.generated.resources.label_all_cards
import fancycards.composeapp.generated.resources.label_favorites
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun FancyBottomBar(
    viewModel: MainViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isNavBarRequired = uiState.isNavBarRequired

    if (isNavBarRequired) {
        NavigationBar(
            containerColor = Color.White
        ) {
            var selectedItemIndex by rememberSaveable {
                mutableStateOf(uiState.lastNavIndex)
            }
            getNavigationItemsList(viewModel).forEachIndexed { index, item ->
                NavigationBarItem(
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Color.White
                    ),
                    selected = selectedItemIndex == index,
                    onClick = {
                        selectedItemIndex = index
                        item.onClickedAction.invoke()
                        if (uiState.currentDestination != Destination.TilesScreen) {
                            viewModel.toggleSearchIsActive(false)
                        }
                    },
                    icon = {
                        Icon(
                            imageVector =
                                if (selectedItemIndex == index) {
                                    item.selectedIcon
                                } else {
                                    item.unselectedIcon
                                },
                            contentDescription = stringResource(Res.string.description_item_selected)
                        )

                    },
                    label = {
                        Text(
                            text = stringResource(item.labelRes)
                        )
                    }
                )
            }
        }
    }
}

private fun getNavigationItemsList(
    viewModel: MainViewModel
): List<NavigationItem> {
    val itemsList = mutableListOf<NavigationItem>()
    itemsList.apply {
        add(
            NavigationItem(
                labelRes = Res.string.label_favorites,
                unselectedIcon = Icons.Outlined.FavoriteBorder,
                selectedIcon = Icons.Filled.Favorite,
                onClickedAction = { viewModel.goToCarouselScreen() }
            )
        )
        add(
            NavigationItem(
                labelRes = Res.string.label_all_cards,
                unselectedIcon = Icons.Outlined.ViewCozy,
                selectedIcon = Icons.Filled.ViewCozy,
                onClickedAction = { viewModel.goToTilesScreen() }
            )
        )
    }
    return itemsList
}

private data class NavigationItem(
    val labelRes: StringResource,
    val unselectedIcon: ImageVector,
    val selectedIcon: ImageVector,
    val onClickedAction: () -> Unit
)

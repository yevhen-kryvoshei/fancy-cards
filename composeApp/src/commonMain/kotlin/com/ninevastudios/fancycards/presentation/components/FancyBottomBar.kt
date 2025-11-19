package com.ninevastudios.fancycards.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ViewCozy
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ViewCozy
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel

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
            var selectedItemIndex by remember {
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
                    },
                    icon = {
                        Icon(
                            imageVector =
                                if (selectedItemIndex == index) {
                                    item.selectedIcon
                                } else {
                                    item.unselectedIcon
                                },
                            contentDescription = ""
                        )

                    },
                    label = {
                        Text(
                            text = item.label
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
                label = "Favorites",
                unselectedIcon = Icons.Outlined.FavoriteBorder,
                selectedIcon = Icons.Filled.Favorite,
                onClickedAction = { viewModel.goToCarouselScreen() }
            )
        )
        add(
            NavigationItem(
                label = "All Cards",
                unselectedIcon = Icons.Outlined.ViewCozy,
                selectedIcon = Icons.Filled.ViewCozy,
                onClickedAction = { viewModel.goToTilesScreen() }
            )
        )
        add(
            NavigationItem(
                label = "Settings",
                unselectedIcon = Icons.Outlined.Settings,
                selectedIcon = Icons.Filled.Settings,
                onClickedAction = { viewModel.goToSettingsScreen() }
            )
        )
    }
    return itemsList
}

private data class NavigationItem(
    val label: String,
    val unselectedIcon: ImageVector,
    val selectedIcon: ImageVector,
    val onClickedAction: () -> Unit
)

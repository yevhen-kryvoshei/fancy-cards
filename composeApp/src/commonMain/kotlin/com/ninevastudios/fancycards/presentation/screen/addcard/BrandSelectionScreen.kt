package com.ninevastudios.fancycards.presentation.screen.addcard

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ninevastudios.fancycards.data.Brand
import com.ninevastudios.fancycards.domain.getLogoRes
import com.ninevastudios.fancycards.presentation.components.CommonButton
import com.ninevastudios.fancycards.presentation.theme.commonCardShape
import com.ninevastudios.fancycards.presentation.viewmodel.AddCardViewModel
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel
import fancycards.composeapp.generated.resources.Res
import fancycards.composeapp.generated.resources.btn_custom_card
import fancycards.composeapp.generated.resources.description_brand_logo
import fancycards.composeapp.generated.resources.description_item_selected
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun BrandSelectionScreen(
    paddingValues: PaddingValues,
    mainViewModel: MainViewModel,
    addCardViewModel: AddCardViewModel
) {
    mainViewModel.setUiStateToBrandSelection()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
    ) {
        AddCustomBrandButton(
            mainViewModel,
            addCardViewModel
        )
        ExistingBrandsList(
            mainViewModel,
            addCardViewModel
        ) {
            mainViewModel.goToScanCardScreen()
            addCardViewModel.setCurrentCardBrand(it)
            addCardViewModel.setCardBrandAsCustom(false)
        }
    }
}

@Composable
private fun AddCustomBrandButton(
    mainViewModel: MainViewModel,
    addCardViewModel: AddCardViewModel
) {
    Column(
        modifier = Modifier.padding(16.dp),
    ) {
        CommonButton(
            text = stringResource(Res.string.btn_custom_card),
        ) {
            mainViewModel.goToScanCardScreen()
            addCardViewModel.setCurrentCardBrand(null)
            addCardViewModel.setCardBrandAsCustom(true)
        }
    }
}

@Composable
private fun ExistingBrandsList(
    mainViewModel: MainViewModel,
    addCardViewModel: AddCardViewModel,
    onBrandSelectedAction: (Brand?) -> Unit
) {
    val mainState by mainViewModel.uiState.collectAsStateWithLifecycle()
    val addCardState by addCardViewModel.uiState.collectAsStateWithLifecycle()
    val brandsList = mainState.allBrands
    var selectedBrand by remember { mutableStateOf(addCardState.currentCardBrand) }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 80.dp),
        contentPadding = PaddingValues(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(items = brandsList, key = { it.brandId }) { currentBrand ->
            val isSelected = currentBrand == selectedBrand
            Column(
                modifier = Modifier.clip(commonCardShape)
                    .background(
                        shape = commonCardShape,
                        color = if (isSelected) Color.LightGray else Color.Transparent
                    )
                    .border(
                        width = 2.dp, shape = commonCardShape, color =
                            if (isSelected) Color.White else Color.Transparent
                    ).clickable {
                        selectedBrand = if (isSelected) null else currentBrand
                        onBrandSelectedAction(selectedBrand)
                    },
            ) {
                val logoDrawable = currentBrand.getLogoRes()
                val targetBackground = if (logoDrawable != null) {
                    Color(currentBrand.accentColor)
                } else {
                    MaterialTheme.colorScheme.background
                }
                Box(
                    modifier = Modifier
                        .padding(2.dp)
                        .wrapContentSize(align = Alignment.Center)
                        .aspectRatio(1f)
                        .fillMaxSize()
                        .background(
                            shape = commonCardShape,
                            color = targetBackground
                        ),
                    contentAlignment = Alignment.Center,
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
                    Image(
                        modifier = Modifier.padding(targetPadding),
                        painter = targetPainter,
                        contentDescription = stringResource(Res.string.description_brand_logo)
                    )
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp),
                            contentAlignment = Alignment.TopEnd
                        ) {
                            Icon(
                                modifier = Modifier.size(24.dp),
                                imageVector = Icons.Default.CheckCircle,
                                tint = Color.White,
                                contentDescription = stringResource(Res.string.description_item_selected)
                            )
                        }
                    }
                }
                Text(
                    modifier = Modifier.padding(horizontal = 4.dp),
                    text = currentBrand.name,
                    textAlign = TextAlign.Start,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.MiddleEllipsis
                )
            }
        }
    }
}

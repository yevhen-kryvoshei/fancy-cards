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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ninevastudios.fancycards.data.Brand
import com.ninevastudios.fancycards.domain.CameraPermissionStatus
import com.ninevastudios.fancycards.domain.checkCameraPermission
import com.ninevastudios.fancycards.domain.getLogoRes
import com.ninevastudios.fancycards.domain.requestCameraPermission
import com.ninevastudios.fancycards.presentation.components.CommonButton
import com.ninevastudios.fancycards.presentation.components.ScannerView
import com.ninevastudios.fancycards.presentation.navigation.rememberSettingsController
import com.ninevastudios.fancycards.presentation.theme.colorList
import com.ninevastudios.fancycards.presentation.theme.commonCardShape
import com.ninevastudios.fancycards.presentation.viewmodel.AddCardViewModel
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel
import fancycards.composeapp.generated.resources.Res
import fancycards.composeapp.generated.resources.btn_scan_card_number
import fancycards.composeapp.generated.resources.description_brand_logo
import fancycards.composeapp.generated.resources.description_item_selected
import fancycards.composeapp.generated.resources.err_card_name_empty
import fancycards.composeapp.generated.resources.err_card_name_long
import fancycards.composeapp.generated.resources.err_card_number_length
import fancycards.composeapp.generated.resources.label_add_card_hint
import fancycards.composeapp.generated.resources.label_custom_style
import fancycards.composeapp.generated.resources.label_enter_card_name
import fancycards.composeapp.generated.resources.label_enter_card_number
import fancycards.composeapp.generated.resources.label_existing_brands
import fancycards.composeapp.generated.resources.label_grand_camera_permission
import fancycards.composeapp.generated.resources.label_request_camera_permission
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun AddCardScreen(
    paddingValues: PaddingValues,
    viewModel: MainViewModel,
    addCardViewModel: AddCardViewModel
) {
    viewModel.setUiStateToAddCard()
    val uiState by addCardViewModel.uiState.collectAsStateWithLifecycle()
    val lastCameraPermissionStatus = checkCameraPermission()
    var currentCameraPermissionStatus by remember { mutableStateOf(lastCameraPermissionStatus) }
    var needToCheckPermission by remember { mutableStateOf(true) }
    val onScanSuccess: (String) -> Unit = { barcode ->
        addCardViewModel.setNeedToScanCard(false)
        addCardViewModel.setCurrentCardNumber(barcode)
    }
    when (currentCameraPermissionStatus) {
        CameraPermissionStatus.GRANTED -> {
            viewModel.updateSaveButtonState(!uiState.isNeedToScanCard)
            if (uiState.isNeedToScanCard) {
                ScannerView(
                    paddingValues = paddingValues,
                    addCardViewModel = addCardViewModel,
                    onScanSuccess = onScanSuccess,
                    onScannedFailed = {},
                )
            } else {
                AddCustomCardView(
                    mainViewModel = viewModel,
                    addCardViewModel = addCardViewModel,
                    paddingValues = paddingValues
                )
            }
        }

        else -> {
            requestCameraPermission() {
                if (needToCheckPermission) {
                    currentCameraPermissionStatus = it
                    needToCheckPermission = false
                }
            }
            NoCameraPermissionView()
        }
    }
}

@Composable
private fun AddCustomCardView(
    mainViewModel: MainViewModel,
    addCardViewModel: AddCardViewModel,
    paddingValues: PaddingValues
) {
    val addCardState by addCardViewModel.uiState.collectAsStateWithLifecycle()
    var initialPage by remember { mutableStateOf(addCardState.currentSelectedPage) }
    val pagerState = rememberPagerState(initialPage = initialPage) { 2 }

    val onBrandSelectedAction: (Brand?) -> Unit = {
        if (pagerState.currentPage == 0) {
            addCardViewModel.setCurrentCardBrand(it)
            addCardViewModel.setCurrentCardColor(null)
            it?.let {
                addCardViewModel.setCurrentCardName(it.name)
            }
        }
    }
    val onStyleSelectedAction: (Int?) -> Unit = {
        if (pagerState.currentPage == 1) {
            addCardViewModel.setCurrentCardColor(it)
            addCardViewModel.setCurrentCardBrand(null)
        }
    }
    val onScanButtonClickedAction: () -> Unit = {
        addCardViewModel.setNeedToScanCard(true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            HintView()
            CardNameInput(addCardViewModel)
            CardNumberInput(addCardViewModel)
        }
        Column(
            modifier = Modifier.weight(1.5f)
        ) {
            TabsWithTitles(
                addCardViewModel = addCardViewModel,
                pagerState = pagerState
            )
            BrandsAndStyles(
                mainViewModel,
                addCardViewModel,
                pagerState,
                onBrandSelectedAction,
                onStyleSelectedAction
            )
            CommonButton(
                text = stringResource(Res.string.btn_scan_card_number)
            ) {
                onScanButtonClickedAction.invoke()
            }
        }
    }
}

@Composable
private fun TabsWithTitles(
    addCardViewModel: AddCardViewModel,
    pagerState: PagerState
) {
    val addCardState by addCardViewModel.uiState.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()
    coroutineScope.launch {
        pagerState.scrollToPage(addCardState.currentSelectedPage)
    }
    val tabTitles = listOf(
        stringResource(Res.string.label_existing_brands),
        stringResource(Res.string.label_custom_style)
    )
    SecondaryTabRow(
        modifier = Modifier.fillMaxWidth().wrapContentHeight(),
        selectedTabIndex = pagerState.currentPage,
    ) {
        tabTitles.forEachIndexed { index, title ->
            Tab(
                selected = pagerState.currentPage == index,
                onClick = {
                    coroutineScope.launch {
                        addCardViewModel.setCurrentPage(index)
                        pagerState.animateScrollToPage(index)
                    }
                },
                text = {
                    Text(
                        text = title
                    )
                }
            )
        }
    }
}

@Composable
private fun BrandsAndStyles(
    mainViewModel: MainViewModel,
    addCardViewModel: AddCardViewModel,
    pagerState: PagerState,
    onBrandSelectedAction: (Brand?) -> Unit,
    onStyleSelectedAction: (Int?) -> Unit
) {
    HorizontalPager(
        modifier = Modifier.fillMaxHeight(0.825f),
        state = pagerState
    ) { pageIndex ->
        when (pageIndex) {
            0 -> {
                ExistingBrandsList(
                    mainViewModel = mainViewModel,
                    addCardViewModel = addCardViewModel
                ) { onBrandSelectedAction(it) }
            }

            1 -> {
                CustomStyleList {
                    onStyleSelectedAction(it)
                }
            }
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

@Composable
private fun CustomStyleList(
    onStyleSelectedAction: (Int?) -> Unit
) {
    var selectedColor by remember { mutableStateOf<Int?>(null) }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 80.dp),
        contentPadding = PaddingValues(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(items = colorList, key = { it }) { currentColor ->
            val aRGBColor = Color(currentColor).toArgb()
            val isSelected = aRGBColor == selectedColor
            Box(
                modifier = Modifier
                    .padding(2.dp)
                    .wrapContentSize(align = Alignment.Center)
                    .clip(commonCardShape)
                    .background(
                        shape = commonCardShape,
                        color = if (isSelected) Color.LightGray else Color.Transparent
                    )
                    .border(
                        width = 2.dp, shape = commonCardShape, color =
                            if (isSelected) Color.LightGray else Color.Transparent
                    ).clickable {
                        selectedColor = if (isSelected) null else aRGBColor
                        onStyleSelectedAction(selectedColor)
                    },
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxSize()
                        .aspectRatio(1f),
                    shape = commonCardShape,
                    colors = CardDefaults.cardColors().copy(
                        containerColor = Color(currentColor)
                    )
                ) {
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
            }
        }
    }
}

@Composable
private fun HintView() {
    Text(
        modifier = Modifier
            .padding(4.dp),
        text = stringResource(Res.string.label_add_card_hint),
        style = MaterialTheme.typography.bodyMedium.copy(
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        textAlign = TextAlign.Start
    )
}

@Composable
private fun CardNameInput(
    addCardViewModel: AddCardViewModel,
) {
    var isCardNameTooLong by remember { mutableStateOf(false) }
    var isCardNameEmpty by remember { mutableStateOf(false) }
    var isAllowErrors by remember { mutableStateOf(false) }
    var inputValue by remember { mutableStateOf("") }

    TextField(
        maxLines = 1,
        modifier = Modifier
            .fillMaxWidth(0.7f)
            .padding(4.dp),
        value = inputValue,
        onValueChange = {
            isAllowErrors = true
            inputValue = it
            isCardNameTooLong = inputValue.length >= 24
            isCardNameEmpty = inputValue.isEmpty()

            if (!isCardNameTooLong && !isCardNameEmpty) {
                addCardViewModel.setCurrentCardName(inputValue)
            } else {
                addCardViewModel.setCurrentCardName(null)
            }
        },
        singleLine = true,
        placeholder = {
            Text(text = stringResource(Res.string.label_enter_card_name))
        },
        supportingText = {
            if (isAllowErrors) {
                if (isCardNameTooLong) {
                    Text(
                        text = stringResource(Res.string.err_card_name_long),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.error
                        )
                    )
                } else if (isCardNameEmpty) {
                    Text(
                        text = stringResource(Res.string.err_card_name_empty),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.error
                        )
                    )
                }
            }
        }
    )
}

@Composable
private fun CardNumberInput(
    addCardViewModel: AddCardViewModel,
) {
    var isNewNumberValid by remember { mutableStateOf(false) }
    var isAllowErrors by remember { mutableStateOf(false) }
    var inputValue by remember { mutableStateOf("") }
    TextField(
        maxLines = 1,
        modifier = Modifier.fillMaxWidth(0.7f)
            .padding(4.dp),
        value = inputValue,
        onValueChange = {
            isAllowErrors = true
            inputValue = it
            isNewNumberValid = inputValue.length in 4..20

            if (isNewNumberValid) {
                addCardViewModel.setCurrentCardNumber(inputValue)
            } else {
                addCardViewModel.setCurrentCardNumber(null)
            }
        },
        placeholder = {
            Text(text = stringResource(Res.string.label_enter_card_number))
        },
        supportingText = {
            if (isAllowErrors) {
                if (!isNewNumberValid) {
                    Text(
                        text = stringResource(Res.string.err_card_number_length),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.error
                        )
                    )
                }
            }
        }
    )
}

@Composable
private fun NoCameraPermissionView() {
    val settingsState = rememberSettingsController()

    Column(Modifier.fillMaxWidth(0.9f)) {
        Text(
            text = stringResource(Res.string.label_grand_camera_permission)
        )
        TextButton(
            onClick = {
                settingsState.open()
            }
        ) {
            Text(
                text = stringResource(Res.string.label_request_camera_permission)
            )
        }
    }
}

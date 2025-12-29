package com.ninevastudios.fancycards.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ninevastudios.fancycards.presentation.theme.smallCardShape

@Composable
fun CommonButton(
    modifier: Modifier = Modifier,
    isThemeColors: Boolean = true,
    text: String,
    onClickAction: () -> Unit
) {
    TextButton(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
            .padding(8.dp)
            .background(
                color = if (isThemeColors) MaterialTheme.colorScheme.primary else Color.White,
                shape = smallCardShape
            ),
        onClick = {
            onClickAction.invoke()
        },
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = if (isThemeColors) MaterialTheme.colorScheme.onPrimary else Color.Black
            )
        )
    }
}

package com.ninevastudios.fancycards.presentation.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import fancycards.composeapp.generated.resources.Res
import fancycards.composeapp.generated.resources.description_add_card
import org.jetbrains.compose.resources.stringResource

@Composable
fun AddCardAction(
    onActionClicked: () -> Unit
) {
    FloatingActionButton(
        onClick = {
            onActionClicked.invoke()
        }
    ) {
        Icon(
            modifier = Modifier.size(40.dp),
            imageVector = Icons.Default.Add,
            contentDescription = stringResource(Res.string.description_add_card)
        )
    }
}

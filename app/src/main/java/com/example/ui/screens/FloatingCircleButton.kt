package com.example.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CardWhite

@Composable
internal fun FloatingCircleButton(
    onClick: () -> Unit,
    contentDescription: String,
    testTag: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = CardWhite,
        shadowElevation = 4.dp,
        modifier = Modifier
            .testTag(testTag)
            .semantics { this.contentDescription = contentDescription }
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.minimumInteractiveComponentSize()
        ) {
            Box(contentAlignment = Alignment.Center) {
                content()
            }
        }
    }
}

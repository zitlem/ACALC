package com.acalc.ui.screens

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** A ◀ or ▶ key that moves the text cursor one character, for edits too fine to tap. */
@Composable
fun CursorButton(forward: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    FilledTonalButton(onClick = onClick, modifier = modifier.width(88.dp).height(44.dp)) {
        Icon(
            imageVector = if (forward) Icons.Default.KeyboardArrowRight else Icons.Default.KeyboardArrowLeft,
            contentDescription = if (forward) "Move cursor right" else "Move cursor left",
            modifier = Modifier.size(32.dp)
        )
    }
}

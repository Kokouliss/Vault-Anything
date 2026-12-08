package com.kokouliss.vaultanything.feature.documents

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.kokouliss.vaultanything.core.ui.component.PadlockDrawing
import com.kokouliss.vaultanything.core.ui.theme.VaultAnythingTheme

/** The padlock of the PIN dialog as it opens on the right PIN: shut, rising, risen, turning, open. */
@PreviewLightDark
@Composable
private fun PadlockOpeningPreview() {
    VaultAnythingTheme {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh) {
            Row { listOf(0f, 0.25f, 0.5f, 0.75f, 1f).forEach { PadlockDrawing(it) } }
        }
    }
}

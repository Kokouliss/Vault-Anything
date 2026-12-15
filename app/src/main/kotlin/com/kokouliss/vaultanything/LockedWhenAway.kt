package com.kokouliss.vaultanything

import android.os.SystemClock
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.lifecycle.compose.LifecycleStartEffect
import com.kokouliss.vaultanything.core.ui.R as CoreR
import com.kokouliss.vaultanything.core.ui.component.PadlockDrawing
import com.kokouliss.vaultanything.core.ui.component.confirmWithDeviceLock
import com.kokouliss.vaultanything.core.ui.settings.appLock
import com.kokouliss.vaultanything.core.ui.settings.lockGrace
import com.kokouliss.vaultanything.core.ui.settings.locksOnReturn
import com.kokouliss.vaultanything.core.ui.theme.VaultAnythingTheme
import ds.tokens.DsSpace

/**
 * Keeps [content] behind the phone's own lock when Settings say so: on opening, and again after the
 * app was away longer than the grace chosen there. A turn of the screen is not being away.
 */
@Composable
internal fun LockedWhenAway(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    var locked by rememberSaveable { mutableStateOf(appLock(context)) }
    // A clock reading from when the app went away, or below 0 while it is here.
    var awaySince by rememberSaveable { mutableLongStateOf(-1L) }
    LifecycleStartEffect(Unit) {
        if (locksOnReturn(appLock(context), awaySince, SystemClock.elapsedRealtime(), lockGrace(context))) locked = true
        awaySince = -1L
        onStopOrDispose { if (activity?.isChangingConfigurations != true) awaySince = SystemClock.elapsedRealtime() }
    }
    val title = stringResource(R.string.lock_title)
    val ask = { activity?.confirmWithDeviceLock(title) { confirmed -> if (confirmed) locked = false } }
    // Asked once as the lock comes down; the button asks again for someone who gave up.
    LaunchedEffect(locked) { if (locked) ask() }
    if (locked) LockedScreen(onUnlock = { ask() }) else content()
}

@Composable
private fun LockedScreen(onUnlock: () -> Unit) {
    Surface(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().padding(DsSpace.space32),
            verticalArrangement = Arrangement.spacedBy(DsSpace.space16, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            PadlockDrawing(opened = 0f, Modifier.size(DsSpace.sizeIconHero))
            Text(stringResource(R.string.lock_title), style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
            Button(onClick = onUnlock) { Text(stringResource(CoreR.string.core_ui_unlock)) }
        }
    }
}

@PreviewLightDark
@Composable
private fun LockedScreenPreview() {
    VaultAnythingTheme { LockedScreen(onUnlock = {}) }
}

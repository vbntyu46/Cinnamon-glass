package com.sosauce.cinnamon.core.ui.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import top.yukonga.miuix.kmp.glass.GlassBottomSheet
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.theme.MiuixTheme


/**
 * Keeps the root backdrop recording on while a glass overlay is visible or animating out.
 * Returns a callback to call when the exit animation finished.
 */
@Composable
private fun rememberRootRecording(): () -> Unit {
    val rootState = LocalGlassRootState.current
    var active by remember { mutableStateOf(true) }
    DisposableEffect(rootState, active) {
        if (active) rootState?.let { it.activeOverlays += 1 }
        onDispose { if (active) rootState?.let { it.activeOverlays -= 1 } }
    }
    return remember { { active = false } }
}

/** Shows the overlay after the root recording had two frames to capture the screen. */
private suspend fun awaitRootRecorded() {
    withFrameNanos { }
    withFrameNanos { }
}

/**
 * Self-animating GlassDialog.
 *
 * Callers in Cinnamon show dialogs with `if (show) Dialog(...)`. GlassDialog must stay composed
 * during its exit animation, so this wrapper owns the visibility: it animates in on first
 * composition and, on dismissal, animates out first and only then runs the caller's action.
 *
 * @param content receives `dismissThen(action)`: hides the dialog, then runs `action`.
 */
@Composable
fun CinnamonGlassDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    content: @Composable (dismissThen: (() -> Unit) -> Unit) -> Unit
) {
    val latestOnDismiss by rememberUpdatedState(onDismissRequest)

    if (!LocalGlassRootAvailable.current) {
        // Outside GlassRoot (e.g. another Activity): plain window dialog, same content.
        Dialog(onDismissRequest = onDismissRequest) {
            Column(
                modifier = modifier
                    .clip(RoundedCornerShape(28.dp))
                    .background(MiuixTheme.colorScheme.surface)
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                title?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.titleLarge,
                        color = MiuixTheme.colorScheme.onSurface
                    )
                }
                summary?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MiuixTheme.colorScheme.onSurfaceContainerVariant
                    )
                }
                content { action -> action() }
            }
        }
        return
    }

    val stopRootRecording = rememberRootRecording()
    var show by remember { mutableStateOf(false) }
    var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    val dismissThen: (() -> Unit) -> Unit = remember {
        { action ->
            pendingAction = action
            show = false
        }
    }
    LaunchedEffect(Unit) {
        awaitRootRecorded()
        show = true
    }

    GlassDialog(
        show = show,
        onDismissRequest = { dismissThen { latestOnDismiss() } },
        backdrop = LocalOverlayBackdrop.current,
        modifier = modifier,
        title = title,
        summary = summary,
        onDismissFinished = {
            stopRootRecording()
            val action = pendingAction
            pendingAction = null
            action?.invoke()
        }
    ) {
        content(dismissThen)
    }
}

/**
 * Drop-in replacement of Material3 `AlertDialog` rendered on a GlassDialog surface.
 * Switch an existing file with:
 * `import com.sosauce.cinnamon.core.ui.glass.GlassAlertDialog as AlertDialog`
 *
 * Visual-only parameters (shape, colors, elevation) are accepted for source compatibility and
 * ignored: the glass material defines them.
 */
@Composable
fun GlassAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: @Composable (() -> Unit)? = null,
    icon: @Composable (() -> Unit)? = null,
    title: @Composable (() -> Unit)? = null,
    text: @Composable (() -> Unit)? = null,
    shape: Shape = RoundedCornerShape(28.dp),
    containerColor: Color = Color.Unspecified,
    iconContentColor: Color = Color.Unspecified,
    titleContentColor: Color = Color.Unspecified,
    textContentColor: Color = Color.Unspecified,
    tonalElevation: Dp = 0.dp,
    properties: DialogProperties = DialogProperties()
) {
    if (!LocalGlassRootAvailable.current) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = onDismissRequest,
            confirmButton = confirmButton,
            modifier = modifier,
            dismissButton = dismissButton,
            icon = icon,
            title = title,
            text = text,
            properties = properties
        )
        return
    }

    CinnamonGlassDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier
    ) { _ ->
        GlassAlertContent(
            icon = icon,
            title = title,
            text = text,
            confirmButton = confirmButton,
            dismissButton = dismissButton
        )
    }
}

/**
 * Overload matching Material3 `AlertDialog(onDismissRequest, modifier, properties, content)`.
 */
@Composable
fun GlassAlertDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    properties: DialogProperties = DialogProperties(),
    content: @Composable () -> Unit
) {
    CinnamonGlassDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier
    ) { _ -> content() }
}

@Composable
private fun GlassAlertContent(
    icon: @Composable (() -> Unit)?,
    title: @Composable (() -> Unit)?,
    text: @Composable (() -> Unit)?,
    confirmButton: @Composable () -> Unit,
    dismissButton: @Composable (() -> Unit)?
) {
    CompositionLocalProvider(LocalContentColor provides MiuixTheme.colorScheme.onSurface) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            icon?.let {
                Box(Modifier.padding(bottom = 12.dp)) { it() }
            }
            title?.let {
                ProvideTextStyle(
                    MaterialTheme.typography.headlineSmall.copy(textAlign = TextAlign.Center)
                ) {
                    Box(Modifier.padding(bottom = 12.dp)) { it() }
                }
            }
            text?.let {
                ProvideTextStyle(MaterialTheme.typography.bodyMedium) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(bottom = 20.dp)
                    ) { it() }
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                dismissButton?.invoke()
                confirmButton()
            }
        }
    }
}

/**
 * Self-animating GlassBottomSheet, same visibility contract as [CinnamonGlassDialog].
 * Use it instead of Material `ModalBottomSheet` when migrating sheets.
 */
@Composable
fun CinnamonGlassSheet(
    onDismissRequest: () -> Unit,
    title: String? = null,
    content: @Composable (dismissThen: (() -> Unit) -> Unit) -> Unit
) {
    val latestOnDismiss by rememberUpdatedState(onDismissRequest)
    val stopRootRecording = rememberRootRecording()
    var show by remember { mutableStateOf(false) }
    var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    val dismissThen: (() -> Unit) -> Unit = remember {
        { action ->
            pendingAction = action
            show = false
        }
    }
    LaunchedEffect(Unit) {
        awaitRootRecorded()
        show = true
    }

    GlassBottomSheet(
        show = show,
        onDismissRequest = { dismissThen { latestOnDismiss() } },
        backdrop = LocalOverlayBackdrop.current,
        title = title,
        onDismissFinished = {
            stopRootRecording()
            val action = pendingAction
            pendingAction = null
            action?.invoke()
        }
    ) { innerPadding ->
        Box(Modifier.padding(innerPadding)) {
            content(dismissThen)
        }
    }
}

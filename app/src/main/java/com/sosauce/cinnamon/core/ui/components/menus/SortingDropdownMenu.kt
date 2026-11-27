package com.sosauce.cinnamon.core.ui.components.menus

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import com.sosauce.cinnamon.R
import com.sosauce.cinnamon.core.ui.glass.GlassIcon
import com.sosauce.cinnamon.core.ui.glass.GlassOverlay
import com.sosauce.cinnamon.core.ui.glass.liquid.LiquidIconButton
import top.yukonga.miuix.kmp.glass.GlassPopup
import top.yukonga.miuix.kmp.glass.GlassPopupItem

/**
 * Legacy API kept for call sites that still pass their own rows in [content].
 * New code should use `GlassSortingMenu` (core/ui/glass/GlassControls.kt) with `GlassMenuItem`s,
 * so every row is a GlassPopupItem.
 */
@Composable
fun SortingDropdownMenu(
    isSortedAscending: Boolean,
    onChangeSorting: (Boolean) -> Unit,
    topContent: @Composable (() -> Unit)? = null,
    content: @Composable (ColumnScope.() -> Unit)
) {
    var expanded by remember { mutableStateOf(false) }
    var anchorBounds by remember { mutableStateOf(Rect.Zero) }

    LiquidIconButton(
        onClick = { expanded = !expanded },
        modifier = Modifier.onGloballyPositioned { anchorBounds = it.boundsInWindow() }
    ) {
        GlassIcon(
            icon = if (isSortedAscending) R.drawable.up else R.drawable.down,
            contentDescription = stringResource(R.string.sort)
        )
    }

    GlassOverlay {
        GlassPopup(
            show = expanded,
            onDismissRequest = { expanded = false },
            anchorBounds = anchorBounds,
            backdrop = null
        ) {
            topContent?.invoke()
            GlassPopupItem(
                text = stringResource(R.string.sort_ascending),
                icon = ImageVector.vectorResource(R.drawable.up),
                selected = isSortedAscending,
                onClick = { onChangeSorting(true) }
            )
            GlassPopupItem(
                text = stringResource(R.string.sort_descending),
                icon = ImageVector.vectorResource(R.drawable.down),
                selected = !isSortedAscending,
                onClick = { onChangeSorting(false) }
            )
            content()
        }
    }
}

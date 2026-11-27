package com.sosauce.cinnamon.core.ui.glass

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import com.sosauce.cinnamon.R
import com.sosauce.cinnamon.app.navigation.Screen
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.glass.GlassCard
import top.yukonga.miuix.kmp.glass.GlassCardDefaults
import androidx.compose.foundation.layout.height
import com.kyant.shapes.Capsule
import com.sosauce.cinnamon.core.ui.glass.liquid.LiquidCapsule
import com.sosauce.cinnamon.core.ui.glass.liquid.LiquidIconButton
import top.yukonga.miuix.kmp.basic.TextFieldDefaults
import top.yukonga.miuix.kmp.glass.GlassPopup
import top.yukonga.miuix.kmp.glass.GlassPopupItem
import top.yukonga.miuix.kmp.glass.GlassTextField
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.glass.glassPress
import top.yukonga.miuix.kmp.theme.MiuixTheme

// ---------------------------------------------------------------------------------------------
// Menus
// ---------------------------------------------------------------------------------------------

/**
 * Row of a glass menu (rendered as GlassPopupItem).
 */
data class GlassMenuItem(
    val text: String,
    val onClick: () -> Unit,
    @DrawableRes val icon: Int? = null,
    val summary: String? = null,
    val selected: Boolean = false,
    val enabled: Boolean = true,
    val dismissOnClick: Boolean = true
)

/**
 * GlassIconButton that opens an anchored GlassPopup. Works inside GlassTopAppBar actions,
 * toolbars and navigation bars; the popup itself is drawn by the page overlay host.
 */
@Composable
fun GlassMenuButton(
    @DrawableRes icon: Int,
    contentDescription: String?,
    items: List<GlassMenuItem>,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 44.dp
) {
    var expanded by remember { mutableStateOf(false) }
    var anchorBounds by remember { mutableStateOf(Rect.Zero) }

    LiquidIconButton(
        onClick = { expanded = !expanded },
        size = size,
        modifier = modifier.onGloballyPositioned { anchorBounds = it.boundsInWindow() }
    ) {
        GlassIcon(icon = icon, contentDescription = contentDescription)
    }

    GlassOverlay {
        GlassPopup(
            show = expanded,
            onDismissRequest = { expanded = false },
            anchorBounds = anchorBounds,
            // the popup lives above the page recording: opaque miuix surface (no self-sampling)
            backdrop = null
        ) {
            items.forEach { item ->
                GlassPopupItem(
                    text = item.text,
                    icon = item.icon?.let { ImageVector.vectorResource(it) },
                    summary = item.summary,
                    selected = item.selected,
                    enabled = item.enabled,
                    onClick = {
                        item.onClick()
                        if (item.dismissOnClick) expanded = false
                    }
                )
            }
        }
    }
}

/**
 * Sort direction + extra filter options in one glass menu.
 */
@Composable
fun GlassSortingMenu(
    isSortedAscending: Boolean,
    onChangeSorting: (Boolean) -> Unit,
    options: List<GlassMenuItem> = emptyList(),
    modifier: Modifier = Modifier
) {
    val items = buildList {
        add(
            GlassMenuItem(
                text = stringResource(R.string.sort_ascending),
                icon = R.drawable.up,
                selected = isSortedAscending,
                onClick = { onChangeSorting(true) }
            )
        )
        add(
            GlassMenuItem(
                text = stringResource(R.string.sort_descending),
                icon = R.drawable.down,
                selected = !isSortedAscending,
                onClick = { onChangeSorting(false) }
            )
        )
        addAll(options)
    }
    GlassMenuButton(
        icon = if (isSortedAscending) R.drawable.up else R.drawable.down,
        contentDescription = stringResource(R.string.sort),
        items = items,
        modifier = modifier
    )
}

// ---------------------------------------------------------------------------------------------
// Top bar
// ---------------------------------------------------------------------------------------------

/**
 * Collapsing glass title bar of the main tabs (Messages / Contacts / Calls).
 * Bind `scrollBehavior.nestedScrollConnection` on the page list.
 */
@Composable
fun MainGlassTopBar(
    title: String,
    isContentScrolled: Boolean,
    scrollBehavior: ScrollBehavior,
    onNavigate: (Screen) -> Unit,
    actions: @Composable RowScope.() -> Unit = {}
) {
    GlassTopAppBar(
        title = title,
        isContentScrolled = isContentScrolled,
        // buttons are liquid glass (Kyant); the bar itself keeps its gradient band
        backdrop = null,
        scrollBehavior = scrollBehavior,
        // the title blur transition re-renders the title every scroll frame
        titleBlurRadius = 0.dp,
        actions = {
            actions()
            Spacer(Modifier.width(8.dp))
            LiquidIconButton(onClick = { onNavigate(Screen.Settings) }) {
                GlassIcon(
                    icon = R.drawable.settings_filled,
                    contentDescription = stringResource(R.string.settings)
                )
            }
        }
    )
}

// ---------------------------------------------------------------------------------------------
// Search
// ---------------------------------------------------------------------------------------------

/**
 * Floating glass capsule with a glass text field, bound to the ViewModel's TextFieldState.
 */
@Composable
fun GlassSearchCapsule(
    textFieldState: TextFieldState,
    modifier: Modifier = Modifier,
    placeholder: String = stringResource(R.string.search_here),
    @DrawableRes leadingIcon: Int = R.drawable.search,
    outsidePadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
    trailing: (@Composable RowScope.() -> Unit)? = null
) {
    LiquidCapsule(
        modifier = modifier
            .fillMaxWidth()
            .padding(outsidePadding)
            .height(54.dp),
        contentPadding = PaddingValues(start = 6.dp, end = 5.dp)
    ) {
        GlassTextField(
            state = textFieldState,
            modifier = Modifier.weight(1f),
            label = placeholder,
            useLabelAsPlaceholder = true,
            cornerRadius = 50.dp,
            lineLimits = TextFieldLineLimits.SingleLine,
            // the liquid capsule is the container: transparent field
            colors = TextFieldDefaults.textFieldColors(
                backgroundColor = Color.Transparent,
                labelColor = MiuixTheme.colorScheme.onSurfaceContainerVariant
            ),
            leadingIcon = {
                GlassIcon(
                    icon = leadingIcon,
                    contentDescription = null,
                    tint = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                    modifier = Modifier.padding(start = 10.dp, end = 4.dp)
                )
            },
            trailingIcon = {
                AnimatedVisibility(
                    visible = textFieldState.text.isNotEmpty(),
                    enter = fadeIn() + scaleIn(),
                    exit = fadeOut() + scaleOut()
                ) {
                    GlassIcon(
                        icon = R.drawable.cancel_filled,
                        contentDescription = stringResource(R.string.clear_search),
                        tint = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .clip(Capsule())
                            .clickable { textFieldState.clearText() }
                            .padding(4.dp)
                    )
                }
            }
        )
        trailing?.invoke(this)
    }
}

// ---------------------------------------------------------------------------------------------
// In-content buttons
// ---------------------------------------------------------------------------------------------

/**
 * Pill button for the page content (e.g. "Archived", "Voicemail").
 * Content can't sample its own recording, so it uses GlassCard's translucent glass fill.
 */
@Composable
fun GlassPillButton(
    text: String,
    @DrawableRes icon: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        cornerRadius = 50.dp,
        insideMargin = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
        colors = GlassCardDefaults.colors(
            color = MiuixTheme.colorScheme.primary.copy(alpha = 0.12f)
        ),
        onClick = onClick
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GlassIcon(
                icon = icon,
                contentDescription = null,
                tint = MiuixTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = MiuixTheme.colorScheme.primary
            )
        }
    }
}

/**
 * Borderless icon action for the inside of a glass toolbar: press-scale like glass buttons,
 * without stacking a second glass layer on the toolbar.
 */
@Composable
fun GlassToolbarAction(
    @DrawableRes icon: Int,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MiuixTheme.colorScheme.onBackground,
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    androidx.compose.foundation.layout.Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(44.dp)
            .glassPress(interactionSource)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
    ) {
        GlassIcon(
            icon = icon,
            contentDescription = contentDescription,
            tint = if (enabled) tint else tint.copy(alpha = 0.38f)
        )
    }
}

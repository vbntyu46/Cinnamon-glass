package com.sosauce.cinnamon.core.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sosauce.cinnamon.R
import com.sosauce.cinnamon.app.navigation.Screen
import com.sosauce.cinnamon.core.ui.glass.liquid.LiquidBottomTab
import com.sosauce.cinnamon.core.ui.glass.liquid.LiquidBottomTabs
import com.sosauce.cinnamon.core.ui.glass.liquid.LocalLiquidBackdrop
import com.sosauce.cinnamon.core.utils.LocalScreen
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.theme.MiuixTheme

private data class MainTab(
    val screen: Screen,
    @StringRes val name: Int,
    @DrawableRes val unselectedIcon: Int,
    @DrawableRes val selectedIcon: Int
)

private val mainTabs = listOf(
    MainTab(Screen.Conversations, R.string.messages, R.drawable.message_rounded, R.drawable.messages_filled),
    MainTab(Screen.Contacts, R.string.contacts, R.drawable.contacts, R.drawable.contacts_filled),
    MainTab(Screen.Calls, R.string.calls, R.drawable.call_log, R.drawable.call_log_filled),
    MainTab(Screen.Dialer(), R.string.dialer, R.drawable.dialpad, R.drawable.dialpad)
)

/**
 * Floating Liquid Glass tab bar (Kyant backdrop, same look as CZero / ZeroUI):
 * refracting capsule + a liquid lens indicator you can drag between tabs.
 *
 * @param trailingAction independent action next to the capsule (e.g. the page FAB).
 */
@Composable
fun MainTabsNavigationBar(
    onNavigate: (Screen) -> Unit,
    modifier: Modifier = Modifier,
    trailingAction: (@Composable () -> Unit)? = null
) {
    val currentScreen = LocalScreen.current
    val haptic = LocalHapticFeedback.current
    val backdrop = LocalLiquidBackdrop.current

    // compared by type, the dialer can be opened with a prefilled number
    val selectedIndex = remember(currentScreen) {
        mainTabs.indexOfFirst { it.screen::class == currentScreen::class }.coerceAtLeast(0)
    }
    val latestScreen by rememberUpdatedState(currentScreen)
    val latestOnNavigate by rememberUpdatedState(onNavigate)
    val navigateTo: (Int) -> Unit = remember {
        { index ->
            val target = mainTabs[index].screen
            if (target::class != latestScreen::class) {
                haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                latestOnNavigate(target)
            }
        }
    }

    if (backdrop == null) {
        // Android < 13: no RuntimeShader, keep the miuix bar with its opaque fill
        val items = mainTabs.mapIndexed { index, tab ->
            GlassNavigationItem(
                icon = ImageVector.vectorResource(
                    if (index == selectedIndex) tab.selectedIcon else tab.unselectedIcon
                ),
                label = stringResource(tab.name)
            )
        }
        GlassNavigationBar(
            items = items,
            selectedIndex = selectedIndex,
            onSelect = navigateTo,
            backdrop = null,
            modifier = modifier.padding(horizontal = 24.dp),
            trailingAction = trailingAction
        )
        return
    }

    // the indicator moves first (tap or drag), the navigation follows from onTabSelected
    var visualIndex by remember(selectedIndex) { mutableIntStateOf(selectedIndex) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        LiquidBottomTabs(
            selectedTabIndex = { visualIndex },
            onTabSelected = navigateTo,
            backdrop = backdrop,
            tabsCount = mainTabs.size,
            activeColor = MiuixTheme.colorScheme.primary,
            modifier = Modifier.weight(1f)
        ) {
            mainTabs.forEachIndexed { index, tab ->
                LiquidBottomTab(onClick = { visualIndex = index }) {
                    Icon(
                        painter = painterResource(
                            if (index == selectedIndex) tab.selectedIcon else tab.unselectedIcon
                        ),
                        contentDescription = null,
                        tint = MiuixTheme.colorScheme.onSurface,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = stringResource(tab.name),
                        color = MiuixTheme.colorScheme.onSurface,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        trailingAction?.invoke()
    }
}

/**
 * Kept for source compatibility with older call sites.
 */
@Composable
fun ScreenSelection(
    onNavigate: (Screen) -> Unit,
    dismiss: () -> Unit
) {
    MainTabsNavigationBar(
        onNavigate = { screen ->
            dismiss()
            onNavigate(screen)
        }
    )
}

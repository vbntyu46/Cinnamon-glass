package com.sosauce.cinnamon.core.ui.components.searchbars

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.sosauce.cinnamon.app.navigation.Screen
import com.sosauce.cinnamon.core.ui.barsContentTransform
import com.sosauce.cinnamon.core.ui.components.MainTabsNavigationBar
import com.sosauce.cinnamon.core.ui.glass.GlassIcon
import com.sosauce.cinnamon.core.ui.glass.GlassSearchCapsule
import androidx.compose.ui.unit.dp
import com.sosauce.cinnamon.core.ui.glass.liquid.LiquidIconButton
import top.yukonga.miuix.kmp.theme.MiuixTheme

val MainTabs: List<Screen> = listOf(Screen.Conversations, Screen.Contacts, Screen.Calls, Screen.Dialer())

/**
 * Primary action shown as a glass FAB next to the tab bar capsule.
 */
data class GlassFab(
    @DrawableRes val icon: Int,
    val contentDescription: String? = null,
    val visible: Boolean = true,
    val onClick: () -> Unit
)

/**
 * Bottom chrome of the main tabs:
 *
 * ```
 *   ( 🔍  Search here …                 ✕ )      <- liquid capsule + text field
 *   ( 💬  👥  🕘  ⌨ )  ( + )                     <- LiquidBottomTabs + liquid FAB
 * ```
 * In selection mode it morphs into the glass selection toolbar ([selectedBar]).
 * Sorting and settings moved to the glass top bar (see MainGlassTopBar).
 */
@Composable
fun MainSearchbar(
    textFieldState: TextFieldState,
    isInSelectionMode: Boolean,
    selectedBar: @Composable () -> Unit,
    onNavigate: (Screen) -> Unit,
    fab: GlassFab? = null
) {
    val trailingAction: (@Composable () -> Unit)? =
        if (fab != null && fab.visible) {
            {
                LiquidIconButton(
                    onClick = fab.onClick,
                    size = 64.dp,
                    tint = MiuixTheme.colorScheme.primary
                ) {
                    GlassIcon(
                        icon = fab.icon,
                        contentDescription = fab.contentDescription,
                        tint = MiuixTheme.colorScheme.onPrimary
                    )
                }
            }
        } else null

    AnimatedContent(
        targetState = isInSelectionMode,
        transitionSpec = { barsContentTransform },
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier.fillMaxWidth()
    ) { inSelectionMode ->
        if (inSelectionMode) {
            selectedBar()
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
            ) {
                GlassSearchCapsule(textFieldState = textFieldState)
                MainTabsNavigationBar(
                    onNavigate = onNavigate,
                    trailingAction = trailingAction
                )
            }
        }
    }
}

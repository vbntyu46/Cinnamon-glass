package com.sosauce.cinnamon.core.ui.components.searchbars

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sosauce.cinnamon.R
import com.sosauce.cinnamon.app.navigation.Screen
import com.sosauce.cinnamon.core.ui.components.MainTabsNavigationBar
import com.sosauce.cinnamon.core.ui.glass.GlassIcon
import com.sosauce.cinnamon.core.ui.glass.GlassSearchCapsule
import com.sosauce.cinnamon.core.ui.glass.liquid.LiquidIconButton

/**
 * Same API as before, now: optional FAB row, glass search capsule (+ sorting & settings),
 * glass tab bar.
 */
@Composable
fun CuteSearchbar2(
    modifier: Modifier = Modifier,
    textFieldState: TextFieldState = rememberTextFieldState(),
    sortingMenu: @Composable (() -> Unit)? = null,
    navigationButton: @Composable (() -> Unit)? = null,
    fab: @Composable (() -> Unit)? = null,
    backButton: @Composable (() -> Unit)? = null,
    barModifier: Modifier = Modifier,
    fabRowModifier: Modifier = Modifier,
    onNavigate: (Screen) -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (navigationButton != null || fab != null) {
            Row(
                modifier = fabRowModifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                navigationButton?.invoke()
                Spacer(Modifier.weight(1f))
                fab?.invoke()
            }
        }

        Column(modifier = barModifier) {
            GlassSearchCapsule(
                textFieldState = textFieldState,
                trailing = {
                    sortingMenu?.invoke()
                    LiquidIconButton(
                        onClick = { onNavigate(Screen.Settings) },
                        size = 42.dp
                    ) {
                        GlassIcon(
                            icon = R.drawable.settings_filled,
                            contentDescription = stringResource(R.string.settings)
                        )
                    }
                }
            )
            MainTabsNavigationBar(onNavigate = onNavigate)
        }
    }
}

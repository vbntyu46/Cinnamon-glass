@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.sosauce.cinnamon.features.phone.presentation.dialer

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.insert
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEach
import androidx.compose.ui.util.fastMap
import androidx.paging.compose.LazyPagingItems
import com.sosauce.cinnamon.R
import com.sosauce.cinnamon.app.navigation.Screen
import com.sosauce.cinnamon.core.ui.components.items.CuteListItem
import com.sosauce.cinnamon.core.ui.glass.GlassIcon
import com.sosauce.cinnamon.core.ui.glass.GlassScaffold
import com.sosauce.cinnamon.core.ui.glass.liquid.LiquidIconButton
import com.sosauce.cinnamon.core.ui.glass.liquid.LocalLiquidBackdrop
import com.sosauce.cinnamon.core.ui.glass.liquid.liquidGlass
import com.sosauce.cinnamon.core.ui.glass.liquid.liquidSurfaceTint
import com.sosauce.cinnamon.core.utils.backspace
import com.sosauce.cinnamon.core.utils.rememberFocusRequester
import com.sosauce.cinnamon.features.contacts.domain.CuteContact
import com.sosauce.cinnamon.features.contacts.presentation.ContactListItem
import com.sosauce.cinnamon.features.contacts.presentation.ContactsListItem
import com.sosauce.cinnamon.features.contacts.presentation.components.FavoriteContact
import com.sosauce.cinnamon.features.contacts.presentation.components.dialogs.NumberPickerDialog
import com.sosauce.cinnamon.features.contacts.presentation.contactsList
import com.sosauce.cinnamon.features.incall.presentation.components.DisableSoftKeyboard
import com.sosauce.nekobites.components.LoadingBox
import com.sosauce.nekobites.components.NoXFound
import top.yukonga.miuix.kmp.glass.GlassCard
import top.yukonga.miuix.kmp.glass.GlassCardDefaults
import top.yukonga.miuix.kmp.glass.GlassTextField
import top.yukonga.miuix.kmp.glass.GlassTextFieldDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme

private val dialpadLayout = listOf(
    listOf("1", "2", "3"),
    listOf("4", "5", "6"),
    listOf("7", "8", "9"),
    listOf("*", "0", "#")
)

private val t9Map = mapOf(
    "2" to "ABC",
    "3" to "DEF",
    "4" to "GHI",
    "5" to "JKL",
    "6" to "MNO",
    "7" to "PQRS",
    "8" to "TUV",
    "9" to "WXYZ",
    "0" to "+"
)

@Composable
fun SharedTransitionScope.DialerScreen(
    state: DialerState,
    contacts: LazyPagingItems<ContactsListItem>,
    textFieldState: TextFieldState,
    onNavigate: (Screen) -> Unit,
    onNavigateUp: () -> Unit,
    onHandleDialerAction: (DialerAction) -> Unit
) {
    val focusRequester = rememberFocusRequester()
    var numberPickerContact by remember { mutableStateOf<CuteContact?>(null) }

    numberPickerContact?.let { contact ->
        NumberPickerDialog(
            onDismissRequest = { numberPickerContact = null },
            onPickNumber = { number ->
                numberPickerContact = null
                onHandleDialerAction(DialerAction.CallNumber(number))
            },
            phoneNumbers = contact.phoneNumbers.fastMap { it.number }
        )
    }

    GlassScaffold(
        sharedTransitionScope = this,
        bottomBar = {
            GlassDialpad(
                textFieldState = textFieldState,
                focusModifier = Modifier.focusRequester(focusRequester),
                onNavigateUp = onNavigateUp,
                onCall = {
                    onHandleDialerAction(DialerAction.CallNumber(textFieldState.text.toString()))
                }
            )
        }
    ) { paddingValues ->
        LoadingBox(
            isLoading = state.isLoading
        ) {
            LazyColumn(
                contentPadding = paddingValues,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp)
            ) {
                val onContactClick: (CuteContact) -> Unit = { contact ->
                    if (contact.phoneNumbers.size > 1) {
                        numberPickerContact = contact
                    } else {
                        contact.phoneNumbers.firstOrNull()?.let {
                            onHandleDialerAction(DialerAction.CallNumber(it.number))
                        }
                    }
                }

                contactsList(
                    favorites = state.favorites,
                    contacts = contacts,
                    emptyState = {
                        if (textFieldState.text.isEmpty()) {
                            NoXFound(
                                headlineText = R.string.no_contacts_found,
                                bodyText = R.string.no_contacts_found_desc,
                                icon = R.drawable.contacts
                            )
                        } else {
                            val number = textFieldState.text.toString()
                            CuteListItem(
                                modifier = Modifier.animateItem(),
                                backgroundColor = MaterialTheme.colorScheme.surfaceContainer,
                                onClick = {
                                    onNavigate(
                                        Screen.ContactEditor(
                                            rawContactId = null,
                                            prefilledNumber = number
                                        )
                                    )
                                },
                                leadingContent = {
                                    Box(
                                        modifier = Modifier
                                            .padding(start = 10.dp)
                                            .size(50.dp)
                                            .background(
                                                color = MaterialTheme.colorScheme.primary,
                                                shape = MaterialShapes.Cookie9Sided.toShape()
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.add),
                                            contentDescription = null,
                                            tint = contentColorFor(MaterialTheme.colorScheme.primary)
                                        )
                                    }
                                }
                            ) {
                                Text(
                                    text = stringResource(R.string.add_contact),
                                    style = MaterialTheme.typography.bodyLargeEmphasized
                                )
                                Text(
                                    text = number,
                                    style = MaterialTheme.typography.bodyMediumEmphasized.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }
                    },
                    favoriteContactItem = { contact ->
                        FavoriteContact(
                            modifier = Modifier.animateItem(),
                            contact = contact,
                            isSelected = false,
                            onClick = { onContactClick(contact) },
                            onLongClick = {},
                            showNumber = true
                        )
                    }
                ) { contact ->
                    ContactListItem(
                        modifier = Modifier.animateItem(),
                        contact = contact,
                        isSelected = false,
                        onClick = { onContactClick(contact) },
                        showNumber = true
                    )
                }
            }
        }
    }
}

/**
 * Floating glass dialpad panel:
 *
 * ```
 *  ╭──────────────────────────────────────╮
 *  │ (←)      +33 6 12 34 56 78       (⌫) │
 *  │  [ 1 ]      [ 2 ABC ]   [ 3 DEF ]    │
 *  │  ...                                 │
 *  │               (  📞  )               │
 *  ╰──────────────────────────────────────╯
 * ```
 * Panel = liquid glass (Kyant) over the contact list, keys = GlassCard, call = liquid button.
 */
@Composable
private fun GlassDialpad(
    textFieldState: TextFieldState,
    focusModifier: Modifier,
    onNavigateUp: () -> Unit,
    onCall: () -> Unit
) {
    val backdrop = LocalLiquidBackdrop.current
    val panelShape = RoundedCornerShape(32.dp)
    val panelTint = liquidSurfaceTint()
    val hasNumber = textFieldState.text.isNotEmpty()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .liquidGlass(
                backdrop = backdrop,
                shape = { panelShape },
                fallbackColor = MiuixTheme.colorScheme.surfaceContainer,
                tint = panelTint,
                blurRadius = 16.dp,
                refractionHeight = 20.dp,
                refractionAmount = 28.dp
            )
            .padding(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            LiquidIconButton(onClick = onNavigateUp) {
                GlassIcon(icon = R.drawable.back, contentDescription = null)
            }

            // DisableSoftKeyboard's slot is not a RowScope: the weight goes on a wrapper
            Box(modifier = Modifier.weight(1f)) {
                DisableSoftKeyboard {
                GlassTextField(
                    state = textFieldState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(focusModifier),
                    label = stringResource(R.string.enter_number),
                    useLabelAsPlaceholder = true,
                    cornerRadius = 50.dp,
                    lineLimits = TextFieldLineLimits.SingleLine,
                    insideMargin = GlassTextFieldDefaults.InsideMargin,
                    textStyle = MaterialTheme.typography.titleLarge.copy(
                        color = MiuixTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                }
            }

            LiquidIconButton(
                onClick = { if (hasNumber) textFieldState.backspace() },
                enabled = hasNumber
            ) {
                GlassIcon(
                    icon = R.drawable.backspace,
                    contentDescription = stringResource(R.string.backspace)
                )
            }
        }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                dialpadLayout.fastForEach { rowKeys ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        rowKeys.fastForEach { number ->
                            val letters = t9Map[number] ?: ""
                            GlassDialKey(
                                number = number,
                                letters = letters,
                                onClick = {
                                    textFieldState.edit {
                                        insert(textFieldState.text.length, number)
                                    }
                                },
                                onLongClick = if (letters == "+") {
                                    { textFieldState.edit { insert(selection.start, "+") } }
                                } else null,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        LiquidIconButton(
            onClick = { if (textFieldState.text.isNotBlank()) onCall() },
            size = 64.dp,
            tint = MiuixTheme.colorScheme.primary,
            enabled = textFieldState.text.isNotBlank(),
            modifier = Modifier.padding(top = 4.dp)
        ) {
            GlassIcon(
                icon = R.drawable.call,
                contentDescription = stringResource(R.string.call),
                tint = MiuixTheme.colorScheme.onPrimary
            )
        }
    }
}

@Composable
private fun GlassDialKey(
    number: String,
    letters: String,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.height(60.dp),
        cornerRadius = 22.dp,
        insideMargin = PaddingValues(0.dp),
        colors = GlassCardDefaults.colors(),
        onClick = onClick,
        onLongPress = onLongClick
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = number,
                style = MaterialTheme.typography.headlineSmallEmphasized.copy(
                    fontWeight = FontWeight.ExtraBold
                ),
                color = MiuixTheme.colorScheme.onSurfaceContainer
            )
            if (letters.isNotEmpty()) {
                Text(
                    text = letters,
                    style = MaterialTheme.typography.labelSmallEmphasized.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MiuixTheme.colorScheme.onSurfaceContainerVariant
                )
            }
        }
    }
}

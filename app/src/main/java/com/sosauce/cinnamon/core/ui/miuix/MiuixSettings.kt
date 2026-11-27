package com.sosauce.cinnamon.core.ui.miuix

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sosauce.cinnamon.R
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.basic.rememberTopAppBarState
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.basic.ArrowRight
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

/*
 * HyperOS preference building blocks, implemented with Miuix
 * (SmallTitle + Card + SwitchPreference / ArrowPreference / BasicComponent).
 * They replace the former NekoBites Material settings components with the same call shape.
 */

/** Back arrow used in every Miuix top app bar of the app. */
@Composable
fun MiuixBackButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            painter = painterResource(R.drawable.back),
            contentDescription = stringResource(R.string.back),
            tint = MiuixTheme.colorScheme.onBackground,
            modifier = Modifier.size(24.dp)
        )
    }
}

/**
 * A full HyperOS page: Miuix [Scaffold] + collapsing large title [TopAppBar] + scrollable column.
 */
@Composable
fun MiuixPage(
    title: String,
    onNavigateUp: (() -> Unit)?,
    modifier: Modifier = Modifier,
    actions: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {},
    scrollBehavior: ScrollBehavior = MiuixScrollBehavior(rememberTopAppBarState()),
    content: @Composable ColumnScope.() -> Unit
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = title,
                scrollBehavior = scrollBehavior,
                navigationIcon = { onNavigateUp?.let { MiuixBackButton(onClick = it) } },
                actions = actions
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .verticalScroll(rememberScrollState())
                .padding(top = paddingValues.calculateTopPadding())
                .navigationBarsPadding()
                .padding(bottom = 16.dp),
            content = content
        )
    }
}

@Composable
fun MiuixPreferenceIcon(
    @DrawableRes icon: Int,
    tint: Color = MiuixTheme.colorScheme.onBackground
) {
    Icon(
        painter = painterResource(icon),
        contentDescription = null,
        tint = tint,
        modifier = Modifier
            .padding(end = 8.dp)
            .size(24.dp)
    )
}

@Composable
fun MiuixArrow(modifier: Modifier = Modifier) {
    Image(
        imageVector = MiuixIcons.Basic.ArrowRight,
        contentDescription = null,
        colorFilter = ColorFilter.tint(MiuixTheme.colorScheme.onSurfaceVariantActions),
        modifier = modifier.size(width = 10.dp, height = 16.dp)
    )
}

private fun iconAction(@DrawableRes icon: Int?): (@Composable () -> Unit)? =
    icon?.let { res -> @Composable { MiuixPreferenceIcon(res) } }

private val ArrowEndAction: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {
    MiuixArrow(Modifier.padding(end = 16.dp))
}

/** Small grey section title followed by a white rounded card containing the preferences. */
@Composable
fun SettingsGroup(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = modifier.fillMaxWidth()) {
        SmallTitle(text = title)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .padding(bottom = 12.dp),
            content = content
        )
    }
}

/** Miuix card without a title, for content that doesn't need a section header. */
@Composable
fun SettingsCardGroup(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .padding(bottom = 12.dp),
        content = content
    )
}

@Composable
fun SettingsSwitch(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    description: String? = null,
    @DrawableRes icon: Int? = null,
    enabled: Boolean = true
) {
    SwitchPreference(
        checked = checked,
        onCheckedChange = onCheckedChange,
        title = title,
        summary = description,
        startAction = iconAction(icon),
        enabled = enabled
    )
}

@Composable
fun SettingsClickable(
    title: String,
    onClick: () -> Unit,
    description: String? = null,
    @DrawableRes icon: Int? = null,
    enabled: Boolean = true
) {
    ArrowPreference(
        title = title,
        summary = description,
        startAction = iconAction(icon),
        onClick = onClick,
        enabled = enabled
    )
}

/** A free-form clickable row of a settings card (shows the HyperOS chevron when clickable). */
@Composable
fun SettingsItem(
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    BasicComponent(
        onClick = onClick,
        insideMargin = PaddingValues(0.dp),
        endActions = if (onClick != null) ArrowEndAction else null,
        content = content
    )
}

@Composable
fun SettingsRow(
    title: String,
    description: String? = null,
    @DrawableRes icon: Int? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        icon?.let { MiuixPreferenceIcon(it) }
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = MiuixTheme.textStyles.headline1.fontSize,
                fontWeight = FontWeight.Medium,
                color = MiuixTheme.colorScheme.onBackground
            )
            description?.let {
                Text(
                    text = it,
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                )
            }
        }
        trailing?.let {
            Spacer(Modifier.width(8.dp))
            it()
        }
    }
}

/** Title / summary row followed by an horizontal list of [SelectableTile]s. */
@Composable
fun SettingsPicker(
    title: String,
    description: String? = null,
    content: LazyListScope.() -> Unit
) {
    Column(Modifier.fillMaxWidth()) {
        BasicComponent(
            title = title,
            summary = description,
            insideMargin = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth(),
            content = content
        )
    }
}

/** HyperOS style selectable tile: rounded preview, blue outline + check when selected. */
@Composable
fun SelectableTile(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    width: Dp = 72.dp,
    containerColor: Color = MiuixTheme.colorScheme.secondaryContainer,
    content: @Composable () -> Unit
) {
    val colors = MiuixTheme.colorScheme
    val shape = RoundedCornerShape(18.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(width)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(shape)
                .background(containerColor)
                .border(
                    width = 2.dp,
                    color = if (selected) colors.primary else Color.Transparent,
                    shape = shape
                )
                .clickable(onClick = onClick)
        ) {
            ProvideMiuixContentColor(colors.onSurface) { content() }
            if (selected) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(5.dp)
                        .size(16.dp)
                        .background(colors.primary, CircleShape)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.check),
                        contentDescription = null,
                        tint = colors.onPrimary,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            fontSize = MiuixTheme.textStyles.footnote1.fontSize,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            color = if (selected) colors.primary else colors.onSurfaceVariantSummary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun SettingsEmptyState(
    @DrawableRes icon: Int,
    text: String
) {
    BasicComponent(
        title = text,
        titleColor = BasicComponentDefaults.titleColor(
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary
        ),
        startAction = {
            MiuixPreferenceIcon(icon, tint = MiuixTheme.colorScheme.onSurfaceVariantSummary)
        }
    )
}

@Composable
fun SettingsIconBadge(
    @DrawableRes icon: Int,
    containerColor: Color = MiuixTheme.colorScheme.tertiaryContainer,
    contentColor: Color = MiuixTheme.colorScheme.onTertiaryContainer,
    shape: Shape = RoundedCornerShape(12.dp)
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(44.dp)
            .background(containerColor, shape)
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(24.dp)
        )
    }
}

/** Plain vertical container used by pages that build their own scrolling. */
@Composable
fun SettingsPage(
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier.padding(contentPadding),
        content = content
    )
}

/*
 * Liquid Glass primitives for Cinnamon, built on Kyant0/AndroidLiquidGlass ("backdrop").
 * LiquidButton is adapted from ZeroUI (https://github.com/Xocio/ZeroUI), Copyright 2026 Xocio,
 * Apache License 2.0.
 */
package com.sosauce.cinnamon.core.ui.glass.liquid

import android.os.Build
import androidx.annotation.ChecksSdkIntAtLeast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.Shadow
import com.kyant.shapes.Capsule
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Kyant backdrop of the current page, recorded by GlassScaffold.
 * Null below Android 13 (no RuntimeShader): liquid components draw an opaque fallback.
 */
val LocalLiquidBackdrop = compositionLocalOf<LayerBackdrop?> { null }

/** True on Android 13 and above. */
@ChecksSdkIntAtLeast(api = Build.VERSION_CODES.TIRAMISU)
fun isLiquidGlassSupported(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

/** Translucent body color drawn on liquid surfaces (same recipe as ZeroUI). */
@Composable
fun liquidSurfaceTint(): Color = MiuixTheme.colorScheme.surfaceContainer.copy(alpha = 0.4f)

/**
 * Refracting liquid glass surface over [backdrop].
 * Without a backdrop it clips to [shape] and fills it with [fallbackColor].
 */
fun Modifier.liquidGlass(
    backdrop: Backdrop?,
    shape: () -> Shape,
    fallbackColor: Color,
    tint: Color = Color.Unspecified,
    blurRadius: Dp = 8.dp,
    refractionHeight: Dp = 16.dp,
    refractionAmount: Dp = 24.dp,
    highlight: Boolean = true,
    shadow: Boolean = true,
): Modifier {
    if (backdrop == null) {
        return this
            .clip(shape())
            .background(fallbackColor)
    }
    return drawBackdrop(
        backdrop = backdrop,
        shape = shape,
        effects = {
            vibrancy()
            blur(blurRadius.toPx())
            lens(refractionHeight.toPx(), refractionAmount.toPx())
        },
        highlight = if (highlight) {
            { Highlight.Default }
        } else null,
        shadow = if (shadow) {
            { Shadow.Default }
        } else null,
        onDrawSurface = if (tint.isSpecified) {
            { drawRect(tint) }
        } else null
    )
}

/**
 * Capsule liquid glass container (search bar, toolbars, selection bar…).
 */
@Composable
fun LiquidCapsule(
    modifier: Modifier = Modifier,
    backdrop: Backdrop? = LocalLiquidBackdrop.current,
    tint: Color = liquidSurfaceTint(),
    contentPadding: PaddingValues = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
    content: @Composable RowScope.() -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .liquidGlass(
                backdrop = backdrop,
                shape = { Capsule() },
                fallbackColor = MiuixTheme.colorScheme.surfaceContainer,
                tint = tint
            )
            .padding(contentPadding),
        content = content
    )
}

/**
 * Interactive liquid glass button: refracts, follows the finger, squishes when pressed.
 *
 * @param tint colors the glass (e.g. primary for a FAB / call button).
 */
@Composable
fun LiquidButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backdrop: Backdrop? = LocalLiquidBackdrop.current,
    enabled: Boolean = true,
    tint: Color = Color.Unspecified,
    surfaceColor: Color = Color.Unspecified,
    minHeight: Dp = 48.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp),
    content: @Composable RowScope.() -> Unit
) {
    if (backdrop == null) {
        val fallback = when {
            tint.isSpecified -> tint
            surfaceColor.isSpecified -> surfaceColor
            else -> MiuixTheme.colorScheme.surfaceContainer
        }
        Row(
            modifier = modifier
                .alpha(if (enabled) 1f else 0.5f)
                .clip(Capsule())
                .background(fallback)
                .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
                .defaultMinSize(minHeight = minHeight)
                .padding(contentPadding),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
        return
    }

    val animationScope = rememberCoroutineScope()
    val interactiveHighlight = remember(animationScope) { InteractiveHighlight(animationScope) }

    Row(
        modifier
            .alpha(if (enabled) 1f else 0.5f)
            .drawBackdrop(
                backdrop = backdrop,
                shape = { Capsule() },
                effects = {
                    vibrancy()
                    blur(2.dp.toPx())
                    lens(12.dp.toPx(), 24.dp.toPx())
                },
                layerBlock = {
                    val width = size.width
                    val height = size.height
                    val progress = interactiveHighlight.pressProgress
                    val scale = lerp(1f, 1f + 4.dp.toPx() / height, progress)
                    val maxOffset = size.minDimension
                    val initialDerivative = 0.05f
                    val offset = interactiveHighlight.offset
                    translationX = maxOffset * tanh(initialDerivative * offset.x / maxOffset)
                    translationY = maxOffset * tanh(initialDerivative * offset.y / maxOffset)
                    val maxDragScale = 4.dp.toPx() / height
                    val offsetAngle = atan2(offset.y, offset.x)
                    scaleX = scale +
                        maxDragScale * abs(cos(offsetAngle) * offset.x / size.maxDimension) *
                        (width / height).coerceAtMost(1f)
                    scaleY = scale +
                        maxDragScale * abs(sin(offsetAngle) * offset.y / size.maxDimension) *
                        (height / width).coerceAtMost(1f)
                },
                onDrawSurface = {
                    if (tint.isSpecified) {
                        drawRect(tint, blendMode = BlendMode.Hue)
                        drawRect(tint.copy(alpha = 0.75f))
                    }
                    if (surfaceColor.isSpecified) {
                        drawRect(surfaceColor)
                    }
                }
            )
            .clickable(
                enabled = enabled,
                interactionSource = null,
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
            .then(interactiveHighlight.modifier)
            .then(interactiveHighlight.gestureModifier)
            .defaultMinSize(minHeight = minHeight)
            .padding(contentPadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

/**
 * Round liquid glass icon button (top bar actions, back, backspace, FAB…).
 */
@Composable
fun LiquidIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    backdrop: Backdrop? = LocalLiquidBackdrop.current,
    enabled: Boolean = true,
    tint: Color = Color.Unspecified,
    surfaceColor: Color = liquidSurfaceTint(),
    content: @Composable BoxScope.() -> Unit
) {
    LiquidButton(
        onClick = onClick,
        modifier = modifier.size(size),
        backdrop = backdrop,
        enabled = enabled,
        tint = tint,
        surfaceColor = if (tint.isSpecified) Color.Unspecified else surfaceColor,
        minHeight = size,
        contentPadding = PaddingValues(0.dp)
    ) {
        Box(contentAlignment = Alignment.Center, content = content)
    }
}

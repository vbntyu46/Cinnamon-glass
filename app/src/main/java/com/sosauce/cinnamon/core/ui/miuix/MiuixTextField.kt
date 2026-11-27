package com.sosauce.cinnamon.core.ui.miuix

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.theme.MiuixTheme
import androidx.compose.material3.TextFieldColors as M3TextFieldColors

/**
 * Text field drawn with the Miuix (HyperOS) text field chrome: grey container, 16dp corners and
 * the 2dp accent border when focused. It accepts the Material slot parameters the screens use
 * (placeholder / label / leading & trailing icons), which the plain Miuix TextField doesn't.
 */
@Composable
fun TextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = LocalTextStyle.current,
    label: (@Composable () -> Unit)? = null,
    placeholder: (@Composable () -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    prefix: (@Composable () -> Unit)? = null,
    suffix: (@Composable () -> Unit)? = null,
    supportingText: (@Composable () -> Unit)? = null,
    isError: Boolean = false,
    inputTransformation: InputTransformation? = null,
    outputTransformation: OutputTransformation? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
    lineLimits: TextFieldLineLimits = TextFieldLineLimits.Default,
    scrollState: ScrollState = rememberScrollState(),
    shape: Shape = RoundedCornerShape(16.dp),
    colors: M3TextFieldColors? = null,
    interactionSource: MutableInteractionSource? = null
) {
    val miuix = MiuixTheme.colorScheme
    @Suppress("NAME_SHADOWING")
    val interactionSource = interactionSource ?: remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val container = when {
        colors == null -> miuix.secondaryContainer
        !enabled -> colors.disabledContainerColor
        isFocused -> colors.focusedContainerColor
        else -> colors.unfocusedContainerColor
    }
    val borderWidth by animateDpAsState(if (isFocused && !readOnly && container.alpha > 0f) 2.dp else 0.dp)
    val borderColor by animateColorAsState(
        when {
            isError -> miuix.error
            isFocused -> miuix.primary
            else -> Color.Transparent
        }
    )
    val textColor = textStyle.color.takeOrElse {
        if (enabled) miuix.onSurface else miuix.disabledOnSurface
    }
    val resolvedStyle = textStyle.merge(TextStyle(color = textColor))
    val isEmpty = state.text.isEmpty()

    Column(modifier = modifier) {
        BasicTextField(
            state = state,
            enabled = enabled,
            readOnly = readOnly,
            textStyle = resolvedStyle,
            keyboardOptions = keyboardOptions,
            onKeyboardAction = onKeyboardAction,
            lineLimits = lineLimits,
            interactionSource = interactionSource,
            inputTransformation = inputTransformation,
            outputTransformation = outputTransformation,
            scrollState = scrollState,
            cursorBrush = SolidColor(miuix.primary),
            decorator = TextFieldDecorator { innerTextField ->
                Box(
                    modifier = Modifier
                        .clip(shape)
                        .background(container, shape)
                        .border(borderWidth, borderColor, shape),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.heightIn(min = 52.dp)
                    ) {
                        if (leadingIcon != null) {
                            Box(Modifier.padding(start = 6.dp)) {
                                ProvideMiuixContentColor(miuix.onSurfaceVariantSummary, leadingIcon)
                            }
                        }
                        prefix?.let {
                            Box(Modifier.padding(start = 12.dp)) {
                                ProvideMiuixContentColor(miuix.onSurfaceVariantSummary, it)
                            }
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            if (label != null && (!isEmpty || isFocused)) {
                                ProvideMiuixContentColor(if (isFocused) miuix.primary else miuix.onSurfaceVariantSummary) {
                                    ProvideTextStyle(MiuixTheme.textStyles.footnote2, label)
                                }
                            }
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (isEmpty) {
                                    val hint: (@Composable () -> Unit)? = placeholder ?: if (!isFocused) label else null
                                    if (hint != null) {
                                        ProvideMiuixContentColor(miuix.onSurfaceVariantSummary) {
                                            ProvideTextStyle(resolvedStyle.copy(color = Color.Unspecified), hint)
                                        }
                                    }
                                }
                                innerTextField()
                            }
                        }
                        suffix?.let {
                            Box(Modifier.padding(end = 12.dp)) {
                                ProvideMiuixContentColor(miuix.onSurfaceVariantSummary, it)
                            }
                        }
                        if (trailingIcon != null) {
                            Box(Modifier.padding(end = 6.dp)) {
                                ProvideMiuixContentColor(miuix.onSurfaceVariantSummary, trailingIcon)
                            }
                        }
                    }
                }
            }
        )
        if (supportingText != null) {
            Box(Modifier.padding(start = 16.dp, top = 4.dp)) {
                ProvideMiuixContentColor(if (isError) miuix.error else miuix.onSurfaceVariantSummary) {
                    ProvideTextStyle(MiuixTheme.textStyles.footnote1, supportingText)
                }
            }
        }
    }
}

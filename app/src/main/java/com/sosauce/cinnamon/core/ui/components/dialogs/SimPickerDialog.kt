package com.sosauce.cinnamon.core.ui.components.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEach
import com.sosauce.cinnamon.R
import com.sosauce.cinnamon.core.ui.glass.CinnamonGlassDialog
import com.sosauce.cinnamon.core.ui.glass.GlassIcon
import com.sosauce.cinnamon.core.utils.beautifyNumber
import com.sosauce.cinnamon.features.phone.domain.SimChoice
import com.sosauce.cinnamon.features.phone.domain.SimPickerState
import top.yukonga.miuix.kmp.glass.GlassCard
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.basic.Text as MiuixText

/**
 * Asks which SIM to call with, when there are multiple SIMs and no default one.
 */
@Composable
fun SimPickerDialog(
    state: SimPickerState,
    onPickSim: (SimChoice) -> Unit,
    onDismissRequest: () -> Unit
) {
    CinnamonGlassDialog(
        onDismissRequest = onDismissRequest,
        title = stringResource(R.string.call_with),
        summary = state.number.beautifyNumber()
    ) { dismissThen ->
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            state.sims.fastForEach { sim ->
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    insideMargin = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    onClick = { dismissThen { onPickSim(sim) } }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GlassIcon(
                            icon = R.drawable.sim_card_filled,
                            contentDescription = null,
                            tint = Color(sim.color)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = sim.label.ifEmpty { stringResource(R.string.unknown) },
                            style = MaterialTheme.typography.bodyLarge,
                            color = MiuixTheme.colorScheme.onSurfaceContainer
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            GlassDialogButton(
                onClick = { dismissThen(onDismissRequest) },
                modifier = Modifier.fillMaxWidth()
            ) {
                MiuixText(
                    text = stringResource(R.string.cancel),
                    style = MiuixTheme.textStyles.button
                )
            }
        }
    }
}

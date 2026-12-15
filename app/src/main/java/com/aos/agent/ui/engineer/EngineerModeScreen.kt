package com.aos.agent.ui.engineer

import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.aos.agent.R
import com.aos.agent.core.voice.WakeDebug
import com.aos.agent.core.voice.WakeWordPhrases
import com.aos.agent.system.DriveUxDiagnostics
import com.aos.agent.system.SystemInfo
import com.aos.agent.ui.components.AOSCard
import com.aos.agent.ui.components.AOSDataRow
import com.aos.agent.ui.components.AOSLabels
import com.aos.agent.ui.components.AOSPageHeader
import com.aos.agent.ui.components.AOSRowDivider
import com.aos.agent.ui.components.AOSSecondaryButton
import com.aos.agent.ui.theme.AOSDataText
import com.aos.agent.ui.theme.AOSSizing
import com.aos.agent.ui.theme.AOSSpacing
import com.aos.agent.ui.theme.AOSTheme
import com.aos.agent.ui.theme.aosLegendStyle
import com.aos.agent.ui.theme.aosOverlineStyle

/**
 * 工程师模式 v12：蓝诊断带 + 左右分栏（左诊断/唤醒，右系统/设备）。
 * 不再是三指标卡 + 自适应双栏。
 */
@Composable
fun EngineerModeScreen(
    systemInfo: SystemInfo,
    wakePhrases: List<String> = emptyList(),
    driveDiagnostics: DriveUxDiagnostics? = null,
    onBackClick: () -> Unit,
) {
    DisposableEffect(Unit) {
        WakeDebug.open()
        onDispose { WakeDebug.close() }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(AOSSizing.safeZone),
    ) {
        AOSPageHeader(
            title = stringResource(R.string.engineer_title),
            subtitle = stringResource(R.string.engineer_subtitle),
            onBackClick = onBackClick,
        )
        Spacer(modifier = Modifier.height(AOSSpacing.lg))
        DiagBand(systemInfo = systemInfo)
        Spacer(modifier = Modifier.height(AOSSpacing.lg))
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
            val wide = maxWidth >= AOSSizing.paneMinWidth
            if (wide) {
                Row(horizontalArrangement = Arrangement.spacedBy(AOSSpacing.md)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AOSSpacing.md)) {
                        if (driveDiagnostics != null) DriveDiagnosticsCard(diagnostics = driveDiagnostics)
                        WakeDebugCard(phrases = wakePhrases)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AOSSpacing.md)) {
                        InfoCards(systemInfo = systemInfo)
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(AOSSpacing.md)) {
                    if (driveDiagnostics != null) DriveDiagnosticsCard(diagnostics = driveDiagnostics)
                    WakeDebugCard(phrases = wakePhrases)
                    InfoCards(systemInfo = systemInfo)
                }
            }
        }
    }
}

/** 蓝诊断带：版本 / API / 车机三格，替代原来的三张白指标卡。 */
@Composable
private fun DiagBand(systemInfo: SystemInfo) {
    Row(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(AOSSizing.cardCorner))
            .background(MaterialTheme.colorScheme.primary)
            .padding(horizontal = AOSSpacing.xl, vertical = AOSSpacing.lg),
        horizontalArrangement = Arrangement.spacedBy(AOSSpacing.xl),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DiagCell(stringResource(R.string.label_android_version), systemInfo.androidVersion, Modifier.weight(1f))
        DiagCell(stringResource(R.string.label_api_level), systemInfo.sdkInt.toString(), Modifier.weight(1f))
        DiagCell(
            stringResource(R.string.label_automotive),
            stringResource(if (systemInfo.isAutomotive) R.string.value_yes else R.string.value_no),
            Modifier.weight(1f),
        )
    }
}

@Composable
private fun DiagCell(overline: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(AOSSpacing.xs)) {
        Text(overline.uppercase(), style = aosOverlineStyle, color = Color.White.copy(alpha = 0.72f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(value, style = AOSDataText.large, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun InfoCards(systemInfo: SystemInfo) {
    AOSCard(modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.section_system).uppercase(), style = aosLegendStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(AOSSpacing.sm))
        AOSDataRow(stringResource(R.string.label_android_version), systemInfo.androidVersion)
        AOSRowDivider()
        AOSDataRow(stringResource(R.string.label_api_level), systemInfo.sdkInt.toString())
        AOSRowDivider()
        AOSDataRow(
            stringResource(R.string.label_automotive),
            if (systemInfo.isAutomotive) stringResource(R.string.value_yes) else stringResource(R.string.value_no),
        )
        AOSRowDivider()
        AOSDataRow(stringResource(R.string.label_network), AOSLabels.networkLabel(systemInfo.networkTransport))
        Spacer(modifier = Modifier.height(AOSSpacing.lg))
        Text(stringResource(R.string.section_device).uppercase(), style = aosLegendStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(AOSSpacing.sm))
        AOSDataRow(stringResource(R.string.label_manufacturer), systemInfo.manufacturer)
        AOSRowDivider()
        AOSDataRow(stringResource(R.string.label_brand), systemInfo.brand)
        AOSRowDivider()
        AOSDataRow(stringResource(R.string.label_model), systemInfo.model)
        AOSRowDivider()
        AOSDataRow(stringResource(R.string.label_device), systemInfo.device)
    }
}

@Composable
private fun DriveDiagnosticsCard(diagnostics: DriveUxDiagnostics) {
    AOSCard(modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.section_drive_diag).uppercase(), style = aosLegendStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(AOSSpacing.sm))
        when (diagnostics) {
            is DriveUxDiagnostics.Bound -> {
                AOSDataRow(stringResource(R.string.drive_diag_state), AOSLabels.driveRestrictionLabel(diagnostics.restriction))
                AOSRowDivider()
                AOSDataRow(stringResource(R.string.drive_diag_binding), diagnostics.carService)
            }
            is DriveUxDiagnostics.Unavailable -> {
                AOSDataRow(
                    stringResource(R.string.drive_diag_state),
                    AOSLabels.driveRestrictionLabel(com.aos.agent.system.DriveRestriction.UNKNOWN),
                )
                AOSRowDivider()
                AOSDataRow(
                    stringResource(R.string.drive_diag_reason),
                    AOSLabels.driveFailureLabel(diagnostics.stage) + "（${diagnostics.reason}）",
                )
                Spacer(modifier = Modifier.height(AOSSpacing.sm))
                Text(
                    text = stringResource(R.string.drive_diag_unavailable_hint),
                    style = aosLegendStyle,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Composable
private fun WakeDebugCard(phrases: List<String>) {
    val debug by WakeDebug.state.collectAsState()
    AOSCard(modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.section_wake_debug).uppercase(), style = aosLegendStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(AOSSpacing.sm))
        AOSDataRow(
            stringResource(R.string.wake_debug_phrases),
            if (phrases.isEmpty()) stringResource(R.string.wake_debug_phrases_none) else WakeWordPhrases.displayOf(phrases),
        )
        AOSRowDivider()
        AOSDataRow(stringResource(R.string.wake_debug_hits), debug.hits.toString())
        AOSRowDivider()
        AOSDataRow(stringResource(R.string.wake_debug_misses), debug.misses.toString())
        Spacer(modifier = Modifier.height(AOSSpacing.sm))
        if (debug.observations.isEmpty()) {
            Text(stringResource(R.string.wake_debug_empty), style = aosLegendStyle, color = AOSTheme.textTertiary)
        } else {
            debug.observations.asReversed().forEach { item ->
                AOSDataRow(
                    "+%.1fs".format(item.sinceOpenMillis / 1000f),
                    stringResource(
                        if (item.matched) R.string.wake_debug_result_hit else R.string.wake_debug_result_miss,
                        item.text.ifBlank { stringResource(R.string.wake_debug_result_empty) },
                    ),
                )
                AOSRowDivider()
            }
        }
        Spacer(modifier = Modifier.height(AOSSpacing.sm))
        AOSSecondaryButton(stringResource(R.string.wake_debug_reset), onClick = { WakeDebug.resetCounters() })
    }
}

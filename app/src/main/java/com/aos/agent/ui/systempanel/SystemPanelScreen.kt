package com.aos.agent.ui.systempanel

import com.aos.agent.ui.state.rememberSystemSnapshot
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.aos.agent.R
import com.aos.agent.core.tools.DegradeStatus
import com.aos.agent.system.SystemInfo
import com.aos.agent.system.SystemInfoProvider
import com.aos.agent.ui.components.AOSCard
import com.aos.agent.ui.components.AOSDataRow
import com.aos.agent.ui.components.AOSLabels
import com.aos.agent.ui.components.AOSPageHeader
import com.aos.agent.ui.components.AOSRowDivider
import com.aos.agent.ui.components.AOSSectionHeader
import com.aos.agent.ui.components.AOSSecondaryButton
import com.aos.agent.ui.theme.AOSDataText
import com.aos.agent.ui.theme.AOSSizing
import com.aos.agent.ui.theme.AOSSpacing
import com.aos.agent.ui.theme.aosOverlineStyle

/**
 * 系统面板 v12：蓝遥测带 + 单张分组清单。不再是三指标卡 + 四宫格卡。
 * 宽屏左右分栏（系统/设备 | 网络/电源），窄屏纵向单列。
 */
@Composable
fun SystemPanelScreen(
    provider: SystemInfoProvider,
    onBackClick: () -> Unit,
) {
    val snapshot = rememberSystemSnapshot(provider)
    val shown = snapshot.info
    val batteryStatus = snapshot.batteryStatus
    val updatedAt = snapshot.updatedAt
    val refresh = snapshot::refresh

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(AOSSizing.safeZone),
    ) {
        AOSPageHeader(
            title = stringResource(R.string.panel_title),
            subtitle = stringResource(R.string.panel_updated_at, updatedAt),
            onBackClick = onBackClick,
        ) { AOSSecondaryButton(stringResource(R.string.panel_action_refresh), refresh) }
        Spacer(modifier = Modifier.height(AOSSpacing.lg))
        TelemetryBand(
            battery = batteryLevelLabel(shown.battery.levelPercent, batteryStatus),
            network = AOSLabels.networkLabel(shown.networkTransport),
            auto = stringResource(if (shown.isAutomotive) R.string.value_yes else R.string.value_no),
        )
        Spacer(modifier = Modifier.height(AOSSpacing.lg))
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
            val wide = maxWidth >= AOSSizing.paneMinWidth
            if (wide) {
                Row(horizontalArrangement = Arrangement.spacedBy(AOSSpacing.md)) {
                    AOSCard(Modifier.weight(1f)) {
                        SectionBlock(stringResource(R.string.section_system)) {
                            AOSDataRow(stringResource(R.string.label_android_version), shown.androidVersion)
                            AOSRowDivider()
                            AOSDataRow(stringResource(R.string.label_api_level), shown.sdkInt.toString())
                            AOSRowDivider()
                            AOSDataRow(
                                stringResource(R.string.label_automotive),
                                if (shown.isAutomotive) stringResource(R.string.value_yes) else stringResource(R.string.value_no),
                            )
                        }
                        Spacer(Modifier.height(AOSSpacing.lg))
                        SectionBlock(stringResource(R.string.section_device)) {
                            DeviceRows(shown)
                        }
                    }
                    AOSCard(Modifier.weight(1f)) {
                        SectionBlock(stringResource(R.string.section_network)) {
                            AOSDataRow(stringResource(R.string.label_network), AOSLabels.networkLabel(shown.networkTransport))
                        }
                        Spacer(Modifier.height(AOSSpacing.lg))
                        SectionBlock(stringResource(R.string.section_power)) {
                            AOSDataRow(
                                stringResource(R.string.label_battery_level),
                                batteryLevelLabel(shown.battery.levelPercent, batteryStatus),
                            )
                            AOSRowDivider()
                            AOSDataRow(stringResource(R.string.label_battery_state), AOSLabels.batteryStateLabel(shown.battery))
                        }
                    }
                }
            } else {
                AOSCard(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                    SectionBlock(stringResource(R.string.section_system)) {
                        AOSDataRow(stringResource(R.string.label_android_version), shown.androidVersion)
                        AOSRowDivider()
                        AOSDataRow(stringResource(R.string.label_api_level), shown.sdkInt.toString())
                    }
                    Spacer(Modifier.height(AOSSpacing.lg))
                    SectionBlock(stringResource(R.string.section_device)) { DeviceRows(shown) }
                    Spacer(Modifier.height(AOSSpacing.lg))
                    SectionBlock(stringResource(R.string.section_network)) {
                        AOSDataRow(stringResource(R.string.label_network), AOSLabels.networkLabel(shown.networkTransport))
                    }
                    Spacer(Modifier.height(AOSSpacing.lg))
                    SectionBlock(stringResource(R.string.section_power)) {
                        AOSDataRow(
                            stringResource(R.string.label_battery_level),
                            batteryLevelLabel(shown.battery.levelPercent, batteryStatus),
                        )
                        AOSRowDivider()
                        AOSDataRow(stringResource(R.string.label_battery_state), AOSLabels.batteryStateLabel(shown.battery))
                    }
                }
            }
        }
    }
}

/** 蓝遥测带：三个大白字并排，替代原来的三张白指标卡。 */
@Composable
private fun TelemetryBand(battery: String, network: String, auto: String) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(AOSSizing.cardCorner))
            .background(MaterialTheme.colorScheme.primary)
            .padding(horizontal = AOSSpacing.xl, vertical = AOSSpacing.lg),
        horizontalArrangement = Arrangement.spacedBy(AOSSpacing.xl),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TelemetryCell(stringResource(R.string.label_battery_level), battery, Modifier.weight(1f))
        TelemetryCell(stringResource(R.string.label_network), network, Modifier.weight(1f))
        TelemetryCell(stringResource(R.string.label_automotive), auto, Modifier.weight(1f))
    }
}

@Composable
private fun TelemetryCell(overline: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(AOSSpacing.xs)) {
        Text(overline.uppercase(), style = aosOverlineStyle, color = Color.White.copy(alpha = 0.72f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(value, style = AOSDataText.large, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun SectionBlock(title: String, content: @Composable () -> Unit) {
    Column {
        AOSSectionHeader(title = title)
        Spacer(modifier = Modifier.height(AOSSpacing.sm))
        content()
    }
}

@Composable
private fun DeviceRows(info: SystemInfo) {
    AOSDataRow(stringResource(R.string.label_manufacturer), info.manufacturer)
    AOSRowDivider()
    AOSDataRow(stringResource(R.string.label_brand), info.brand)
    AOSRowDivider()
    AOSDataRow(stringResource(R.string.label_model), info.model)
    AOSRowDivider()
    AOSDataRow(stringResource(R.string.label_device), info.device)
}

@Composable
private fun batteryLevelLabel(levelPercent: Int?, unavailableStatus: DegradeStatus?): String = when {
    levelPercent != null -> "$levelPercent%"
    unavailableStatus == DegradeStatus.PermissionDenied ->
        stringResource(R.string.battery_level_permission_denied)
    else -> stringResource(R.string.value_unavailable)
}

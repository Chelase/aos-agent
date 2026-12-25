package com.aos.agent.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.aos.agent.R
import com.aos.agent.core.tools.DegradeStatus
import com.aos.agent.system.SystemInfo
import com.aos.agent.system.SystemInfoProvider
import com.aos.agent.ui.components.*
import com.aos.agent.ui.theme.*
import com.aos.agent.ui.voice.VoiceUiState
import com.aos.agent.ui.state.rememberSystemSnapshot

/** v12 首页：左座舱主舱（窑蓝整块）+ 车辆与设备，右快捷方格 + 系统状态一览（合并原系统面板）。 */
@Composable
fun HomeScreen(
    systemInfo: SystemInfo,
    currentLanguageLabel: String,
    targetLanguageLabel: String,
    languageSwitchable: Boolean,
    driveRestricted: Boolean = false,
    driveStateKnown: Boolean = true,
    onEngineerModeClick: () -> Unit,
    onChatClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onLanguageToggle: () -> Unit,
    provider: SystemInfoProvider? = null,
    voiceState: VoiceUiState = VoiceUiState(),
    appVersionLabel: String = "",
) {
    val snapshot = provider?.let { rememberSystemSnapshot(it) }
    val info = snapshot?.info ?: systemInfo
    val driveLabel = stringResource(when {
        !driveStateKnown -> R.string.status_drive_mode_unknown
        driveRestricted -> R.string.status_drive_mode_driving
        else -> R.string.status_drive_mode_parked
    })
    val ready = stringResource(R.string.badge_ready)
    val networkLabel = AOSLabels.networkLabel(info.networkTransport)
    val batteryLabel = info.battery.levelPercent?.let { "$it%" }
        ?: stringResource(R.string.value_unavailable)
    val batteryDetailLabel = batteryLevelLabel(info.battery.levelPercent, snapshot?.batteryStatus)

    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .padding(AOSSizing.safeZone).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(AOSSpacing.lg),
    ) {
        // 顶状态带：细信号行，不再是大横幅
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AOSSpacing.sm),
            modifier = Modifier.fillMaxWidth(),
        ) {
            AOSStatusDot(AOSStatusTone.SUCCESS)
            Text(
                stringResource(R.string.status_agent_standby) + " · " + driveLabel + " · " + networkLabel,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.weight(1f))
            Text(appVersionLabel, style = AOSDataText.standard, color = AOSTheme.textTertiary)
        }
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val wide = maxWidth >= AOSSizing.paneMinWidth
            val cockpit: @Composable (Modifier) -> Unit = { mod ->
                CockpitCluster(
                    vehicleName = info.manufacturer + " " + info.model,
                    summary = info.summary,
                    driveLabel = driveLabel,
                    networkLabel = networkLabel,
                    batteryLabel = batteryLabel,
                    ctaLabel = stringResource(R.string.action_chat),
                    onCtaClick = onChatClick,
                    modifier = mod,
                )
            }
            val grid: @Composable (Modifier) -> Unit = { mod ->
                Row(mod.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AOSSpacing.md)) {
                    HomeTile(stringResource(R.string.action_chat), ready, true, onChatClick, Modifier.weight(1f))
                    HomeTile(
                        stringResource(R.string.home_voice),
                        if (voiceState.usable) ready else stringResource(voiceState.blockedReasonRes ?: R.string.voice_err_no_service),
                        voiceState.usable, onChatClick, Modifier.weight(1f),
                    )
                }
            }
            val statusPanel: @Composable (Modifier) -> Unit = { mod ->
                AOSCard(mod) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AOSSpacing.md),
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AOSSpacing.xs)) {
                            AOSSectionTitle(
                                overline = stringResource(R.string.section_system),
                                title = stringResource(R.string.home_at_a_glance),
                            )
                            snapshot?.let {
                                Text(
                                    text = stringResource(R.string.panel_updated_at, it.updatedAt),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        if (snapshot != null) {
                            AOSSecondaryButton(
                                text = stringResource(R.string.panel_action_refresh),
                                onClick = snapshot::refresh,
                            )
                        }
                    }
                    Spacer(Modifier.height(AOSSpacing.md))
                    AOSSectionHeader(stringResource(R.string.section_power))
                    Spacer(Modifier.height(AOSSpacing.xs))
                    AOSDataRow(stringResource(R.string.label_battery_level), batteryDetailLabel)
                    AOSRowDivider()
                    AOSDataRow(
                        stringResource(R.string.label_battery_state),
                        AOSLabels.batteryStateLabel(info.battery),
                    )
                    Spacer(Modifier.height(AOSSpacing.md))
                    AOSSectionHeader(stringResource(R.string.section_network))
                    Spacer(Modifier.height(AOSSpacing.xs))
                    AOSDataRow(stringResource(R.string.label_network), networkLabel)
                    Spacer(Modifier.height(AOSSpacing.md))
                    AOSSectionHeader(stringResource(R.string.section_platform))
                    Spacer(Modifier.height(AOSSpacing.xs))
                    AOSDataRow(stringResource(R.string.label_android_version), info.androidVersion)
                    AOSRowDivider()
                    AOSDataRow(stringResource(R.string.label_api_level), info.sdkInt.toString())
                    AOSRowDivider()
                    AOSDataRow(
                        stringResource(R.string.label_automotive),
                        stringResource(if (info.isAutomotive) R.string.value_yes else R.string.value_no),
                    )
                }
            }
            val vehicle: @Composable (Modifier) -> Unit = { mod ->
                AOSCard(mod) {
                    AOSSectionTitle(
                        overline = stringResource(R.string.home_vehicle),
                        title = info.manufacturer + " " + info.model,
                    )
                    Spacer(Modifier.height(AOSSpacing.md))
                    AOSDataRow(stringResource(R.string.label_manufacturer), info.manufacturer)
                    AOSRowDivider()
                    AOSDataRow(stringResource(R.string.label_brand), info.brand)
                    AOSRowDivider()
                    AOSDataRow(stringResource(R.string.label_model), info.model)
                    AOSRowDivider()
                    AOSDataRow(stringResource(R.string.label_device), info.device)
                    AOSRowDivider()
                    AOSDataRow(
                        stringResource(R.string.status_platform),
                        stringResource(if (info.isAutomotive) R.string.status_platform_automotive else R.string.status_platform_generic),
                    )
                    AOSRowDivider()
                    AOSDataRow(stringResource(R.string.status_drive_mode), driveLabel)
                    Spacer(Modifier.height(AOSSpacing.md))
                    AOSLanguageSwitch(
                        currentLanguageLabel, targetLanguageLabel,
                        stringResource(R.string.language_switch_description), onLanguageToggle,
                        enabled = languageSwitchable,
                        disabledLabel = stringResource(R.string.language_follow_system),
                        disabledReason = stringResource(R.string.language_follow_system_reason),
                    )
                }
            }
            if (wide) {
                Row(horizontalArrangement = Arrangement.spacedBy(AOSSpacing.md)) {
                    Column(Modifier.weight(1.05f), verticalArrangement = Arrangement.spacedBy(AOSSpacing.md)) {
                        cockpit(Modifier.fillMaxWidth())
                        vehicle(Modifier.fillMaxWidth())
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AOSSpacing.md)) {
                        grid(Modifier.fillMaxWidth())
                        statusPanel(Modifier.fillMaxWidth())
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(AOSSpacing.md)) {
                    cockpit(Modifier.fillMaxWidth())
                    grid(Modifier.fillMaxWidth())
                    statusPanel(Modifier.fillMaxWidth())
                    vehicle(Modifier.fillMaxWidth())
                }
            }
        }
        if (driveRestricted) Text(
            stringResource(R.string.drive_entry_unavailable),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** 左座舱：整块窑蓝，标题 + 大驾驶态 + 网络/电量 + 白色主行动。 */
@Composable
private fun CockpitCluster(
    vehicleName: String,
    summary: String?,
    driveLabel: String,
    networkLabel: String,
    batteryLabel: String,
    ctaLabel: String,
    onCtaClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(AOSSizing.cardCorner))
            .background(MaterialTheme.colorScheme.primary)
            .padding(AOSSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(AOSSpacing.sm),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AOSSpacing.md),
        ) {
            Box(
                Modifier.size(AOSSizing.heroMarkSize).clip(CircleShape).background(Color.White),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_brand_mark),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(AOSSizing.logoSize),
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AOSSpacing.xs)) {
                Text(
                    vehicleName.uppercase(),
                    style = aosOverlineStyle,
                    color = Color.White.copy(alpha = 0.75f),
                    maxLines = 1,
                )
                Text(
                    driveLabel,
                    style = MaterialTheme.typography.displayLarge,
                    color = Color.White,
                    maxLines = 1,
                )
            }
        }
        summary?.let {
            Text(
                it, style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.8f),
                maxLines = 2,
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(AOSSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(networkLabel, style = AOSDataText.standard, color = Color.White)
            Text("·", style = AOSDataText.standard, color = Color.White.copy(alpha = 0.6f))
            Text(batteryLabel, style = AOSDataText.standard, color = Color.White)
            Spacer(Modifier.weight(1f))
            Box(
                Modifier
                    .heightIn(min = AOSSizing.touchTarget)
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable(onClick = onCtaClick)
                    .padding(horizontal = AOSSpacing.xl, vertical = AOSSpacing.md),
                contentAlignment = Alignment.Center,
            ) {
                Text(ctaLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

/** 右快捷方格：大触控瓷砖，标题 + 徽章 + 箭头。 */
@Composable
private fun HomeTile(
    title: String,
    badgeText: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .heightIn(min = AOSSizing.driveTarget)
            .clip(RoundedCornerShape(AOSSizing.cardCorner))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(AOSSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(AOSSpacing.sm, Alignment.CenterVertically),
    ) {
        Text(
            title, style = MaterialTheme.typography.titleLarge,
            color = if (enabled) MaterialTheme.colorScheme.onSurface else AOSTheme.textTertiary,
            maxLines = 1,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AOSSpacing.sm),
        ) {
            AOSStatusBadge(badgeText, if (enabled) AOSStatusTone.SUCCESS else AOSStatusTone.NEUTRAL)
            Spacer(Modifier.weight(1f))
            Text(
                "›", style = MaterialTheme.typography.headlineSmall,
                color = if (enabled) MaterialTheme.colorScheme.primary else AOSTheme.textTertiary.copy(alpha = 0.4f),
            )
        }
    }
}

@Composable
private fun batteryLevelLabel(levelPercent: Int?, unavailableStatus: DegradeStatus?): String = when {
    levelPercent != null -> "$levelPercent%"
    unavailableStatus == DegradeStatus.PermissionDenied ->
        stringResource(R.string.battery_level_permission_denied)
    else -> stringResource(R.string.value_unavailable)
}

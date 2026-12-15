package com.aos.agent.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.aos.agent.ui.theme.AOSDataText
import com.aos.agent.ui.theme.AOSSizing
import com.aos.agent.ui.theme.AOSSpacing
import com.aos.agent.ui.theme.AOSTheme

/**
 * v11 交互控件「Kiln Porcelain」：实色窑蓝主钮、描边次钮、圆点徽章、导航行、语言开关。
 * 最小触控 72dp；按压 0.97 缩放 / 100ms。禁用渐变铺色。
 */

private const val PRESS_SCALE = 0.97f
private const val PRESS_DURATION_MS = 100

private val controlShape = RoundedCornerShape(AOSSizing.controlCorner)

/** 主按钮：实色钴蓝 + 白字；禁用降为描边灰。 */
@Composable
fun AOSPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) PRESS_SCALE else 1f,
        animationSpec = tween(PRESS_DURATION_MS),
        label = "primaryPress",
    )
    Box(
        modifier = modifier
            .scale(scale)
            .heightIn(min = AOSSizing.touchTarget)
            .clip(controlShape)
            .background(
                if (enabled) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = AOSSpacing.xl, vertical = AOSSpacing.md),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            color = if (enabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** 次按钮：瓷白面 + 中灰描边。 */
@Composable
fun AOSSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = AOSSizing.touchTarget,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) PRESS_SCALE else 1f,
        animationSpec = tween(PRESS_DURATION_MS),
        label = "secondaryPress",
    )
    Box(
        modifier = modifier
            .scale(scale)
            .heightIn(min = height)
            .clip(controlShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = AOSSizing.borderWidth,
                color = if (enabled) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.outlineVariant,
                shape = controlShape,
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = AOSSpacing.lg, vertical = AOSSpacing.md),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            color = if (enabled) MaterialTheme.colorScheme.onSurface else AOSTheme.textTertiary.copy(alpha = 0.5f),
        )
    }
}

/** 状态标签语义。 */
enum class AOSStatusTone { SUCCESS, WARNING, ERROR, INFO, NEUTRAL }

@Composable
fun AOSStatusBadge(
    text: String,
    tone: AOSStatusTone,
    modifier: Modifier = Modifier,
) {
    val extended = AOSTheme
    val background: Color
    val foreground: Color
    when (tone) {
        AOSStatusTone.SUCCESS -> {
            background = extended.successSurface
            foreground = extended.statusSuccess
        }
        AOSStatusTone.WARNING -> {
            background = extended.warningSurface
            foreground = extended.statusWarning
        }
        AOSStatusTone.ERROR -> {
            background = extended.errorSurface
            foreground = extended.statusError
        }
        AOSStatusTone.INFO -> {
            background = extended.infoSurface
            foreground = MaterialTheme.colorScheme.primary
        }
        AOSStatusTone.NEUTRAL -> {
            background = MaterialTheme.colorScheme.surfaceVariant
            foreground = MaterialTheme.colorScheme.onSurfaceVariant
        }
    }

    Row(
        modifier = modifier
            .heightIn(min = AOSSizing.badgeHeight)
            .clip(CircleShape)
            .background(background)
            .padding(horizontal = AOSSizing.badgePadding, vertical = AOSSizing.badgeVPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AOSSpacing.sm),
    ) {
        Box(
            Modifier.size(AOSSizing.dotSize).clip(CircleShape).background(foreground),
        )
        Text(text = text, style = MaterialTheme.typography.labelSmall, color = foreground)
    }
}

/** 状态灯：语义色圆点 + 微光晕。 */
@Composable
fun AOSStatusDot(tone: AOSStatusTone, modifier: Modifier = Modifier) {
    val extended = AOSTheme
    val color = when (tone) {
        AOSStatusTone.SUCCESS -> extended.statusSuccess
        AOSStatusTone.WARNING -> extended.statusWarning
        AOSStatusTone.ERROR -> extended.statusError
        AOSStatusTone.INFO -> MaterialTheme.colorScheme.primary
        AOSStatusTone.NEUTRAL -> extended.textTertiary
    }
    Box(
        modifier = modifier.size(AOSSizing.statusHalo).clip(CircleShape).background(color.copy(alpha = 0.18f)),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(AOSSizing.dotSize).clip(CircleShape).background(color))
    }
}

/**
 * v11 导航行：标题 + 徽章 + 箭头。
 * 整行卡片化，点击区整行。
 */
@Composable
fun AOSDestinationRow(
    title: String,
    badgeText: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = AOSSizing.touchTarget)
            .clip(controlShape)
            .background(
                if (enabled) MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.55f)
                else Color.Transparent,
            )
            .border(
                width = AOSSizing.borderWidth,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                shape = controlShape,
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(start = AOSSpacing.md, end = AOSSpacing.md, top = AOSSpacing.sm, bottom = AOSSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AOSSpacing.md),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = if (enabled) MaterialTheme.colorScheme.onSurface else AOSTheme.textTertiary,
            modifier = Modifier.weight(1f),
        )
        AOSStatusBadge(
            text = badgeText,
            tone = if (enabled) AOSStatusTone.SUCCESS else AOSStatusTone.NEUTRAL,
            modifier = Modifier.widthIn(max = AOSSizing.sidebarWidth),
        )
        Text(
            text = "›",
            style = MaterialTheme.typography.headlineSmall,
            color = if (enabled) MaterialTheme.colorScheme.primary else AOSTheme.textTertiary.copy(alpha = 0.4f),
        )
    }
}

/** 语言开关：当前 → 目标。 */
@Composable
fun AOSLanguageSwitch(
    currentLabel: String,
    targetLabel: String,
    description: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    disabledLabel: String? = null,
    disabledReason: String? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) PRESS_SCALE else 1f,
        animationSpec = tween(PRESS_DURATION_MS),
        label = "languageSwitchScale",
    )
    val descriptionText = if (enabled) description else (disabledReason ?: description)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(AOSSpacing.sm)) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .scale(scale)
                .heightIn(min = AOSSizing.touchTarget)
                .clip(controlShape)
                .background(
                    if (enabled) MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.6f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                )
                .border(
                    width = AOSSizing.borderWidth,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = controlShape,
                )
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onToggle,
                )
                .semantics { contentDescription = descriptionText }
                .padding(horizontal = AOSSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AOSSpacing.sm),
        ) {
            Text(
                text = currentLabel,
                style = AOSDataText.standard,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else AOSTheme.textTertiary,
            )
            if (enabled) {
                Text(text = "→", style = AOSDataText.standard, color = MaterialTheme.colorScheme.primary)
                Text(text = targetLabel, style = AOSDataText.standard, color = MaterialTheme.colorScheme.primary)
            }
        }
        if (!enabled) {
            disabledLabel?.let { AOSStatusBadge(text = it, tone = AOSStatusTone.NEUTRAL) }
            disabledReason?.let {
                Text(text = it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

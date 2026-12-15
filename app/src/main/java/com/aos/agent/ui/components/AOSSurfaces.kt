package com.aos.agent.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.aos.agent.R
import com.aos.agent.ui.theme.AOSDataText
import com.aos.agent.ui.theme.AOSSizing
import com.aos.agent.ui.theme.AOSSpacing
import com.aos.agent.ui.theme.AOSTheme
import com.aos.agent.ui.theme.aosLegendStyle
import com.aos.agent.ui.theme.aosOverlineStyle

/**
 * v11 承载面「Kiln Porcelain」：瓷釉实色。
 * 卡片：白 / 墨蓝面 + 发丝边框，无色条、无嵌套、无渐变。
 * 横幅：窑蓝实心块 + 白瓷印 + 大标题（单行裁尾，不撑爆）。
 */

/** 标准卡：白 / 墨面 + 发丝边框，平整无饰。 */
@Composable
fun AOSCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(AOSSizing.cardCorner))
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = AOSSizing.borderWidth,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(AOSSizing.cardCorner),
            )
            .padding(AOSSizing.cardPadding),
        content = content,
    )
}

/** 主视觉横幅：窑蓝实色块 + 白瓷印 + 白字标题。v11 首页第一眼。 */
@Composable
fun AOSBrandHero(
    title: String,
    desc: String?,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(AOSSizing.cardCorner))
            .background(MaterialTheme.colorScheme.primary)
            .padding(AOSSpacing.lg),
        horizontalArrangement = Arrangement.spacedBy(AOSSpacing.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 瓷印：白底窑蓝印，窑蓝块上最亮的一点
        Box(
            modifier = Modifier
                .size(AOSSizing.heroMarkSize)
                .clip(CircleShape)
                .background(Color.White),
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
                text = "KILN · PORCELAIN",
                style = aosOverlineStyle,
                color = Color.White.copy(alpha = 0.75f),
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            desc?.let { descText ->
                Spacer(Modifier.height(AOSSpacing.xs))
                Text(
                    text = descText, style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f),
                    maxLines = 2, overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** 区块眉题：大字距声呐体。 */
@Composable
fun AOSSectionHeader(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title.uppercase(), modifier = modifier.fillMaxWidth(),
        style = aosLegendStyle, color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** 眉题 + 大标题双行。 */
@Composable
fun AOSSectionTitle(
    overline: String,
    title: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(AOSSpacing.xs)) {
        Text(
            text = overline.uppercase(), style = aosOverlineStyle,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth(),
            maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = title, style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
    }
}

/** 数据行。 */
@Composable
fun AOSDataRow(label: String, value: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = AOSSpacing.xs),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label, style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.42f),
            maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.width(AOSSpacing.md))
        Text(
            text = value, style = AOSDataText.standard,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.58f),
            maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun AOSRowDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier,
        thickness = AOSSizing.borderWidth,
        color = MaterialTheme.colorScheme.outlineVariant,
    )
}

/** 指标卡：overline + 等宽数值。数值单行裁尾，不撑爆。 */
@Composable
fun AOSMetricCard(value: String, label: String, modifier: Modifier = Modifier) {
    AOSCard(modifier) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(AOSSpacing.sm)) {
            Text(
                text = label.uppercase(), style = aosOverlineStyle,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value, style = AOSDataText.large,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** 透明层。 */
@Composable
fun AOSSurface(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(AOSSizing.cardCorner))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.5f))
            .border(width = AOSSizing.borderWidth, color = MaterialTheme.colorScheme.outlineVariant, shape = RoundedCornerShape(AOSSizing.cardCorner)),
    ) { content() }
}

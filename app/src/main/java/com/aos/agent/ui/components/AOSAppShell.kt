package com.aos.agent.ui.components

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import com.aos.agent.R
import com.aos.agent.ui.theme.*

/** 导航目的地不变，只换呈现。装配点仍是 MainActivity。 */
private val mastShape = RoundedCornerShape(AOSSizing.mastCorner)
private val mastItemShape = RoundedCornerShape(AOSSizing.mastItemCorner)
enum class AOSDestination(@param:StringRes val label: Int, val icon: Int) {
    Home(R.string.nav_home, R.drawable.ic_nav_home),
    Chat(R.string.action_chat, R.drawable.ic_nav_chat),
    Browser(R.string.nav_browser, R.drawable.ic_nav_browser),
    Terminal(R.string.action_terminal, R.drawable.ic_nav_terminal),
    SystemPanel(R.string.nav_panel, R.drawable.ic_nav_panel),
    Settings(R.string.action_settings, R.drawable.ic_nav_settings),
    Engineer(R.string.nav_engineer, R.drawable.ic_nav_engineer),
}

/**
 * v11 骨架「Kiln Porcelain」：瓷轨 + 瓷面。
 * 左侧是一根瓷轨（日间白、夜间墨），选中项是实心窑蓝药丸；
 * 右侧内容直接铺在瓷釉底上，截图键悬浮右下。
 */
@Composable
fun AOSAppShell(
    destination: AOSDestination,
    driveRestricted: Boolean,
    onNavigate: (AOSDestination) -> Unit,
    onCapture: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    BackHandler(enabled = destination != AOSDestination.Home) { onNavigate(AOSDestination.Home) }
    BoxWithConstraints(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        val mastWidth = if (maxWidth < AOSSizing.paneMinWidth) AOSSizing.railCompactWidth else AOSSizing.railWidth
        Row(
            Modifier.fillMaxSize().padding(AOSSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(AOSSpacing.md),
        ) {
            Mast(
                width = mastWidth,
                destination = destination,
                driveRestricted = driveRestricted,
                onNavigate = onNavigate,
            )
            Box(Modifier.weight(1f).fillMaxHeight()) {
                content()
                if (onCapture != null) {
                    CaptureButton(
                        onClick = onCapture,
                        modifier = Modifier.align(Alignment.BottomEnd).padding(AOSSpacing.md),
                    )
                }
            }
        }
    }
}

@Composable
private fun Mast(
    width: Dp,
    destination: AOSDestination,
    driveRestricted: Boolean,
    onNavigate: (AOSDestination) -> Unit,
) {
    Column(
        modifier = Modifier
            .width(width)
            .fillMaxHeight()
            .clip(mastShape)
            .background(MaterialTheme.colorScheme.primary)
            .padding(vertical = AOSSpacing.md, horizontal = AOSSpacing.sm),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        KilnMark(Modifier.padding(bottom = AOSSpacing.md))
        KilnDivider(Modifier.padding(horizontal = AOSSpacing.sm))
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AOSSpacing.xs),
        ) {
            AOSDestination.entries.filter { it != AOSDestination.Engineer }.forEach { item ->
                MastItem(item, destination, driveRestricted, onNavigate)
            }
        }
        KilnDivider(Modifier.padding(horizontal = AOSSpacing.sm))
        Spacer(Modifier.height(AOSSpacing.xs))
        MastItem(AOSDestination.Engineer, destination, driveRestricted, onNavigate)
    }
}

@Composable
private fun KilnDivider(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(AOSSizing.hairline)
            .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.22f)),
    )
}

/** 窑印（轨上）：白瓷底 + 窑蓝印，钴蓝轨上最亮的一点。 */
@Composable
private fun KilnMark(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(AOSSizing.mastMarkSize)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.onPrimary),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_brand_mark),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(AOSSizing.logoSize * 0.68f),
        )
    }
}

@Composable
private fun MastItem(
    item: AOSDestination,
    selected: AOSDestination,
    restricted: Boolean,
    onNavigate: (AOSDestination) -> Unit,
) {
    val enabled = !restricted || item !in listOf(AOSDestination.Terminal, AOSDestination.Engineer)
    val isSelected = item == selected
    val onRail = MaterialTheme.colorScheme.onPrimary
    val iconTint = when {
        isSelected -> MaterialTheme.colorScheme.primary
        !enabled -> onRail.copy(alpha = 0.35f)
        else -> onRail.copy(alpha = 0.82f)
    }
    Column(
        modifier = Modifier
            .width(AOSSizing.railItem)
            .heightIn(min = AOSSizing.railItemHeight)
            .clip(mastItemShape)
            .background(if (isSelected) onRail else Color.Transparent)
            .clickable(enabled = enabled) { onNavigate(item) }
            .padding(vertical = AOSSpacing.sm, horizontal = AOSSpacing.xxs),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AOSSpacing.xs, Alignment.CenterVertically),
    ) {
        Icon(
            painterResource(item.icon),
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(AOSSizing.iconSize),
        )
        Text(
            stringResource(item.label),
            style = MaterialTheme.typography.labelMedium,
            color = if (isSelected) MaterialTheme.colorScheme.primary else onRail.copy(alpha = 0.8f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun CaptureButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.capture_screen)
    Box(
        modifier = modifier
            .size(AOSSizing.touchTarget)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = AOSSizing.borderWidth,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = CircleShape,
            )
            .clickable(onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_capture),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(AOSSizing.iconSize),
        )
    }
}

/** v11 页眉：窑题 + 大标题 + 副标题，返回是深色圆钮。 */
@Composable
fun AOSPageHeader(
    title: String,
    subtitle: String? = null,
    overline: String? = null,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = AOSSizing.topBarHeight),
        horizontalArrangement = Arrangement.spacedBy(AOSSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBackClick != null) HeaderBackButton(onBackClick)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AOSSpacing.xxs)) {
            if (overline != null) Text(
                overline.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            Text(title, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
            if (subtitle != null) Text(
                subtitle, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2, overflow = TextOverflow.Ellipsis,
            )
        }
        actions()
    }
}

@Composable
private fun HeaderBackButton(onClick: () -> Unit) {
    val label = stringResource(R.string.action_back)
    val chevronColor = MaterialTheme.colorScheme.primary
    Box(
        modifier = Modifier
            .size(AOSSizing.driveTarget)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = AOSSizing.borderWidth,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = CircleShape,
            )
            .clickable(onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(AOSSizing.chevronSize)) {
            val stroke = size.minDimension * 0.12f
            val midY = size.height / 2f
            val c = chevronColor
            drawLine(c, Offset(size.width * 0.62f, size.height * 0.18f), Offset(size.width * 0.30f, midY), stroke)
            drawLine(c, Offset(size.width * 0.30f, midY), Offset(size.width * 0.62f, size.height * 0.82f), stroke)
        }
    }
}

/** 双栏在空间不足或大字体时自然退为纵向。 */
@Composable
fun AOSAdaptivePanes(
    modifier: Modifier = Modifier,
    first: @Composable () -> Unit,
    second: @Composable () -> Unit,
) {
    val fontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
    BoxWithConstraints(modifier) {
        if (maxWidth >= AOSSizing.paneMinWidth && fontScale <= 1.2f) {
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(AOSSpacing.md)) {
                Column(Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(AOSSpacing.md)) { first() }
                Column(Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(AOSSpacing.md)) { second() }
            }
        } else {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(AOSSpacing.md)) {
                first()
                second()
            }
        }
    }
}

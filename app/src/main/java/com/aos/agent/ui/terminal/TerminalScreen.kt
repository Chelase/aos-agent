package com.aos.agent.ui.terminal

import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import com.aos.agent.ui.theme.AOSDataText
import com.aos.agent.ui.components.AOSPageHeader
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aos.agent.R
import com.aos.agent.terminal.TerminalUiState
import com.aos.agent.terminal.TerminalViewModel
import com.aos.agent.ui.components.AOSCard
import com.aos.agent.ui.components.AOSPrimaryButton
import com.aos.agent.ui.components.AOSSecondaryButton
import com.aos.agent.ui.components.AOSStatusBadge
import com.aos.agent.ui.components.AOSStatusTone
import com.aos.agent.ui.theme.AOSSizing
import com.aos.agent.ui.theme.AOSSpacing
import com.aos.agent.ui.theme.AOSTheme

/**
 * 终端页 v12：窗口铬 + 暗画布 + 下置控制排。不再用白面顶栏配大圆角盒。
 * 状态条收进窗口顶（红绿灯 + 标题 + 运行徽），输入区固定为“输入行 + 快捷键排”。
 */
@Composable
fun TerminalScreen(
    viewModel: TerminalViewModel,
    onBackClick: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val frameTick by viewModel.frameTick.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.start() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(AOSSizing.safeZone),
    ) {
        TopBar(
            running = state is TerminalUiState.Running,
            onBackClick = onBackClick,
        )
        Spacer(modifier = Modifier.height(AOSSpacing.lg))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(AOSSizing.cardCorner))
                .background(AOSTheme.terminalBackground)
                .border(
                    width = AOSSizing.borderWidth,
                    color = if (AOSTheme.isDark) MaterialTheme.colorScheme.outline else AOSTheme.borderAccent,
                    shape = RoundedCornerShape(AOSSizing.cardCorner),
                ),
        ) {
            WindowChrome(running = state is TerminalUiState.Running)
            Box(
                Modifier.fillMaxWidth().weight(1f).padding(horizontal = AOSSpacing.lg).padding(bottom = AOSSpacing.md),
            ) {
                val session = (state as? TerminalUiState.Running)?.session
                TerminalCanvas(
                    session = session,
                    frameTick = frameTick,
                    onSizeChanged = viewModel::updateSize,
                )
                when (val current = state) {
                    TerminalUiState.Starting -> CenteredNotice(
                        text = stringResource(R.string.terminal_starting),
                    )
                    is TerminalUiState.Exited -> CenteredNotice(
                        text = stringResource(R.string.terminal_session_exited, current.exitCode),
                        actionText = stringResource(R.string.terminal_restart),
                        onAction = viewModel::restart,
                    )
                    is TerminalUiState.Running -> Unit
                }
            }
        }

        Spacer(modifier = Modifier.height(AOSSpacing.md))
        InputBar(
            enabled = state is TerminalUiState.Running,
            onSend = viewModel::send,
            onControl = viewModel::sendControl,
        )
    }
}

@Composable
private fun TopBar(
    running: Boolean,
    onBackClick: () -> Unit,
) {
    AOSPageHeader(
        title = stringResource(R.string.terminal_title),
        subtitle = stringResource(R.string.terminal_subtitle),
        onBackClick = onBackClick,
    ) {
        AOSStatusBadge(stringResource(if (running) R.string.terminal_status_running else R.string.terminal_status_stopped),
            if (running) AOSStatusTone.SUCCESS else AOSStatusTone.NEUTRAL)
    }
}

/** 窗口顶条：红绿灯 + 标题 + 运行点，替代原来光秃的暗盒顶。 */
@Composable
private fun WindowChrome(running: Boolean) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = AOSSpacing.lg, vertical = AOSSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AOSSpacing.sm),
    ) {
        listOf(Color(0xFFFF5F57), Color(0xFFFEBC2E), Color(0xFF28C840)).forEach { dot ->
            Box(Modifier.size(AOSSpacing.md).clip(CircleShape).background(dot.copy(alpha = 0.9f)))
        }
        Spacer(Modifier.size(AOSSpacing.sm))
        Text(
            stringResource(R.string.terminal_title),
            style = MaterialTheme.typography.bodySmall,
            color = AOSTheme.terminalForeground.copy(alpha = 0.75f),
            modifier = Modifier.weight(1f),
        )
        Box(Modifier.size(AOSSpacing.sm).clip(CircleShape).background(
            if (running) Color(0xFF28C840) else Color(0xFF8A9AB5),
        ))
    }
}

@Composable
private fun CenteredNotice(
    text: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        AOSCard(modifier = Modifier.fillMaxWidth(0.6f)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
                if (actionText != null && onAction != null) {
                    Spacer(modifier = Modifier.height(AOSSpacing.md))
                    AOSPrimaryButton(text = actionText, onClick = onAction)
                }
            }
        }
    }
}

/** 输入区 v12：输入行置顶全宽，快捷键排垫底。不再按宽度折叠。 */
@Composable
private fun InputBar(
    enabled: Boolean,
    onSend: (String) -> Unit,
    onControl: (Byte) -> Unit,
) {
    var input by remember { mutableStateOf("") }

    val submit: () -> Unit = {
        if (input.isNotBlank()) {
            onSend(input.replace("\n", "\r") + "\r")
            input = ""
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(AOSSpacing.sm)) {
        OutlinedTextField(
            value = input, onValueChange = { input = it },
            modifier = Modifier.fillMaxWidth().heightIn(min = AOSSizing.fieldHeight),
            enabled = enabled, singleLine = true,
            shape = RoundedCornerShape(AOSSizing.cardCorner),
            textStyle = AOSDataText.standard,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            ),
            placeholder = { Text(stringResource(R.string.terminal_input_hint), style = MaterialTheme.typography.bodySmall) },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { if (enabled) submit() }),
        )
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AOSSpacing.sm),
        ) {
            AOSSecondaryButton(stringResource(R.string.terminal_key_tab), { onControl(0x09) }, enabled = enabled, modifier = Modifier.weight(1f))
            AOSSecondaryButton(stringResource(R.string.terminal_key_ctrl_c), { onControl(0x03) }, enabled = enabled, modifier = Modifier.weight(1f))
            AOSSecondaryButton(stringResource(R.string.terminal_key_esc), { onControl(0x1B) }, enabled = enabled, modifier = Modifier.weight(1f))
            AOSPrimaryButton(stringResource(R.string.terminal_send), submit, enabled = enabled && input.isNotBlank(), modifier = Modifier.weight(1f))
        }
    }
}

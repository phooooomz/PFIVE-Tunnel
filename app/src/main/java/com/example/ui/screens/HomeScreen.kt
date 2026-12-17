package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selectableGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.TunnelUiState
import com.example.ui.components.PowerLineIcon
import com.example.ui.components.ServerRadioRow
import com.example.ui.components.TunnelCard
import com.example.ui.components.TunnelDivider
import com.example.ui.components.UnderlinedTextButton
import com.example.ui.components.focusVisibleOutline
import com.example.ui.theme.LocalReduceMotion
import com.example.ui.theme.LocalTunnelColors

@Composable
fun HomeScreen(
    uiState: TunnelUiState,
    bottomInsetPadding: Dp,
    onToggleConnection: () -> Unit,
    onCycleMode: () -> Unit,
    onSelectServer: (String) -> Unit,
    onTestAllPings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalTunnelColors.current
    val reduceMotion = LocalReduceMotion.current

    val ringSpread by animateDpAsState(
        targetValue = if (uiState.isConnected) 12.dp else 0.dp,
        animationSpec = if (reduceMotion) snap() else tween(durationMillis = 300),
        label = "powerHalo",
    )
    val powerBorderColor by animateColorAsState(
        targetValue = if (uiState.isConnected) colors.ok else colors.line,
        animationSpec = if (reduceMotion) snap() else tween(durationMillis = 200),
        label = "powerBorder",
    )
    val powerIconColor by animateColorAsState(
        targetValue = if (uiState.isConnected) colors.ok else colors.text,
        animationSpec = if (reduceMotion) snap() else tween(durationMillis = 200),
        label = "powerIcon",
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 12.dp,
            bottom = bottomInsetPadding,
        ),
    ) {
        // Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Pfive Tunnel",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.text,
                )
                Surface(
                    onClick = onCycleMode,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .focusVisibleOutline(RoundedCornerShape(999.dp))
                        .testTag("mode_chip")
                        .semantics {
                            contentDescription = "โหมดการเลือกเซิร์ฟเวอร์ ตอนนี้เป็น ${uiState.selectionMode.label}"
                        },
                    shape = RoundedCornerShape(999.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.line),
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = uiState.selectionMode.label,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Normal),
                            color = colors.muted,
                        )
                    }
                }
            }
        }

        // Hero Power Button
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp, bottom = 28.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val powerLabel = if (uiState.isConnected) {
                    "การเชื่อมต่อ เปิดอยู่ แตะเพื่อปิด"
                } else {
                    "การเชื่อมต่อ ปิดอยู่ แตะเพื่อเชื่อมต่อ"
                }

                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .clip(CircleShape)
                        .background(
                            if (uiState.isConnected) colors.ok.copy(alpha = 0.10f) else Color.Transparent,
                        )
                        .padding(ringSpread),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        modifier = Modifier
                            .size(176.dp)
                            .clip(CircleShape)
                            .focusVisibleOutline(CircleShape)
                            .clickable(
                                role = Role.Button,
                                onClick = onToggleConnection,
                            )
                            .testTag("power_button")
                            .semantics {
                                contentDescription = powerLabel
                                stateDescription = if (uiState.isConnected) "เปิดอยู่" else "ปิดอยู่"
                            },
                        shape = CircleShape,
                        color = colors.surface,
                        border = BorderStroke(
                            width = if (uiState.isConnected) 1.5.dp else 1.dp,
                            color = powerBorderColor,
                        ),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            PowerLineIcon(
                                color = powerIconColor,
                                modifier = Modifier.size(48.dp),
                                strokeWidth = 2.2.dp,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (uiState.isConnected) "เชื่อมต่อแล้ว" else "ยังไม่ได้เชื่อมต่อ",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.text,
                    modifier = Modifier.testTag("connection_state_text"),
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = if (uiState.isConnected) {
                        "${uiState.formattedTimer} · ${uiState.selectedServer.name}"
                    } else {
                        "แตะเพื่อเชื่อมต่อ"
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFeatureSettings = "tnum",
                    ),
                    color = colors.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("connection_meta_text"),
                )
            }
        }

        // 3-Column Stats Card
        item {
            TunnelCard(
                modifier = Modifier
                    .padding(bottom = 24.dp)
                    .semantics { contentDescription = "สถิติการใช้งาน" },
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                ) {
                    StatCell(
                        label = "ดาวน์โหลด",
                        value = uiState.formattedDownload,
                        modifier = Modifier.weight(1f),
                    )
                    VerticalDivider(
                        modifier = Modifier.fillMaxHeight(),
                        thickness = 1.dp,
                        color = colors.line,
                    )
                    StatCell(
                        label = "อัปโหลด",
                        value = uiState.formattedUpload,
                        modifier = Modifier.weight(1f),
                    )
                    VerticalDivider(
                        modifier = Modifier.fillMaxHeight(),
                        thickness = 1.dp,
                        color = colors.line,
                    )
                    StatCell(
                        label = "ปิงเฉลี่ย",
                        value = uiState.formattedAvgPing,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Section Header: Servers + Test All
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, end = 0.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "เซิร์ฟเวอร์",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Normal),
                        color = colors.muted,
                    )
                    Text(
                        text = "วัดการเชื่อมต่อ TCP ไปยัง host:port",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted,
                    )
                }
                UnderlinedTextButton(
                    text = if (uiState.isTestingPing) "กำลังทดสอบ…" else "ทดสอบทั้งหมด",
                    onClick = onTestAllPings,
                    testTag = "home_test_all_button",
                )
            }
        }

        // Quick Server Radio List Card
        item {
            TunnelCard(
                modifier = Modifier.semantics { selectableGroup() },
            ) {
                uiState.homeServers.forEachIndexed { index, server ->
                    ServerRadioRow(
                        server = server,
                        selected = server.id == uiState.selectedServerId,
                        onSelect = { onSelectServer(server.id) },
                        showFullSubtitle = false,
                    )
                    if (index < uiState.homeServers.lastIndex) {
                        TunnelDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalTunnelColors.current
    Column(
        modifier = modifier.padding(horizontal = 12.dp, vertical = 14.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = colors.muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 17.sp,
                fontWeight = FontWeight.Medium,
                fontFeatureSettings = "tnum",
            ),
            color = colors.text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

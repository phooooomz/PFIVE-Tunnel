package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DnsPreset
import com.example.data.TunnelSettings
import com.example.ui.TunnelUiState
import com.example.ui.components.ChevronRightLineIcon
import com.example.ui.components.CircularBackButton
import com.example.ui.components.TunnelCard
import com.example.ui.components.TunnelDivider
import com.example.ui.components.TunnelSegmentedControl
import com.example.ui.components.TunnelSwitch
import com.example.ui.components.focusVisibleOutline
import com.example.ui.theme.LocalTunnelColors
import com.example.ui.theme.ThemePreference

@Composable
fun SettingsScreen(
    uiState: TunnelUiState,
    bottomInsetPadding: Dp,
    onBack: () -> Unit,
    onUpdateSettings: ((TunnelSettings) -> TunnelSettings) -> Unit,
    onThemeChange: (ThemePreference) -> Unit,
    onDnsChange: (DnsPreset) -> Unit,
    onResetDefaults: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalTunnelColors.current
    val settings = uiState.settings
    var showDnsDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }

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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CircularBackButton(onClick = onBack)
                Text(
                    text = "ตั้งค่า",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.text,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Section: Connection
        item {
            SectionLabel("การเชื่อมต่อ")
            TunnelCard {
                SettingSwitchRow(
                    badge = "AC",
                    title = "เชื่อมต่ออัตโนมัติ",
                    subtitle = "เริ่มเชื่อมต่อทันทีเมื่อเปิดแอป",
                    checked = settings.autoConnect,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(autoConnect = enabled) }
                    },
                    testTag = "setting_auto_connect",
                )
                TunnelDivider()
                SettingSwitchRow(
                    badge = "TN",
                    title = "โหมด TUN (VPN)",
                    subtitle = "ยังไม่มีผล · รอเชื่อมต่อ VpnService และ sing-box",
                    checked = settings.tunMode,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(tunMode = enabled) }
                    },
                    testTag = "setting_tun_mode",
                )
                TunnelDivider()
                SettingSwitchRow(
                    badge = "LN",
                    title = "ยกเว้นเครือข่ายภายใน",
                    subtitle = "ยังไม่มีผล · รอเชื่อมต่อ sing-box",
                    checked = settings.bypassLan,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(bypassLan = enabled) }
                    },
                    testTag = "setting_bypass_lan",
                )
            }
        }

        // Section: Network & DNS
        item {
            SectionLabel("เครือข่ายและ DNS")
            TunnelCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .focusVisibleOutline(RoundedCornerShape(0.dp))
                        .clickable(
                            role = Role.Button,
                            onClick = { showDnsDialog = true },
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .testTag("setting_dns_row"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    SettingBadge("NS")
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "เซิร์ฟเวอร์ DNS",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = colors.text,
                        )
                        Text(
                            text = "${settings.dnsPreset.label} · ${settings.dnsPreset.address} (ยังไม่มีผล)",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted,
                        )
                    }
                    ChevronRightLineIcon(
                        color = colors.muted,
                        modifier = Modifier.size(18.dp),
                    )
                }
                TunnelDivider()
                SettingSwitchRow(
                    badge = "V6",
                    title = "รองรับ IPv6",
                    subtitle = "ยังไม่มีผล · รอเชื่อมต่อ sing-box",
                    checked = settings.ipv6Enabled,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(ipv6Enabled = enabled) }
                    },
                    testTag = "setting_ipv6",
                )
                TunnelDivider()
                SettingSwitchRow(
                    badge = "MX",
                    title = "รวมการเชื่อมต่อ (Mux)",
                    subtitle = "ยังไม่มีผล · รอเชื่อมต่อ sing-box",
                    checked = settings.muxEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(muxEnabled = enabled) }
                    },
                    testTag = "setting_mux",
                )
            }
        }

        // Section: Appearance & Accessibility
        item {
            SectionLabel("หน้าตาและการเข้าถึง")
            TunnelSegmentedControl(
                options = listOf(
                    ThemePreference.SYSTEM to "ตามระบบ",
                    ThemePreference.LIGHT to "สว่าง",
                    ThemePreference.DARK to "มืด",
                ),
                selected = settings.themePreference,
                onSelect = onThemeChange,
                groupDescription = "เลือกธีมสี",
                modifier = Modifier.padding(bottom = 12.dp),
            )
            TunnelCard {
                SettingSwitchRow(
                    badge = "RM",
                    title = "ลดการเคลื่อนไหว",
                    subtitle = "ปิดแอนิเมชันและเอฟเฟกต์วงแหวน",
                    checked = settings.reduceMotion,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(reduceMotion = enabled) }
                    },
                    testTag = "setting_reduce_motion",
                )
            }
        }

        // Section: About & Reset
        item {
            SectionLabel("เกี่ยวกับ")
            TunnelCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    SettingBadge("CR")
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "แกนประมวลผล",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = colors.text,
                        )
                        Text(
                            text = "sing-box core · 1.11.4",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted,
                        )
                    }
                    Text(
                        text = "พร้อมใช้งาน",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = colors.ok,
                    )
                }
                TunnelDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .focusVisibleOutline(RoundedCornerShape(0.dp))
                        .clickable(
                            role = Role.Button,
                            onClick = { showResetDialog = true },
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .testTag("setting_reset_row"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    SettingBadge("RS")
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "รีเซ็ตการตั้งค่าทั้งหมด",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = colors.text,
                        )
                        Text(
                            text = "คืนค่าเซิร์ฟเวอร์ กฎ และธีมเป็นค่าเริ่มต้น",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showDnsDialog) {
        DnsPickerDialog(
            current = settings.dnsPreset,
            onDismiss = { showDnsDialog = false },
            onSelect = { preset ->
                onDnsChange(preset)
                showDnsDialog = false
            },
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = colors.surface,
            titleContentColor = colors.text,
            textContentColor = colors.text,
            shape = RoundedCornerShape(18.dp),
            title = {
                Text(
                    text = "รีเซ็ตการตั้งค่าทั้งหมด",
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            text = {
                Text(
                    text = "เซิร์ฟเวอร์ที่เพิ่มเอง กฎกำหนดเอง และการตั้งค่าทั้งหมดจะถูกคืนค่าเริ่มต้น",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.muted,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetDefaults()
                        showResetDialog = false
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text("ยืนยันรีเซ็ต", color = colors.text)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text("ยกเลิก", color = colors.muted)
                }
            },
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    val colors = LocalTunnelColors.current
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Normal),
        color = colors.muted,
        modifier = Modifier.padding(start = 4.dp, top = 18.dp, bottom = 10.dp),
    )
}

@Composable
private fun SettingBadge(text: String) {
    val colors = LocalTunnelColors.current
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(colors.bg),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
            ),
            color = colors.text,
        )
    }
}

@Composable
private fun SettingSwitchRow(
    badge: String,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    val colors = LocalTunnelColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SettingBadge(badge)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = colors.text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        TunnelSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            contentDescriptionText = title,
            testTag = testTag,
        )
    }
}

@Composable
private fun DnsPickerDialog(
    current: DnsPreset,
    onDismiss: () -> Unit,
    onSelect: (DnsPreset) -> Unit,
) {
    val colors = LocalTunnelColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        titleContentColor = colors.text,
        textContentColor = colors.text,
        shape = RoundedCornerShape(18.dp),
        title = {
            Text(
                text = "เลือกเซิร์ฟเวอร์ DNS",
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            TunnelCard {
                DnsPreset.entries.forEachIndexed { index, preset ->
                    val isSelected = preset == current
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .clickable(role = Role.RadioButton) { onSelect(preset) }
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .semantics { selected = isSelected },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                color = colors.text,
                            )
                            Text(
                                text = preset.address,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.muted,
                            )
                        }
                        if (isSelected) {
                            Text(
                                text = "เลือกอยู่",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = colors.ok,
                            )
                        }
                    }
                    if (index < DnsPreset.entries.lastIndex) {
                        TunnelDivider()
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text("ปิด", color = colors.text)
            }
        },
    )
}

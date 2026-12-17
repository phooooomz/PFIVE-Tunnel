package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selectableGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.ServerFilter
import com.example.ui.TunnelUiState
import com.example.ui.components.CircularBackButton
import com.example.ui.components.CloseLineIcon
import com.example.ui.components.SearchLineIcon
import com.example.ui.components.ServerRadioRow
import com.example.ui.components.TunnelCard
import com.example.ui.components.TunnelDivider
import com.example.ui.components.TunnelSegmentedControl
import com.example.ui.components.UnderlinedTextButton
import com.example.ui.components.focusVisibleOutline
import com.example.ui.theme.LocalTunnelColors

@Composable
fun ServersScreen(
    uiState: TunnelUiState,
    bottomInsetPadding: Dp,
    onBack: () -> Unit,
    onSearchChange: (String) -> Unit,
    onFilterChange: (ServerFilter) -> Unit,
    onSelectServer: (String) -> Unit,
    onTestAllPings: () -> Unit,
    onAddServer: (code: String, name: String, protocol: String, host: String, portText: String) -> String?,
    onDeleteServer: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalTunnelColors.current
    var showAddDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 12.dp,
            bottom = bottomInsetPadding,
        ),
    ) {
        // Header: Back + Title + Add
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
                    text = "เซิร์ฟเวอร์",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.text,
                    modifier = Modifier.weight(1f),
                )
                UnderlinedTextButton(
                    text = "+ เพิ่ม",
                    onClick = { showAddDialog = true },
                    testTag = "add_server_button",
                )
            }
        }

        // Search Bar
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 12.dp)
                    .heightIn(min = 48.dp)
                    .focusVisibleOutline(RoundedCornerShape(14.dp)),
                shape = RoundedCornerShape(14.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.line),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SearchLineIcon(
                        color = colors.muted,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (uiState.searchQuery.isEmpty()) {
                            Text(
                                text = "ค้นหาเซิร์ฟเวอร์",
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.muted,
                            )
                        }
                        BasicTextField(
                            value = uiState.searchQuery,
                            onValueChange = onSearchChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.text),
                            cursorBrush = SolidColor(colors.accent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                                .testTag("server_search_input")
                                .semantics { contentDescription = "ค้นหาเซิร์ฟเวอร์" },
                        )
                    }
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchChange("") },
                            modifier = Modifier.testTag("clear_search_button"),
                        ) {
                            CloseLineIcon(
                                color = colors.muted,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }

        // Segmented Filter: All / Fast / Reality
        item {
            TunnelSegmentedControl(
                options = listOf(
                    ServerFilter.ALL to ServerFilter.ALL.label,
                    ServerFilter.FAST to ServerFilter.FAST.label,
                    ServerFilter.REALITY to ServerFilter.REALITY.label,
                ),
                selected = uiState.serverFilter,
                onSelect = onFilterChange,
                groupDescription = "กรองตามโปรโตคอล",
                modifier = Modifier.padding(bottom = 12.dp),
            )
        }

        // Section Head: Count + Test All
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, end = 0.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "ทั้งหมด ${uiState.filteredServers.size} รายการ",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Normal),
                    color = colors.muted,
                    modifier = Modifier.testTag("server_count_text"),
                )
                UnderlinedTextButton(
                    text = if (uiState.isTestingPing) "กำลังทดสอบ…" else "ทดสอบทั้งหมด",
                    onClick = onTestAllPings,
                    testTag = "servers_test_all_button",
                )
            }
        }

        // Server Radio List Card
        item {
            val filtered = uiState.filteredServers
            if (filtered.isEmpty()) {
                TunnelCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        SearchLineIcon(
                            color = colors.muted,
                            modifier = Modifier.size(28.dp),
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "ไม่พบเซิร์ฟเวอร์ที่ตรงกัน",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = colors.text,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "ลองเปลี่ยนคำค้นหาหรือตัวกรอง",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.muted,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        UnderlinedTextButton(
                            text = "ล้างตัวกรอง",
                            onClick = {
                                onSearchChange("")
                                onFilterChange(ServerFilter.ALL)
                            },
                            testTag = "clear_filter_button",
                        )
                    }
                }
            } else {
                TunnelCard(
                    modifier = Modifier.semantics { selectableGroup() },
                ) {
                    filtered.forEachIndexed { index, server ->
                        ServerRadioRow(
                            server = server,
                            selected = server.id == uiState.selectedServerId,
                            onSelect = { onSelectServer(server.id) },
                            showFullSubtitle = true,
                            onDelete = if (server.isCustom) {
                                { onDeleteServer(server.id) }
                            } else {
                                null
                            },
                        )
                        if (index < filtered.lastIndex) {
                            TunnelDivider()
                        }
                    }
                }
            }
        }

        // Helper Note
        item {
            Text(
                text = "แตะเพื่อเลือกเซิร์ฟเวอร์ การทดสอบเป็นการวัดการเชื่อมต่อ TCP ไปยัง host:port",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.muted,
                modifier = Modifier
                    .padding(horizontal = 4.dp, vertical = 14.dp)
                    .testTag("servers_helper_note"),
            )
        }
    }

    if (showAddDialog) {
        AddServerDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { code, name, protocol, host, portText ->
                val error = onAddServer(code, name, protocol, host, portText)
                if (error == null) {
                    showAddDialog = false
                }
                error
            },
        )
    }
}

@Composable
private fun AddServerDialog(
    onDismiss: () -> Unit,
    onConfirm: (code: String, name: String, protocol: String, host: String, portText: String) -> String?,
) {
    val colors = LocalTunnelColors.current
    var code by remember { mutableStateOf("TH") }
    var name by remember { mutableStateOf("") }
    var host by remember { mutableStateOf("") }
    var portText by remember { mutableStateOf("443") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val protocols = remember {
        listOf("VLESS · Reality", "Hysteria2", "Trojan", "Shadowsocks")
    }
    var selectedProtocol by remember { mutableStateOf(protocols.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        titleContentColor = colors.text,
        textContentColor = colors.text,
        shape = RoundedCornerShape(18.dp),
        title = {
            Text(
                text = "เพิ่มเซิร์ฟเวอร์",
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = code,
                        onValueChange = { if (it.length <= 3) code = it.uppercase() },
                        label = { Text("รหัส") },
                        singleLine = true,
                        modifier = Modifier.width(88.dp),
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            errorMessage = null
                        },
                        label = { Text("ชื่อเซิร์ฟเวอร์") },
                        placeholder = { Text("Bangkok 01") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("add_server_name_input"),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = host,
                        onValueChange = {
                            host = it
                            errorMessage = null
                        },
                        label = { Text("โฮสต์ / IP") },
                        placeholder = { Text("1.1.1.1") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("add_server_host_input"),
                    )
                    OutlinedTextField(
                        value = portText,
                        onValueChange = {
                            portText = it.filter(Char::isDigit).take(5)
                            errorMessage = null
                        },
                        label = { Text("พอร์ต") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .width(96.dp)
                            .testTag("add_server_port_input"),
                    )
                }
                if (errorMessage != null) {
                    Text(
                        text = errorMessage ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.testTag("add_server_error_text"),
                    )
                }
                Text(
                    text = "โปรโตคอล",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    protocols.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            pair.forEach { proto ->
                                val isSelected = proto == selectedProtocol
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSelected) colors.accent else colors.bg)
                                        .clickable(role = Role.RadioButton) { selectedProtocol = proto }
                                        .padding(horizontal = 10.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = proto,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                                        ),
                                        color = if (isSelected) colors.onAccent else colors.text,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    errorMessage = onConfirm(code, name, selectedProtocol, host, portText)
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("save_server_button"),
            ) {
                Text("บันทึก", color = colors.ok)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text("ยกเลิก", color = colors.muted)
            }
        },
    )
}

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.RoutingMode
import com.example.data.RuleAction
import com.example.data.TunnelRule
import com.example.ui.TunnelUiState
import com.example.ui.components.CircularBackButton
import com.example.ui.components.CloseLineIcon
import com.example.ui.components.TunnelCard
import com.example.ui.components.TunnelDivider
import com.example.ui.components.TunnelSegmentedControl
import com.example.ui.components.TunnelSwitch
import com.example.ui.components.UnderlinedTextButton
import com.example.ui.components.focusVisibleOutline
import com.example.ui.theme.LocalTunnelColors

@Composable
fun RulesScreen(
    uiState: TunnelUiState,
    bottomInsetPadding: Dp,
    onBack: () -> Unit,
    onRoutingModeChange: (RoutingMode) -> Unit,
    onToggleRule: (String) -> Unit,
    onAddCustomRule: (pattern: String, action: RuleAction) -> String?,
    onDeleteRule: (String) -> Unit,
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
        // Header: Back + Title + Add Rule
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
                    text = "กฎการเชื่อมต่อ",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.text,
                    modifier = Modifier.weight(1f),
                )
                UnderlinedTextButton(
                    text = "+ เพิ่มกฎ",
                    onClick = { showAddDialog = true },
                    testTag = "add_rule_button",
                )
            }
        }

        // 3-Segment Routing Mode: Direct / Rule / All
        item {
            Spacer(modifier = Modifier.height(8.dp))
            TunnelSegmentedControl(
                options = listOf(
                    RoutingMode.DIRECT to RoutingMode.DIRECT.label,
                    RoutingMode.RULE to RoutingMode.RULE.label,
                    RoutingMode.GLOBAL to RoutingMode.GLOBAL.label,
                ),
                selected = uiState.routingMode,
                onSelect = onRoutingModeChange,
                groupDescription = "โหมดการทำงาน",
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = uiState.routingMode.description,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.muted,
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .testTag("routing_mode_desc"),
            )
        }

        // Active Rules Section Head
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, end = 4.dp, top = 20.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "กฎที่ใช้งาน",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Normal),
                    color = colors.muted,
                )
                Text(
                    text = "${uiState.builtInRules.size} รายการ",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Normal),
                    color = colors.muted,
                )
            }
        }

        // Built-in Rules Card
        item {
            TunnelCard {
                uiState.builtInRules.forEachIndexed { index, rule ->
                    RuleRow(
                        rule = rule,
                        onToggle = { onToggleRule(rule.id) },
                    )
                    if (index < uiState.builtInRules.lastIndex) {
                        TunnelDivider()
                    }
                }
            }
        }

        // Custom Rules Section Head
        item {
            Text(
                text = "กฎที่กำหนดเอง",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Normal),
                color = colors.muted,
                modifier = Modifier.padding(start = 4.dp, top = 20.dp, bottom = 10.dp),
            )
        }

        // Custom Rules Card + Add Domain/IP Row
        item {
            TunnelCard {
                uiState.customRules.forEach { rule ->
                    RuleRow(
                        rule = rule,
                        onToggle = { onToggleRule(rule.id) },
                        onDelete = { onDeleteRule(rule.id) },
                    )
                    TunnelDivider()
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .focusVisibleOutline(RoundedCornerShape(0.dp))
                        .clickable(
                            role = Role.Button,
                            onClick = { showAddDialog = true },
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .testTag("add_custom_domain_row"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.bg),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "+",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.text,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "เพิ่มโดเมนหรือ IP",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = colors.text,
                        )
                        Text(
                            text = "เช่น example.com หรือ 10.0.0.0/8",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted,
                        )
                    }
                }
            }
        }

        // Footer Note
        item {
            Text(
                text = "กฎจะถูกจัดลำดับจากบนลงล่าง กฎที่อยู่ด้านบนมีความสำคัญกว่า",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.muted,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 14.dp),
            )
        }
    }

    if (showAddDialog) {
        AddRuleDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { pattern, action ->
                val error = onAddCustomRule(pattern, action)
                if (error == null) {
                    showAddDialog = false
                }
                error
            },
        )
    }
}

@Composable
private fun RuleRow(
    rule: TunnelRule,
    onToggle: () -> Unit,
    onDelete: (() -> Unit)? = null,
) {
    val colors = LocalTunnelColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.bg),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = rule.badge,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                ),
                color = colors.text,
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = rule.title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = colors.text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = rule.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Surface(
            shape = RoundedCornerShape(999.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.line),
        ) {
            Text(
                text = rule.action.label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.muted,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
        }

        if (onDelete != null) {
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_rule_${rule.id}"),
            ) {
                CloseLineIcon(
                    color = colors.muted,
                    modifier = Modifier.size(16.dp),
                )
            }
        }

        TunnelSwitch(
            checked = rule.enabled,
            onCheckedChange = { onToggle() },
            contentDescriptionText = "เปิดกฎ${rule.title}",
            testTag = "rule_switch_${rule.id}",
        )
    }
}

@Composable
private fun AddRuleDialog(
    onDismiss: () -> Unit,
    onConfirm: (pattern: String, action: RuleAction) -> String?,
) {
    val colors = LocalTunnelColors.current
    var pattern by remember { mutableStateOf("") }
    var action by remember { mutableStateOf(RuleAction.PROXY) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        titleContentColor = colors.text,
        textContentColor = colors.text,
        shape = RoundedCornerShape(18.dp),
        title = {
            Text(
                text = "เพิ่มกฎกำหนดเอง",
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = pattern,
                    onValueChange = {
                        pattern = it
                        errorMessage = null
                    },
                    label = { Text("โดเมน หรือ CIDR IP") },
                    placeholder = { Text("example.com หรือ 10.0.0.0/8") },
                    isError = errorMessage != null,
                    supportingText = if (errorMessage != null) {
                        {
                            Text(
                                text = errorMessage ?: "",
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.testTag("add_rule_error_text"),
                            )
                        }
                    } else null,
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_rule_pattern_input"),
                )
                Text(
                    text = "การจัดการเส้นทาง",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                )
                TunnelSegmentedControl(
                    options = listOf(
                        RuleAction.DIRECT to RuleAction.DIRECT.label,
                        RuleAction.PROXY to RuleAction.PROXY.label,
                        RuleAction.BLOCK to RuleAction.BLOCK.label,
                    ),
                    selected = action,
                    onSelect = { action = it },
                    groupDescription = "เลือกการจัดการเส้นทาง",
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { errorMessage = onConfirm(pattern, action) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_add_rule_button"),
            ) {
                Text("เพิ่มกฎ", color = colors.ok)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("cancel_add_rule_button"),
            ) {
                Text("ยกเลิก", color = colors.muted)
            }
        },
    )
}

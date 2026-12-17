package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ServerNode
import com.example.data.TunnelDestination
import com.example.ui.theme.LocalReduceMotion
import com.example.ui.theme.LocalTunnelColors

fun Modifier.focusVisibleOutline(
    shape: Shape = RoundedCornerShape(12.dp),
): Modifier = composed {
    val colors = LocalTunnelColors.current
    var isFocused by remember { mutableStateOf(false) }
    this
        .onFocusChanged { isFocused = it.isFocused }
        .then(
            if (isFocused) {
                Modifier.border(width = 2.dp, color = colors.focus, shape = shape)
            } else {
                Modifier
            },
        )
}

@Composable
fun TunnelCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = LocalTunnelColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.line),
    ) {
        Column(content = content)
    }
}

@Composable
fun CircularBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalTunnelColors.current
    Surface(
        onClick = onClick,
        modifier = modifier
            .size(48.dp)
            .focusVisibleOutline(CircleShape)
            .testTag("back_button")
            .semantics { contentDescription = "กลับ" },
        shape = CircleShape,
        color = colors.surface,
        border = BorderStroke(1.dp, colors.line),
    ) {
        Box(contentAlignment = Alignment.Center) {
            BackArrowLineIcon(
                color = colors.text,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
fun UnderlinedTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "text_button",
) {
    val colors = LocalTunnelColors.current
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .focusVisibleOutline(RoundedCornerShape(12.dp))
            .clickable(
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 8.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Normal,
                textDecoration = TextDecoration.Underline,
            ),
            color = colors.text,
        )
    }
}

@Composable
fun <T> TunnelSegmentedControl(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    groupDescription: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalTunnelColors.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = groupDescription },
        shape = RoundedCornerShape(14.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.line),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            options.forEach { (item, label) ->
                val isSelected = item == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) colors.accent else Color.Transparent)
                        .focusVisibleOutline(RoundedCornerShape(10.dp))
                        .clickable(
                            role = Role.RadioButton,
                            onClick = { onSelect(item) },
                        )
                        .semantics {
                            this.selected = isSelected
                            stateDescription = if (isSelected) "เลือกอยู่" else "ไม่ได้เลือก"
                        }
                        .testTag("segment_$label"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                        ),
                        color = if (isSelected) colors.onAccent else colors.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun TunnelSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    contentDescriptionText: String,
    modifier: Modifier = Modifier,
    testTag: String = "tunnel_switch",
) {
    val colors = LocalTunnelColors.current
    val reduceMotion = LocalReduceMotion.current
    val trackColor by animateColorAsState(
        targetValue = if (checked) colors.ok else colors.line,
        animationSpec = if (reduceMotion) snap() else tween(durationMillis = 200),
        label = "switchTrack",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 20.dp else 0.dp,
        animationSpec = if (reduceMotion) snap() else tween(durationMillis = 200),
        label = "switchThumb",
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(width = 52.dp, height = 32.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(trackColor)
            .focusVisibleOutline(RoundedCornerShape(999.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, radius = 26.dp),
                role = Role.Switch,
                onClick = { onCheckedChange(!checked) },
            )
            .padding(4.dp)
            .testTag(testTag)
            .semantics {
                role = Role.Switch
                contentDescription = contentDescriptionText
                stateDescription = if (checked) "เปิดอยู่" else "ปิดอยู่"
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(24.dp)
                .shadow(elevation = 2.dp, shape = CircleShape)
                .clip(CircleShape)
                .background(colors.surface),
        )
    }
}

@Composable
fun ServerRadioRow(
    server: ServerNode,
    selected: Boolean,
    onSelect: () -> Unit,
    showFullSubtitle: Boolean,
    modifier: Modifier = Modifier,
    onDelete: (() -> Unit)? = null,
) {
    val colors = LocalTunnelColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .focusVisibleOutline(RoundedCornerShape(0.dp))
            .clickable(
                role = Role.RadioButton,
                onClick = onSelect,
            )
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("server_row_${server.id}")
            .semantics(mergeDescendants = true) {
                role = Role.RadioButton
                this.selected = selected
                stateDescription = if (selected) "เลือกอยู่" else "ไม่ได้เลือก"
            },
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
                text = server.code,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                ),
                color = colors.text,
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = server.name,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = colors.text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = if (showFullSubtitle) server.fullSubtitle else server.protocol,
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Text(
            text = server.pingLabel,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (server.isGoodPing) FontWeight.Medium else FontWeight.Normal,
                fontFeatureSettings = "tnum",
            ),
            color = if (server.isGoodPing) colors.ok else colors.muted,
        )

        if (onDelete != null) {
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_server_${server.id}"),
            ) {
                CloseLineIcon(
                    color = colors.muted,
                    modifier = Modifier.size(16.dp),
                )
            }
        }

        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .border(
                    width = if (selected) 6.dp else 1.5.dp,
                    color = if (selected) colors.accent else colors.muted,
                    shape = CircleShape,
                ),
        )
    }
}

@Composable
fun FloatingPillNavBar(
    currentTab: TunnelDestination,
    onSelectTab: (TunnelDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalTunnelColors.current
    val items = remember {
        listOf(
            TunnelDestination.HOME to "หน้าหลัก",
            TunnelDestination.SERVERS to "เซิร์ฟเวอร์",
            TunnelDestination.RULES to "กฎ",
            TunnelDestination.SETTINGS to "ตั้งค่า",
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 10.dp,
                    shape = RoundedCornerShape(24.dp),
                    ambientColor = Color.Black.copy(alpha = 0.08f),
                    spotColor = Color.Black.copy(alpha = 0.08f),
                ),
            shape = RoundedCornerShape(24.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.line),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items.forEach { (destination, label) ->
                    val isCurrent = destination == currentTab
                    val itemColor = if (isCurrent) colors.onAccent else colors.muted
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 56.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (isCurrent) colors.accent else Color.Transparent)
                            .focusVisibleOutline(RoundedCornerShape(18.dp))
                            .clickable(
                                role = Role.Tab,
                                onClick = { onSelectTab(destination) },
                            )
                            .padding(vertical = 8.dp)
                            .testTag("nav_${destination.route}")
                            .semantics {
                                selected = isCurrent
                                contentDescription = label
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        when (destination) {
                            TunnelDestination.HOME -> HomeLineIcon(
                                color = itemColor,
                                modifier = Modifier.size(22.dp),
                            )
                            TunnelDestination.SERVERS -> ServersLineIcon(
                                color = itemColor,
                                modifier = Modifier.size(22.dp),
                            )
                            TunnelDestination.RULES -> RulesLineIcon(
                                color = itemColor,
                                modifier = Modifier.size(22.dp),
                            )
                            TunnelDestination.SETTINGS -> SettingsLineIcon(
                                color = itemColor,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isCurrent) FontWeight.Medium else FontWeight.Normal,
                            ),
                            color = itemColor,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TunnelDivider() {
    val colors = LocalTunnelColors.current
    HorizontalDivider(thickness = 1.dp, color = colors.line)
}

package com.orion.orionclaw.ui.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orion.orionclaw.R
import com.orion.orionclaw.security.CapabilityManager
import com.orion.orionclaw.security.PermissionLevel

@Composable
fun SecurityPanel(
    killSwitchActive: Boolean,
    onKillSwitchToggle: () -> Unit,
    devicePermission: PermissionLevel,
    onDevicePermissionChange: (PermissionLevel) -> Unit,
    externalEnabled: Boolean,
    onExternalEnabledChange: (Boolean) -> Unit,
    whitelistCount: Int,
    onManageWhitelist: () -> Unit,
    capabilityStates: Map<CapabilityManager.Capability, Boolean> = emptyMap(),
    onCapabilityToggle: (CapabilityManager.Capability, Boolean) -> Unit = { _, _ -> }
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.security_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        KillSwitchButton(
            isActive = killSwitchActive,
            onClick = onKillSwitchToggle
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.security_device_ops),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        PermissionLevelSelector(
            selected = devicePermission,
            onSelect = onDevicePermissionChange,
            enabled = !killSwitchActive
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = stringResource(R.string.security_capabilities),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = stringResource(R.string.security_capabilities_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))

        CapabilityManager.Capability.entries.forEach { cap ->
            val enabled = capabilityStates[cap] ?: false
            val labelRes = capabilityLabelRes(cap)
            val descRes = capabilityDescRes(cap)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(labelRes),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = stringResource(descRes),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = enabled && !killSwitchActive,
                    onCheckedChange = { onCapabilityToggle(cap, it) },
                    enabled = !killSwitchActive
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = stringResource(R.string.security_external),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = stringResource(R.string.security_external_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = externalEnabled && !killSwitchActive,
                onCheckedChange = onExternalEnabledChange,
                enabled = !killSwitchActive
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable(enabled = externalEnabled && !killSwitchActive) { onManageWhitelist() }
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.security_authorized_apps),
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = stringResource(R.string.security_apps_count, whitelistCount),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun capabilityLabelRes(cap: CapabilityManager.Capability): Int = when (cap) {
    CapabilityManager.Capability.SCREEN_READ -> R.string.cap_screen_read
    CapabilityManager.Capability.SCREENSHOT -> R.string.cap_screenshot
    CapabilityManager.Capability.DEVICE_CONTROL -> R.string.cap_device_control
    CapabilityManager.Capability.APP_MANAGE -> R.string.cap_app_manage
}

private fun capabilityDescRes(cap: CapabilityManager.Capability): Int = when (cap) {
    CapabilityManager.Capability.SCREEN_READ -> R.string.cap_screen_read_desc
    CapabilityManager.Capability.SCREENSHOT -> R.string.cap_screenshot_desc
    CapabilityManager.Capability.DEVICE_CONTROL -> R.string.cap_device_control_desc
    CapabilityManager.Capability.APP_MANAGE -> R.string.cap_app_manage_desc
}

@Composable
private fun KillSwitchButton(
    isActive: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isActive) Color(0xFFD32F2F) else Color(0xFFB71C1C),
        label = "killSwitchBg"
    )
    val text = if (isActive) stringResource(R.string.security_kill_resume)
        else stringResource(R.string.security_kill_stop)

    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            contentColor = Color.White
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = text,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun PermissionLevelSelector(
    selected: PermissionLevel,
    onSelect: (PermissionLevel) -> Unit,
    enabled: Boolean
) {
    val levels = listOf(
        PermissionLevel.DENIED to stringResource(R.string.security_perm_deny),
        PermissionLevel.ASK to stringResource(R.string.security_perm_ask),
        PermissionLevel.ALLOWED to stringResource(R.string.security_perm_allow)
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        levels.forEach { (level, label) ->
            val isSelected = selected == level
            val bgColor = when {
                !enabled -> MaterialTheme.colorScheme.surfaceVariant
                isSelected && level == PermissionLevel.DENIED -> MaterialTheme.colorScheme.error
                isSelected && level == PermissionLevel.ASK -> MaterialTheme.colorScheme.primary
                isSelected && level == PermissionLevel.ALLOWED -> Color(0xFF2E7D32)
                else -> MaterialTheme.colorScheme.surface
            }
            val textColor = when {
                !enabled -> MaterialTheme.colorScheme.onSurfaceVariant
                isSelected -> Color.White
                else -> MaterialTheme.colorScheme.onSurface
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(bgColor)
                    .border(
                        width = if (isSelected) 0.dp else 1.dp,
                        color = MaterialTheme.colorScheme.outline,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .clickable(enabled = enabled) { onSelect(level) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = textColor,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 15.sp
                )
            }
        }
    }
}

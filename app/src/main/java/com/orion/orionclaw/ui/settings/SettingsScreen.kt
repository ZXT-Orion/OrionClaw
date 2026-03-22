package com.orion.orionclaw.ui.settings

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.orion.orionclaw.R
import com.orion.orionclaw.accessibility.OrionAccessibilityService
import com.orion.orionclaw.security.AppWhitelist
import com.orion.orionclaw.security.CapabilityManager
import com.orion.orionclaw.security.KillSwitch
import com.orion.orionclaw.security.PermissionGate
import com.orion.orionclaw.security.PermissionLevel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateToSetup: () -> Unit = {},
    permissionGate: PermissionGate? = null,
    appWhitelist: AppWhitelist? = null,
    capabilityManager: CapabilityManager? = null
) {
    val context = LocalContext.current
    val killSwitchActive by KillSwitch.isActive.collectAsState()

    val devicePermission = permissionGate?.devicePermission?.collectAsState()?.value
        ?: PermissionLevel.ASK
    val externalEnabled = permissionGate?.externalEnabled?.collectAsState()?.value
        ?: false
    val whitelistCount = remember(externalEnabled) {
        appWhitelist?.getEntries()?.size ?: 0
    }

    val capabilityStates = CapabilityManager.Capability.entries.associateWith { cap ->
        capabilityManager?.getState(cap)?.collectAsState()?.value ?: false
    }

    // Track accessibility service status, refresh on resume
    var a11yEnabled by remember { mutableStateOf(OrionAccessibilityService.isRunning()) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                a11yEnabled = OrionAccessibilityService.isRunning()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.settings_title)) })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // Accessibility Service Status
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clickable {
                        if (!a11yEnabled) {
                            context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                        }
                    },
                colors = CardDefaults.cardColors(
                    containerColor = if (a11yEnabled)
                        Color(0xFF1B5E20).copy(alpha = 0.1f)
                    else
                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (a11yEnabled) Icons.Default.CheckCircle else Icons.Default.Warning,
                        contentDescription = null,
                        tint = if (a11yEnabled) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.settings_accessibility),
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (a11yEnabled) stringResource(R.string.settings_a11y_enabled)
                                else stringResource(R.string.settings_a11y_disabled),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!a11yEnabled) {
                            Text(
                                text = stringResource(R.string.settings_a11y_required),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            // Security Control Panel
            SecurityPanel(
                killSwitchActive = killSwitchActive,
                onKillSwitchToggle = {
                    if (killSwitchActive) {
                        KillSwitch.deactivate(context)
                    } else {
                        KillSwitch.activate(context)
                    }
                },
                devicePermission = devicePermission,
                onDevicePermissionChange = { level ->
                    permissionGate?.setDevicePermission(level)
                },
                externalEnabled = externalEnabled,
                onExternalEnabledChange = { enabled ->
                    permissionGate?.setExternalEnabled(enabled)
                },
                whitelistCount = whitelistCount,
                onManageWhitelist = {
                    // TODO: navigate to whitelist management screen
                },
                capabilityStates = capabilityStates,
                onCapabilityToggle = { cap, enabled ->
                    capabilityManager?.setEnabled(cap, enabled)
                }
            )

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.settings_ai_provider),
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onNavigateToSetup,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.settings_configure_ai))
                }
            }
        }
    }
}

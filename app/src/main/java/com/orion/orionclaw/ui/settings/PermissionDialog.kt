package com.orion.orionclaw.ui.settings

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import com.orion.orionclaw.R
import com.orion.orionclaw.security.PermissionGate

@Composable
fun PermissionDialog(
    permissionGate: PermissionGate
) {
    val request by permissionGate.pendingRequest.collectAsState()
    val req = request ?: return

    AlertDialog(
        onDismissRequest = { permissionGate.respondToRequest(false) },
        title = { Text(stringResource(R.string.perm_dialog_title)) },
        text = {
            Text(stringResource(R.string.perm_dialog_action, req.toolName, req.description))
        },
        confirmButton = {
            TextButton(onClick = { permissionGate.respondToRequest(true) }) {
                Text(stringResource(R.string.perm_dialog_allow))
            }
        },
        dismissButton = {
            TextButton(onClick = { permissionGate.respondToRequest(false) }) {
                Text(stringResource(R.string.perm_dialog_deny))
            }
        }
    )
}

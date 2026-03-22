package com.orion.orionclaw.ui.settings

import androidx.lifecycle.ViewModel
import com.orion.orionclaw.security.AppWhitelist
import com.orion.orionclaw.security.CapabilityManager
import com.orion.orionclaw.security.PermissionGate
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    val permissionGate: PermissionGate,
    val appWhitelist: AppWhitelist,
    val capabilityManager: CapabilityManager
) : ViewModel()

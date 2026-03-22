package com.orion.orionclaw.ui.setup

import androidx.lifecycle.ViewModel
import com.orion.orionclaw.ai.ProviderConfig
import com.orion.orionclaw.ai.ProviderType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class SetupViewModel @Inject constructor(
    private val providerConfig: ProviderConfig
) : ViewModel() {

    private val _isConfigured = MutableStateFlow(providerConfig.isConfigured())
    val isConfigured: StateFlow<Boolean> = _isConfigured

    fun getProviderType(): ProviderType = providerConfig.getProviderType()
    fun getApiKey(): String = providerConfig.getApiKey() ?: ""
    fun getModel(): String = providerConfig.getModel()
    fun getBaseUrl(): String = providerConfig.getBaseUrl() ?: ""

    fun save(provider: ProviderType, apiKey: String, model: String, baseUrl: String?) {
        providerConfig.setProviderType(provider)
        providerConfig.setApiKey(apiKey)
        providerConfig.setModel(model)
        providerConfig.setBaseUrl(baseUrl)
        _isConfigured.value = true
    }
}

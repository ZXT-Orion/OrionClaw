package com.orion.orionclaw.ui.setup

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.orion.orionclaw.R
import com.orion.orionclaw.ai.ProviderType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetupScreen(
    onSetupComplete: () -> Unit = {},
    viewModel: SetupViewModel = hiltViewModel()
) {
    var baseUrl by remember { mutableStateOf(viewModel.getBaseUrl()) }
    var apiKey by remember { mutableStateOf(viewModel.getApiKey()) }
    var model by remember { mutableStateOf(viewModel.getModel()) }
    var showApiKey by remember { mutableStateOf(false) }

    val detectedProvider = detectProvider(baseUrl)
    val modelPlaceholder = when (detectedProvider) {
        ProviderType.ANTHROPIC -> "claude-sonnet-4-20250514"
        ProviderType.OPENAI -> "gpt-4o"
        ProviderType.GOOGLE -> "gemini-2.0-flash"
        ProviderType.CUSTOM -> "model-name"
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.setup_title)) })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            OutlinedTextField(
                value = baseUrl,
                onValueChange = { baseUrl = it },
                label = { Text(stringResource(R.string.setup_base_url)) },
                placeholder = { Text(stringResource(R.string.setup_base_url_placeholder)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                supportingText = {
                    if (baseUrl.isNotBlank()) {
                        val hint = when (detectedProvider) {
                            ProviderType.ANTHROPIC -> stringResource(R.string.setup_provider_anthropic)
                            ProviderType.OPENAI -> stringResource(R.string.setup_provider_openai)
                            ProviderType.GOOGLE -> stringResource(R.string.setup_provider_google)
                            ProviderType.CUSTOM -> stringResource(R.string.setup_provider_custom)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = Color(0xFF2E7D32)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(hint, fontSize = 12.sp)
                        }
                    } else {
                        Text(stringResource(R.string.setup_base_url_empty_hint), fontSize = 12.sp)
                    }
                }
            )

            OutlinedTextField(
                value = apiKey,
                onValueChange = { apiKey = it },
                label = { Text(stringResource(R.string.setup_api_key)) },
                placeholder = { Text(stringResource(R.string.setup_api_key_placeholder)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = if (showApiKey) VisualTransformation.None
                    else PasswordVisualTransformation(),
                trailingIcon = {
                    TextButton(onClick = { showApiKey = !showApiKey }) {
                        Text(if (showApiKey) stringResource(R.string.setup_hide) else stringResource(R.string.setup_show))
                    }
                }
            )

            OutlinedTextField(
                value = model,
                onValueChange = { model = it },
                label = { Text(stringResource(R.string.setup_model)) },
                placeholder = { Text(modelPlaceholder) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val finalBaseUrl = baseUrl.trim().ifBlank { null }
                    val finalModel = model.trim().ifBlank { modelPlaceholder }
                    viewModel.save(detectedProvider, apiKey, finalModel, finalBaseUrl)
                    onSetupComplete()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = apiKey.isNotBlank() && model.isNotBlank()
            ) {
                Text(stringResource(R.string.setup_save), fontWeight = FontWeight.SemiBold)
            }

            Text(
                text = stringResource(R.string.setup_supported_providers),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun detectProvider(url: String): ProviderType {
    val lower = url.trim().lowercase()
    if (lower.isBlank()) return ProviderType.ANTHROPIC

    return when {
        "anthropic" in lower -> ProviderType.ANTHROPIC
        "openai" in lower -> ProviderType.OPENAI
        "googleapis" in lower || "google" in lower || "gemini" in lower -> ProviderType.GOOGLE
        else -> ProviderType.CUSTOM
    }
}

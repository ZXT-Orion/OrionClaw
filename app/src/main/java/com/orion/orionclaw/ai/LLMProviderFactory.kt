package com.orion.orionclaw.ai

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Factory that creates the appropriate LLMProvider based on config.
 * Anthropic uses its own Messages API protocol; everything else uses OpenAI-compatible.
 */
@Singleton
class LLMProviderFactory @Inject constructor(
    private val config: ProviderConfig
) {
    fun create(): LLMProvider {
        return when (config.getProviderType()) {
            ProviderType.ANTHROPIC -> AnthropicProvider(config)
            ProviderType.OPENAI,
            ProviderType.GOOGLE,
            ProviderType.CUSTOM -> OpenAICompatProvider(config)
        }
    }
}

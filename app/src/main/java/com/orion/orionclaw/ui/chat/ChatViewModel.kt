package com.orion.orionclaw.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.orion.orionclaw.agent.AgentLoop
import com.orion.orionclaw.data.ConversationDao
import com.orion.orionclaw.data.ConversationEntity
import com.orion.orionclaw.data.MessageDao
import com.orion.orionclaw.data.MessageEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatMessage(
    val role: String,  // "user", "assistant", "tool_use", "tool_result", "error"
    val content: String
)

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val agentLoop: AgentLoop,
    private val conversationDao: ConversationDao,
    private val messageDao: MessageDao
) : ViewModel() {

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing

    private var currentConversationId: Long? = null

    init {
        // Restore latest conversation on creation
        viewModelScope.launch {
            val latest = conversationDao.getLatestConversation()
            if (latest != null) {
                currentConversationId = latest.id
                val entities = messageDao.getMessagesList(latest.id)
                if (entities.isNotEmpty()) {
                    _messages.value = entities.map { ChatMessage(it.role, it.content) }
                }
            }
        }

        viewModelScope.launch {
            agentLoop.events.collect { event ->
                when (event) {
                    is AgentLoop.Event.AssistantText -> {
                        addMessage(ChatMessage("assistant", event.text))
                        persistMessage("assistant", event.text)
                    }
                    is AgentLoop.Event.ToolUse -> {
                        val display = "${event.name}: ${event.args.take(200)}"
                        addMessage(ChatMessage("tool_use", display))
                        persistMessage("tool_use", display, toolName = event.name)
                    }
                    is AgentLoop.Event.ToolResult -> {
                        val prefix = if (event.isError) "[Error] " else ""
                        val display = "$prefix${event.name}: ${event.result.take(500)}"
                        addMessage(ChatMessage("tool_result", display))
                        persistMessage("tool_result", display, toolName = event.name, isError = event.isError)
                    }
                    is AgentLoop.Event.Error -> {
                        addMessage(ChatMessage("error", event.message))
                        persistMessage("error", event.message, isError = true)
                    }
                    is AgentLoop.Event.Done -> {
                        _isProcessing.value = false
                    }
                }
            }
        }
    }

    fun sendMessage(text: String) {
        if (text.isBlank() || _isProcessing.value) return

        addMessage(ChatMessage("user", text))
        _isProcessing.value = true

        viewModelScope.launch {
            ensureConversation(text)
            persistMessage("user", text)

            agentLoop.run(text)
        }
    }

    fun clearChat() {
        _messages.value = emptyList()
        agentLoop.reset()
        currentConversationId = null
    }

    fun loadConversation(conversationId: Long) {
        currentConversationId = conversationId
        viewModelScope.launch {
            val entities = messageDao.getMessagesList(conversationId)
            _messages.value = entities.map { ChatMessage(it.role, it.content) }
        }
    }

    private fun addMessage(message: ChatMessage) {
        _messages.value = _messages.value + message
    }

    private suspend fun ensureConversation(firstMessage: String) {
        if (currentConversationId != null) return
        val title = firstMessage.take(50).let {
            if (firstMessage.length > 50) "$it..." else it
        }
        currentConversationId = conversationDao.insertConversation(
            ConversationEntity(title = title)
        )
    }

    private fun persistMessage(
        role: String,
        content: String,
        toolName: String? = null,
        toolCallId: String? = null,
        isError: Boolean = false
    ) {
        val convId = currentConversationId ?: return
        viewModelScope.launch {
            messageDao.insertMessage(
                MessageEntity(
                    conversationId = convId,
                    role = role,
                    content = content,
                    toolName = toolName,
                    toolCallId = toolCallId,
                    isError = isError
                )
            )
            conversationDao.getConversation(convId)?.let {
                conversationDao.updateConversation(it.copy(updatedAt = System.currentTimeMillis()))
            }
        }
    }
}

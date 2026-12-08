package com.example.fuddyai.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fuddyai.data.ChefChatSession
import com.example.fuddyai.data.FoodAiService
import com.example.fuddyai.model.ChatMessage
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChatScreenState(
    val messages: List<ChatMessage> = listOf(
        ChatMessage(
            text = "Hey! I'm Fuddy, your AI Chef. Ask me about recipe ideas, ingredient swaps, nutrition tweaks, or snap a photo of what's in your kitchen.",
            isFromUser = false
        )
    ),
    val draftText: String = "",
    val attachedBitmap: Bitmap? = null,
    val isSending: Boolean = false
)

class ChatViewModel(
    private val aiService: FoodAiService,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private var chatSession: ChefChatSession = aiService.startChefChat()

    private val _state = MutableStateFlow(ChatScreenState())
    val state: StateFlow<ChatScreenState> = _state.asStateFlow()

    fun updateDraft(text: String) {
        _state.update { it.copy(draftText = text) }
    }

    fun attachBitmap(bitmap: Bitmap?) {
        _state.update { it.copy(attachedBitmap = bitmap) }
    }

    fun sendMessage(overrideText: String? = null) {
        val current = _state.value
        if (current.isSending) return
        val textToSend = (overrideText ?: current.draftText).trim()
        val imageToSend = current.attachedBitmap
        if (textToSend.isEmpty() && imageToSend == null) return

        val prompt = textToSend.ifEmpty { "What can I cook with this, or what is this dish?" }
        val userMsg = ChatMessage(
            text = prompt,
            isFromUser = true,
            attachedImageLabel = if (imageToSend != null) "Photo attached" else null
        )

        _state.update {
            it.copy(
                messages = it.messages + userMsg,
                draftText = if (overrideText == null) "" else it.draftText,
                attachedBitmap = null,
                isSending = true
            )
        }

        viewModelScope.launch(ioDispatcher) {
            try {
                val reply = chatSession.sendMessage(prompt, imageToSend)
                _state.update {
                    it.copy(
                        messages = it.messages + ChatMessage(text = reply, isFromUser = false),
                        isSending = false
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        messages = it.messages + ChatMessage(
                            text = e.localizedMessage ?: "Couldn't reach Chef Fuddy right now. Please try again.",
                            isFromUser = false,
                            isError = true
                        ),
                        isSending = false
                    )
                }
            }
        }
    }

    fun clearChat() {
        chatSession = aiService.startChefChat()
        _state.value = ChatScreenState()
    }
}

package com.example.sakanak.feature.owner.chats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.domain.model.ChatMessage
import com.example.sakanak.domain.repository.OwnerRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OwnerChatsViewModel(
    private val repository: OwnerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OwnerChatsUiState(isLoading = true))
    val uiState: StateFlow<OwnerChatsUiState> = _uiState.asStateFlow()

    private var detailJob: Job? = null
    private var aiJob: Job? = null

    init {
        initInitialAiMessages()
        loadChats()
    }

    private fun initInitialAiMessages() {
        val welcomeMessages = listOf(
            ChatMessage(
                id = "owner_ai_welcome_1",
                senderName = "SAKANAK Landlord Support AI",
                text = "مرحباً بك في دعم سكنك للمالكين! 🏢 🤖\nأنا مساعدك الذكي لمساعدتك في إدارة عقاراتك وتأجيرها للطلاب واستقبال الطلبات.",
                timestamp = getCurrentTimestamp(),
                isFromMe = false
            ),
            ChatMessage(
                id = "owner_ai_welcome_2",
                senderName = "SAKANAK Landlord Support AI",
                text = "كيف يمكنني مساعدتك اليوم؟ اختر سؤالاً مقترحاً أو اكتب استفسارك مباشرة.",
                timestamp = getCurrentTimestamp(),
                isFromMe = false
            )
        )
        _uiState.update { it.copy(messages = welcomeMessages) }
    }

    private fun loadChats() {
        viewModelScope.launch {
            repository.getOwnerChats().collect { list ->
                _uiState.update { it.copy(chats = list, isLoading = false) }
            }
        }
    }

    fun loadChatDetail(chatId: String) {
        detailJob?.cancel()
        detailJob = viewModelScope.launch {
            launch {
                repository.getOwnerChats().collect { list ->
                    _uiState.update { it.copy(activeChat = list.find { chat -> chat.id == chatId }) }
                }
            }
            launch {
                repository.getOwnerChatMessages(chatId).collect { msgs ->
                    _uiState.update { it.copy(activeChatMessages = msgs.ifEmpty { _uiState.value.messages }) }
                }
            }
        }
    }

    fun onMessageInputChange(input: String) {
        _uiState.update { it.copy(currentMessageInput = input, backendNotice = null) }
    }

    fun sendMessage(customText: String? = null) {
        val textToSend = customText ?: _uiState.value.currentMessageInput
        if (textToSend.isBlank()) return

        val trimmedText = textToSend.trim()
        val activeChatId = _uiState.value.activeChat?.id
        if (activeChatId != null && customText == null) {
            _uiState.update {
                it.copy(
                    currentMessageInput = "",
                    backendNotice = "Real-time messaging server is not connected yet. Message saved locally."
                )
            }
            viewModelScope.launch {
                repository.sendMessage(activeChatId, trimmedText)
            }
            return
        }

        val userMsg = ChatMessage(
            id = "owner_user_${System.currentTimeMillis()}",
            senderName = "You",
            text = trimmedText,
            timestamp = getCurrentTimestamp(),
            isFromMe = true
        )

        _uiState.update { state ->
            val updatedMessages = (state.messages + userMsg).takeLast(10)
            state.copy(
                messages = updatedMessages,
                currentMessageInput = "",
                isAiTyping = true,
                backendNotice = "Real-time messaging server is not connected yet. Backend integration pending."
            )
        }

        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            delay(500)
            val replyText = generateOwnerAiResponse(trimmedText)
            val aiMsg = ChatMessage(
                id = "owner_ai_${System.currentTimeMillis()}",
                senderName = "SAKANAK Landlord Support AI",
                text = replyText,
                timestamp = getCurrentTimestamp(),
                isFromMe = false
            )

            _uiState.update { state ->
                val updatedMessages = (state.messages + aiMsg).takeLast(10)
                state.copy(
                    messages = updatedMessages,
                    isAiTyping = false
                )
            }
        }
    }

    fun sendSuggestedQuestion(question: String) {
        sendMessage(question)
    }

    fun clearChat() {
        aiJob?.cancel()
        _uiState.update { it.copy(isAiTyping = false) }
        initInitialAiMessages()
    }

    private fun generateOwnerAiResponse(query: String): String {
        val q = query.lowercase(Locale.getDefault())
        return when {
            q.contains("إضافة") || q.contains("عقار") || q.contains("تأجير") || q.contains("شقة") -> {
                "إضافة عقار جديد عبر سكنك 🏢:\n\n1️⃣ اذهب إلى تبويب Properties واضغط على Add New Property.\n2️⃣ أدخل بيانات الشقة، العنوان، الإيجار الشهري، والمرافق.\n3️⃣ قم برفع صور عالية الجودة وحدد الأسرة المتاحة ثم نشر العقار."
            }
            q.contains("طلب") || q.contains("طلاب") || q.contains("قبول") || q.contains("حجز") -> {
                "إدارة طلبات الإيجار 📑:\n\nيمكنك مراجعة كافة الطلبات المقدمة من الطلاب في تبويب Requests، والاطلاع على ملفاتهم الدراسية ثم اختيار قبول (Approve) أو رفض (Reject)."
            }
            q.contains("مستحقات") || q.contains("إيجار") || q.contains("دفع") || q.contains("أموال") || q.contains("عقد") -> {
                "متابعة المستحقات والعقود 💰:\n\nيمكنك الاطلاع على ملخص الإيرادات والعقود النشطة من خلال لوحة تحكم المالك Dashboard وتبويب Tenants."
            }
            q.contains("حماية") || q.contains("سياسة") || q.contains("ضمان") -> {
                "سياسة حماية المالك 🛡️:\n\nيضمن لك تطبيق سكنك التحقق من هوية الطلاب والبطاقة الجامعية قبل تأكيد الحجز، مع توفير شروط منزل ملزمة للحفاظ على العقار."
            }
            else -> {
                "أهلاً بك عزيزي المالك! 🏢\n\nأنا مساعدك الذكي في منصة سكنك لمساعدتك في إضافة وتأجير عقاراتك ومتابعة الطلبات والدعم الفني."
            }
        }
    }

    private fun getCurrentTimestamp(): String {
        return try {
            val sdf = SimpleDateFormat("hh:mm a", Locale.ENGLISH)
            sdf.format(Date())
        } catch (e: Exception) {
            "Just now"
        }
    }
}

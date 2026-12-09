package com.example.sakanak.feature.student.chats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.domain.model.ChatMessage
import com.example.sakanak.domain.repository.StudentRepository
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

class ChatsViewModel(
    private val studentRepository: StudentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatsUiState())
    val uiState: StateFlow<ChatsUiState> = _uiState.asStateFlow()

    private var aiJob: Job? = null
    private var detailJob: Job? = null

    init {
        initInitialAiMessages()
        loadChats()
    }

    private fun loadChats() {
        viewModelScope.launch {
            studentRepository.getChats().collect { list ->
                _uiState.update { it.copy(chats = list) }
            }
        }
    }

    private fun initInitialAiMessages() {
        val welcomeMessages = listOf(
            ChatMessage(
                id = "ai_welcome_1",
                senderName = "SAKANAK AI Support",
                text = "مرحباً بك في دعم سكنك الذكي! 🤖 👋\nأنا مساعدك الذكي المتخصص لإجابة كافة استفساراتك حول السكن الطلابي والخدمات.",
                timestamp = getCurrentTimestamp(),
                isFromMe = false
            ),
            ChatMessage(
                id = "ai_welcome_2",
                senderName = "SAKANAK AI Support",
                text = "كيف يمكنني مساعدتك اليوم؟ يمكنك اختيار أي سؤال من الأسئلة المقترحة أو كتابة استفسارك هنا مباشرة.",
                timestamp = getCurrentTimestamp(),
                isFromMe = false
            )
        )
        _uiState.update { it.copy(messages = welcomeMessages, activeChatMessages = welcomeMessages) }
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
            _uiState.update { it.copy(currentMessageInput = "", backendNotice = "Local demo mode: messages are stored locally.") }
            viewModelScope.launch {
                studentRepository.sendMessage(activeChatId, trimmedText)
            }
            return
        }

        val userMsg = ChatMessage(
            id = "user_${System.currentTimeMillis()}",
            senderName = "You",
            text = trimmedText,
            timestamp = getCurrentTimestamp(),
            isFromMe = true
        )

        _uiState.update { state ->
            val updatedMessages = (state.messages + userMsg).takeLast(10)
            state.copy(
                messages = updatedMessages,
                activeChatMessages = updatedMessages,
                currentMessageInput = "",
                isAiTyping = true,
                backendNotice = null
            )
        }

        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            delay(500)
            val replyText = generateAiResponse(trimmedText)
            val aiMsg = ChatMessage(
                id = "ai_${System.currentTimeMillis()}",
                senderName = "SAKANAK AI Support",
                text = replyText,
                timestamp = getCurrentTimestamp(),
                isFromMe = false
            )

            _uiState.update { state ->
                val updatedMessages = (state.messages + aiMsg).takeLast(10)
                state.copy(
                    messages = updatedMessages,
                    activeChatMessages = updatedMessages,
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

    fun loadChatDetail(chatId: String) {
        detailJob?.cancel()
        detailJob = viewModelScope.launch {
            launch {
                studentRepository.getChats().collect { list ->
                    _uiState.update { it.copy(activeChat = list.find { chat -> chat.id == chatId }) }
                }
            }
            launch {
                studentRepository.getChatMessages(chatId).collect { msgs ->
                    _uiState.update { it.copy(activeChatMessages = msgs) }
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectFilter(filter: String) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    private fun generateAiResponse(query: String): String {
        val q = query.lowercase(Locale.getDefault())
        return when {
            q.contains("حجز") || q.contains("غرفة") || q.contains("شقة") || q.contains("book") -> {
                "طريقة الحجز عبر تطبيق سكنك 🏠:\n\n1️⃣ تصفح العقارات المتاحة في صفحة Explore.\n2️⃣ اختر الغرفة أو السرير المناسب واضغط على Request Booking.\n3️⃣ حدد تاريخ الانتقال ومدة العقد وأرسل الطلب.\n4️⃣ يمكنك متابعة حالة طلبك فوراً من تبويب Bookings."
            }
            q.contains("جامع") || q.contains("قريب") || q.contains("بحث") || q.contains("منطقة") || q.contains("جامعتي") -> {
                "البحث عن سكن قريب من الجامعات 🎓:\n\n📍 يمكنك استخدام تصفية البحث في صفحة Explore لتحديد جامعتك (مثل جامعة القاهرة، عين شمس، الأزهر) أو منطقتك (الدقي، مدينة نصر، المعادي) للوصول لأفضل الخيارات المناسبة."
            }
            q.contains("شركاء") || q.contains("روم") || q.contains("مجموع") || q.contains("رفيق") || q.contains("roommate") -> {
                "البحث عن شركاء سكن 👥:\n\nانتقل إلى تبويب Community للتعرف على مجموعات الطلاب والبحث عن رفقاء سكن متوافقين في نفس الجامعة أو المنطقة."
            }
            q.contains("مالك") || q.contains("صاحب") || q.contains("تواصل") || q.contains("رقم") || q.contains("هاتف") -> {
                "التواصل مع صاحب العقار 📞:\n\nبمجرد موافقة صاحب العقار على طلب الحجز الخاص بك، سيظهر رقم هاتفه وزر الاتصال المباشر داخل صفحة Bookings."
            }
            q.contains("دعم") || q.contains("مشكل") || q.contains("شكوى") || q.contains("فني") || q.contains("support") -> {
                "الدعم الفني والخدمة 🛡️:\n\nفريق دعم سكنك متواجد دائماً لمساعدتك!\n• البريد الإلكتروني: support@sakanak.app\n• الخط الساخن: 19800\nساعات العمل: 24/7 طوال الأسبوع."
            }
            q.contains("سعر") || q.contains("إيجار") || q.contains("دفع") || q.contains("تكلف") || q.contains("جنيه") -> {
                "تفاصيل الإيجار والأسعار 💰:\n\nجميع الأسعار الموضحة بالجنيه المصري (EGP) وتحدد القيمة المكتوبة التكلفة الشهرية للسرير أو الشقة شاملة المرافق الموضحة."
            }
            else -> {
                "شكرًا لتواصلك مع دعم سكنك الذكي 🤖!\n\nأنا هنا لمساعدتك في أي استفسارات تخص الحجوزات، البحث عن سكن، شركاء السكن، أو التواصل مع الدعم الفني."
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

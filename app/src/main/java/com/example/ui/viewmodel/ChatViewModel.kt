package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.QBotAiService
import com.example.data.model.LibraryDocument
import com.example.data.model.QaEntry
import com.example.data.model.QualityTopic
import com.example.data.rag.DocumentParserAndRag
import com.example.data.repository.ActivityRepository
import com.example.data.repository.KnowledgeRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ChatUiMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val sources: List<String> = emptyList(),
    val isStreaming: Boolean = false
)

class ChatViewModel(
    private val aiService: QBotAiService,
    private val knowledgeRepo: KnowledgeRepository,
    private val activityRepo: ActivityRepository
) : ViewModel() {

    private val _messages = MutableStateFlow<List<ChatUiMessage>>(
        listOf(
            ChatUiMessage(
                id = "welcome_msg",
                isUser = false,
                text = "أهلًا بك في عالم الجودة! أنا Q-BOT، سفير الجودة الذكي بكلية التمريض جامعة الفيوم.\nاسألني بالفصحى أو باللهجة المصرية عن الجودة الشاملة، الاعتماد المؤسسي أو البرامجي، معايير قطاع التمريض، أو دور وحدة ضمان الجودة."
            )
        )
    )
    val messages: StateFlow<List<ChatUiMessage>> = _messages.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _errorBanner = MutableStateFlow<String?>(null)
    val errorBanner: StateFlow<String?> = _errorBanner.asStateFlow()

    private val _activeSessionId = MutableStateFlow<String?>(null)
    val activeSessionId: StateFlow<String?> = _activeSessionId.asStateFlow()

    private var sessionListenerJob: Job? = null

    fun startNewChat() {
        sessionListenerJob?.cancel()
        sessionListenerJob = null
        _activeSessionId.value = null
        _errorBanner.value = null
        _messages.value = listOf(
            ChatUiMessage(
                id = "welcome_new_${System.currentTimeMillis()}",
                isUser = false,
                text = "تم بدء محادثة جديدة! كيف يمكنني مساعدتك اليوم في الجودة والاعتماد الأكاديمي؟"
            )
        )
    }

    fun loadSessionMessages(sessionId: String, userId: String) {
        sessionListenerJob?.cancel()
        _activeSessionId.value = sessionId
        _errorBanner.value = null
        sessionListenerJob = viewModelScope.launch {
            try {
                activityRepo.observeSessionMessages(sessionId, userId).collect { records ->
                    if (records.isNotEmpty() && !_isGenerating.value) {
                        _messages.value = records.map { rec ->
                            ChatUiMessage(
                                id = rec.id,
                                isUser = rec.role == "user",
                                text = rec.content,
                                sources = rec.sourcesUsed
                            )
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ChatVM", "Failed observing session messages", e)
                _errorBanner.value = e.localizedMessage ?: "تعذر تحميل رسائل المحادثة من Firestore."
            }
        }
    }

    fun deleteSession(sessionId: String, userId: String) {
        viewModelScope.launch {
            val res = activityRepo.deleteChatSession(sessionId, userId)
            if (res.isFailure) {
                _errorBanner.value = res.exceptionOrNull()?.localizedMessage ?: "تعذر حذف المحادثة."
            } else if (_activeSessionId.value == sessionId) {
                startNewChat()
            }
        }
    }

    fun sendQuestion(
        question: String,
        documents: List<LibraryDocument>,
        topics: List<QualityTopic>,
        qaEntries: List<QaEntry>
    ) {
        val trimmed = question.trim()
        if (trimmed.isEmpty() || _isGenerating.value) return

        _errorBanner.value = null
        val userMsgId = "user_${System.currentTimeMillis()}"
        val botMsgId = "bot_${System.currentTimeMillis() + 1}"

        val historyPairs = _messages.value
            .filter { it.id != "welcome_msg" && !it.id.startsWith("welcome_new") }
            .map { (if (it.isUser) "user" else "assistant") to it.text }

        _messages.value = _messages.value +
            ChatUiMessage(id = userMsgId, isUser = true, text = trimmed) +
            ChatUiMessage(id = botMsgId, isUser = false, text = "", isStreaming = true)

        _isGenerating.value = true

        viewModelScope.launch {
            try {
                // 1. Fetch document chunks for real RAG retrieval
                val docIds = documents.filter { it.indexed }.map { it.id }
                val chunks = knowledgeRepo.fetchChunksForDocuments(docIds)

                // 2. Retrieve relevant passages from Documents + Q&A + Topics
                val retrieved = DocumentParserAndRag.retrieveRelevantContext(
                    query = trimmed,
                    chunks = chunks,
                    documents = documents,
                    topics = topics,
                    qaEntries = qaEntries,
                    topK = 6
                )
                val sourceLabels = retrieved.map { "${it.sourceTitle} (${it.sourceMeta})" }.distinct()

                // Increment topic/QA analytics counters if matched
                val matchedTopic = topics.firstOrNull { topic ->
                    retrieved.any { it.sourceTitle == topic.title }
                }
                if (matchedTopic != null) {
                    knowledgeRepo.incrementTopicRequestCount(matchedTopic.id)
                }
                val matchedQa = qaEntries.firstOrNull { qa ->
                    retrieved.any { it.sourceTitle == qa.question }
                }
                if (matchedQa != null) {
                    knowledgeRepo.incrementQaAskCount(matchedQa.id)
                }

                // 3. Stream grounded answer from Gemini 3.8 Flash
                var latestText = ""
                aiService.streamGroundedAnswer(
                    userQuestion = trimmed,
                    retrievedContext = retrieved,
                    conversationHistory = historyPairs
                ).collect { partial ->
                    latestText = partial
                    _messages.value = _messages.value.map { msg ->
                        if (msg.id == botMsgId) {
                            msg.copy(text = partial, sources = sourceLabels, isStreaming = true)
                        } else msg
                    }
                }

                _messages.value = _messages.value.map { msg ->
                    if (msg.id == botMsgId) {
                        msg.copy(text = latestText, sources = sourceLabels, isStreaming = false)
                    } else msg
                }

                // 4. Persist session & messages to Firestore
                val topicLabel = matchedTopic?.category
                    ?: matchedQa?.topicCategory
                    ?: retrieved.firstOrNull()?.sourceTitle
                    ?: "استفسار عام"
                val sessionRes = activityRepo.createOrAppendChatExchange(
                    existingSessionId = _activeSessionId.value,
                    userQuestion = trimmed,
                    assistantAnswer = latestText,
                    topicMatched = topicLabel,
                    sourcesUsed = sourceLabels
                )
                sessionRes.onSuccess { sid ->
                    _activeSessionId.value = sid
                }.onFailure { err ->
                    _errorBanner.value = "تم توليد الإجابة، لكن تعذر حفظ المحادثة في السحابة: ${err.localizedMessage ?: ""}"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ChatVM", "Failed chat exchange", e)
                val msg = e.localizedMessage ?: "حدث خطأ أثناء الاتصال بالمساعد الذكي."
                _errorBanner.value = msg
                _messages.value = _messages.value.map { item ->
                    if (item.id == botMsgId) {
                        item.copy(
                            text = "تعذر إكمال الرد حاليًا: $msg",
                            isStreaming = false
                        )
                    } else item
                }
            } finally {
                _isGenerating.value = false
            }
        }
    }
}

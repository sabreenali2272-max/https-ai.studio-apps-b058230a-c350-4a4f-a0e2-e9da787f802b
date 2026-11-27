package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ChatSession
import com.example.data.model.LibraryDocument
import com.example.data.model.QaEntry
import com.example.data.model.QualityTopic
import com.example.ui.components.QualityEncouragementBanner
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.TurquoiseAccent
import com.example.ui.viewmodel.ChatUiMessage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    messages: List<ChatUiMessage>,
    isGenerating: Boolean,
    errorBanner: String?,
    sessions: List<ChatSession>,
    activeSessionId: String?,
    documents: List<LibraryDocument>,
    topics: List<QualityTopic>,
    qaEntries: List<QaEntry>,
    currentUserId: String,
    onSendQuestion: (String) -> Unit,
    onNewChat: () -> Unit,
    onLoadSession: (String, String) -> Unit,
    onDeleteSession: (String, String) -> Unit
) {
    var input by remember { mutableStateOf("") }
    var showHistory by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val quickPrompts = remember {
        listOf(
            "إيه الفرق بين الاعتماد المؤسسي والبرامجي؟",
            "دوري كطالب تمريض في الجودة إيه؟",
            "شرح مبسط لمعايير التدريب الإكلينيكي",
            "ما اختصاصات وحدة ضمان الجودة بالكلية؟",
            "إيه هو ملف المقرر لعضو هيئة التدريس؟"
        )
    }

    LaunchedEffect(messages.size, messages.lastOrNull()?.text) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        // Top Action Bar for Chat
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_qbot_mascot_1795539756272),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                    )
                    Column {
                        Text(
                            text = "مساعد Q-BOT الذكي",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (activeSessionId != null) {
                                Icon(
                                    imageVector = Icons.Default.CloudDone,
                                    contentDescription = "محفوظة في Firestore",
                                    tint = TurquoiseAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = "متصل بـ Firestore (${documents.size} وثيقة • ${topics.size} موضوع)",
                                style = MaterialTheme.typography.bodySmall,
                                color = TurquoiseAccent
                            )
                        }
                    }
                }
                Row {
                    IconButton(
                        onClick = { showHistory = true },
                        modifier = Modifier.testTag("chat_history_button")
                    ) {
                        Icon(Icons.Default.History, contentDescription = "سجل المحادثات", tint = RoyalBlue)
                    }
                    IconButton(
                        onClick = onNewChat,
                        modifier = Modifier.testTag("chat_new_button")
                    ) {
                        Icon(Icons.Default.AddComment, contentDescription = "محادثة جديدة", tint = RoyalBlue)
                    }
                }
            }
        }

        // Disclaimer Note
        Surface(
            color = GoldAccent.copy(alpha = 0.14f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "تنبيه: يعتمد Q-BOT على الوثائق المضافة بمكتبة الجودة وقاعدة المعرفة، ولا يُعد أي محتوى تفسيري بديلًا عن الوثائق الرسمية المعتمدة من NAQAAE.",
                style = MaterialTheme.typography.bodySmall,
                color = DeepNavy,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }

        // Rotating encouraging sentences about quality
        Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
            QualityEncouragementBanner(compact = true)
        }

        // Quick Egyptian/MSA Prompts
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickPrompts.forEach { prompt ->
                AssistChip(
                    onClick = { if (!isGenerating) onSendQuestion(prompt) },
                    label = { Text(prompt, style = MaterialTheme.typography.bodySmall) }
                )
            }
        }

        if (errorBanner != null) {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = errorBanner,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        // Chat Messages List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                ChatBubble(message = msg)
            }
        }

        // Input Box
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("اسأل بالفصحى أو المصرية...") },
                    maxLines = 4,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (input.isNotBlank() && !isGenerating) {
                                onSendQuestion(input)
                                input = ""
                            }
                        }
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input_field")
                )
                IconButton(
                    onClick = {
                        if (input.isNotBlank() && !isGenerating) {
                            onSendQuestion(input)
                            input = ""
                        }
                    },
                    enabled = !isGenerating && input.isNotBlank(),
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isGenerating || input.isBlank()) RoyalBlue.copy(alpha = 0.4f) else RoyalBlue)
                        .testTag("chat_send_button")
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = PureWhite,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "إرسال",
                            tint = PureWhite
                        )
                    }
                }
            }
        }
    }

    if (showHistory) {
        ModalBottomSheet(onDismissRequest = { showHistory = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "سجل محادثاتك المحفوظة (${sessions.size})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                if (sessions.isEmpty()) {
                    Text(
                        text = "لا توجد محادثات سابقة محفوظة بعد.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    sessions.take(25).forEach { sess ->
                        val isCurrent = sess.id == activeSessionId
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onLoadSession(sess.id, currentUserId)
                                    showHistory = false
                                }
                                .testTag("chat_history_item_${sess.id}"),
                            shape = RoundedCornerShape(14.dp),
                            border = if (isCurrent) BorderStroke(1.5.dp, RoyalBlue) else null
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = sess.firstQuestion,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 2
                                    )
                                    Text(
                                        text = "الموضوع: ${sess.topicMatched} • ${sess.messageCount} رسائل",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TurquoiseAccent
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteSession(sess.id, currentUserId) },
                                    modifier = Modifier.testTag("delete_session_${sess.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "حذف المحادثة",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ChatBubble(message: ChatUiMessage) {
    val alignment = if (message.isUser) Alignment.CenterStart else Alignment.CenterEnd
    val containerColor = if (message.isUser) RoyalBlue else MaterialTheme.colorScheme.surface
    val textColor = if (message.isUser) PureWhite else MaterialTheme.colorScheme.onSurface

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = alignment
    ) {
        Card(
            modifier = Modifier.widthIn(max = 520.dp),
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (message.isUser) 4.dp else 18.dp,
                bottomEnd = if (message.isUser) 18.dp else 4.dp
            ),
            colors = CardDefaults.cardColors(containerColor = containerColor),
            border = if (message.isUser) null else BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.16f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                if (!message.isUser) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(bottom = 6.dp)
                    ) {
                        Text(
                            text = "Q-BOT • سفير الجودة",
                            style = MaterialTheme.typography.labelMedium,
                            color = TurquoiseAccent,
                            fontWeight = FontWeight.Bold
                        )
                        if (message.isStreaming) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(12.dp),
                                strokeWidth = 1.5.dp,
                                color = TurquoiseAccent
                            )
                        }
                    }
                }

                Text(
                    text = message.text.ifBlank { "جارٍ البحث في قاعدة المعرفة وصياغة الإجابة..." },
                    style = MaterialTheme.typography.bodyLarge,
                    color = textColor
                )

                if (!message.isUser && message.sources.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        color = TurquoiseAccent.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MenuBook,
                                    contentDescription = null,
                                    tint = RoyalBlue,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "المصادر المسترجعة:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = RoyalBlue,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            message.sources.forEach { src ->
                                Text(
                                    text = "• $src",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import android.content.Context
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.DocumentCategories
import com.example.data.model.LibraryDocument
import com.example.data.model.QualityTopic
import com.example.data.rag.DocumentParserAndRag
import com.example.data.repository.KnowledgeRepository
import com.example.ui.components.QBotEmptyState
import com.example.ui.components.QBotSectionHeader
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TurquoiseAccent
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    documents: List<LibraryDocument>,
    topics: List<QualityTopic>,
    knowledgeRepo: KnowledgeRepository
) {
    val context = LocalContext.current
    val prefs = remember(context) {
        context.applicationContext.getSharedPreferences("qbot_library_prefs", Context.MODE_PRIVATE)
    }
    var favoriteStandardIds by remember {
        mutableStateOf(prefs.getStringSet("favorite_standard_ids", emptySet())?.toSet() ?: emptySet())
    }
    var showFavoritesOnly by rememberSaveable { mutableStateOf(false) }

    fun toggleFavoriteStandard(standardId: String) {
        if (standardId.isBlank()) return
        val updated = if (favoriteStandardIds.contains(standardId)) {
            favoriteStandardIds - standardId
        } else {
            favoriteStandardIds + standardId
        }
        favoriteStandardIds = updated
        prefs.edit().putStringSet("favorite_standard_ids", updated).apply()
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("الكل") }
    var openedDoc by remember { mutableStateOf<LibraryDocument?>(null) }
    var openedDocContent by remember { mutableStateOf("") }
    var loadingDocContent by remember { mutableStateOf(false) }
    var expandedTopicId by remember { mutableStateOf<String?>(null) }
    val collapsedCategories = remember { mutableStateMapOf<String, Boolean>() }
    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current

    val categories = remember(documents, topics) {
        val dynamicTopicCats = topics.map { it.category }.filter { it.isNotBlank() }
        val dynamicDocCats = documents.map { it.category }.filter { it.isNotBlank() }
        (listOf("الكل") + DocumentCategories.all + dynamicDocCats + dynamicTopicCats).distinct()
    }

    val queryTokens = remember(searchQuery) {
        DocumentParserAndRag.normalizeArabic(searchQuery)
            .split(' ')
            .filter { it.isNotBlank() }
    }

    val filteredDocs = remember(documents, queryTokens, selectedCategory, showFavoritesOnly) {
        if (showFavoritesOnly) return@remember emptyList()
        documents.filter { doc ->
            val catMatch = selectedCategory == "الكل" || doc.category == selectedCategory
            if (!catMatch) return@filter false
            if (queryTokens.isEmpty()) return@filter true
            val searchable = DocumentParserAndRag.normalizeArabic(
                "${doc.title} ${doc.issuer} ${doc.description} ${doc.category} ${doc.fileName} ${doc.issueYear}"
            )
            queryTokens.all { token -> searchable.contains(token) }
        }
    }

    val filteredTopics = remember(topics, queryTokens, selectedCategory, showFavoritesOnly, favoriteStandardIds) {
        topics.filter { topic ->
            val favMatch = !showFavoritesOnly || favoriteStandardIds.contains(topic.id)
            if (!favMatch) return@filter false
            val catMatch = selectedCategory == "الكل" || topic.category == selectedCategory
            if (!catMatch) return@filter false
            if (queryTokens.isEmpty()) return@filter true
            val searchable = DocumentParserAndRag.normalizeArabic(
                "${topic.title} ${topic.category} ${topic.officialInfo} ${topic.simplifiedExplanation} ${topic.referenceSource}"
            )
            queryTokens.all { token -> searchable.contains(token) }
        }
    }

    val groupedDocs = remember(filteredDocs) {
        filteredDocs.groupBy { it.category.ifBlank { "أدلة ومعايير عامة" } }
    }
    val groupedTopics = remember(filteredTopics) {
        filteredTopics.groupBy { it.category.ifBlank { "معايير الجودة في التمريض" } }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Pinned Top Search & Category Filter Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QBotSectionHeader(
                    title = "مكتبة الجودة الذكية",
                    subtitle = "معايير الاعتماد الأكاديمي وأدلة قطاع التمريض مصنفةً حسب الفئة",
                    icon = Icons.Default.MenuBook
                )

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "بحث في المعايير والوثائق",
                            tint = RoyalBlue
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.testTag("library_search_clear")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "مسح البحث"
                                )
                            }
                        }
                    },
                    placeholder = { Text("ابحث في معايير الجودة أو الوثائق أو الجهة...") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() }),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("library_search_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = showFavoritesOnly,
                        onClick = { showFavoritesOnly = !showFavoritesOnly },
                        leadingIcon = {
                            Icon(
                                imageVector = if (showFavoritesOnly) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = null,
                                tint = if (showFavoritesOnly) PureWhite else MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        label = {
                            Text(
                                text = "المفضلة (${favoriteStandardIds.size})",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.error,
                            selectedLabelColor = PureWhite
                        ),
                        modifier = Modifier.testTag("library_chip_favorites")
                    )

                    categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalBlue,
                                selectedLabelColor = PureWhite
                            ),
                            modifier = Modifier.testTag("library_chip_$cat")
                        )
                    }
                }

                if (searchQuery.isNotBlank() || selectedCategory != "الكل" || showFavoritesOnly) {
                    Text(
                        text = if (showFavoritesOnly) {
                            "المعايير المفضلة المطابقة: ${filteredTopics.size}"
                        } else {
                            "النتائج المطابقة: ${filteredTopics.size} معيار جودة • ${filteredDocs.size} وثيقة رسمية"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = RoyalBlue,
                        modifier = Modifier.testTag("library_search_count")
                    )
                }
            }
        }
        HorizontalDivider(color = RoyalBlue.copy(alpha = 0.12f))

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("library_lazy_column"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (groupedDocs.isEmpty() && groupedTopics.isEmpty()) {
            item(key = "empty_library") {
                QBotEmptyState(
                    title = if (showFavoritesOnly) "لا توجد معايير مفضلة مطابقة" else "لا توجد معايير أو وثائق مطابقة حاليًا",
                    message = if (showFavoritesOnly) {
                        "اضغط على أيقونة القلب بجانب أي معيار أكاديمي لإضافته إلى قائمتك المفضلة والرجوع إليه سريعًا."
                    } else {
                        "تُضاف الوثائق الرسمية (PDF / Word / Excel / PowerPoint / TXT) ومعايير الجودة عبر لوحة الإدارة لتظهر هنا مصنفةً ومربوطةً بالمساعد الذكي."
                    },
                    icon = if (showFavoritesOnly) Icons.Outlined.FavoriteBorder else Icons.Default.MenuBook
                )
            }
        } else {
            // Section 1: Categorized Academic Standards & Nursing Guidelines (Topics)
            if (groupedTopics.isNotEmpty()) {
                item(key = "standards_section_title") {
                    QBotSectionHeader(
                        title = "معايير وأدلة الجودة الأكاديمية للتمريض (${filteredTopics.size})",
                        subtitle = "اضغط على أي تصنيف أو معيار لاستعراض المعلومة الرسمية والتطبيق العملي"
                    )
                }

                groupedTopics.forEach { (categoryName, categoryTopics) ->
                    val groupKey = "topic_$categoryName"
                    val isCollapsed = collapsedCategories[groupKey] == true

                    item(key = "header_$groupKey") {
                        LibraryCategoryHeader(
                            categoryTitle = categoryName,
                            itemCount = categoryTopics.size,
                            accent = TurquoiseAccent,
                            isCollapsed = isCollapsed,
                            onToggle = { collapsedCategories[groupKey] = !isCollapsed }
                        )
                    }

                    if (!isCollapsed) {
                        items(categoryTopics, key = { "topic_${it.id}" }) { topic ->
                            val isExpanded = expandedTopicId == topic.id
                            NursingStandardCard(
                                topic = topic,
                                isExpanded = isExpanded,
                                isFavorite = favoriteStandardIds.contains(topic.id),
                                onToggleFavorite = { toggleFavoriteStandard(topic.id) },
                                onClick = {
                                    expandedTopicId = if (isExpanded) null else topic.id
                                    if (!isExpanded && topic.id.isNotBlank()) {
                                        scope.launch {
                                            knowledgeRepo.incrementTopicRequestCount(topic.id)
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // Section 2: Categorized Official Uploaded Documents (PDF / Office / TXT)
            if (groupedDocs.isNotEmpty()) {
                item(key = "docs_section_title") {
                    Spacer(modifier = Modifier.height(6.dp))
                    QBotSectionHeader(
                        title = "الوثائق والأدلة الرسمية المفهرسة (${filteredDocs.size})",
                        subtitle = "ملفات NAQAAE ولوائح كلية التمريض المعتمدة في البحث الذكي"
                    )
                }

                groupedDocs.forEach { (categoryName, categoryDocs) ->
                    val groupKey = "doc_$categoryName"
                    val isCollapsed = collapsedCategories[groupKey] == true

                    item(key = "header_$groupKey") {
                        LibraryCategoryHeader(
                            categoryTitle = categoryName,
                            itemCount = categoryDocs.size,
                            accent = RoyalBlue,
                            isCollapsed = isCollapsed,
                            onToggle = { collapsedCategories[groupKey] = !isCollapsed }
                        )
                    }

                    if (!isCollapsed) {
                        items(categoryDocs, key = { "doc_${it.id}" }) { doc ->
                            LibraryDocumentCard(
                                doc = doc,
                                onClick = {
                                    openedDoc = doc
                                    loadingDocContent = true
                                    scope.launch {
                                        openedDocContent = knowledgeRepo.fetchDocumentFullText(doc.id)
                                            .ifBlank { doc.contentPreview }
                                        loadingDocContent = false
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
    }

    if (openedDoc != null) {
        val doc = openedDoc!!
        ModalBottomSheet(onDismissRequest = { openedDoc = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(doc.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    text = "الجهة المصدرة: ${doc.issuer} • سنة الإصدار: ${doc.issueYear}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = RoyalBlue
                )
                Text("التصنيف: ${doc.category}", style = MaterialTheme.typography.bodySmall)
                Text("الملف الأصلي: ${doc.fileName} (${doc.fileType})", style = MaterialTheme.typography.bodySmall)
                if (doc.description.isNotBlank()) {
                    Text(doc.description, style = MaterialTheme.typography.bodyMedium)
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (loadingDocContent) "جارٍ تحميل النص المفهرس..." else openedDocContent.ifBlank { "لا يوجد نص مستخرج لهذه الوثيقة بعد." },
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(14.dp)
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun LibraryCategoryHeader(
    categoryTitle: String,
    itemCount: Int,
    accent: Color,
    isCollapsed: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onToggle)
            .testTag("library_category_header_$categoryTitle"),
        color = accent.copy(alpha = 0.11f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Folder,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = categoryTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = DeepNavy,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Surface(
                color = accent,
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = "$itemCount",
                    style = MaterialTheme.typography.labelMedium,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp)
                )
            }
            Icon(
                imageVector = if (isCollapsed) Icons.Default.ExpandMore else Icons.Default.ExpandLess,
                contentDescription = if (isCollapsed) "توسيع التصنيف" else "طي التصنيف",
                tint = DeepNavy
            )
        }
    }
}

@Composable
private fun NursingStandardCard(
    topic: QualityTopic,
    isExpanded: Boolean,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("standard_card_${topic.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (isFavorite) MaterialTheme.colorScheme.error.copy(alpha = 0.35f) else TurquoiseAccent.copy(alpha = 0.22f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Verified,
                    contentDescription = null,
                    tint = TurquoiseAccent,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = topic.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("favorite_toggle_${topic.id}")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (isFavorite) "إزالة من المفضلة" else "إضافة إلى المفضلة",
                        tint = if (isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (isExpanded) "إخفاء التفاصيل" else "عرض التفاصيل",
                    tint = RoyalBlue
                )
            }

            Surface(
                color = RoyalBlue.copy(alpha = 0.06f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "المعلومة الرسمية: ${topic.officialInfo}",
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = if (isExpanded) Int.MAX_VALUE else 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(10.dp)
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        color = TurquoiseAccent.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "التطبيق والتوضيح في كلية التمريض: ${topic.simplifiedExplanation}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    if (topic.referenceSource.isNotBlank()) {
                        Text(
                            text = "المرجع الموثق: ${topic.referenceSource}",
                            style = MaterialTheme.typography.bodySmall,
                            color = GoldAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryDocumentCard(doc: LibraryDocument, onClick: () -> Unit) {
    val dateFmt = remember { SimpleDateFormat("yyyy/MM/dd", Locale("ar")) }
    val dateLabel = doc.createdAt?.toDate()?.let { dateFmt.format(it) } ?: "حديثًا"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("doc_card_${doc.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.14f))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(color = RoyalBlue.copy(alpha = 0.12f), shape = RoundedCornerShape(8.dp)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Description, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(16.dp))
                            Text(doc.fileType, style = MaterialTheme.typography.labelMedium, color = RoyalBlue, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (doc.indexed) {
                        Surface(color = SuccessGreen.copy(alpha = 0.14f), shape = RoundedCornerShape(8.dp)) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(14.dp))
                                Text("مفهرسة في RAG (${doc.chunkCount} فقرة)", style = MaterialTheme.typography.labelSmall, color = SuccessGreen)
                            }
                        }
                    }
                }
                Text(doc.issueYear, style = MaterialTheme.typography.labelLarge, color = GoldAccent, fontWeight = FontWeight.Bold)
            }

            Text(doc.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("الجهة: ${doc.issuer}", style = MaterialTheme.typography.bodySmall, color = RoyalBlue)
            Text("التصنيف: ${doc.category}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (doc.description.isNotBlank()) {
                Text(doc.description, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Text("الملف: ${doc.fileName} • أضيفت: $dateLabel", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

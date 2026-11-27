package com.example.ui.screens

import android.content.Context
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.QBotEmptyState
import com.example.ui.components.QBotFooterSignature
import com.example.ui.components.QBotSectionHeader
import com.example.ui.theme.CreamGoldLight
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.MintAquaLight
import com.example.ui.theme.OutlineBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SkyLightTint
import com.example.ui.theme.TurquoiseAccent
import com.example.ui.theme.TurquoiseSoft

data class AcademicGlossaryTerm(
    val id: String,
    val arabicTerm: String,
    val englishTerm: String,
    val category: String,
    val simpleExplanation: String,
    val practicalExample: String
)

private object AcademicGlossaryCatalog {
    val categories = listOf(
        "الكل",
        "المفضلة",
        "الاعتماد والمعايير",
        "التعليم والتقييم",
        "التحسين والحوكمة",
        "التمريض والتدريب"
    )

    val terms = listOf(
        AcademicGlossaryTerm(
            id = "naqaae",
            arabicTerm = "الهيئة القومية لضمان جودة التعليم والاعتماد",
            englishTerm = "NAQAAE",
            category = "الاعتماد والمعايير",
            simpleExplanation = "الجهة الرسمية المسؤولة في مصر عن تقييم الجامعات والكليات والتأكد من التزامها بمعايير الجودة قبل منحها شهادة الاعتماد.",
            practicalExample = "عندما تتقدم كلية التمريض للاعتماد، يزورها فريق مراجعين من الهيئة للتحقق من المعامل والمقررات وكفاءة التدريب الإكلينيكي."
        ),
        AcademicGlossaryTerm(
            id = "accreditation",
            arabicTerm = "الاعتماد الأكاديمي",
            englishTerm = "Accreditation",
            category = "الاعتماد والمعايير",
            simpleExplanation = "اعتراف رسمي بأن الكلية أو البرنامج الدراسي يحقق مستويات ومعايير الجودة المطلوبة لإعداد خريج مؤهل لسوق العمل.",
            practicalExample = "حصول برنامج بكالوريوس التمريض على الاعتماد يعزز ثقة المستشفيات المحلية والدولية في خريجي الكلية."
        ),
        AcademicGlossaryTerm(
            id = "inst_vs_prog",
            arabicTerm = "الاعتماد المؤسسي والاعتماد البرامجي",
            englishTerm = "Institutional & Program Accreditation",
            category = "الاعتماد والمعايير",
            simpleExplanation = "الاعتماد المؤسسي يقيّم الكلية ككل (الإدارة، الموارد، المباني، الخطط)، أما البرامجي فيركّز على برنامج دراسي محدد كبرنامج بكالوريوس علوم التمريض.",
            practicalExample = "تستهدف الكلية استيفاء معايير المؤسسة كاملة إلى جانب معايير قطاع التمريض الخاصة بالبرنامج الأكاديمي."
        ),
        AcademicGlossaryTerm(
            id = "qa_unit",
            arabicTerm = "وحدة ضمان الجودة",
            englishTerm = "Quality Assurance Unit (QAU)",
            category = "التحسين والحوكمة",
            simpleExplanation = "الوحدة الداخلية داخل الكلية التي تتابع تنفيذ معايير الجودة، وتحلل استبيانات الطلاب، وتعد خطط التحسين وتنشر ثقافة الجودة.",
            practicalExample = "تنسق وحدة ضمان الجودة استطلاعات رأي الطلاب في نهاية كل فصل دراسي وترفع التوصيات للأقسام العلمية."
        ),
        AcademicGlossaryTerm(
            id = "ilos",
            arabicTerm = "مخرجات التعلم المستهدفة",
            englishTerm = "ILOs (Intended Learning Outcomes)",
            category = "التعليم والتقييم",
            simpleExplanation = "المعارف والمهارات الذهنية والعملية والمهنية التي يُفترض أن يتقنها الطالب بنجاح عند انتهاء دراسة المقرر أو البرنامج.",
            practicalExample = "في مقرر تمريض الباطنة والجراحة، تشمل المخرجات قدرة الطالب على تقييم العلامات الحيوية ووضع خطة رعاية تمريضية آمنة."
        ),
        AcademicGlossaryTerm(
            id = "course_specs",
            arabicTerm = "توصيف المقرر وتقرير المقرر",
            englishTerm = "Course Specs & Report",
            category = "التعليم والتقييم",
            simpleExplanation = "التوصيف هو خطة المقرر قبل التدريس (أهدافه وموضوعاته وطرق التقييم)، والتقرير هو تقييم ما تحقق فعليًا بعد انتهاء الفصل الدراسي.",
            practicalExample = "يستخدم أستاذ المقرر تقرير المقرر ونسب النجاح لاقتراح تطوير المحاضرات أو ساعات التدريب المعملية للدفعة التالية."
        ),
        AcademicGlossaryTerm(
            id = "self_study",
            arabicTerm = "الدراسة الذاتية",
            englishTerm = "Self-Study Report (SSR)",
            category = "الاعتماد والمعايير",
            simpleExplanation = "تقرير شامل تعدّه الكلية لتقييم أدائها بصدق وموضوعية مقارنة بمعايير الجودة، مع تحديد نقاط القوة والضعف وفرص التحسين.",
            practicalExample = "تشمل الدراسة الذاتية أدلة موثقة عن جودة المعامل، ونسب حضور الطلاب، وإنجازات البحث العلمي وخدمة المجتمع."
        ),
        AcademicGlossaryTerm(
            id = "pdca",
            arabicTerm = "دورة التحسين المستمر",
            englishTerm = "PDCA Cycle (Plan-Do-Check-Act)",
            category = "التحسين والحوكمة",
            simpleExplanation = "أسلوب عملي من أربع خطوات متكررة: خطّط للهدف، نفّذ الخطة، افحص النتائج وقِسها، ثم صحّح وطوّر الأداء باستمرار.",
            practicalExample = "إذا أظهرت النتائج صعوبة في مهارة حقن معينة، تُعدّل الكلية ساعات التدريب العملي وتعيد التقييم في المرة التالية."
        ),
        AcademicGlossaryTerm(
            id = "kpis",
            arabicTerm = "مؤشرات الأداء الرئيسية",
            englishTerm = "KPIs (Key Performance Indicators)",
            category = "التحسين والحوكمة",
            simpleExplanation = "أرقام ونسب قابلة للقياس توضح مدى نجاح الكلية في تحقيق أهدافها (مثل نسبة رضا الطلاب أو نسبة توظيف الخريجين).",
            practicalExample = "ارتفاع نسبة رضا الطلاب عن التدريب الإكلينيكي من 75% إلى 90% يُعد مؤشر أداء إيجابيًا."
        ),
        AcademicGlossaryTerm(
            id = "rubric",
            arabicTerm = "معايير التقييم المتدرجة (الروبرك)",
            englishTerm = "Assessment Rubric",
            category = "التعليم والتقييم",
            simpleExplanation = "جدول واضح يحدد الدرجات والمستويات المطلوبة لتقييم أداء الطالب في المهارات العملية أو الأبحاث بشكل عادل وموضوعي.",
            practicalExample = "في اختبار OSCE العملي، يحدد الروبرك درجة كل خطوة مثل تعقيم اليدين، تعريف المريض، ودقة تنفيذ الإجراء التمريضي."
        ),
        AcademicGlossaryTerm(
            id = "osce",
            arabicTerm = "الامتحان السريري الموضوعي المنظم",
            englishTerm = "OSCE",
            category = "التمريض والتدريب",
            simpleExplanation = "نظام تقييم عملي يمر فيه الطالب على محطات سريرية محددة الوقت لتقييم مهاراته التمريضية والتواصلية بعدالة ودقة.",
            practicalExample = "محطة لقياس ضغط الدم والتثقيف الصحي لمريض، ومحطة أخرى للتعامل مع حالات الطوارئ أو مكافحة العدوى."
        ),
        AcademicGlossaryTerm(
            id = "ebp",
            arabicTerm = "الممارسة التمريضية المبنية على الدليل",
            englishTerm = "Evidence-Based Practice (EBP)",
            category = "التمريض والتدريب",
            simpleExplanation = "اتخاذ القرارات التمريضية بناءً على أحدث الأبحاث العلمية الموثوقة مع الخبرة الإكلينيكية واحتياجات المريض.",
            practicalExample = "اختيار أحدث بروتوكول علمي مثبت للوقاية من قرح الفراش أو عدوى القسطرة الوريدية."
        ),
        AcademicGlossaryTerm(
            id = "sops",
            arabicTerm = "إجراءات التشغيل القياسية",
            englishTerm = "SOPs (Standard Operating Procedures)",
            category = "التحسين والحوكمة",
            simpleExplanation = "تعليمات مكتوبة وموحدة توضح الخطوات الصحيحة خطوة بخطوة لأداء أي عمل إداري أو معملي أو تمريضي بأمان وجودة.",
            practicalExample = "وجود دليل إجراءات قياسي لطريقة تعقيم الأدوات داخل معامل التمريض أو التعامل مع شكاوى ومقترحات الطلاب."
        ),
        AcademicGlossaryTerm(
            id = "benchmarking",
            arabicTerm = "المرجعية القياسية (المقارنة المرجعية)",
            englishTerm = "Benchmarking",
            category = "الاعتماد والمعايير",
            simpleExplanation = "مقارنة أداء الكلية وبرامجها بأفضل الكليات المناظرة محليًا أو عالميًا للاستفادة من خبراتها والوصول لمستويات أعلى.",
            practicalExample = "مقارنة لائحة الساعات المعتمدة والتدريب الإكلينيكي بكلية التمريض مع معايير قطاع التمريض وكليات رائدة."
        ),
        AcademicGlossaryTerm(
            id = "academic_advising",
            arabicTerm = "الإرشاد الأكاديمي",
            englishTerm = "Academic Advising",
            category = "التعليم والتقييم",
            simpleExplanation = "توجيه مستمر يقدمه عضو هيئة التدريس للطالب لمساعدته في اختيار المقررات، تنظيم الدراسة، وتجاوز أي صعوبات أكاديمية.",
            practicalExample = "تخصيص مرشد أكاديمي لكل مجموعة طلاب لمتابعة تقدمهم الدراسي وتقديم الدعم قبل فترات التسجيل والامتحانات."
        ),
        AcademicGlossaryTerm(
            id = "student_feedback",
            arabicTerm = "التغذية الراجعة واستطلاعات الرأي",
            englishTerm = "Student Feedback",
            category = "التعليم والتقييم",
            simpleExplanation = "آراء الطلاب وملاحظاتهم حول المقررات، وأساليب التدريس، والتدريب الميداني؛ وتُعد مدخلًا أساسيًا لتطوير العملية التعليمية.",
            practicalExample = "مشاركة الطالب في استبيان تقييم المقرر تساعد في تحسين جودة الشرح أو توفير أجهزة إضافية في المعامل."
        ),
        AcademicGlossaryTerm(
            id = "corrective_plan",
            arabicTerm = "خطة التحسين والتعزيز",
            englishTerm = "Corrective & Enhancement Plan",
            category = "التحسين والحوكمة",
            simpleExplanation = "خطة عملية محددة بمواعيد ومسؤولين لمعالجة أي نقاط ضعف تم رصدها وتعزيز نقاط القوة للحفاظ على التميز.",
            practicalExample = "جدولة ورش تدريبية إضافية للطلاب في مهارات الإسعافات الأولية بناءً على نتائج التقييم الفصلي."
        ),
        AcademicGlossaryTerm(
            id = "patient_safety",
            arabicTerm = "ثقافة سلامة المرضى ومكافحة العدوى",
            englishTerm = "Patient Safety Culture",
            category = "التمريض والتدريب",
            simpleExplanation = "مجموعة الممارسات والالتزامات التي تحمي المريض من أي أخطاء دوائية أو عدوى مكتسبة أثناء تقديم الرعاية الصحية.",
            practicalExample = "تطبيق قاعدة التحقق المزدوج من الدواء وغسل الأيدي في اللحظات الخمس الموصى بها عالميًا."
        ),
        AcademicGlossaryTerm(
            id = "governance",
            arabicTerm = "الحوكمة والشفافية المؤسسية",
            englishTerm = "Governance & Transparency",
            category = "التحسين والحوكمة",
            simpleExplanation = "وضوح القوانين واللوائح، وتحديد الصلاحيات والمسؤوليات، وإتاحة المعلومات والقرارات بعدالة للطلاب وأعضاء الكلية.",
            practicalExample = "إعلان لائحة التظلمات ومعايير توزيع الدرجات وقواعد التدريب بوضوح لجميع الطلاب منذ بداية العام الجامعي."
        ),
        AcademicGlossaryTerm(
            id = "peer_review",
            arabicTerm = "المراجعة الداخلية والخارجية",
            englishTerm = "Internal & External Peer Review",
            category = "الاعتماد والمعايير",
            simpleExplanation = "فحص دوري للملفات والمقررات وجودة الامتحانات يقوم به خبراء من داخل الكلية أو مراجعون مستقلون من خارجها لضمان الجودة.",
            practicalExample = "مراجعة ورقة الامتحان من مراجع خارجي للتأكد من تغطيتها لمخرجات التعلم المستهدفة ومناسبتها لمستوى الطلاب."
        )
    )
}

private fun normalizeArabicForSearch(text: String): String {
    return text.lowercase()
        .replace('أ', 'ا')
        .replace('إ', 'ا')
        .replace('آ', 'ا')
        .replace('ة', 'ه')
        .replace('ى', 'ي')
        .replace(Regex("[\u064B-\u065F]"), "")
        .trim()
}

@Composable
fun GlossaryScreen(
    onAskQBot: (String) -> Unit
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val prefs = remember(context) {
        context.applicationContext.getSharedPreferences("qbot_glossary_prefs", Context.MODE_PRIVATE)
    }
    var favoriteIds by remember {
        mutableStateOf(prefs.getStringSet("favorite_glossary_ids", emptySet())?.toSet() ?: emptySet())
    }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("الكل") }
    var expandedTermId by rememberSaveable { mutableStateOf<String?>(null) }

    fun toggleFavorite(termId: String) {
        val updated = if (favoriteIds.contains(termId)) favoriteIds - termId else favoriteIds + termId
        favoriteIds = updated
        prefs.edit().putStringSet("favorite_glossary_ids", updated).apply()
    }

    val normalizedQuery = remember(searchQuery) { normalizeArabicForSearch(searchQuery) }
    val filteredTerms = remember(normalizedQuery, selectedCategory, favoriteIds) {
        AcademicGlossaryCatalog.terms.filter { term ->
            val matchesCategory = when (selectedCategory) {
                "الكل" -> true
                "المفضلة" -> favoriteIds.contains(term.id)
                else -> term.category == selectedCategory
            }
            val matchesSearch = if (normalizedQuery.isBlank()) {
                true
            } else {
                normalizeArabicForSearch(term.arabicTerm).contains(normalizedQuery) ||
                    normalizeArabicForSearch(term.englishTerm).contains(normalizedQuery) ||
                    normalizeArabicForSearch(term.simpleExplanation).contains(normalizedQuery) ||
                    normalizeArabicForSearch(term.category).contains(normalizedQuery)
            }
            matchesCategory && matchesSearch
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .testTag("glossary_screen")
    ) {
        // Pinned Search & Category Filter Header
        Surface(
            color = PureWhite.copy(alpha = 0.94f),
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QBotSectionHeader(
                    title = stringResource(R.string.glossary_title),
                    subtitle = stringResource(R.string.glossary_subtitle),
                    icon = Icons.Default.AutoStories
                )

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("ابحث بالعربي أو الإنجليزي (مثل: الاعتماد، ILOs، PDCA)...") },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = RoyalBlue)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.testTag("glossary_search_clear")
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "مسح البحث")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalBlue,
                        unfocusedBorderColor = OutlineBlue,
                        focusedContainerColor = PureWhite,
                        unfocusedContainerColor = SkyLightTint.copy(alpha = 0.45f)
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("glossary_search_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AcademicGlossaryCatalog.categories.forEach { category ->
                        val isSelected = selectedCategory == category
                        val label = if (category == "المفضلة") "المفضلة (${favoriteIds.size})" else category
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCategory = category },
                            label = { Text(label, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                            leadingIcon = if (category == "المفضلة") {
                                {
                                    Icon(
                                        imageVector = Icons.Default.Favorite,
                                        contentDescription = null,
                                        tint = if (isSelected) PureWhite else GoldAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalBlue,
                                selectedLabelColor = PureWhite
                            ),
                            modifier = Modifier.testTag("glossary_filter_$category")
                        )
                    }
                }

                Text(
                    text = "يعرض ${filteredTerms.size} من أصل ${AcademicGlossaryCatalog.terms.size} مصطلحًا — اضغط على أي بطاقة لعرض المثال العملي",
                    style = MaterialTheme.typography.labelSmall,
                    color = RoyalBlue
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (filteredTerms.isEmpty()) {
                item {
                    QBotEmptyState(
                        title = if (selectedCategory == "المفضلة") "لا توجد مصطلحات محفوظة في المفضلة" else "لم يتم العثور على مصطلح مطابق",
                        message = if (selectedCategory == "المفضلة") {
                            "اضغط على أيقونة القلب بجانب أي مصطلح لحفظه والرجوع إليه سريعًا."
                        } else {
                            "جرّب البحث بكلمة أخرى أو اختر تصنيف «الكل» لاستعراض جميع المصطلحات."
                        },
                        modifier = Modifier.widthIn(max = 760.dp)
                    )
                }
            } else {
                items(filteredTerms, key = { it.id }) { term ->
                    val isExpanded = expandedTermId == term.id
                    val isFav = favoriteIds.contains(term.id)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 760.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { expandedTermId = if (isExpanded) null else term.id }
                            .testTag("glossary_card_${term.id}"),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isExpanded) TurquoiseAccent.copy(alpha = 0.65f) else OutlineBlue
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (isExpanded) 4.dp else 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        color = SkyLightTint,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.2f))
                                    ) {
                                        Text(
                                            text = term.englishTerm,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = RoyalBlue,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Surface(
                                        color = CreamGoldLight,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = term.category,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DeepNavy,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { toggleFavorite(term.id) },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("glossary_fav_${term.id}")
                                    ) {
                                        Icon(
                                            imageVector = if (isFav) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                                            contentDescription = if (isFav) "إزالة من المفضلة" else "إضافة للمفضلة",
                                            tint = if (isFav) GoldAccent else RoyalBlue.copy(alpha = 0.6f)
                                        )
                                    }
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = if (isExpanded) "إخفاء التفاصيل" else "عرض المثال العملي",
                                        tint = TurquoiseAccent
                                    )
                                }
                            }

                            Text(
                                text = term.arabicTerm,
                                style = MaterialTheme.typography.titleMedium,
                                color = DeepNavy,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = term.simpleExplanation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = DeepNavy.copy(alpha = 0.9f)
                            )

                            AnimatedVisibility(visible = isExpanded) {
                                Column(
                                    modifier = Modifier.padding(top = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    HorizontalDivider(color = OutlineBlue.copy(alpha = 0.6f))
                                    Surface(
                                        color = MintAquaLight,
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, TurquoiseAccent.copy(alpha = 0.35f))
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Surface(
                                                color = TurquoiseSoft,
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Lightbulb,
                                                    contentDescription = null,
                                                    tint = TurquoiseAccent,
                                                    modifier = Modifier
                                                        .padding(6.dp)
                                                        .size(18.dp)
                                                )
                                            }
                                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(
                                                    text = "مثال تطبيقي في كلية التمريض",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = RoyalBlue,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = term.practicalExample,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = DeepNavy
                                                )
                                            }
                                        }
                                    }

                                    FilledTonalButton(
                                        onClick = {
                                            onAskQBot("اشرح لي مصطلح «${term.arabicTerm}» (${term.englishTerm}) بمزيد من التفصيل وأعطني أمثلة لطلاب كلية التمريض.")
                                        },
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = RoyalBlue,
                                            contentColor = PureWhite
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("glossary_ask_${term.id}")
                                    ) {
                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.size(6.dp))
                                        Text("اسأل Q-BOT للتوسع في المصطلح")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                QBotFooterSignature(modifier = Modifier.widthIn(max = 760.dp))
            }
        }
    }
}

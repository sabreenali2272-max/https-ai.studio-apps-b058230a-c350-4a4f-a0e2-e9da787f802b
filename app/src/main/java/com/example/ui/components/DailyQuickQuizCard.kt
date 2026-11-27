package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CreamGoldLight
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.ErrorSoft
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.MintAquaLight
import com.example.ui.theme.OutlineBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SkyLightTint
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessSoft
import com.example.ui.theme.TurquoiseAccent
import com.example.ui.theme.TurquoiseSoft
import kotlinx.coroutines.delay
import java.util.TimeZone

data class DailyQuickQuestion(
    val id: String,
    val standardTag: String,
    val questionText: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val correctPoints: Long = 15L,
    val participationPoints: Long = 5L
)

data class DailyQuickQuizAnswerState(
    val answeredDayKey: Long = -1L,
    val selectedOptionIndex: Int = -1,
    val wasCorrect: Boolean = false,
    val pointsAwarded: Long = 0L,
    val streakDays: Int = 0
)

object DailyQuickQuizBank {
    private const val MILLIS_PER_DAY = 86_400_000L

    val questions: List<DailyQuickQuestion> = listOf(
        DailyQuickQuestion(
            id = "dq_naqaae_role",
            standardTag = "معيار الاعتماد القومي",
            questionText = "ما الجهة الرسمية المختصة بمنح الاعتماد الأكاديمي للمؤسسات والبرامج الجامعية في مصر؟",
            options = listOf(
                "الهيئة القومية لضمان جودة التعليم والاعتماد (NAQAAE)",
                "إدارة شؤون الطلاب المركزية فقط",
                "مجلس اتحاد الطلاب بالجامعة"
            ),
            correctIndex = 0,
            explanation = "تُعد الهيئة القومية لضمان جودة التعليم والاعتماد (NAQAAE) المرجعية الوطنية المسؤولة عن تقييم واعتماد الكليات والبرامج."
        ),
        DailyQuickQuestion(
            id = "dq_program_vs_inst",
            standardTag = "أنواع الاعتماد",
            questionText = "أي نوع من الاعتماد يركّز على تقييم برنامج «بكالوريوس علوم التمريض» تحديدًا من حيث المقررات والتدريب الإكلينيكي؟",
            options = listOf(
                "الاعتماد المالي فقط",
                "الاعتماد البرامجي",
                "الاعتماد الإنشائي للمباني"
            ),
            correctIndex = 1,
            explanation = "الاعتماد البرامجي يختص بتقييم البرنامج الدراسي ومخرجاته وتدريبه العملي، بينما الاعتماد المؤسسي يقيّم الكلية ككل."
        ),
        DailyQuickQuestion(
            id = "dq_ilos",
            standardTag = "التعليم والتعلم",
            questionText = "ماذا يقيس مصطلح «مخرجات التعلم المستهدفة» (ILOs) في توصيف المقرر التمريضي؟",
            options = listOf(
                "عدد الصفحات في الكتاب الجامعي",
                "المعارف والمهارات التي يجب أن يتقنها الطالب بنهاية المقرر",
                "مواعيد العطلات الرسمية خلال الفصل الدراسي"
            ),
            correctIndex = 1,
            explanation = "تحدد ILOs بدقة ما يكتسبه الطالب من معارف ومهارات ذهنية وعملية ومهنية عند إتمام المقرر."
        ),
        DailyQuickQuestion(
            id = "dq_pdca",
            standardTag = "التحسين المستمر",
            questionText = "في دورة التحسين المستمر (PDCA)، ماذا تأتي مباشرة بعد خطوة «التنفيذ» (Do)؟",
            options = listOf(
                "الفحص والقياس (Check)",
                "إلغاء الخطة فورًا",
                "تجاهل نتائج الطلاب"
            ),
            correctIndex = 0,
            explanation = "تسير دورة التحسين بالترتيب: خطط (Plan) ← نفّذ (Do) ← افحص وقِس النتائج (Check) ← صحّح وطوّر (Act)."
        ),
        DailyQuickQuestion(
            id = "dq_student_feedback",
            standardTag = "الشراكة الطلابية",
            questionText = "ما الفائدة المباشرة من مشاركة طلاب التمريض بموضوعية في استبيانات تقييم المقررات؟",
            options = listOf(
                "لا توجد فائدة عملية منها",
                "تحديد نقاط القوة ومعالجة تحديات التدريس والتدريب العملي",
                "استبدال الامتحانات النهائية بالاستبيانات"
            ),
            correctIndex = 1,
            explanation = "تُحلل وحدة ضمان الجودة نتائج الاستبيانات لرفع توصيات تطوير حقيقية للمقررات والمعامل والتدريب الإكلينيكي."
        ),
        DailyQuickQuestion(
            id = "dq_self_study",
            standardTag = "الدراسة الذاتية",
            questionText = "ما الهدف الرئيسي من إعداد تقرير «الدراسة الذاتية» للكلية؟",
            options = listOf(
                "تقييم الأداء بموضوعية مقارنة بمعايير الاعتماد وتحديد خطط التحسين",
                "حصر أسماء الخريجين الجدد فقط",
                "نشر أخبار الأنشطة الرياضية"
            ),
            correctIndex = 0,
            explanation = "الدراسة الذاتية هي مرآة الكلية التي توثق نقاط القوة والضعف وخطط التطوير استعدادًا لزيارة الاعتماد."
        ),
        DailyQuickQuestion(
            id = "dq_osce",
            standardTag = "التقويم والامتحانات",
            questionText = "لماذا تُستخدم اختبارات (OSCE) ومعايير التقييم المتدرجة (Rubrics) في التدريب التمريضي؟",
            options = listOf(
                "لإطالة وقت الامتحان دون سبب",
                "لضمان العدالة والموضوعية في تقييم المهارات السريرية بدقة",
                "لإلغاء الجانب النظري من التمريض"
            ),
            correctIndex = 1,
            explanation = "الامتحان السريري الموضوعي المنظم مع قوائم المراجعة المتدرجة يضمن تقييم كل طالب وفق معايير واضحة وعادلة."
        ),
        DailyQuickQuestion(
            id = "dq_advising",
            standardTag = "الطلاب والخريجون",
            questionText = "كيف يسهم «الإرشاد الأكاديمي» في تحقيق معايير جودة التعليم بكلية التمريض؟",
            options = listOf(
                "بتوجيه الطالب أكاديميًا ومساعدته مبكرًا على تجاوز صعوبات الدراسة",
                "بتحديد الزي الجامعي فقط",
                "بإعفاء الطالب من حضور المعامل"
            ),
            correctIndex = 0,
            explanation = "الإرشاد الأكاديمي الفعّال يقلل التعثر الدراسي ويدعم الطالب في التخطيط لمساره التعليمي والمهني."
        ),
        DailyQuickQuestion(
            id = "dq_patient_safety",
            standardTag = "معايير قطاع التمريض",
            questionText = "أي ممارسة تمريضية تُعد ركيزة أساسية في معايير سلامة المرضى ومكافحة العدوى أثناء التدريب؟",
            options = listOf(
                "الالتزام بغسل الأيدي في اللحظات الخمس وبروتوكولات التعقيم",
                "مشاركة الأدوات دون تعقيم لتوفير الوقت",
                "الاعتماد على الذاكرة في إعطاء الأدوية"
            ),
            correctIndex = 0,
            explanation = "الالتزام ببروتوكولات مكافحة العدوى والتحقق المزدوج من الدواء أساس جودة الرعاية التمريضية وسلامة المرضى."
        ),
        DailyQuickQuestion(
            id = "dq_ebp",
            standardTag = "البحث العلمي والجودة",
            questionText = "ماذا تعني «الممارسة التمريضية المبنية على الدليل» (Evidence-Based Practice)؟",
            options = listOf(
                "اتخاذ القرار التمريضي استنادًا لأحدث الأبحاث الموثوقة والخبرة السريرية",
                "اتباع العادات القديمة دون مراجعة علمية",
                "استخدام مصطلحات إنجليزية دون تطبيق"
            ),
            correctIndex = 0,
            explanation = "الجمع بين الدليل البحثي الموثوق والخبرة الإكلينيكية واحتياجات المريض يرفع جودة الرعاية ويحد من الأخطاء."
        ),
        DailyQuickQuestion(
            id = "dq_kpis",
            standardTag = "القيادة والحوكمة",
            questionText = "ما دور «مؤشرات الأداء الرئيسية» (KPIs) في متابعة خطة الكلية الاستراتيجية؟",
            options = listOf(
                "قياس مدى تحقق الأهداف بأرقام ونسب موضوعية قابلة للمقارنة",
                "تزيين لوحات الإعلانات فقط",
                "تأجيل اتخاذ القرارات الإدارية"
            ),
            correctIndex = 0,
            explanation = "مؤشرات الأداء توفر قياسًا رقميًا واضحًا للتقدم في معدلات النجاح، ورضا المستفيدين، وكفاءة الخريجين."
        ),
        DailyQuickQuestion(
            id = "dq_qa_unit",
            standardTag = "وحدة ضمان الجودة",
            questionText = "من الذي تقع على عاتقه مسؤولية نشر ثقافة الجودة داخل كلية التمريض؟",
            options = listOf(
                "فريق وحدة ضمان الجودة بمفرده",
                "مسؤولية جماعية يشارك فيها الطلاب وأعضاء هيئة التدريس والإدارة",
                "المراجع الخارجي عند الزيارة فقط"
            ),
            correctIndex = 1,
            explanation = "الجودة ثقافة وممارسة يومية يتكامل فيها دور الطالب الواعي مع عضو هيئة التدريس والقيادة والإدارة."
        ),
        DailyQuickQuestion(
            id = "dq_peer_review",
            standardTag = "المراجعة والتحقق",
            questionText = "لماذا تُراجع أوراق الامتحانات بواسطة مراجع داخلي وخارجي؟",
            options = listOf(
                "لضمان مطابقة الأسئلة لمخرجات التعلم المستهدفة ومستوى الطلاب",
                "لتقليل عدد الأسئلة عشوائيًا",
                "لتأخير إعلان النتائج"
            ),
            correctIndex = 0,
            explanation = "المراجعة المستقلة تتحقق من مصداقية التقييم وشموله لمخرجات التعلم وتوازن مستويات الصعوبة."
        ),
        DailyQuickQuestion(
            id = "dq_sops",
            standardTag = "النظم والإجراءات",
            questionText = "ما أهمية وجود «إجراءات تشغيل قياسية» (SOPs) موثقة في معامل التمريض والوحدات الإدارية؟",
            options = listOf(
                "توحيد خطوات الأداء الآمن وتقليل التفاوت والأخطاء البشرية",
                "زيادة الأوراق دون تطبيق",
                "منع تدريب الطلاب الجدد"
            ),
            correctIndex = 0,
            explanation = "الأدلة الإجرائية القياسية توضح الخطوات الدقيقة لكل إجراء، مما يضمن الاتساق والسلامة والجودة المستدامة."
        )
    )

    fun currentDayKey(
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long = (nowMillis + timeZone.getOffset(nowMillis)) / MILLIS_PER_DAY

    fun questionForDay(dayKey: Long): DailyQuickQuestion {
        val size = questions.size
        val idx = (((dayKey % size) + size) % size).toInt()
        return questions[idx]
    }
}

@Composable
fun DailyQuickQuizCard(
    answerState: DailyQuickQuizAnswerState,
    onSubmitAnswer: (dayKey: Long, selectedIndex: Int, question: DailyQuickQuestion) -> Unit,
    onAskQBot: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var currentDayKey by remember { mutableLongStateOf(DailyQuickQuizBank.currentDayKey()) }

    LaunchedEffect(currentDayKey) {
        val waitMillis = DailyQualityTips.millisUntilNext24hChange()
        delay(waitMillis)
        currentDayKey = DailyQuickQuizBank.currentDayKey()
    }

    val question = remember(currentDayKey) { DailyQuickQuizBank.questionForDay(currentDayKey) }
    val alreadyAnsweredToday = answerState.answeredDayKey == currentDayKey

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_quick_quiz_card"),
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.28f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(PureWhite, SkyLightTint, MintAquaLight)
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            color = RoyalBlue.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.3f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = null,
                                tint = RoyalBlue,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.quick_quality_quiz_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = DeepNavy,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = question.standardTag,
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalBlue,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (answerState.streakDays > 0) {
                            Surface(
                                color = CreamGoldLight,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = GoldAccent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "${answerState.streakDays}ي",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DeepNavy,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Surface(
                            color = GoldSoft,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = stringResource(R.string.quick_quiz_daily_badge),
                                style = MaterialTheme.typography.labelSmall,
                                color = DeepNavy,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Question Box
                Surface(
                    color = PureWhite.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, OutlineBlue)
                ) {
                    Text(
                        text = question.questionText,
                        style = MaterialTheme.typography.titleSmall,
                        color = DeepNavy,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                            .testTag("daily_quiz_question_text")
                    )
                }

                // Answer Options
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    question.options.forEachIndexed { idx, optionText ->
                        val isChosen = alreadyAnsweredToday && answerState.selectedOptionIndex == idx
                        val isCorrectOption = idx == question.correctIndex

                        val containerColor = when {
                            !alreadyAnsweredToday -> PureWhite
                            isCorrectOption -> SuccessSoft
                            isChosen -> ErrorSoft
                            else -> PureWhite.copy(alpha = 0.7f)
                        }
                        val borderColor = when {
                            !alreadyAnsweredToday -> RoyalBlue.copy(alpha = 0.28f)
                            isCorrectOption -> SuccessGreen
                            isChosen -> ErrorCrimson
                            else -> OutlineBlue
                        }
                        val icon = when {
                            !alreadyAnsweredToday -> Icons.Default.RadioButtonUnchecked
                            isCorrectOption -> Icons.Default.CheckCircle
                            isChosen -> Icons.Default.Cancel
                            else -> Icons.Default.RadioButtonUnchecked
                        }
                        val iconTint = when {
                            !alreadyAnsweredToday -> RoyalBlue
                            isCorrectOption -> SuccessGreen
                            isChosen -> ErrorCrimson
                            else -> OutlineBlue
                        }

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(enabled = !alreadyAnsweredToday) {
                                    onSubmitAnswer(currentDayKey, idx, question)
                                }
                                .testTag("daily_quiz_option_$idx"),
                            color = containerColor,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, borderColor)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = iconTint,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = optionText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DeepNavy,
                                    fontWeight = if (isChosen || (alreadyAnsweredToday && isCorrectOption)) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Result & Educational Explanation after Answering
                AnimatedVisibility(visible = alreadyAnsweredToday) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            color = if (answerState.wasCorrect) SuccessSoft else CreamGoldLight,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                1.dp,
                                if (answerState.wasCorrect) SuccessGreen.copy(alpha = 0.5f) else GoldAccent.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("daily_quiz_result_banner")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = if (answerState.wasCorrect) {
                                        "أحسنت! إجابة صحيحة (+${answerState.pointsAwarded} نقطة جودة)"
                                    } else {
                                        "محاولة رائعة! تم منحك +${answerState.pointsAwarded} نقاط تشجيعية للمشاركة"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (answerState.wasCorrect) SuccessGreen else DeepNavy,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = question.explanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DeepNavy
                                )
                            }
                        }

                        FilledTonalButton(
                            onClick = {
                                onAskQBot("اشرح لي أكثر عن سؤال اليوم في الاعتماد الأكاديمي: «${question.questionText}» وكيف نطبقه في كلية التمريض؟")
                            },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = RoyalBlue,
                                contentColor = PureWhite
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("daily_quiz_ask_qbot_button")
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("تعمّق مع Q-BOT في هذا المعيار")
                        }
                    }
                }

                if (!alreadyAnsweredToday) {
                    Surface(
                        color = TurquoiseSoft.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "اختر الإجابة الصحيحة لكسب +${question.correctPoints} نقطة فورية (أو +${question.participationPoints} نقاط تشجيعية للمشاركة).",
                            style = MaterialTheme.typography.labelSmall,
                            color = DeepNavy,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

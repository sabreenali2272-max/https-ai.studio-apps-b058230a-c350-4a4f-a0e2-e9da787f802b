package com.example.ui.components

import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CreamGoldLight
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.MintAquaLight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SkyLightTint
import com.example.ui.theme.TurquoiseAccent
import com.example.ui.theme.TurquoiseSoft
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DailyQualityTips {
    private const val MILLIS_PER_DAY = 86_400_000L

    data class QualityTip(
        val id: Int,
        val category: String,
        val title: String,
        val body: String
    )

    val all: List<QualityTip> = listOf(
        QualityTip(
            id = 1,
            category = "دورة التحسين المستمر PDCA",
            title = "خطط، نفّذ، افحص، صحّح",
            body = "اجعل دورة التحسين المستمر أسلوب عملك اليومي: حدّد هدفًا واضحًا قبل البدء، قِس النتائج بموضوعية، واستفد من الملاحظات لتطوير الأداء في الخطوة التالية."
        ),
        QualityTip(
            id = 2,
            category = "التعليم والتعلم",
            title = "اقرأ توصيف المقرر ومخرجات التعلم",
            body = "معرفتك بمخرجات التعلم المستهدفة (ILOs) منذ الأسبوع الأول تمنحك خريطة واضحة لما يجب إتقانه معرفيًا ومهاريًا وعمليًا في كل مقرر تمريضي."
        ),
        QualityTip(
            id = 3,
            category = "صوت الطالب والشراكة",
            title = "رأيك في الاستبيان يصنع التطوير",
            body = "تعبئة استبيانات تقييم المقررات والتدريب بموضوعية وشفافية تساعد وحدة ضمان الجودة على رصد نقاط القوة ومعالجة أي تحديات تعليمية بسرعة."
        ),
        QualityTip(
            id = 4,
            category = "التدريب الإكلينيكي",
            title = "ربط النظرية بالممارسة السريرية",
            body = "التدريب المعملي والإكلينيكي الدقيق قبل التعامل المباشر مع المرضى هو الركيزة الأساسية لجودة الرعاية التمريضية وسلامة المريض."
        ),
        QualityTip(
            id = 5,
            category = "سلامة المرضى",
            title = "الالتزام ببروتوكولات مكافحة العدوى",
            body = "الالتزام الصارم بغسل الأيدي وارتداء الواقيات الشخصية والتخلص الآمن من النفايات الطبية يمثل أسمى صور الجودة المهنية في التمريض."
        ),
        QualityTip(
            id = 6,
            category = "التوثيق والأدلة",
            title = "ما لا يُوثَّق لا يمكن قياس أثره",
            body = "التوثيق الدقيق للأنشطة التدريبية، وسجلات الإرشاد الأكاديمي، والخطط التصحيحية يحفظ الحقوق ويثبت التزام الكلية بمعايير الاعتماد القومية."
        ),
        QualityTip(
            id = 7,
            category = "الإرشاد الأكاديمي",
            title = "تواصل دوري مع مرشدك الأكاديمي",
            body = "اللقاءات المنتظمة مع المرشد الأكاديمي تمنحك دعمًا مبكرًا في اختيار المقررات، وتنظيم وقت الدراسة، وتجاوز أي صعوبات أكاديمية."
        ),
        QualityTip(
            id = 8,
            category = "أخلاقيات المهنة",
            title = "السرية والاحترام جوهر الجودة الإنسانية",
            body = "حماية خصوصية المريض، والتواصل اللطيف الواضح مع الأسرة، والالتزام بميثاق الشرف المهني ترفع جودة الخدمة الصحية وتكسب ثقة المجتمع."
        ),
        QualityTip(
            id = 9,
            category = "التقويم والامتحانات",
            title = "العدالة والشفافية في التقييم",
            body = "مواصفات الورقة الامتحانية ومعايير التصحيح الواضحة (Rubrics) تضمن قياسًا عادلًا ودقيقًا لمستوى تحصيل الطالب ومهاراته السريرية."
        ),
        QualityTip(
            id = 10,
            category = "المهارات البحثية",
            title = "الممارسة المبنية على الدليل العلمي",
            body = "اعتماد القرارات التمريضية على أحدث الأبحاث الموثوقة والمصادر العلمية المعتمدة يرتقي بكفاءة الخريج ويعزز التميز الأكاديمي."
        ),
        QualityTip(
            id = 11,
            category = "ثقافة التميّز",
            title = "الجودة مسؤولية جماعية وليست مهمة فرد",
            body = "نجاح منظومة الجودة يتكامل بتعاون الطالب وعضو هيئة التدريس والجهاز الإداري والقيادة الأكاديمية لتحقيق رسالة كلية التمريض."
        ),
        QualityTip(
            id = 12,
            category = "الاستعداد للاعتماد",
            title = "معايير NAQAAE بوصلة الجودة الوطنية",
            body = "تطبيق معايير الهيئة القومية لضمان جودة التعليم والاعتماد يضمن حصول الطالب على تعليم تنافسي معترف به محليًا وإقليميًا."
        ),
        QualityTip(
            id = 13,
            category = "الابتكار والتحول الرقمي",
            title = "استثمر الأدوات الذكية في التعلّم",
            body = "استخدام المنصات التفاعلية والذكاء الاصطناعي المسؤول في المراجعة واستكشاف المعايير يختصر الوقت ويرسّخ الفهم العميق."
        ),
        QualityTip(
            id = 14,
            category = "إدارة المخاطر والأزمات",
            title = "الاستعداد والوقاية قبل وقوع الخطأ",
            body = "الإبلاغ الإيجابي عن أي معوقات في القاعات أو المعامل وتعلّم خطط الإخلاء والسلامة المهنية يحميان الجميع ويحققان معيار الموارد الآمنة."
        )
    )

    fun tipForTime(
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): QualityTip {
        val localEpochDay = (nowMillis + timeZone.getOffset(nowMillis)) / MILLIS_PER_DAY
        val size = all.size
        val index = (((localEpochDay % size) + size) % size).toInt()
        return all[index]
    }

    fun millisUntilNext24hChange(
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val localMillis = nowMillis + timeZone.getOffset(nowMillis)
        val currentDay = localMillis / MILLIS_PER_DAY
        val nextDayStartLocal = (currentDay + 1L) * MILLIS_PER_DAY
        return (nextDayStartLocal - localMillis + 1_000L).coerceAtLeast(1_000L)
    }

    fun formattedArabicDate(nowMillis: Long = System.currentTimeMillis()): String {
        val formatter = SimpleDateFormat("EEEE d MMMM", Locale("ar", "EG"))
        return formatter.format(Date(nowMillis))
    }
}

@Composable
fun DailyQualityTipCard(
    onAskQBotAboutTip: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(currentTimeMillis) {
        val waitMillis = DailyQualityTips.millisUntilNext24hChange(currentTimeMillis)
        delay(waitMillis)
        currentTimeMillis = System.currentTimeMillis()
    }

    val currentTip = remember(currentTimeMillis) {
        DailyQualityTips.tipForTime(currentTimeMillis)
    }
    val dateLabel = remember(currentTimeMillis) {
        DailyQualityTips.formattedArabicDate(currentTimeMillis)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_quality_tip_card"),
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, TurquoiseAccent.copy(alpha = 0.35f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(PureWhite, MintAquaLight, SkyLightTint)
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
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
                            color = TurquoiseSoft,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, TurquoiseAccent.copy(alpha = 0.4f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = TurquoiseAccent,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.daily_quality_tip_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = DeepNavy,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = dateLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalBlue
                            )
                        }
                    }

                    Surface(
                        color = GoldSoft,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = DeepNavy,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = stringResource(R.string.daily_tip_auto_refresh),
                                style = MaterialTheme.typography.labelSmall,
                                color = DeepNavy,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                AnimatedContent(
                    targetState = currentTip,
                    transitionSpec = {
                        (fadeIn(tween(350)) + slideInVertically { it / 4 })
                            .togetherWith(fadeOut(tween(250)) + slideOutVertically { -it / 4 })
                    },
                    label = "daily_quality_tip_transition"
                ) { tip ->
                    Surface(
                        color = PureWhite.copy(alpha = 0.88f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.14f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                color = CreamGoldLight,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = tip.category,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoyalBlue,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = tip.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = DeepNavy,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("daily_tip_title_text")
                            )
                            Text(
                                text = tip.body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = DeepNavy.copy(alpha = 0.9f),
                                modifier = Modifier.testTag("daily_tip_body_text")
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = {
                            onAskQBotAboutTip(
                                "اشرح لي كيف نطبّق نصيحة اليوم عن الجودة عمليًا في كلية التمريض: ${currentTip.title} — ${currentTip.body}"
                            )
                        },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = RoyalBlue,
                            contentColor = PureWhite
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("daily_tip_ask_qbot_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = stringResource(R.string.daily_tip_ask_qbot),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Surface(
                        color = PureWhite,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, TurquoiseAccent.copy(alpha = 0.5f))
                    ) {
                        IconButton(
                            onClick = { shareDailyQualityTip(context, currentTip) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("daily_tip_share_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = stringResource(R.string.cd_daily_tip_share),
                                tint = RoyalBlue
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun shareDailyQualityTip(context: Context, tip: DailyQualityTips.QualityTip) {
    val shareText = """
        💡 نصيحة اليوم عن الجودة – منصة Q-BOT
        [${tip.category}] ${tip.title}
        ${tip.body}
        
        كلية التمريض – جامعة الفيوم | «معًا نحقق الجودة.. معًا نصنع الفرق»
    """.trimIndent()
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "نصيحة اليوم عن الجودة: ${tip.title}")
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    context.startActivity(Intent.createChooser(intent, "مشاركة نصيحة اليوم عن الجودة"))
}

package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.QBotFooterSignature
import com.example.ui.components.QBotSectionHeader
import com.example.ui.theme.CreamGoldLight
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.MintAquaLight
import com.example.ui.theme.OutlineBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SkyLightTint
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TurquoiseAccent

private data class UserGuideStep(
    val id: String,
    val title: String,
    val summary: String,
    val bullets: List<String>,
    val actionLabel: String,
    val icon: ImageVector,
    val accent: Color,
    val onAction: () -> Unit
)

@Composable
fun UserGuideScreen(
    onNavigateToGlossary: () -> Unit,
    onNavigateToQuizzes: () -> Unit,
    onNavigateToDashboard: () -> Unit,
    onNavigateToLibrary: () -> Unit,
    onNavigateToChat: () -> Unit,
    onNavigateToLearning: () -> Unit
) {
    val steps = listOf(
        UserGuideStep(
            id = "glossary",
            title = "قاموس المصطلحات الأكاديمية",
            summary = "افهم لغة الجودة والاعتماد ببساطة دون تعقيد.",
            bullets = listOf(
                "استخدم شريط البحث للعثور على أي مصطلح بالعربي أو الإنجليزي (مثل: NAQAAE أو ILOs أو PDCA).",
                "اضغط على أي بطاقة مصطلح لعرض مثال تطبيقي عملي داخل كلية التمريض.",
                "احفظ المصطلحات المهمة بالقلب في المفضلة للرجوع إليها قبل الامتحانات."
            ),
            actionLabel = "افتح القاموس الآن",
            icon = Icons.Default.AutoStories,
            accent = GoldAccent,
            onAction = onNavigateToGlossary
        ),
        UserGuideStep(
            id = "quizzes",
            title = "اختبارات الجودة السريعة والتحديات",
            summary = "تدرّب بسؤال يومي سريع واختبارات تفاعلية لجمع النقاط.",
            bullets = listOf(
                "أجب عن «سؤال اليوم» في اختبارات الجودة السريعة لكسب +15 نقطة فورية (أو +5 نقاط تشجيعية).",
                "خض الاختبارات المتنوعة في قسم التحديات لزيادة رصيدك ورفع ترتيبك في لوحة سفراء الجودة.",
                "عند الوصول إلى 100 نقطة جودة، تُفعّل شارة «سفير الجودة» في ملفك الشخصي."
            ),
            actionLabel = "انتقل إلى الاختبارات",
            icon = Icons.Default.Bolt,
            accent = RoyalBlue,
            onAction = onNavigateToQuizzes
        ),
        UserGuideStep(
            id = "dashboard",
            title = "لوحة الإنجازات والتقدم",
            summary = "تابع تطورك في دراسة معايير الجودة عبر رسوم بيانية واضحة.",
            bullets = listOf(
                "راقب توزيع نشاطك الإجمالي عبر المخطط الدائري التفاعلي (الدروس، الاختبارات، المحادثات، المفضلة).",
                "تابع أشرطة التقدم عبر المستويات الأربعة لمسار سفير الجودة.",
                "اضغط على أي عمود في رسم نتائج الاختبارات أو على الأوسمة لمعرفة التفاصيل."
            ),
            actionLabel = "اعرض لوحة الإنجازات",
            icon = Icons.Default.Analytics,
            accent = TurquoiseAccent,
            onAction = onNavigateToDashboard
        ),
        UserGuideStep(
            id = "library",
            title = "مكتبة الجودة والمفضلة",
            summary = "تصفح الأدلة الرسمية للهيئة القومية ومعايير التمريض.",
            bullets = listOf(
                "تصفح المعايير المصنفة أو استخدم شريط البحث للوصول السريع لأي معيار أو وثيقة.",
                "اضغط على أيقونة القلب لحفظ المعايير المفضلة وفرزها من تبويب «المفضلة»."
            ),
            actionLabel = "افتح مكتبة الجودة",
            icon = Icons.Default.MenuBook,
            accent = RoyalBlue,
            onAction = onNavigateToLibrary
        ),
        UserGuideStep(
            id = "chat",
            title = "المحادثة الذكية مع Q-BOT",
            summary = "مساعدك الشخصي لفهم معايير الجودة والإجابة عن استفساراتك.",
            bullets = listOf(
                "اكتب سؤالك بالعربية الفصحى أو اللهجة المصرية في أي وقت.",
                "يمكنك إرسال أي مصطلح أو نصيحة يومية مباشرة إلى Q-BOT لشرح كيفية تطبيقها عمليًا."
            ),
            actionLabel = "ابدأ محادثة مع Q-BOT",
            icon = Icons.AutoMirrored.Filled.Chat,
            accent = TurquoiseAccent,
            onAction = onNavigateToChat
        ),
        UserGuideStep(
            id = "learning",
            title = "مسارات التعلم ونصيحة اليوم",
            summary = "تدرّج عبر 4 مستويات لتصبح سفير الجودة المعتمد.",
            bullets = listOf(
                "اقرأ «نصيحة اليوم عن الجودة» في الشاشة الرئيسية حيث تتجدد تلقائيًا كل 24 ساعة.",
                "أتمّ الدروس والأنشطة في مسارات التعلم الأربعة واطبع شهادة مشاركتك بصيغة PDF."
            ),
            actionLabel = "استعرض مسارات التعلم",
            icon = Icons.Default.School,
            accent = SuccessGreen,
            onAction = onNavigateToLearning
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .testTag("user_guide_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            QBotSectionHeader(
                title = stringResource(R.string.user_guide_title),
                subtitle = stringResource(R.string.user_guide_subtitle),
                icon = Icons.AutoMirrored.Filled.HelpOutline,
                modifier = Modifier.widthIn(max = 760.dp)
            )
        }

        // Intro Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, TurquoiseAccent.copy(alpha = 0.35f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(PureWhite, SkyLightTint, MintAquaLight, CreamGoldLight)
                            )
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = GoldSoft,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.WorkspacePremium,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier
                                    .padding(10.dp)
                                    .size(26.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "كيف تبدأ رحلتك كسفير جودة؟",
                                style = MaterialTheme.typography.titleMedium,
                                color = DeepNavy,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "اتبع الخطوات التالية لاكتشاف القاموس، والاختبارات السريعة، ولوحة الإنجازات بكل سهولة.",
                                style = MaterialTheme.typography.bodySmall,
                                color = RoyalBlue
                            )
                        }
                    }
                }
            }
        }

        // Numbered Step Cards
        itemsIndexed(steps, key = { _, step -> step.id }) { index, step ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .testTag("user_guide_step_${step.id}"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, step.accent.copy(alpha = 0.3f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(step.accent),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${index + 1}",
                                style = MaterialTheme.typography.titleSmall,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = step.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = DeepNavy,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = step.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = RoyalBlue
                            )
                        }
                        Surface(
                            color = step.accent.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = step.icon,
                                contentDescription = null,
                                tint = step.accent,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .size(22.dp)
                            )
                        }
                    }

                    Surface(
                        color = SkyLightTint.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, OutlineBlue.copy(alpha = 0.7f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            step.bullets.forEach { bullet ->
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = step.accent,
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(16.dp)
                                    )
                                    Text(
                                        text = bullet,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DeepNavy
                                    )
                                }
                            }
                        }
                    }

                    FilledTonalButton(
                        onClick = step.onAction,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = step.accent,
                            contentColor = PureWhite
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("guide_action_${step.id}")
                    ) {
                        Text(step.actionLabel, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.size(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        item {
            QBotFooterSignature(modifier = Modifier.widthIn(max = 760.dp))
        }
    }
}

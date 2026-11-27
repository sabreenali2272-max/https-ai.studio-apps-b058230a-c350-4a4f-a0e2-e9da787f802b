package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AcademicRole
import com.example.data.model.AmbassadorLevels
import com.example.data.model.QuizAttempt
import com.example.data.model.UserProfile
import com.example.ui.theme.CreamGoldLight
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.MintAquaLight
import com.example.ui.theme.OutlineBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SkyLightTint
import com.example.ui.theme.SoftSlateSurface
import com.example.ui.theme.TurquoiseAccent

object QualityAmbassadorPolicy {
    const val BADGE_THRESHOLD_POINTS = 100L

    fun hasAmbassadorBadge(points: Long): Boolean = points >= BADGE_THRESHOLD_POINTS

    fun badgeTierLabel(points: Long): String = when {
        points >= 450L -> "سفير الجودة المتميز"
        points >= 250L -> "سفير الجودة الذهبي"
        points >= BADGE_THRESHOLD_POINTS -> "سفير الجودة"
        else -> "مرشح سفير الجودة"
    }

    fun pointsRemainingForBadge(points: Long): Long =
        (BADGE_THRESHOLD_POINTS - points).coerceAtLeast(0L)
}

@Composable
fun QualityAmbassadorBadgeChip(
    points: Long,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    if (!QualityAmbassadorPolicy.hasAmbassadorBadge(points)) return
    val label = if (compact) {
        stringResource(R.string.ambassador_badge_title)
    } else {
        QualityAmbassadorPolicy.badgeTierLabel(points)
    }

    Surface(
        modifier = modifier.testTag("quality_ambassador_badge"),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, GoldAccent),
        color = GoldSoft,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 8.dp else 10.dp,
                vertical = if (compact) 3.dp else 5.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.WorkspacePremium,
                contentDescription = label,
                tint = GoldAccent,
                modifier = Modifier.size(if (compact) 14.dp else 17.dp)
            )
            Text(
                text = label,
                style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium,
                color = DeepNavy,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun QualityAmbassadorProfileCard(
    userProfile: UserProfile?,
    userAttempts: List<QuizAttempt>,
    rank: Int?,
    modifier: Modifier = Modifier
) {
    val points = userProfile?.points ?: 0L
    val unlocked = QualityAmbassadorPolicy.hasAmbassadorBadge(points)
    val tierLabel = QualityAmbassadorPolicy.badgeTierLabel(points)
    val remaining = QualityAmbassadorPolicy.pointsRemainingForBadge(points)
    val progress = (points.toFloat() / QualityAmbassadorPolicy.BADGE_THRESHOLD_POINTS.toFloat()).coerceIn(0f, 1f)
    val levelInfo = AmbassadorLevels.infoForLevel((userProfile?.level ?: 1L).toInt())
    val bestPct = userAttempts.maxOfOrNull { it.percentage } ?: 0L

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("user_profile_ambassador_card"),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(
            width = if (unlocked) 1.5.dp else 1.dp,
            color = if (unlocked) GoldAccent else OutlineBlue
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = if (unlocked) {
                            listOf(PureWhite, CreamGoldLight, GoldSoft.copy(alpha = 0.7f))
                        } else {
                            listOf(PureWhite, SkyLightTint, MintAquaLight)
                        }
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    if (unlocked) listOf(GoldBright, GoldAccent)
                                    else listOf(RoyalBlue.copy(alpha = 0.16f), TurquoiseAccent.copy(alpha = 0.2f))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (unlocked) Icons.Default.WorkspacePremium else Icons.Default.Person,
                            contentDescription = null,
                            tint = if (unlocked) DeepNavy else RoyalBlue,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = userProfile?.displayName?.ifBlank { "مستخدم Q-BOT" } ?: "مستخدم Q-BOT",
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepNavy,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${AcademicRole.fromCode(userProfile?.academicRole).arabicLabel} • ${levelInfo.title}",
                            style = MaterialTheme.typography.bodySmall,
                            color = RoyalBlue,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    if (rank != null) {
                        Surface(
                            color = PureWhite,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "#$rank",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = DeepNavy,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Ambassador Badge Showcase or Progress Banner
                if (unlocked) {
                    Surface(
                        color = GoldSoft,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, GoldAccent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_ambassador_badge_unlocked")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(color = GoldAccent, shape = CircleShape) {
                                Icon(
                                    imageVector = Icons.Default.WorkspacePremium,
                                    contentDescription = tierLabel,
                                    tint = PureWhite,
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "شارة «$tierLabel» مُفعّلة",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = DeepNavy,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "تقديرًا لحصولك على $points نقطة عالية في اختبارات ومعايير الجودة.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DeepNavy.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                } else {
                    Surface(
                        color = PureWhite.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, OutlineBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_ambassador_badge_locked")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.Lock, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = "شارة «سفير الجودة»",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = DeepNavy,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = "$points / ${QualityAmbassadorPolicy.BADGE_THRESHOLD_POINTS} نقطة",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = RoyalBlue,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = GoldAccent,
                                trackColor = SoftSlateSurface
                            )
                            Text(
                                text = "اجمع $remaining نقطة إضافية في اختبارات الجودة لفتح شارة «سفير الجودة» في ملفك الشخصي.",
                                style = MaterialTheme.typography.bodySmall,
                                color = RoyalBlue
                            )
                        }
                    }
                }

                // Quick Profile Metrics
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProfileMiniStat("النقاط", "$points", Modifier.weight(1f))
                    ProfileMiniStat("الاختبارات", "${userAttempts.size}", Modifier.weight(1f))
                    ProfileMiniStat("أعلى نسبة", if (userAttempts.isEmpty()) "--" else "$bestPct%", Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ProfileMiniStat(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = PureWhite.copy(alpha = 0.88f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, OutlineBlue)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleSmall, color = DeepNavy, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = RoyalBlue)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun UserProfileBottomSheet(
    userProfile: UserProfile?,
    userAttempts: List<QuizAttempt>,
    rank: Int?,
    onUpdateRole: (AcademicRole) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val currentRole = AcademicRole.fromCode(userProfile?.academicRole)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PureWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "الملف الشخصي وشارة الجودة",
                style = MaterialTheme.typography.titleLarge,
                color = DeepNavy,
                fontWeight = FontWeight.Bold
            )

            QualityAmbassadorProfileCard(
                userProfile = userProfile,
                userAttempts = userAttempts,
                rank = rank
            )

            if (!userProfile?.email.isNullOrBlank()) {
                Surface(
                    color = SkyLightTint,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "البريد الجامعي / الحساب: ${userProfile?.email}",
                        style = MaterialTheme.typography.bodySmall,
                        color = DeepNavy,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "الصفة الأكاديمية",
                    style = MaterialTheme.typography.titleSmall,
                    color = DeepNavy,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AcademicRole.entries.forEach { role ->
                        FilterChip(
                            selected = role == currentRole,
                            onClick = { onUpdateRole(role) },
                            label = { Text(role.arabicLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalBlue,
                                selectedLabelColor = PureWhite
                            ),
                            modifier = Modifier.testTag("profile_role_${role.code}")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

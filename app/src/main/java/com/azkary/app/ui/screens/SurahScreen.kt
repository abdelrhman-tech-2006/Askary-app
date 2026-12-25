package com.azkary.app.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.foundation.clickable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.azkary.app.data.AzkaryRepository
import com.azkary.app.data.SurahItem
import com.azkary.app.data.SurahRepository
import com.azkary.app.ui.theme.GoldAccent
import com.azkary.app.ui.theme.GreenLight
import com.azkary.app.ui.theme.GreenPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahScreen(
    surahId: String,
    repository: AzkaryRepository,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val surah: SurahItem = remember(surahId) {
        SurahRepository.getSurahById(surahId) ?: SurahRepository.SURAH_KAHF
    }

    var fontMultiplier by remember { mutableStateOf(repository.getFontSizeMultiplier()) }
    val isFriday = remember { repository.isTodayFriday() }
    val scrollState = rememberScrollState()
    var isCompleted by remember { mutableStateOf(repository.isSurahCompleted(surahId)) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = surah.nameArabic,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                        Text(
                            text = "${surah.type} • ${surah.versesCount} آية",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                            )
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "رجوع",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                actions = {
                    // Quick Font Size Adjuster
                    IconButton(
                        onClick = {
                            fontMultiplier = if (fontMultiplier >= 1.35f) 0.95f else fontMultiplier + 0.15f
                        }
                    ) {
                        Icon(
                            Icons.Default.FormatSize,
                            contentDescription = "تغيير حجم الخط",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    // Share Surah
                    IconButton(
                        onClick = {
                            shareSurah(context, surah)
                        }
                    ) {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = "مشاركة السورة",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = GreenPrimary
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Friday specific highlight banner for Surah Al-Kahf
            if (surah.id == SurahRepository.SURAH_KAHF_ID && isFriday) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = GoldAccent.copy(alpha = 0.15f)),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = Brush.horizontalGradient(listOf(GoldAccent, GreenLight))
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(
                                text = "اليوم الجمعة المباركة ✨",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = GreenPrimary
                                )
                            )
                            Text(
                                text = "تُسن قراءة سورة الكهف اليوم، وهي نور لقارئها ما بين الجمعتين.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }
                    }
                }
            }

            // Virtue Card
            if (surah.virtue.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "فضل السورة:",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = GreenPrimary
                            )
                        )
                        Text(
                            text = surah.virtue,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Medium,
                                lineHeight = 22.sp
                            )
                        )
                        if (surah.reference.isNotEmpty()) {
                            Text(
                                text = "المصدر: ${surah.reference}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }

            // Quran Reading Container
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Surah Name Decorative Frame
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(GreenPrimary.copy(alpha = 0.1f))
                            .border(1.dp, GoldAccent.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 24.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "﴿ ${surah.nameArabic} ﴾",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = GreenPrimary,
                                textAlign = TextAlign.Center
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Surah Text
                    Text(
                        text = surah.textArabic,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = (21 * fontMultiplier).sp,
                            lineHeight = (38 * fontMultiplier).sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Justify
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Separate Sadaqah Allah Al-Azeem display component (not part of Quran verse text)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(GoldAccent.copy(alpha = 0.12f))
                            .border(1.dp, GoldAccent.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 24.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "۝ ${SurahRepository.SADAQA_ALLAH} ۝",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = GreenPrimary,
                                textAlign = TextAlign.Center
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Final Reverent Ornament
                    HorizontalDivider(
                        color = GoldAccent.copy(alpha = 0.5f),
                        thickness = 1.dp,
                        modifier = Modifier.width(180.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Surah Completion Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isCompleted) com.azkary.app.ui.theme.GreenLight
                        else com.azkary.app.ui.theme.GreenPrimary
                    )
                    .clickable {
                        isCompleted = repository.toggleSurahCompleted(surahId)
                    },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isCompleted) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = "مكتملة",
                            tint = Color.White
                        )
                        Text(
                            text = "تمت القراءة ✓",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    } else {
                        Text(
                            text = "اضغط عند إتمام القراءة",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

fun shareSurah(context: Context, surah: SurahItem) {
    val shareText = buildString {
        append("﴿ ${surah.nameArabic} ﴾ كاملة بالتشكيل\n\n")
        append(surah.textArabic)
        append("\n\n")
        if (surah.virtue.isNotEmpty()) {
            append("فضلها: ")
            append(surah.virtue)
            append("\n\n")
        }
        append("— تطبيق أذكاري")
    }

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    context.startActivity(Intent.createChooser(intent, "مشاركة ${surah.nameArabic}"))
}

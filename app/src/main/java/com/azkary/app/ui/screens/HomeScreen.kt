package com.azkary.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.azkary.app.data.AzkaryRepository
import com.azkary.app.model.DhikrCategory
import com.azkary.app.ui.theme.GoldAccent
import com.azkary.app.ui.theme.GreenLight
import com.azkary.app.ui.theme.GreenPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    repository: AzkaryRepository,
    onCategoryClick: (String) -> Unit,
    onSurahClick: (String) -> Unit,
    onTasbeehClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    var renewalKey by remember { mutableStateOf(0) }
    var surahCompletionKey by remember { mutableStateOf(0) }

    val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                repository.checkAndApplyDailyRenewals()
                renewalKey++
                surahCompletionKey++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(Unit) {
        repository.checkAndApplyDailyRenewals()
        renewalKey++
        surahCompletionKey++
    }

    val morningProg = remember(renewalKey) { repository.getCategoryProgress(AzkaryRepository.CAT_MORNING) }
    val eveningProg = remember(renewalKey) { repository.getCategoryProgress(AzkaryRepository.CAT_EVENING) }
    val isFriday = remember { repository.isTodayFriday() }
    val isKahfCompleted = remember(surahCompletionKey) { repository.isSurahCompleted(com.azkary.app.data.SurahRepository.SURAH_KAHF_ID) }
    val isMulkCompleted = remember(surahCompletionKey) { repository.isSurahCompleted(com.azkary.app.data.SurahRepository.SURAH_MULK_ID) }
    val isSajdahCompleted = remember(surahCompletionKey) { repository.isSurahCompleted(com.azkary.app.data.SurahRepository.SURAH_SAJDAH_ID) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "أذكاري",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onSearchClick) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "بحث",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    IconButton(onClick = onFavoritesClick) {
                        Icon(
                            Icons.Default.Bookmark,
                            contentDescription = "المفضلة",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    IconButton(onClick = onSettingsClick) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "الإعدادات",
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            // Quranic Banner (Daily Changing Quranic Verse)
            item {
                val dailyVerse = remember(renewalKey) { repository.getDailyVerse() }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = GreenPrimary
                    ),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(GreenPrimary, GreenLight)
                                )
                            )
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "﴿ ${dailyVerse.textArabic} ﴾",
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = GoldAccent,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                lineHeight = 34.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = dailyVerse.referenceText,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color.White.copy(alpha = 0.85f),
                                textAlign = TextAlign.Center
                            )
                        )
                    }
                }
            }

            // Friday Special Card for Surah Al-Kahf (prominently highlighted on Friday)
            if (isFriday) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSurahClick(com.azkary.app.data.SurahRepository.SURAH_KAHF_ID) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        border = CardDefaults.outlinedCardBorder().copy(
                            brush = Brush.horizontalGradient(listOf(GoldAccent, GreenLight))
                        ),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(GoldAccent.copy(alpha = 0.08f))
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(GoldAccent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.MenuBook,
                                        contentDescription = null,
                                        tint = GreenPrimary
                                    )
                                }
                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "سورة الكهف",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = GreenPrimary
                                            )
                                        )
                                        if (isKahfCompleted) {
                                            Badge(
                                                containerColor = GreenLight,
                                                contentColor = Color.White
                                            ) {
                                                Text("مكتملة ✓", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp))
                                            }
                                        } else {
                                            Badge(
                                                containerColor = GoldAccent,
                                                contentColor = GreenPrimary
                                            ) {
                                                Text("اليوم الجمعة ✨", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp))
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "سُنّة مباركة اليوم: نورٌ ما بين الجمعتين (110 آيات)",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }
                            }
                            Icon(
                                Icons.Default.ArrowBack,
                                contentDescription = "قراءة",
                                tint = GreenPrimary
                            )
                        }
                    }
                }
            }

            // Daily Progress Overview
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ProgressSummaryCard(
                        title = "أذكار الصباح",
                        completed = morningProg.first,
                        total = morningProg.second,
                        subtitle = "تتجدد عند الفجر",
                        modifier = Modifier.weight(1f),
                        onClick = { onCategoryClick(AzkaryRepository.CAT_MORNING) }
                    )
                    ProgressSummaryCard(
                        title = "أذكار المساء",
                        completed = eveningProg.first,
                        total = eveningProg.second,
                        subtitle = "تتجدد عند الفجر",
                        modifier = Modifier.weight(1f),
                        onClick = { onCategoryClick(AzkaryRepository.CAT_EVENING) }
                    )
                }
            }

            // Categories Section Header (Adhkar first)
            item {
                Text(
                    text = "أقسام الأذكار والأدعية",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
            }

            // Categories List
            items(AzkaryRepository.CATEGORIES) { category ->
                val progress = remember(renewalKey) { repository.getCategoryProgress(category.id) }
                CategoryCard(
                    category = category,
                    completed = progress.first,
                    total = progress.second,
                    onClick = { onCategoryClick(category.id) }
                )
            }

            // Dedicated Surahs Section (after Adhkar)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "سور قرآنية مباركة",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                    Text(
                        text = "قراءة مكتوبة كاملة",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }

            // 1. Surah Al-Kahf
            item {
                SurahNavCard(
                    title = "سورة الكهف",
                    subtitle = if (isFriday) "نورٌ ما بين الجمعتين (مستحبة اليوم)" else "سُنّة يوم الجمعة (نور ما بين الجمعتين)",
                    verseCount = 110,
                    badgeText = if (isFriday) "اليوم الجمعة 🌟" else "سُنّة الجمعة",
                    isHighlighted = isFriday,
                    isCompleted = isKahfCompleted,
                    onClick = {
                        onSurahClick(com.azkary.app.data.SurahRepository.SURAH_KAHF_ID)
                        surahCompletionKey++
                    }
                )
            }

            // 2. Surah Al-Mulk
            item {
                SurahNavCard(
                    title = "سورة الملك",
                    subtitle = "المانعة والمنجية من عذاب القبر والشفيعة لصاحبها",
                    verseCount = 30,
                    badgeText = "تنجي من القبر",
                    isHighlighted = false,
                    isCompleted = isMulkCompleted,
                    onClick = {
                        onSurahClick(com.azkary.app.data.SurahRepository.SURAH_MULK_ID)
                        surahCompletionKey++
                    }
                )
            }

            // 3. Surah As-Sajdah
            item {
                SurahNavCard(
                    title = "سورة السجدة",
                    subtitle = "كان النبي ﷺ لا ينام حتى يقرأها بالليل",
                    verseCount = 30,
                    badgeText = "سُنّة النوم",
                    isHighlighted = false,
                    isCompleted = isSajdahCompleted,
                    onClick = {
                        onSurahClick(com.azkary.app.data.SurahRepository.SURAH_SAJDAH_ID)
                        surahCompletionKey++
                    }
                )
            }

            // Electronic Tasbeeh Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onTasbeehClick() },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(GoldAccent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.TouchApp,
                                    contentDescription = null,
                                    tint = GreenPrimary
                                )
                            }
                            Column {
                                Text(
                                    text = "المسبحة الإلكترونية",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = "تسبيح، تحميد، تكبير واستغفار مع عداد ذكي",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }
                        Icon(
                            Icons.Default.ArrowBack, // RTL arrow
                            contentDescription = "انتقال",
                            tint = GreenPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProgressSummaryCard(
    title: String,
    completed: Int,
    total: Int,
    subtitle: String = "",
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val progress = if (total > 0) completed.toFloat() / total else 0f
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = GreenLight,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "$completed / $total منجز",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            if (subtitle.isNotEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = GreenPrimary,
                        fontSize = 10.sp
                    )
                )
            }
        }
    }
}

@Composable
fun SurahNavCard(
    title: String,
    subtitle: String,
    verseCount: Int,
    badgeText: String,
    isHighlighted: Boolean,
    isCompleted: Boolean = false,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isHighlighted) GoldAccent.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface
        ),
        border = if (isHighlighted) CardDefaults.outlinedCardBorder().copy(
            brush = Brush.horizontalGradient(listOf(GoldAccent, GreenLight))
        ) else null,
        elevation = CardDefaults.cardElevation(if (isHighlighted) 3.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isHighlighted) GoldAccent.copy(alpha = 0.25f)
                            else GreenPrimary.copy(alpha = 0.12f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = null,
                        tint = if (isHighlighted) GreenPrimary else MaterialTheme.colorScheme.primary
                    )
                }

                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Badge(
                            containerColor = if (isHighlighted) GoldAccent else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (isHighlighted) GreenPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        ) {
                            Text(badgeText, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$subtitle • $verseCount آية",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                if (isCompleted) {
                    Badge(
                        containerColor = GreenLight,
                        contentColor = Color.White
                    ) {
                        Text("مكتملة ✓", modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                    }
                } else {
                    Icon(
                        Icons.Default.ArrowBack, // RTL arrow
                        contentDescription = "قراءة",
                        tint = GreenPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryCard(
    category: DhikrCategory,
    completed: Int,
    total: Int,
    onClick: () -> Unit
) {
    val isComplete = total > 0 && completed >= total
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isComplete) GreenLight.copy(alpha = 0.2f)
                            else MaterialTheme.colorScheme.primaryContainer
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    val icon = getCategoryIcon(category.id)
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isComplete) GreenLight else MaterialTheme.colorScheme.primary
                    )
                }

                Column {
                    Text(
                        text = category.titleArabic,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = category.description,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.End
            ) {
                if (isComplete) {
                    Badge(
                        containerColor = GreenLight,
                        contentColor = Color.White
                    ) {
                        Text("مكتمل ✓", modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                    }
                } else {
                    Text(
                        text = "$completed / $total",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    }
}

fun getCategoryIcon(categoryId: String): ImageVector {
    return when (categoryId) {
        AzkaryRepository.CAT_MORNING -> Icons.Default.WbSunny
        AzkaryRepository.CAT_EVENING -> Icons.Default.NightsStay
        AzkaryRepository.CAT_PRAYER -> Icons.Default.DoneAll
        AzkaryRepository.CAT_SLEEP -> Icons.Default.Bedtime
        AzkaryRepository.CAT_WAKE -> Icons.Default.Alarm
        AzkaryRepository.CAT_MOSQUE -> Icons.Default.LocationCity
        AzkaryRepository.CAT_DUA -> Icons.Default.MenuBook
        else -> Icons.Default.Bookmark
    }
}

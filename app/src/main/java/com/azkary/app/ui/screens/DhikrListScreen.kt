package com.azkary.app.ui.screens

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.azkary.app.data.AzkaryRepository
import com.azkary.app.model.DhikrItem
import com.azkary.app.ui.theme.GoldAccent
import com.azkary.app.ui.theme.GreenLight
import com.azkary.app.ui.theme.GreenPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DhikrListScreen(
    categoryId: String,
    repository: AzkaryRepository,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val category = remember(categoryId) {
        AzkaryRepository.CATEGORIES.find { it.id == categoryId }
            ?: AzkaryRepository.CATEGORIES[0]
    }

    var refreshKey by remember { mutableStateOf(0) }
    val fontMultiplier = remember { repository.getFontSizeMultiplier() }
    val isVibration = remember { repository.isVibrationEnabled() }

    val (completedCount, totalCount) = remember(refreshKey) {
        repository.getCategoryProgress(categoryId)
    }

    val visibleItems = remember(categoryId, refreshKey) {
        repository.getVisibleDhikrItems(categoryId)
    }

    var showResetDialog by remember { mutableStateOf(false) }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("إعادة ضبط الأذكار") },
            text = { Text("هل تريد إعادة ضبط عدادات جميع أذكار هذا القسم إلى الصفر؟") },
            confirmButton = {
                TextButton(
                    onClick = {
                        repository.resetCategoryProgress(categoryId)
                        refreshKey++
                        showResetDialog = false
                    }
                ) {
                    Text("نعم، إعادة ضبط", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    // Check and apply daily renewals on screen entry
    LaunchedEffect(Unit) {
        repository.checkAndApplyDailyRenewals()
        refreshKey++
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = category.titleArabic,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    )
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
                    IconButton(onClick = { showResetDialog = true }) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "إعادة ضبط",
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
        ) {
            // Category Progress Banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "التقدم المنجز: $completedCount من $totalCount",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        if (totalCount > completedCount) {
                            Text(
                                text = "المتبقي: ${totalCount - completedCount}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        } else {
                            Text(
                                text = "مكتمل بالكامل ✓",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = GreenLight,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = { if (totalCount > 0) completedCount.toFloat() / totalCount else 0f },
                        modifier = Modifier
                            .width(120.dp)
                            .height(8.dp)
                            .clip(CircleShape),
                        color = GreenLight
                    )
                }
            }

            // Dhikr Items List or All Completed State
            if (visibleItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(CircleShape)
                                    .background(GreenLight.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "أتممت جميع الأذكار",
                                    tint = GreenLight,
                                    modifier = Modifier.size(50.dp)
                                )
                            }

                            Text(
                                text = "أحسنت! أتممت جميع الأذكار",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = GreenPrimary,
                                    textAlign = TextAlign.Center
                                )
                            )

                            Text(
                                text = "تقبل الله طاعتكم وصالح أعمالكم",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            OutlinedButton(
                                onClick = { showResetDialog = true },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = GreenPrimary
                                )
                            ) {
                                Icon(
                                    Icons.Default.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "إعادة ضبط أذكار هذا القسم",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(visibleItems, key = { it.id }) { item ->
                        val isFav = remember(refreshKey) { repository.isFavorite(item.id) }

                        if (item.id == "s4") {
                            SleepTasbeehCard(
                                item = item,
                                repository = repository,
                                isFavorite = isFav,
                                fontMultiplier = fontMultiplier,
                                isVibration = isVibration,
                                onCountChange = { refreshKey++ },
                                onFavoriteTap = {
                                    repository.toggleFavorite(item.id)
                                    refreshKey++
                                },
                                onShareTap = {
                                    shareDhikr(context, item)
                                }
                            )
                        } else {
                            val currentCount = remember(refreshKey) { repository.getDhikrCount(item.id) }
                            DhikrItemCard(
                                item = item,
                                currentCount = currentCount,
                                isFavorite = isFav,
                                fontMultiplier = fontMultiplier,
                                onCountTap = {
                                    val newCount = repository.incrementDhikrCount(item.id, item.countTarget)
                                    refreshKey++
                                    if (isVibration) {
                                        triggerVibration(context, isComplete = (newCount >= item.countTarget))
                                    }
                                },
                                onResetTap = {
                                    repository.resetDhikrCount(item.id)
                                    refreshKey++
                                },
                                onFavoriteTap = {
                                    repository.toggleFavorite(item.id)
                                    refreshKey++
                                },
                                onShareTap = {
                                    shareDhikr(context, item)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DhikrItemCard(
    item: DhikrItem,
    currentCount: Int,
    isFavorite: Boolean,
    fontMultiplier: Float,
    onCountTap: () -> Unit,
    onResetTap: () -> Unit,
    onFavoriteTap: () -> Unit,
    onShareTap: () -> Unit
) {
    val isComplete = currentCount >= item.countTarget
    val cardBg by animateColorAsState(
        targetValue = if (isComplete) GreenLight.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
        label = "cardBg"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(if (isComplete) 1.dp else 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header Bar: Favorite & Share & Reset
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onFavoriteTap) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "المفضلة",
                            tint = if (isFavorite) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onShareTap) {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = "مشاركة",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (currentCount > 0) {
                    IconButton(onClick = onResetTap) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "إعادة ضبط",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Dhikr Arabic Text
            Text(
                text = item.textArabic,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = (20 * fontMultiplier).sp,
                    lineHeight = (32 * fontMultiplier).sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Right
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Virtue / Reference Section
            if (item.virtue.isNotEmpty() || item.reference.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(10.dp)
                ) {
                    if (item.virtue.isNotEmpty()) {
                        Text(
                            text = "الفضل: ${item.virtue}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                    if (item.reference.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "المصدر: ${item.reference}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Counter Button (Big Touch Target)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isComplete) GreenLight
                        else GreenPrimary
                    )
                    .clickable { onCountTap() },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isComplete) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = "مكتمل",
                            tint = Color.White
                        )
                        Text(
                            text = "اكتمل الذكر ($currentCount / ${item.countTarget})",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    } else {
                        Text(
                            text = "اضغط للذكر  ($currentCount / ${item.countTarget})",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }
    }
}

fun triggerVibration(context: Context, isComplete: Boolean) {
    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
    if (!vibrator.hasVibrator()) return

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val duration = if (isComplete) 120L else 35L
        val amplitude = if (isComplete) VibrationEffect.DEFAULT_AMPLITUDE else 100
        vibrator.vibrate(VibrationEffect.createOneShot(duration, amplitude))
    } else {
        @Suppress("DEPRECATION")
        vibrator.vibrate(if (isComplete) 120L else 35L)
    }
}

fun shareDhikr(context: Context, item: DhikrItem) {
    val shareText = buildString {
        append(item.textArabic)
        if (item.virtue.isNotEmpty()) {
            append("\n\nالفضل: ")
            append(item.virtue)
        }
        if (item.reference.isNotEmpty()) {
            append("\nالمصدر: ")
            append(item.reference)
        }
        append("\n\n— تطبيق أذكاري")
    }

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    context.startActivity(Intent.createChooser(intent, "مشاركة الذكر"))
}

@Composable
fun SleepTasbeehCard(
    item: DhikrItem,
    repository: AzkaryRepository,
    isFavorite: Boolean,
    fontMultiplier: Float,
    isVibration: Boolean,
    onCountChange: () -> Unit,
    onFavoriteTap: () -> Unit,
    onShareTap: () -> Unit
) {
    val context = LocalContext.current
    val subhan = repository.getSleepSubhanCount()
    val hamd = repository.getSleepHamdCount()
    val akbar = repository.getSleepAkbarCount()
    val total = subhan + hamd + akbar
    val isAllComplete = (subhan >= 33 && hamd >= 33 && akbar >= 34)

    val cardBg by animateColorAsState(
        targetValue = if (isAllComplete) GreenLight.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
        label = "sleepTasbeehBg"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(if (isAllComplete) 1.dp else 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header: Favorite, Share, Reset
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onFavoriteTap) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "المفضلة",
                            tint = if (isFavorite) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onShareTap) {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = "مشاركة",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (total > 0) {
                    TextButton(
                        onClick = {
                            repository.resetSleepTasbeeh()
                            onCountChange()
                        }
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("إعادة ضبط التسبيح", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Title & Total Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "تسبيح النوم النبوي",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = GreenPrimary
                    )
                )
                Badge(
                    containerColor = if (isAllComplete) GreenLight else MaterialTheme.colorScheme.primaryContainer,
                    contentColor = if (isAllComplete) Color.White else MaterialTheme.colorScheme.onPrimaryContainer
                ) {
                    Text("$total / 100", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3 Separate Interactive Counters (33, 33, 34)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // 1. سبحان الله (33)
                SleepTasbeehItemButton(
                    phrase = "سُبْحَانَ اللَّهِ",
                    count = subhan,
                    target = 33,
                    fontMultiplier = fontMultiplier,
                    onClick = {
                        val newCount = repository.incrementSleepSubhan()
                        onCountChange()
                        if (isVibration) {
                            triggerVibration(context, isComplete = (newCount >= 33))
                        }
                    }
                )

                // 2. الحمد لله (33)
                SleepTasbeehItemButton(
                    phrase = "الْحَمْدُ لِلَّهِ",
                    count = hamd,
                    target = 33,
                    fontMultiplier = fontMultiplier,
                    onClick = {
                        val newCount = repository.incrementSleepHamd()
                        onCountChange()
                        if (isVibration) {
                            triggerVibration(context, isComplete = (newCount >= 33))
                        }
                    }
                )

                // 3. الله أكبر (34)
                SleepTasbeehItemButton(
                    phrase = "اللَّهُ أَكْبَرُ",
                    count = akbar,
                    target = 34,
                    fontMultiplier = fontMultiplier,
                    onClick = {
                        val newCount = repository.incrementSleepAkbar()
                        onCountChange()
                        if (isVibration) {
                            triggerVibration(context, isComplete = (newCount >= 34))
                        }
                    }
                )
            }

            // Virtue / Reference Section
            Spacer(modifier = Modifier.height(14.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(10.dp)
            ) {
                Text(
                    text = "الفضل: ${item.virtue}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "المصدر: ${item.reference}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}

@Composable
fun SleepTasbeehItemButton(
    phrase: String,
    count: Int,
    target: Int,
    fontMultiplier: Float,
    onClick: () -> Unit
) {
    val isComplete = count >= target
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isComplete) GreenLight.copy(alpha = 0.18f)
                else MaterialTheme.colorScheme.surfaceVariant
            )
            .border(
                width = if (isComplete) 1.5.dp else 1.dp,
                color = if (isComplete) GreenLight else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = phrase,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = (18 * fontMultiplier).sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isComplete) GreenPrimary else MaterialTheme.colorScheme.onSurface
                )
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (isComplete) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = "مكتمل",
                        tint = GreenLight,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = "$count / $target",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (isComplete) GreenLight else MaterialTheme.colorScheme.primary
                    )
                )
            }
        }
    }
}


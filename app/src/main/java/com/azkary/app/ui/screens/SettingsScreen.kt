package com.azkary.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.azkary.app.data.AzkaryRepository
import com.azkary.app.ui.theme.GreenLight
import com.azkary.app.ui.theme.GreenPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    repository: AzkaryRepository,
    onBackClick: () -> Unit,
    onThemeChanged: () -> Unit
) {
    var darkMode by remember { mutableStateOf(repository.isDarkMode()) }
    var fontMultiplier by remember { mutableStateOf(repository.getFontSizeMultiplier()) }
    var vibrationEnabled by remember { mutableStateOf(repository.isVibrationEnabled()) }
    var soundEnabled by remember { mutableStateOf(repository.isSoundEnabled()) }
    var showResetAllDialog by remember { mutableStateOf(false) }
    var showResetSnackbar by remember { mutableStateOf(false) }

    if (showResetAllDialog) {
        AlertDialog(
            onDismissRequest = { showResetAllDialog = false },
            title = { Text("إعادة ضبط جميع الإحصائيات") },
            text = { Text("هل تريد تصفير جميع عدادات الأذكار والمسبحة الإلكترونية؟") },
            confirmButton = {
                TextButton(
                    onClick = {
                        AzkaryRepository.CATEGORIES.forEach {
                            repository.resetCategoryProgress(it.id)
                        }
                        repository.resetTasbeeh()
                        showResetAllDialog = false
                        showResetSnackbar = true
                    }
                ) {
                    Text("نعم، تصفير الكل", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetAllDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "الإعدادات",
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
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = GreenPrimary
                )
            )
        },
        snackbarHost = {
            if (showResetSnackbar) {
                Snackbar(
                    modifier = Modifier.padding(16.dp),
                    action = {
                        TextButton(onClick = { showResetSnackbar = false }) {
                            Text("حسناً", color = Color.White)
                        }
                    }
                ) {
                    Text("تم تصفير جميع العدادات بنجاح")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Appearance Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "المظهر والخط",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = GreenPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    // Dark Mode Switch
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "الوضع الليلي (Dark Mode)",
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
                            )
                            Text(
                                text = "مريح للعينين أثناء القراءة الليلية",
                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                        }
                        Switch(
                            checked = darkMode,
                            onCheckedChange = {
                                darkMode = it
                                repository.setDarkMode(it)
                                onThemeChanged()
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = GreenPrimary)
                        )
                    }

                    HorizontalDivider()

                    // Font Size Slider
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "حجم خط الأذكار",
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
                            )
                            Text(
                                text = "${(fontMultiplier * 100).toInt()}%",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = GreenPrimary)
                            )
                        }

                        Slider(
                            value = fontMultiplier,
                            onValueChange = {
                                fontMultiplier = it
                                repository.setFontSizeMultiplier(it)
                            },
                            valueRange = 0.85f..1.4f,
                            steps = 5,
                            colors = SliderDefaults.colors(thumbColor = GreenPrimary, activeTrackColor = GreenLight)
                        )

                        // Preview Text
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Text(
                                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = (20 * fontMultiplier).sp,
                                    lineHeight = (32 * fontMultiplier).sp,
                                    textAlign = TextAlign.Center
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                            )
                        }
                    }
                }
            }

            // Haptic & Sound Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "التفاعل والتنبيهات",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = GreenPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    // Vibration Switch
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "الاهتزاز عند الضغط (Haptic)",
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
                            )
                            Text(
                                text = "نبضة اهتزازية خفيفة عند كل تسبيحة وعند اكتمال الهدف",
                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                        }
                        Switch(
                            checked = vibrationEnabled,
                            onCheckedChange = {
                                vibrationEnabled = it
                                repository.setVibrationEnabled(it)
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = GreenPrimary)
                        )
                    }

                    HorizontalDivider()

                    // Sound Click Switch
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "الصوت مع المسبحة",
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
                            )
                            Text(
                                text = "صوت نقرة لطيف عند التسبيح",
                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                        }
                        Switch(
                            checked = soundEnabled,
                            onCheckedChange = {
                                soundEnabled = it
                                repository.setSoundEnabled(it)
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = GreenPrimary)
                        )
                    }
                }
            }

            // Renewal & Prayer Times Section
            var currentLoc by remember { mutableStateOf(repository.getRenewalLocation()) }
            var showCityDialog by remember { mutableStateOf(false) }

            if (showCityDialog) {
                AlertDialog(
                    onDismissRequest = { showCityDialog = false },
                    title = { Text("اختر المدينة لحساب مواقيت الصلاة") },
                    text = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 300.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            com.azkary.app.data.PrayerTimeCalculator.DEFAULT_LOCATIONS.forEach { loc ->
                                TextButton(
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = {
                                        repository.setRenewalLocation(loc)
                                        currentLoc = loc
                                        showCityDialog = false
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(loc.cityName, fontWeight = if (loc.cityName == currentLoc.cityName) FontWeight.Bold else FontWeight.Normal)
                                        if (loc.cityName == currentLoc.cityName) {
                                            Text("✓", color = GreenPrimary)
                                        }
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showCityDialog = false }) {
                            Text("إغلاق")
                        }
                    }
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "التجديد التلقائي ومواقيت الصلاة",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = GreenPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "• أذكار الصباح: تتجدد يومياً تلقائياً عند وقت صلاة العصر.",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                        Text(
                            text = "• أذكار المساء: تتجدد يومياً تلقائياً عند وقت صلاة الفجر.",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                        Text(
                            text = "• الحساب فلكي دقيق 100% دون الحاجة للاتصال بالإنترنت.",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }

                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "المدينة المختارة",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                            Text(
                                text = currentLoc.cityName,
                                style = MaterialTheme.typography.bodySmall.copy(color = GreenPrimary, fontWeight = FontWeight.Bold)
                            )
                        }

                        OutlinedButton(onClick = { showCityDialog = true }) {
                            Text("تغيير المدينة")
                        }
                    }
                }
            }

            // Data Management Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "إدارة البيانات",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = GreenPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    OutlinedButton(
                        onClick = { showResetAllDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("إعادة تصفير جميع العدادات اليومية")
                    }
                }
            }

            // About App Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "تطبيق أذكاري (Azkary)",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = GreenPrimary
                        )
                    )
                    Text(
                        text = "الإصدار 1.0.0",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                    Text(
                        text = "تم استقاء الأذكار من كتاب «حصن المسلم من أذكار الكتاب والسنة» وصحيح الأحاديث النبوية الشريفة. يعمل بالكامل دون الحاجة لاتصال بالإنترنت وخالٍ تماماً من الإعلانات صدقة جارية.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    )
                }
            }
        }
    }
}

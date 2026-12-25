package com.azkary.app.ui.screens

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.azkary.app.data.AzkaryRepository
import com.azkary.app.ui.theme.GoldAccent
import com.azkary.app.ui.theme.GreenLight
import com.azkary.app.ui.theme.GreenPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasbeehScreen(
    repository: AzkaryRepository,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    var currentCount by remember { mutableStateOf(repository.getTasbeehCurrentCount()) }
    var targetCount by remember { mutableStateOf(repository.getTasbeehTarget()) }
    var lifetimeCount by remember { mutableStateOf(repository.getTasbeehLifetimeTotal()) }
    var selectedPhraseId by remember { mutableStateOf(repository.getSelectedTasbeehPhraseId()) }
    val isVibration = remember { repository.isVibrationEnabled() }
    val isSound = remember { repository.isSoundEnabled() }

    val selectedPhrase = remember(selectedPhraseId) {
        AzkaryRepository.TASBEEH_PHRASES.find { it.id == selectedPhraseId }
            ?: AzkaryRepository.TASBEEH_PHRASES[0]
    }

    var isPressed by remember { mutableStateOf(false) }
    val buttonScale by animateFloatAsState(targetValue = if (isPressed) 0.94f else 1f, label = "buttonScale")

    var showResetDialog by remember { mutableStateOf(false) }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("إعادة ضبط المسبحة") },
            text = { Text("هل تريد تصفير العداد الحالي؟") },
            confirmButton = {
                TextButton(
                    onClick = {
                        repository.resetTasbeeh()
                        currentCount = 0
                        showResetDialog = false
                    }
                ) {
                    Text("نعم، تصفير", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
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
                        text = "المسبحة الإلكترونية",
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
                            contentDescription = "تصفير",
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
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Phrase Selector
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "اختر صيغة الذكر:",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    ),
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    items(AzkaryRepository.TASBEEH_PHRASES) { phrase ->
                        val isSelected = phrase.id == selectedPhraseId
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedPhraseId = phrase.id
                                repository.setSelectedTasbeehPhraseId(phrase.id)
                                targetCount = phrase.defaultTarget
                                repository.setTasbeehTarget(phrase.defaultTarget)
                            },
                            label = { Text(phrase.textArabic) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GreenPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            // Current Phrase Display
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = selectedPhrase.textArabic,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = GreenPrimary,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = selectedPhrase.transliteration,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }

            // Target Selector (33, 100, 1000)
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(33, 100, 1000).forEach { target ->
                    val isSelected = targetCount == target
                    OutlinedButton(
                        onClick = {
                            targetCount = target
                            repository.setTasbeehTarget(target)
                        },
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isSelected) GreenPrimary else Color.Transparent,
                            contentColor = if (isSelected) Color.White else GreenPrimary
                        ),
                        border = ButtonDefaults.outlinedButtonBorder.copy(
                            brush = Brush.horizontalGradient(listOf(GreenPrimary, GreenLight))
                        ),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text("$target")
                    }
                }
            }

            // Big Interactive Circular Bead
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .scale(buttonScale)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(GreenLight, GreenPrimary)
                        )
                    )
                    .border(6.dp, GoldAccent, CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        val (newCount, targetReached) = repository.incrementTasbeeh()
                        currentCount = newCount
                        lifetimeCount = repository.getTasbeehLifetimeTotal()

                        if (isVibration) {
                            triggerVibration(context, isComplete = targetReached)
                        }
                        if (isSound) {
                            try {
                                val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 70)
                                tone.startTone(if (targetReached) ToneGenerator.TONE_PROP_BEEP2 else ToneGenerator.TONE_PROP_BEEP, 30)
                            } catch (_: Exception) {}
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "$currentCount",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            color = Color.White,
                            fontSize = 64.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    Text(
                        text = "الهدف: $targetCount",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = GoldAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "المس للتسبيح",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    )
                }
            }

            // Lifetime Counter & Info
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "مجموع التسبيحات الكلي:",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                    )
                    Text(
                        text = "$lifetimeCount",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = GreenPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

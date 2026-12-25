package com.azkary.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.azkary.app.data.AzkaryRepository
import com.azkary.app.ui.theme.GreenPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    repository: AzkaryRepository,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var refreshKey by remember { mutableStateOf(0) }
    val fontMultiplier = remember { repository.getFontSizeMultiplier() }
    val isVibration = remember { repository.isVibrationEnabled() }

    val filteredResults = remember(searchQuery, refreshKey) {
        if (searchQuery.trim().isEmpty()) {
            emptyList()
        } else {
            val query = searchQuery.trim().lowercase()
            AzkaryRepository.ALL_DHIKR.filter { item ->
                item.textArabic.contains(query, ignoreCase = true) ||
                item.virtue.contains(query, ignoreCase = true) ||
                item.reference.contains(query, ignoreCase = true) ||
                item.transliteration.contains(query, ignoreCase = true)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    TextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("ابحث في الأذكار والأدعية...", color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)) },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedTextColor = MaterialTheme.colorScheme.onPrimary,
                            unfocusedTextColor = MaterialTheme.colorScheme.onPrimary,
                            cursorColor = MaterialTheme.colorScheme.onPrimary,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier.fillMaxWidth()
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
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                Icons.Default.Clear,
                                contentDescription = "مسح",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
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
            if (searchQuery.trim().isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                        Text(
                            text = "اكتب كلمة للبحث في نصوص الأذكار",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        Text(
                            text = "مثل: الصباح، المساء، الاستغفار، سيد الاستغفار، الكرسي",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        )
                    }
                }
            } else if (filteredResults.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "لم يتم العثور على أذكار مطابقة لـ \"$searchQuery\"",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    )
                }
            } else {
                Text(
                    text = "نتائج البحث (${filteredResults.size})",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(16.dp)
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(filteredResults, key = { it.id }) { item ->
                        val currentCount = remember(refreshKey) { repository.getDhikrCount(item.id) }
                        val isFav = remember(refreshKey) { repository.isFavorite(item.id) }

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

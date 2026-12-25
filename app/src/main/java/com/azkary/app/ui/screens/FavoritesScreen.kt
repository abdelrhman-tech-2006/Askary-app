package com.azkary.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.azkary.app.data.AzkaryRepository
import com.azkary.app.ui.theme.GreenPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    repository: AzkaryRepository,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    var refreshKey by remember { mutableStateOf(0) }
    val favorites = remember(refreshKey) { repository.getFavoriteItems() }
    val fontMultiplier = remember { repository.getFontSizeMultiplier() }
    val isVibration = remember { repository.isVibrationEnabled() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "الأذكار المفضلة",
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
        }
    ) { innerPadding ->
        if (favorites.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        Icons.Default.BookmarkBorder,
                        contentDescription = null,
                        modifier = Modifier.size(72.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Text(
                        text = "لا توجد أذكار مفضلة بعد",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "يمكنك الضغط على أيقونة الإشارة المرجعية بجانب أي ذكر لإضافته إلى قائمتك المفضلة للوصول السريع.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                items(favorites, key = { it.id }) { item ->
                    val currentCount = remember(refreshKey) { repository.getDhikrCount(item.id) }
                    DhikrItemCard(
                        item = item,
                        currentCount = currentCount,
                        isFavorite = true,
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

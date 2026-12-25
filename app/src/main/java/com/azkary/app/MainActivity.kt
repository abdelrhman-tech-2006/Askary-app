package com.azkary.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.azkary.app.data.AzkaryRepository
import com.azkary.app.ui.screens.*
import com.azkary.app.ui.theme.AzkaryTheme

class MainActivity : ComponentActivity() {

    private lateinit var repository: AzkaryRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = AzkaryRepository(applicationContext)
        repository.checkAndApplyDailyRenewals()

        setContent {
            val systemDark = isSystemInDarkTheme()
            var isDarkTheme by remember {
                mutableStateOf(repository.isDarkMode())
            }

            AzkaryTheme(darkTheme = isDarkTheme) {
                // Ensure RTL layout for Arabic typography & natural reading flow
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        val navController = rememberNavController()

                        NavHost(
                            navController = navController,
                            startDestination = "home"
                        ) {
                            composable("home") {
                                HomeScreen(
                                    repository = repository,
                                    onCategoryClick = { categoryId ->
                                        navController.navigate("dhikr_list/$categoryId")
                                    },
                                    onSurahClick = { surahId ->
                                        navController.navigate("surah/$surahId")
                                    },
                                    onTasbeehClick = {
                                        navController.navigate("tasbeeh")
                                    },
                                    onFavoritesClick = {
                                        navController.navigate("favorites")
                                    },
                                    onSearchClick = {
                                        navController.navigate("search")
                                    },
                                    onSettingsClick = {
                                        navController.navigate("settings")
                                    }
                                )
                            }

                            composable(
                                route = "surah/{surahId}",
                                arguments = listOf(navArgument("surahId") { type = NavType.StringType })
                            ) { backStackEntry ->
                                val surahId = backStackEntry.arguments?.getString("surahId")
                                    ?: com.azkary.app.data.SurahRepository.SURAH_KAHF_ID
                                SurahScreen(
                                    surahId = surahId,
                                    repository = repository,
                                    onBackClick = {
                                        navController.popBackStack()
                                    }
                                )
                            }

                            composable(
                                route = "dhikr_list/{categoryId}",
                                arguments = listOf(navArgument("categoryId") { type = NavType.StringType })
                            ) { backStackEntry ->
                                val categoryId = backStackEntry.arguments?.getString("categoryId")
                                    ?: AzkaryRepository.CAT_MORNING
                                DhikrListScreen(
                                    categoryId = categoryId,
                                    repository = repository,
                                    onBackClick = {
                                        navController.popBackStack()
                                    }
                                )
                            }

                            composable("tasbeeh") {
                                TasbeehScreen(
                                    repository = repository,
                                    onBackClick = {
                                        navController.popBackStack()
                                    }
                                )
                            }

                            composable("favorites") {
                                FavoritesScreen(
                                    repository = repository,
                                    onBackClick = {
                                        navController.popBackStack()
                                    }
                                )
                            }

                            composable("search") {
                                SearchScreen(
                                    repository = repository,
                                    onBackClick = {
                                        navController.popBackStack()
                                    }
                                )
                            }

                            composable("settings") {
                                SettingsScreen(
                                    repository = repository,
                                    onBackClick = {
                                        navController.popBackStack()
                                    },
                                    onThemeChanged = {
                                        isDarkTheme = repository.isDarkMode()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::repository.isInitialized) {
            repository.checkAndApplyDailyRenewals()
        }
    }
}


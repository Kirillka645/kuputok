package com.kuputok.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.kuputok.ui.screens.about.AboutScreen
import com.kuputok.ui.screens.appearance.AppearanceScreen
import com.kuputok.ui.screens.downloads.DownloadSettingsScreen
import com.kuputok.ui.screens.downloads.DownloadsScreen
import com.kuputok.ui.screens.extras.ExtrasScreen
import com.kuputok.ui.screens.extras.HistoryScreen
import com.kuputok.ui.screens.extras.LibraryScreen
import com.kuputok.ui.screens.feed.FeedScreen
import com.kuputok.ui.screens.feed.FilterKind
import com.kuputok.ui.screens.feed.FilterListScreen
import com.kuputok.ui.screens.feed.SmartFeedScreen
import com.kuputok.ui.screens.home.HomeScreen
import com.kuputok.ui.screens.notifications.NotificationsScreen
import com.kuputok.ui.screens.personalization.PersonalizationScreen
import com.kuputok.ui.screens.privacy.ClearDataScreen
import com.kuputok.ui.screens.privacy.PrivacyScreen
import com.kuputok.ui.screens.search.SearchScreen
import com.kuputok.ui.screens.telegram.FeedbackScreen
import com.kuputok.ui.screens.telegram.TelegramScreen
import com.kuputok.ui.screens.updates.UpdateHistoryScreen
import com.kuputok.ui.screens.updates.UpdatesScreen
import com.kuputok.ui.screens.video.GestureSettingsScreen
import com.kuputok.ui.screens.video.VideoQualityScreen
import com.kuputok.ui.screens.video.VideoSettingsScreen
import com.kuputok.ui.screens.video.VideoSpeedScreen

private const val TRANSITION_MS = 260

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    Scaffold(modifier = Modifier.fillMaxSize()) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(paddingValues),
            enterTransition = {
                slideInHorizontally(
                    initialOffsetX = { it / 8 },
                    animationSpec = androidx.compose.animation.core.tween(TRANSITION_MS)
                ) + fadeIn(androidx.compose.animation.core.tween(TRANSITION_MS))
            },
            exitTransition = {
                fadeOut(androidx.compose.animation.core.tween(TRANSITION_MS / 2))
            },
            popEnterTransition = {
                fadeIn(androidx.compose.animation.core.tween(TRANSITION_MS / 2))
            },
            popExitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { it / 8 },
                    animationSpec = androidx.compose.animation.core.tween(TRANSITION_MS)
                ) + fadeOut(androidx.compose.animation.core.tween(TRANSITION_MS))
            }
        ) {
            composable(Routes.HOME) { HomeScreen(navController) }
            composable(Routes.SEARCH) { SearchScreen(navController) }

            composable(Routes.VIDEO) { VideoSettingsScreen(navController) }
            composable(Routes.VIDEO_SPEED) { VideoSpeedScreen(navController) }
            composable(Routes.VIDEO_QUALITY) { VideoQualityScreen(navController) }
            composable(Routes.GESTURES) { GestureSettingsScreen(navController) }

            composable(Routes.FEED) { FeedScreen(navController) }
            composable(Routes.FILTER_KEYWORD) {
                FilterListScreen(navController, FilterKind.KEYWORD)
            }
            composable(Routes.FILTER_HASHTAG) {
                FilterListScreen(navController, FilterKind.HASHTAG)
            }
            composable(Routes.FILTER_AUTHOR) {
                FilterListScreen(navController, FilterKind.AUTHOR)
            }
            composable(Routes.SMART_FEED) { SmartFeedScreen(navController) }

            composable(Routes.DOWNLOADS) { DownloadsScreen(navController) }
            composable(Routes.DOWNLOAD_SETTINGS) { DownloadSettingsScreen(navController) }

            composable(Routes.APPEARANCE) { AppearanceScreen(navController) }
            composable(Routes.PERSONALIZATION) { PersonalizationScreen(navController) }

            composable(Routes.PRIVACY) { PrivacyScreen(navController) }
            composable(Routes.CLEAR_DATA) { ClearDataScreen(navController) }

            composable(Routes.NOTIFICATIONS) { NotificationsScreen(navController) }

            composable(Routes.EXTRAS) { ExtrasScreen(navController) }
            composable(Routes.LIBRARY) { LibraryScreen(navController) }
            composable(Routes.HISTORY) { HistoryScreen(navController) }

            composable(Routes.TELEGRAM) { TelegramScreen(navController) }
            composable(Routes.FEEDBACK) { FeedbackScreen(navController) }

            composable(Routes.UPDATES) { UpdatesScreen(navController) }
            composable(Routes.UPDATE_HISTORY) { UpdateHistoryScreen(navController) }

            composable(Routes.ABOUT) { AboutScreen(navController) }
        }
    }
}

fun NavHostController.navigateSingle(route: String) {
    navigate(route) { launchSingleTop = true }
}
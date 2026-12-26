package com.magickamy.simplayer.ui.navigation.graph

import androidx.compose.foundation.layout.PaddingValues
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.toRoute
import com.magickamy.simplayer.ui.navigation.destination.home.AppLogDestination
import com.magickamy.simplayer.ui.navigation.destination.home.CreditDestination
import com.magickamy.simplayer.ui.navigation.destination.home.ListenTogetherDestination
import com.magickamy.simplayer.ui.navigation.destination.home.ListenTogetherSettingsDestination
import com.magickamy.simplayer.ui.navigation.destination.home.MoodDestination
import com.magickamy.simplayer.ui.navigation.destination.home.NotificationDestination
import com.magickamy.simplayer.ui.navigation.destination.home.RadioBuilderDestination
import com.magickamy.simplayer.ui.navigation.destination.home.SettingsDestination
import com.magickamy.simplayer.ui.screen.home.ListenTogetherScreen
import com.magickamy.simplayer.ui.screen.home.ListenTogetherSettingsScreen
import com.magickamy.simplayer.ui.screen.home.MoodScreen
import com.magickamy.simplayer.ui.screen.home.NotificationScreen
import com.magickamy.simplayer.ui.screen.home.SettingScreen
import com.magickamy.simplayer.ui.screen.other.AppLogScreen
import com.magickamy.simplayer.ui.screen.other.CreditScreen
import com.magickamy.simplayer.ui.screen.other.RadioBuilderScreen
import com.magickamy.simplayer.ui.navigation.destination.home.MediaQualityDestination
import com.magickamy.simplayer.ui.screen.home.MediaQualityScreen

fun NavGraphBuilder.homeScreenGraph(
    innerPadding: PaddingValues,
    navController: NavController,
) {
    screen<CreditDestination> {
        CreditScreen(
            paddingValues = innerPadding,
            navController = navController,
        )
    }
    screen<MediaQualityDestination> {
        MediaQualityScreen(
            innerPadding = innerPadding,
            navController = navController,
        )
    }
    screen<AppLogDestination> {
        AppLogScreen(
            paddingValues = innerPadding,
            navController = navController,
        )
    }
    screen<MoodDestination> { entry ->
        val params = entry.toRoute<MoodDestination>().params
        MoodScreen(
            navController = navController,
            params = params,
        )
    }
    screen<ListenTogetherDestination> {
        ListenTogetherScreen(
            navController = navController,
            innerPadding = innerPadding,
        )
    }
    screen<RadioBuilderDestination> {
        RadioBuilderScreen(
            navController = navController,
            innerPadding = innerPadding,
        )
    }
    screen<ListenTogetherSettingsDestination> {
        ListenTogetherSettingsScreen(
            navController = navController,
            innerPadding = innerPadding,
        )
    }
    screen<NotificationDestination> {
        NotificationScreen(
            navController = navController,
        )
    }
    screen<SettingsDestination> {
        SettingScreen(
            navController = navController,
            innerPadding = innerPadding,
        )
    }
}

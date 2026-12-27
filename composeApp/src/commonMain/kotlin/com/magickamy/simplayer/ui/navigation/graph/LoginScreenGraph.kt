package com.magickamy.simplayer.ui.navigation.graph

import androidx.compose.foundation.layout.PaddingValues
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import com.magickamy.simplayer.ui.navigation.destination.login.DiscordLoginDestination
import com.magickamy.simplayer.ui.navigation.destination.login.LastfmLoginDestination
import com.magickamy.simplayer.ui.navigation.destination.login.LoginDestination
import com.magickamy.simplayer.ui.navigation.destination.login.SpotifyLoginDestination
import com.magickamy.simplayer.ui.screen.login.DiscordLoginScreen
import com.magickamy.simplayer.ui.screen.login.DiscordOAuthLoginScreen
import com.magickamy.simplayer.ui.screen.login.LastfmLoginScreen
import com.magickamy.simplayer.ui.screen.login.LoginScreen
import com.magickamy.simplayer.ui.screen.login.SpotifyLoginScreen
import org.simplayer.discord.isDiscordOAuthAvailable

fun NavGraphBuilder.loginScreenGraph(
    innerPadding: PaddingValues,
    navController: NavController,
    hideBottomBar: () -> Unit,
    showBottomBar: () -> Unit,
) {
    screen<LoginDestination> {
        LoginScreen(
            innerPadding = innerPadding,
            navController = navController,
            hideBottomNavigation = hideBottomBar,
            showBottomNavigation = showBottomBar,
        )
    }

    screen<SpotifyLoginDestination> {
        SpotifyLoginScreen(
            innerPadding = innerPadding,
            navController = navController,
            hideBottomNavigation = hideBottomBar,
            showBottomNavigation = showBottomBar,
        )
    }

    screen<DiscordLoginDestination> {
        // A Full build carries a Discord application and logs in through Discord's own page; a FOSS
        // build keeps the WebView login whose token kizzy uses.
        if (isDiscordOAuthAvailable()) {
            DiscordOAuthLoginScreen(
                innerPadding = innerPadding,
                navController = navController,
                hideBottomNavigation = hideBottomBar,
                showBottomNavigation = showBottomBar,
            )
        } else {
            DiscordLoginScreen(
                innerPadding = innerPadding,
                navController = navController,
                hideBottomNavigation = hideBottomBar,
                showBottomNavigation = showBottomBar,
            )
        }
    }

    screen<LastfmLoginDestination> {
        LastfmLoginScreen(
            innerPadding = innerPadding,
            navController = navController,
            hideBottomNavigation = hideBottomBar,
            showBottomNavigation = showBottomBar,
        )
    }
}

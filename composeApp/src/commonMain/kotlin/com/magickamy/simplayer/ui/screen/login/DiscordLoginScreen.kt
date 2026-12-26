/*
 * SimpMusic - https://github.com/maxrave-dev/SimpMusic
 * Copyright (C) 2023-present maxrave-dev and contributors
 *
 * Licensed under the GNU General Public License v3.0 with additional terms
 * under section 7 (see the LICENSE file). In short:
 * - Do not use this code in closed-source or non-GPL software. Any software
 *   that includes it and is distributed must be released, with its full
 *   source code, under the GPL v3.
 * - Keep this notice intact and show "Based on SimpMusic by maxrave-dev"
 *   in the app's About or Credits screen.
 * - Give modified versions a different name, application ID and icon, and do
 *   not use the SimpMusic name or logo.
 * - Do not use this code to train, fine-tune or evaluate AI models.
 *
 * Violations will be reported, including DMCA takedown notices to the
 * hosting service or app store.
 */

package com.magickamy.simplayer.ui.screen.login

import com.magickamy.simplayer.ui.component.OfflineOnlyGate
import com.magickamy.simplayer.ui.navigation.destination.library.LibraryDynamicPlaylistDestination
import com.magickamy.simplayer.ui.screen.library.LibraryDynamicPlaylistType
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.magickamy.simplayer.expect.ui.DiscordWebView
import com.magickamy.simplayer.expect.ui.rememberWebViewState
import com.magickamy.simplayer.extension.getStringBlocking
import com.magickamy.simplayer.ui.component.DevLogInBottomSheet
import com.magickamy.simplayer.ui.component.DevLogInType
import com.magickamy.simplayer.ui.component.RippleIconButton
import com.magickamy.simplayer.ui.icon.ArrowBackIosNew
import com.magickamy.simplayer.ui.icon.LogoDev
import com.magickamy.simplayer.ui.icon.SimpIcons
import com.magickamy.simplayer.ui.theme.typo
import com.magickamy.simplayer.viewModel.LogInViewModel
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import simplayer.composeapp.generated.resources.Res
import simplayer.composeapp.generated.resources.log_in_to_discord
import simplayer.composeapp.generated.resources.login_success

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscordLoginScreen(
    innerPadding: PaddingValues,
    navController: NavController,
    viewModel: LogInViewModel = koinInject(),
    hideBottomNavigation: () -> Unit,
    showBottomNavigation: () -> Unit,
) {
    var devLoginSheet by rememberSaveable {
        mutableStateOf(false)
    }
    // Hide bottom navigation when entering this screen
    LaunchedEffect(Unit) {
        hideBottomNavigation()
    }

    // Show bottom navigation when leaving this screen
    DisposableEffect(Unit) {
        onDispose {
            showBottomNavigation()
        }
    }

    val state = rememberWebViewState()
    Box(modifier = Modifier.fillMaxSize()) {
        Column {
            Spacer(
                Modifier
                    .size(
                        innerPadding.calculateTopPadding() + 64.dp,
                    ),
            )
            // WebView for Discord login
            OfflineOnlyGate(onOpenDownloaded = { navController.navigate(LibraryDynamicPlaylistDestination(type = LibraryDynamicPlaylistType.Downloaded.toStringParams())) }) {
                DiscordWebView(
                    state,
                    aboveContent = {
                        if (devLoginSheet) {
                            DevLogInBottomSheet(
                                onDismiss = {
                                    devLoginSheet = false
                                },
                                onDone = { token ->
                                    devLoginSheet = false
                                    viewModel.saveDiscordToken(token)
                                    viewModel.makeToast(getStringBlocking(Res.string.login_success))
                                    navController.navigateUp()
                                },
                                type = DevLogInType.Discord,
                            )
                        }
                    }
                ) { token ->
                    viewModel.saveDiscordToken(token)
                    viewModel.makeToast(getStringBlocking(Res.string.login_success))
                    navController.navigateUp()
                }
            }
        }
        TopAppBar(
            modifier =
                Modifier
                    .align(Alignment.TopCenter),
            title = {
                Text(
                    text = stringResource(Res.string.log_in_to_discord),
                    style = typo().titleMedium,
                )
            },
            navigationIcon = {
                Box(Modifier.padding(horizontal = 5.dp)) {
                    RippleIconButton(
                        SimpIcons.ArrowBackIosNew,
                        Modifier.size(32.dp),
                        true,
                        tint = MaterialTheme.colorScheme.onSurface,
                    ) {
                        navController.navigateUp()
                    }
                }
            },
            actions = {
                IconButton(
                    onClick = {
                        devLoginSheet = true
                    },
                ) {
                    Icon(
                        SimpIcons.LogoDev,
                        "Developer Mode",
                    )
                }
            },
            colors =
                TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                ),
        )
    }
}
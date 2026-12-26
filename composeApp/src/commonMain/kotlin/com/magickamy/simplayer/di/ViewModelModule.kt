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

package com.magickamy.simplayer.di

import com.magickamy.simplayer.viewModel.AndroidAutoViewModel
import com.magickamy.simplayer.ui.tips.FeatureTipCoordinator
import com.magickamy.simplayer.viewModel.AlbumViewModel
import com.magickamy.simplayer.utils.VersionManager
import com.magickamy.simplayer.viewModel.AnalyticsViewModel
import com.magickamy.simplayer.viewModel.BlockedContentViewModel
import com.magickamy.simplayer.viewModel.ListenTogetherSettingsViewModel
import com.magickamy.simplayer.viewModel.ListenTogetherViewModel
import com.magickamy.simplayer.viewModel.ArtistViewModel
import com.magickamy.simplayer.viewModel.BrowseViewModel
import com.magickamy.simplayer.viewModel.BrowserLoginViewModel
import com.magickamy.simplayer.viewModel.CommentsViewModel
import com.magickamy.simplayer.viewModel.FindLyricsViewModel
import com.magickamy.simplayer.viewModel.LyricsSourcesViewModel
import com.magickamy.simplayer.viewModel.RadioBuilderViewModel
import com.magickamy.simplayer.viewModel.RecognitionHistoryViewModel
import com.magickamy.simplayer.viewModel.SoundCloudPlayerViewModel
import com.magickamy.simplayer.viewModel.HomeViewModel
import com.magickamy.simplayer.viewModel.ImportViewModel
import com.magickamy.simplayer.viewModel.LibraryDynamicPlaylistViewModel
import com.magickamy.simplayer.viewModel.LibrarySidebarViewModel
import com.magickamy.simplayer.viewModel.LibraryViewModel
import com.magickamy.simplayer.viewModel.LocalPlaylistViewModel
import com.magickamy.simplayer.viewModel.LibrarySyncHostViewModel
import com.magickamy.simplayer.viewModel.LibrarySyncPhoneViewModel
import com.magickamy.simplayer.viewModel.LogInViewModel
import com.magickamy.simplayer.viewModel.LoginSyncHostViewModel
import com.magickamy.simplayer.viewModel.LoginSyncSenderViewModel
import com.magickamy.simplayer.viewModel.MoodViewModel
import com.magickamy.simplayer.viewModel.MoreAlbumsViewModel
import com.magickamy.simplayer.viewModel.NotificationViewModel
import com.magickamy.simplayer.viewModel.NowPlayingBottomSheetViewModel
import com.magickamy.simplayer.viewModel.PlaylistViewModel
import com.magickamy.simplayer.viewModel.PodcastViewModel
import com.magickamy.simplayer.viewModel.SearchViewModel
import com.magickamy.simplayer.viewModel.AutoEqViewModel
import com.magickamy.simplayer.viewModel.SettingsViewModel
import com.magickamy.simplayer.viewModel.SharedViewModel
import com.magickamy.simplayer.viewModel.SongSelectionViewModel
import com.magickamy.simplayer.viewModel.TasteViewModel
import com.magickamy.simplayer.viewModel.WrappedViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import com.magickamy.simplayer.viewModel.MediaQualityViewModel

val viewModelModule =
    module {
        single {
            SharedViewModel(
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
            )
        }
        // The one tooltip coordinator for every window and screen.
        single { FeatureTipCoordinator(get()) }
        single {
            SearchViewModel(
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            SongSelectionViewModel(
                get(),
                get(),
            )
        }
        // Only one of these resolves on a given platform: Desktop binds the host repository, Android the
        // sender. Koin resolves dependencies when a ViewModel is created, not when it is declared.
        viewModel { LoginSyncHostViewModel(get()) }
        viewModel { LoginSyncSenderViewModel(get(), get()) }
        viewModel { LibrarySyncHostViewModel(get()) }
        viewModel { LibrarySyncPhoneViewModel(get()) }
        viewModel { BrowserLoginViewModel(get()) }
        viewModel { CommentsViewModel(get(), get()) }
        viewModel { LyricsSourcesViewModel(get()) }
        viewModel { BlockedContentViewModel(get(), get()) }
        viewModel { RecognitionHistoryViewModel(get()) }
        viewModel { FindLyricsViewModel(get(), get()) }
        viewModel { SoundCloudPlayerViewModel(get()) }
        viewModel {
            NowPlayingBottomSheetViewModel(
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            LibraryViewModel(
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            LibraryDynamicPlaylistViewModel(
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            ImportViewModel(
                get(),
            )
        }
        viewModel {
            AlbumViewModel(
                get(),
                get(),
            )
        }
        viewModel {
            HomeViewModel(
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            AutoEqViewModel(
                get(),
                get(),
            )
        }
        viewModel {
            SettingsViewModel(
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            ArtistViewModel(
                get(),
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            PlaylistViewModel(
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            LogInViewModel(
                get(),
                get(),
            )
        }
        viewModel {
            PodcastViewModel(
                get(),
                get(),
            )
        }
        viewModel {
            MoreAlbumsViewModel(
                get(),
            )
        }
        viewModel {
            BrowseViewModel(
                get(),
            )
        }
        viewModel {
            RadioBuilderViewModel(
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            LibrarySidebarViewModel(
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            LocalPlaylistViewModel(
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            NotificationViewModel(
                get(),
            )
        }
        viewModel {
            MoodViewModel(
                get(),
                get(),
            )
        }
        viewModel {
            AnalyticsViewModel(
                get(),
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            WrappedViewModel(
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            TasteViewModel(
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            ListenTogetherSettingsViewModel(get())
        }
        viewModel {
            MediaQualityViewModel(get())
        }
        viewModel {
            AndroidAutoViewModel(get(), get(), get(), get(), getOrNull())
        }
        viewModel {
            ListenTogetherViewModel(
                repository = get(),
                dataStore = get(),
                bridge = get(),
            )
        }

    }

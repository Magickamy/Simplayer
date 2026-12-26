package com.magickamy.simplayer.di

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
            )
        }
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
            ListenTogetherViewModel(
                repository = get(),
                dataStore = get(),
                bridge = get(),
            )
        }

    }

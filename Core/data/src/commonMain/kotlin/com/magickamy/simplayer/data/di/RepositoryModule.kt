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

package com.magickamy.simplayer.data.di

import com.magickamy.simplayer.data.mediaservice.LanCastManager
import com.magickamy.simplayer.domain.mediaservice.player.OutputSwitcher
import com.magickamy.simplayer.common.AppIdentity
import com.magickamy.simplayer.common.Config.SERVICE_SCOPE
import com.magickamy.simplayer.data.io.fileDir
import com.magickamy.simplayer.data.repository.AccountRepositoryImpl
import com.magickamy.simplayer.data.repository.AlbumRepositoryImpl
import com.magickamy.simplayer.data.repository.AnalyticsRepositoryImpl
import com.magickamy.simplayer.data.repository.ArtistRepositoryImpl
import com.magickamy.simplayer.data.repository.AutoEqRepositoryImpl
import com.magickamy.simplayer.data.repository.BlockedContentRepositoryImpl
import com.magickamy.simplayer.data.lyrics.LyricsRomanizerRepositoryImpl
import com.magickamy.simplayer.data.repository.CommonRepositoryImpl
import com.magickamy.simplayer.data.repository.DiscordRepositoryImpl
import com.magickamy.simplayer.data.repository.EqualizerRepositoryImpl
import com.magickamy.simplayer.data.repository.HomeRepositoryImpl
import com.magickamy.simplayer.data.repository.ImportRepositoryImpl
import com.magickamy.simplayer.data.repository.LocalPlaylistRepositoryImpl
import com.magickamy.simplayer.data.repository.LyricsCanvasRepositoryImpl
import com.magickamy.simplayer.data.repository.PlaybackPositionRepositoryImpl
import com.magickamy.simplayer.data.repository.PlaylistRepositoryImpl
import com.magickamy.simplayer.data.repository.PodcastRepositoryImpl
import com.magickamy.simplayer.data.repository.CarRepositoryImpl
import com.magickamy.simplayer.data.repository.RecognitionHistoryRepositoryImpl
import com.magickamy.simplayer.data.repository.SearchRepositoryImpl
import com.magickamy.simplayer.data.repository.SongRepositoryImpl
import com.magickamy.simplayer.data.repository.StreamRepositoryImpl
import com.magickamy.simplayer.data.repository.TasteRepositoryImpl
import com.magickamy.simplayer.data.repository.UpdateRepositoryImpl
import com.magickamy.simplayer.data.repository.UsageStatisticsRepositoryImpl
import com.magickamy.simplayer.data.dataStore.createLocalDataStore
import com.magickamy.simplayer.domain.repository.AccountRepository
import com.magickamy.simplayer.domain.repository.AlbumRepository
import com.magickamy.simplayer.domain.repository.AnalyticsRepository
import com.magickamy.simplayer.domain.repository.ArtistRepository
import com.magickamy.simplayer.domain.repository.AutoEqRepository
import com.magickamy.simplayer.domain.repository.BlockedContentRepository
import com.magickamy.simplayer.domain.repository.LyricsRomanizerRepository
import com.magickamy.simplayer.domain.repository.CommonRepository
import com.magickamy.simplayer.domain.repository.DiscordRepository
import com.magickamy.simplayer.domain.repository.EqualizerRepository
import com.magickamy.simplayer.domain.repository.HomeRepository
import com.magickamy.simplayer.domain.repository.ImportRepository
import com.magickamy.simplayer.domain.repository.LocalPlaylistRepository
import com.magickamy.simplayer.domain.repository.LyricsCanvasRepository
import com.magickamy.simplayer.domain.repository.PlaybackPositionRepository
import com.magickamy.simplayer.domain.repository.PlaylistRepository
import com.magickamy.simplayer.domain.repository.PodcastRepository
import com.magickamy.simplayer.domain.repository.CarRepository
import com.magickamy.simplayer.domain.repository.RecognitionHistoryRepository
import com.magickamy.simplayer.domain.repository.SearchRepository
import com.magickamy.simplayer.domain.repository.SongRepository
import com.magickamy.simplayer.domain.repository.StreamRepository
import com.magickamy.simplayer.domain.repository.TasteRepository
import com.magickamy.simplayer.domain.repository.UpdateRepository
import com.magickamy.simplayer.domain.repository.UsageStatisticsRepository
import org.koin.core.qualifier.named
import org.koin.dsl.module

val repositoryModule =
    module {
        single<AccountRepository>(createdAtStart = true) {
            AccountRepositoryImpl(get(), get())
        }

        single<AlbumRepository>(createdAtStart = true) {
            AlbumRepositoryImpl(get(), get())
        }

        single<ArtistRepository>(createdAtStart = true) {
            ArtistRepositoryImpl(get(), get(), get())
        }

        single<CommonRepository>(createdAtStart = true) {
            CommonRepositoryImpl(get(named(SERVICE_SCOPE)), get(), get(), get(), get(), get()).apply {
                this.init("${fileDir()}/ytdlp-cookie.txt", get(), get<AppIdentity>().isDevBuild)
            }
        }

        // At start: a Full build drops the token kizzy's login left behind as soon as it launches.
        single<DiscordRepository>(createdAtStart = true) {
            DiscordRepositoryImpl(get())
        }

        // Lazy for the same reason its client is: the picker is the only thing that wants it.
        single<AutoEqRepository> {
            AutoEqRepositoryImpl(get(), get())
        }

        // Lazy: constructing it costs a few File.length() calls (plus, while the pack is missing,
        // one background read of the stored selection), but the kuromoji dictionary behind it is
        // loaded on first Japanese line, or right after a download installs it, and never at
        // startup — so this must NOT be createdAtStart, or every launch pays for a feature most
        // listeners leave off. The path is where Android keeps the downloaded ipadic pack (the
        // APK no longer bundles it); Desktop and iOS ignore it.
        single<LyricsRomanizerRepository> {
            LyricsRomanizerRepositoryImpl("${fileDir()}/kuromoji-ipadic", get())
        }

        single<HomeRepository>(createdAtStart = true) {
            HomeRepositoryImpl(get(), get(), get())
        }

        single<ImportRepository>(createdAtStart = true) {
            ImportRepositoryImpl(get(), get())
        }

        single<LocalPlaylistRepository>(createdAtStart = true) {
            LocalPlaylistRepositoryImpl(get(), get())
        }

        single<LyricsCanvasRepository>(createdAtStart = true) {
            LyricsCanvasRepositoryImpl(get(), get(), get(), get(), get())
        }

        single<PlaylistRepository>(createdAtStart = true) {
            PlaylistRepositoryImpl(get(), get(), get(), get(), get())
        }

        single<PodcastRepository>(createdAtStart = true) {
            PodcastRepositoryImpl(get(), get())
        }

        single<SearchRepository>(createdAtStart = true) {
            SearchRepositoryImpl(get(), get())
        }

        single<SongRepository>(createdAtStart = true) {
            SongRepositoryImpl(get(), get(), get(), get(), get(), get(), get())
        }

        single<OutputSwitcher> { LanCastManager(get(), get(), get()) }
        single<StreamRepository>(createdAtStart = true) {
            StreamRepositoryImpl(get(), get())
        }

        single<UpdateRepository>(createdAtStart = true) {
            UpdateRepositoryImpl(get())
        }

        single<AnalyticsRepository>(createdAtStart = true) {
            AnalyticsRepositoryImpl(get(), get())
        }

        // Lazy: only the taste card in Library asks for it.
        single<TasteRepository> {
            TasteRepositoryImpl(get(), get())
        }

        single<UsageStatisticsRepository> {
            UsageStatisticsRepositoryImpl(createLocalDataStore("usage_statistics"))
        }

        single<BlockedContentRepository> {
            BlockedContentRepositoryImpl(get())
        }

        single<PlaybackPositionRepository> {
            PlaybackPositionRepositoryImpl(get())
        }

        single<EqualizerRepository> {
            EqualizerRepositoryImpl(get(), get(), get())
        }

        single<CarRepository> {
            CarRepositoryImpl(get())
        }
        single<RecognitionHistoryRepository> {
            RecognitionHistoryRepositoryImpl(get())
        }
    }

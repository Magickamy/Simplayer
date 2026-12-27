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

import DatabaseDao
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.sqlite.SQLiteDriver
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import com.magickamy.simplayer.data.dataStore.DataStoreManagerImpl
import com.magickamy.simplayer.data.dataStore.createDataStoreInstance
import com.magickamy.simplayer.data.dataStore.createLocalDataStore
import com.magickamy.simplayer.data.db.Converters
import com.magickamy.simplayer.data.db.MusicDatabase
import com.magickamy.simplayer.data.db.SyncDao
import com.magickamy.simplayer.data.librarysync.SyncChangeRecorder
import com.magickamy.simplayer.data.librarysync.SyncPrefs
import com.magickamy.simplayer.data.librarysync.createLibrarySyncDataStore
import com.magickamy.simplayer.data.radio.AiArtistFilter
import com.magickamy.simplayer.data.audioanalysis.AudioAnalysisContributor
import com.magickamy.simplayer.data.genre.SongGenreFetcher
import com.magickamy.simplayer.data.db.datasource.AnalyticsDatasource
import com.magickamy.simplayer.data.db.datasource.LocalDataSource
import com.magickamy.simplayer.data.db.getDatabaseBuilder
import com.magickamy.simplayer.domain.manager.DataStoreManager
import com.magickamy.simplayer.kotlinytmusicscraper.YouTube
import com.magickamy.simplayer.spotify.Spotify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import org.koin.dsl.module
import org.simplayer.aiservice.AiClient
import org.simplayer.lyrics.SimplayerLyricsClient
import kotlin.time.ExperimentalTime
import org.simplayer.autoeq.AutoEq

/** How much of the database each connection keeps in memory; null leaves it at SQLite's 2 MB. Room opens five of them. */
var databaseCacheKb: Int? = null

private class CacheLimitedDriver(
    private val driver: SQLiteDriver,
    private val cacheKb: Int,
) : SQLiteDriver by driver {
    override fun open(fileName: String) = driver.open(fileName).also { it.execSQL("PRAGMA cache_size = -$cacheKb") }
}

@OptIn(ExperimentalTime::class)
val databaseModule =
    module {
        single(createdAtStart = true) {
            Converters()
        }
        // Database
        single(createdAtStart = true) {
            getDatabaseBuilder(
                get<Converters>()
            )
                .setDriver(BundledSQLiteDriver().let { driver -> databaseCacheKb?.let { CacheLimitedDriver(driver, it) } ?: driver })
                .setQueryCoroutineContext(Dispatchers.IO)
                .build()
        }
        // DatabaseDao
        single(createdAtStart = true) {
            get<MusicDatabase>().getDatabaseDao()
        }
        // Library sync (#2663): its own small preferences file, its DAO, and the recorder every
        // write to a synced item goes through.
        single(createdAtStart = true) {
            get<MusicDatabase>().getSyncDao()
        }
        single(createdAtStart = true) {
            SyncPrefs(createLibrarySyncDataStore())
        }
        single(createdAtStart = true) {
            SyncChangeRecorder(get<SyncDao>(), get<SyncPrefs>())
        }
        // LocalDataSource
        single(createdAtStart = true) {
            LocalDataSource(get<DatabaseDao>(), get<MusicDatabase>(), get<SyncChangeRecorder>())
        }
        // AnalyticsDatasource
        single(createdAtStart = true) {
            AnalyticsDatasource(get<DatabaseDao>(), get<SyncChangeRecorder>())
        }
        // Datastore
        single(createdAtStart = true) {
            createDataStoreInstance()
        }
        // DatastoreManager
        single<DataStoreManager>(createdAtStart = true) {
            DataStoreManagerImpl(get<DataStore<Preferences>>())
        }

        // Move YouTube from Singleton to Koin DI
        single(createdAtStart = true) {
            YouTube()
        }

        // AiSList, cached in its own file outside the settings backup (see AiArtistFilter).
        single(createdAtStart = true) {
            AiArtistFilter(get<YouTube>(), get<DataStoreManager>(), createLocalDataStore("ai_artist_list"))
        }

        // The one place genres are looked up and stored (song.genres, database 34).
        single {
            SongGenreFetcher(get<LocalDataSource>(), get<YouTube>(), get<DataStoreManager>())
        }

        // Shares a listened song's loudness, length, BPM, key and genres with the lyrics server.
        single {
            AudioAnalysisContributor(
                get<LocalDataSource>(),
                get<SongGenreFetcher>(),
                get<SimplayerLyricsClient>(),
                get<DataStoreManager>(),
            )
        }

        single(createdAtStart = true) {
            Spotify()
        }

        single(createdAtStart = true) {
            AiClient()
        }

        single(createdAtStart = true) {
            SimplayerLyricsClient()
        }

        // Not created at start, unlike the rest: nothing needs it until someone opens the AutoEq
        // picker, and it holds an HTTP client the vast majority of sessions never use.
        single {
            AutoEq()
        }
    }
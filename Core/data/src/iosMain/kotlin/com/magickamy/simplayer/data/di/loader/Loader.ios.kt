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

package com.magickamy.simplayer.data.di.loader

import com.magickamy.simplayer.common.Config.SERVICE_SCOPE
import com.magickamy.simplayer.data.player.AvPlayerAdapter
import com.magickamy.simplayer.data.player.IosAudioCache
import com.magickamy.simplayer.domain.manager.DataStoreManager
import kotlinx.coroutines.flow.first
import com.magickamy.simplayer.data.player.IosDownloads
import com.magickamy.simplayer.domain.mediaservice.handler.DownloadHandler
import com.magickamy.simplayer.domain.mediaservice.player.MediaPlayerInterface
import com.magickamy.simplayer.domain.repository.CacheRepository
import com.magickamy.simplayer.data.librarysync.LibrarySyncPhoneRepositoryImpl
import com.magickamy.simplayer.data.librarysync.SyncApplier
import com.magickamy.simplayer.data.librarysync.SyncEngine
import com.magickamy.simplayer.data.librarysync.SyncedSettings
import com.magickamy.simplayer.data.loginsync.LoginSyncSenderRepositoryImpl
import com.magickamy.simplayer.data.loginsync.LoginSyncStore
import com.magickamy.simplayer.domain.repository.LibrarySyncPhoneRepository
import com.magickamy.simplayer.domain.repository.LibrarySyncRepository
import com.magickamy.simplayer.domain.repository.LoginSyncSenderRepository
import org.simplayer.loginsync.LoginSyncClient
import org.simplayer.loginsync.PairedSyncClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.koin.core.context.loadKoinModules
import org.koin.core.qualifier.named
import org.koin.dsl.module

actual fun loadMediaService() {
    loadKoinModules(module {
        single<CoroutineScope>(named(SERVICE_SCOPE)) {
            CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        }
        single { IosAudioCache { get<DataStoreManager>().maxSongCacheSize.first().toLong() } }
        single { AvPlayerAdapter(get(), get(), get()) }
        single<MediaPlayerInterface> { get<AvPlayerAdapter>() }
        single { IosDownloads(get(), get(), get(), get()) }
        single<DownloadHandler> { get<IosDownloads>() }
        single<CacheRepository> { get<IosDownloads>() }
    })
}

actual fun loadLoginSyncModule() {
    loadKoinModules(
        module {
            // The iPhone sends sign-ins to the Desktop and drives library sync rounds, as Android does.
            single { LoginSyncStore(get(), get(), get()) }
            single<LoginSyncSenderRepository> { LoginSyncSenderRepositoryImpl(get(), LoginSyncClient()) }
            single { SyncedSettings(get(), get()) }
            single { SyncEngine(get(), get(), SyncApplier(get(), get()), get()) }
            single<LibrarySyncPhoneRepository> {
                LibrarySyncPhoneRepositoryImpl(get(), get(), get(), get(), get(), get(), PairedSyncClient())
            }
            single<LibrarySyncRepository> { get<LibrarySyncPhoneRepository>() }
        },
    )
}

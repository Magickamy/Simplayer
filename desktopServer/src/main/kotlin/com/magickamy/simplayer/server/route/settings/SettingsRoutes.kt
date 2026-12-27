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

package com.magickamy.simplayer.server.route.settings

import com.magickamy.simplayer.domain.data.entities.AutoEqEntryEntity
import com.magickamy.simplayer.domain.data.model.blocked.BlockedArtist
import com.magickamy.simplayer.domain.data.model.blocked.BlockedSong
import com.magickamy.simplayer.domain.data.model.lyrics.LyricsSource
import com.magickamy.simplayer.domain.data.model.lyrics.LyricsSourceSetting
import com.magickamy.simplayer.domain.data.player.EqualizerSettings
import com.magickamy.simplayer.domain.manager.DataStoreManager
import com.magickamy.simplayer.domain.manager.DataStoreManager.Values.FALSE
import com.magickamy.simplayer.domain.manager.DataStoreManager.Values.TRUE
import com.magickamy.simplayer.domain.manager.NetworkPrefs
import com.magickamy.simplayer.domain.mediaservice.handler.MediaPlayerHandler
import com.magickamy.simplayer.domain.repository.AutoEqRepository
import com.magickamy.simplayer.domain.repository.BlockedContentRepository
import com.magickamy.simplayer.domain.repository.CommonRepository
import com.magickamy.simplayer.domain.repository.DiscordRepository
import com.magickamy.simplayer.domain.repository.EqualizerRepository
import com.magickamy.simplayer.domain.repository.UpdateRepository
import com.magickamy.simplayer.ktorext.network.AppNetwork
import com.magickamy.simplayer.ktorext.network.DohProbe
import com.magickamy.simplayer.ktorext.network.DohProbeResult
import com.magickamy.simplayer.server.bridge.EqualizerChangeDto
import com.magickamy.simplayer.server.bridge.EqualizerPresetDto
import com.magickamy.simplayer.server.bridge.ImportFileDto
import com.magickamy.simplayer.server.bridge.MINI_WINDOW_BOUNDS
import com.magickamy.simplayer.server.bridge.SettingBlockedArtistDto
import com.magickamy.simplayer.server.bridge.SettingsAudio
import com.magickamy.simplayer.server.bridge.SettingsJobs
import com.magickamy.simplayer.server.bridge.SettingsPages
import com.magickamy.simplayer.server.bridge.TIP_BASELINE_KEY
import com.magickamy.simplayer.server.bridge.badSetting
import com.magickamy.simplayer.server.bridge.latestRelease
import com.magickamy.simplayer.server.bridge.settingsTable
import com.magickamy.simplayer.server.http.HttpFailure
import com.magickamy.simplayer.server.http.SettingSwitchDto
import com.magickamy.simplayer.server.http.SettingValueDto
import com.magickamy.simplayer.server.http.decodeBody
import com.magickamy.simplayer.server.http.postCommand
import com.magickamy.simplayer.server.http.respondJson
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.call
import io.ktor.server.application.install
import io.ktor.server.http.HttpRequestLifecycle
import io.ktor.server.request.receiveText
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.booleanOrNull

/** The ids of ui/tips/FeatureTips.kt. */
internal val tipIds =
    listOf(
        "home_create", "home_avatar", "home_moods", "search_recognize", "search_filters",
        "player_output", "player_lyrics", "player_comments", "player_queue", "lyrics_share",
        "menu_find_lyrics", "menu_block", "menu_sleep_timer", "menu_share_image",
        "library_replay_mix", "library_wrapped", "library_taste", "library_cached",
        "analytics_range", "analytics_receipt", "analytics_calendar", "artist_you_and", "artist_liked",
        "settings_media_quality", "settings_equalizer", "settings_network", "settings_devices",
        "settings_android_auto", "settings_scrobbling", "desktop_sidebar", "desktop_mini_player",
    )

@Serializable
internal data class DownloadedOnlyDto(val enabled: Boolean)

internal fun Route.settingsRoutes(
    dataStore: DataStoreManager,
    handler: MediaPlayerHandler,
    jobs: SettingsJobs,
    pages: SettingsPages,
    audio: SettingsAudio,
    blocked: BlockedContentRepository,
    common: CommonRepository,
    updates: UpdateRepository,
    equalizer: EqualizerRepository,
    autoEq: AutoEqRepository,
    discord: DiscordRepository,
) {
    postCommand("/downloaded-only") { body ->
        val enabled = body.decodeBody<DownloadedOnlyDto>().enabled
        dataStore.putString(NetworkPrefs.OFFLINE_ONLY, if (enabled) TRUE else FALSE)
        withTimeoutOrNull(5_000L) {
            AppNetwork.awaitLoaded()
            AppNetwork.settings.first { it.offlineOnly == enabled }
        } ?: throw HttpFailure(HttpStatusCode.GatewayTimeout, "The network setting did not take effect")
    }
    route("/settings") {
        install(HttpRequestLifecycle) { cancelCallOnClose = true }
        // With `seen`, the answer waits until the pages would show something else than that revision.
        get {
            val seen = call.request.queryParameters["seen"]?.toIntOrNull()
            val now = pages.read()
            call.respondJson(if (seen != null && now.revision == seen) pages.next(seen) ?: now else now)
        }
        post {
            val change = call.receiveText().decodeBody<SettingDto>()
            val setting = settingsTable.firstOrNull { it.key == change.key } ?: throw badSetting()
            val refused = change.key == "eight_d_enabled" && change.value.booleanOrNull == true && !handler.player.eightDAvailable.value
            if (!refused) {
                audio.hear(change.key, change.value)
                setting.write(dataStore, change.value)
            }
            call.respondJson(SettingSwitchDto(!refused))
        }
        rowRoutes(dataStore, blocked, common, updates, jobs)
        equalizerRoutes(equalizer, autoEq, audio)
        serviceRoutes(dataStore, discord)
    }
}

private fun Route.rowRoutes(
    dataStore: DataStoreManager,
    blocked: BlockedContentRepository,
    common: CommonRepository,
    updates: UpdateRepository,
    jobs: SettingsJobs,
) {
    postCommand("/tips/show-again") {
        tipIds.forEach { dataStore.putString(tipSeenKey(it), FALSE) }
        dataStore.putString(TIP_BASELINE_KEY, "0")
        dataStore.putString(TIPS_ENABLED_KEY, TRUE)
    }
    postCommand("/language") { jobs.setLanguage(it.decodeBody<SettingValueDto>().value) }
    postCommand("/mini-window-bounds") { body ->
        val bounds = body.decodeBody<SettingValueDto>().value
        val fields = bounds.split(',', limit = 5).map { it.toFloatOrNull()?.takeIf { value -> value.isFinite() } ?: throw badSetting() }
        if (fields.size != 4 || fields[2] < 200f || fields[3] < 56f) throw badSetting()
        dataStore.putString(MINI_WINDOW_BOUNDS, bounds)
    }
    post("/auto-download-liked") {
        val enabled = call.receiveText().decodeBody<SettingSwitchDto>().enabled
        call.respondJson(SettingCountDto(jobs.setAutoDownloadLikedSongs(enabled)))
    }
    postCommand("/sync-follow") { jobs.setSyncFollowToYouTube(it.decodeBody<SettingSwitchDto>().enabled) }
    postCommand("/unblock-song") { blocked.setSongBlocked(BlockedSong(videoId = it.decodeBody<SettingValueDto>().value, title = ""), false) }
    postCommand("/unblock-artist") { body ->
        val artist = body.decodeBody<SettingBlockedArtistDto>()
        blocked.setArtistBlocked(BlockedArtist(artist.id, artist.name, artist.thumbnail), false)
    }
    postCommand("/lyrics-sources") { body ->
        val sources =
            body.decodeBody<SettingLyricsSourcesDto>().sources.map { row ->
                LyricsSourceSetting(LyricsSource.entries.firstOrNull { it.id == row.id } ?: throw badSetting(), row.enabled)
            }
        dataStore.setLyricsSources(sources)
    }
    get("/secure-dns/probe") {
        val answer =
            when (val result = DohProbe.probe(call.request.queryParameters["url"].orEmpty())) {
                is DohProbeResult.Works -> DnsProbeDto(millis = result.millis)
                is DohProbeResult.Failed -> DnsProbeDto(failure = result.reason.name)
            }
        call.respondJson(answer)
    }
    postCommand("/ai-key") { jobs.setAiKey(it.decodeBody<SettingValueDto>().value) }
    // Empty when the provider has no list to give; the page then lets the user type an ID.
    get("/ai-models") { call.respondJson(AiModelsDto(common.getAiModels().getOrDefault(emptyList()))) }
    post("/clear-history") { call.respondJson(SettingCountDto(jobs.clearHistory())) }
    post("/check-update") { call.respondJson(ReleaseCheckDto(latestRelease(dataStore, updates))) }
    postCommand("/backup") { jobs.backup() }
    postCommand("/restore") { jobs.restore(it.decodeBody<SettingValueDto>().value) }
    postCommand("/import") { jobs.startImport(it.decodeBody<ImportFileDto>()) }
    postCommand("/import/dismiss") { jobs.dismissImport() }
}

private fun Route.equalizerRoutes(equalizer: EqualizerRepository, autoEq: AutoEqRepository, audio: SettingsAudio) {
    postCommand("/equalizer") { body ->
        val change = body.decodeBody<EqualizerChangeDto>()
        audio.hear(change)
        equalizer.update(change.target) {
            it.copy(bandsDb = change.bands ?: it.bandsDb, preampDb = change.preamp ?: it.preampDb)
        }
    }
    postCommand("/equalizer/save-preset") { body ->
        val preset = body.decodeBody<EqualizerPresetDto>()
        equalizer.savePreset(preset.name, preset.bands, preset.preamp)
    }
    postCommand("/equalizer/delete-preset") { equalizer.deletePreset(it.decodeBody<SettingValueDto>().value) }
    get("/autoeq") {
        val cached = autoEq.cachedCurvePaths()
        val found = autoEq.search(call.request.queryParameters["query"].orEmpty())
        call.respondJson(AutoEqListDto(found.map { it.toSettingsDto(it.path in cached) }, autoEq.cachedCount()))
    }
    post("/autoeq/refresh") {
        val changed = autoEq.refreshIndex()
        call.respondJson(AutoEqRefreshDto(changed, autoEq.cachedCount()))
    }
    postCommand("/autoeq/apply") { body ->
        val (entry, target) = body.decodeBody<AutoEqApplyDto>()
        val curve =
            autoEq.loadCurve(AutoEqEntryEntity(entry.path, entry.name, entry.source, entry.rig))
                ?: throw HttpFailure(HttpStatusCode.BadGateway, "The curve could not be downloaded")
        equalizer.update(target) {
            it.copy(
                bandsDb = curve.bandsDb,
                preampDb = curve.preampDb,
                autoEqProfile = EqualizerSettings.autoEqProfile("${entry.name} · ${entry.source}", curve.bandsDb),
            )
        }
    }
}

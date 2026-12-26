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

package com.magickamy.simplayer.server.route.player

import com.magickamy.simplayer.server.bridge.MenuAddToPlaylistDto
import com.magickamy.simplayer.server.bridge.MenuAddToYouTubePlaylistDto
import com.magickamy.simplayer.server.bridge.MenuBlockArtistDto
import com.magickamy.simplayer.server.bridge.MenuBlockSongDto
import com.magickamy.simplayer.server.bridge.MenuCreatePlaylistDto
import com.magickamy.simplayer.server.bridge.MenuDislikeDto
import com.magickamy.simplayer.server.bridge.MenuDownloadSongsDto
import com.magickamy.simplayer.server.bridge.MenuLikePlaylistDto
import com.magickamy.simplayer.server.bridge.MenuLikeSongsDto
import com.magickamy.simplayer.server.bridge.MenuQueueRowDto
import com.magickamy.simplayer.server.bridge.MenuSleepChoiceDto
import com.magickamy.simplayer.server.bridge.MenuSpeedDto
import com.magickamy.simplayer.server.bridge.Menus
import com.magickamy.simplayer.server.http.HttpFailure
import com.magickamy.simplayer.server.http.decodeBody
import com.magickamy.simplayer.server.http.postCommand
import com.magickamy.simplayer.server.http.respondJson
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receiveText
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import kotlinx.serialization.Serializable

@Serializable
internal data class MenuSongIdsDto(val ids: List<String>)

@Serializable
internal data class MenuSongIdDto(val id: String)

@Serializable
internal data class MenuQueuedDto(val count: Int)

@Serializable
internal data class MenuRatedDto(val done: Boolean)

@Serializable
internal data class MenuCreatedPlaylistDto(val id: Long)

internal fun Route.menuRoutes(menus: Menus) {
    get("/menu/state") { call.respondJson(menus.state()) }

    get("/menu/song") {
        val id = call.request.queryParameters["id"] ?: throw HttpFailure(HttpStatusCode.BadRequest, "Song id is required")
        call.respondJson(menus.song(id))
    }
    post("/menu/song") { call.respondJson(menus.song(call.receiveText().decodeBody<PlayTrackDto>().track)) }
    postCommand("/menu/like") { body -> menus.like(body.decodeBody<MenuLikeSongsDto>()) }
    postCommand("/menu/download") { body -> menus.download(body.decodeBody<MenuDownloadSongsDto>()) }
    postCommand("/menu/download/remove") { body -> menus.removeDownload(body.decodeBody<MenuSongIdDto>().id) }
    post("/menu/dislike") { call.respondJson(MenuRatedDto(menus.dislike(call.receiveText().decodeBody<MenuDislikeDto>()))) }

    post("/menu/queue/next") { call.respondJson(MenuQueuedDto(menus.playNext(call.receiveText().decodeBody<MenuSongIdsDto>().ids))) }
    post("/menu/queue/add") { call.respondJson(MenuQueuedDto(menus.addToQueue(call.receiveText().decodeBody<MenuSongIdsDto>().ids))) }
    postCommand("/menu/queue/row") { body -> menus.changeRow(body.decodeBody<MenuQueueRowDto>()) }

    get("/menu/playlists") { call.respondJson(menus.localPlaylists()) }
    get("/menu/playlists/youtube") { call.respondJson(menus.youTubePlaylists()) }
    postCommand("/menu/playlists/add") { body -> menus.addToPlaylist(body.decodeBody<MenuAddToPlaylistDto>()) }
    postCommand("/menu/playlists/youtube/add") { body -> menus.addToYouTubePlaylist(body.decodeBody<MenuAddToYouTubePlaylistDto>()) }
    post("/menu/playlists/create") {
        call.respondJson(MenuCreatedPlaylistDto(menus.createPlaylist(call.receiveText().decodeBody<MenuCreatePlaylistDto>())))
    }

    get("/menu/playlist") {
        val id = call.request.queryParameters["id"] ?: throw HttpFailure(HttpStatusCode.BadRequest, "Playlist id is required")
        call.respondJson(menus.playlist(id))
    }
    postCommand("/menu/playlist/like") { body -> menus.likePlaylist(body.decodeBody<MenuLikePlaylistDto>()) }

    get("/menu/blocked") {
        val query = call.request.queryParameters
        call.respondJson(menus.blocked(query["song"], query.getAll("artist").orEmpty().zip(query.getAll("name").orEmpty())))
    }
    postCommand("/menu/block/song") { body -> menus.blockSong(body.decodeBody<MenuBlockSongDto>()) }
    postCommand("/menu/block/artist") { body -> menus.blockArtist(body.decodeBody<MenuBlockArtistDto>()) }

    postCommand("/menu/sleep") { body -> menus.setSleep(body.decodeBody<MenuSleepChoiceDto>()) }
    postCommand("/menu/speed") { body -> menus.setSpeed(body.decodeBody<MenuSpeedDto>()) }
}

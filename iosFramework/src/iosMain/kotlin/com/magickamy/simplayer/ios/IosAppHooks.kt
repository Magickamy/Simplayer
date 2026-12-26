package com.magickamy.simplayer.ios

import com.magickamy.simplayer.MetricsBridge
import com.magickamy.simplayer.WebViewLinkBridge
import com.magickamy.simplayer.cast.CastBridge

fun iosAppDidLaunch() = com.magickamy.simplayer.iosAppDidLaunch()

fun iosAppDidBecomeActive() = com.magickamy.simplayer.iosAppDidBecomeActive()

fun iosAppDidEnterBackground() = com.magickamy.simplayer.iosAppDidEnterBackground()

fun iosHandleBackgroundSessionEvents(
    identifier: String,
    completion: () -> Unit,
) = com.magickamy.simplayer.iosHandleBackgroundSessionEvents(identifier, completion)

fun iosSetCastBridge(bridge: CastBridge) = com.magickamy.simplayer.iosSetCastBridge(bridge)

fun iosSetMetricsBridge(bridge: MetricsBridge) = com.magickamy.simplayer.iosSetMetricsBridge(bridge)

fun iosSetWebViewLinkBridge(bridge: WebViewLinkBridge) = com.magickamy.simplayer.iosSetWebViewLinkBridge(bridge)

/** What Swift's GoogleCast listeners report (CastBridge.swift); composeApp's own object is not exported. */
object CastEvents {
    fun devicesChanged(
        ids: List<String>,
        names: List<String>,
        connectedId: String?,
    ) = com.magickamy.simplayer.cast.CastEvents.devicesChanged(ids, names, connectedId)

    fun sessionChanged(deviceName: String?) = com.magickamy.simplayer.cast.CastEvents.sessionChanged(deviceName)

    fun statusChanged(
        playing: Boolean,
        buffering: Boolean,
        positionMs: Long,
        durationMs: Long,
        finished: Boolean,
    ) = com.magickamy.simplayer.cast.CastEvents.statusChanged(playing, buffering, positionMs, durationMs, finished)
}

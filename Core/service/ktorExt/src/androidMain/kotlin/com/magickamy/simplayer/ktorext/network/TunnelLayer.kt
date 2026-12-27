package com.magickamy.simplayer.ktorext.network

import okhttp3.ConnectionPool
import okhttp3.Dns
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.net.Inet4Address
import java.net.InetAddress
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

// Keep this file identical to the other JVM copy.

/** One pool for every client, so a connection opened while resolving a song is reused to stream it. */
internal val sharedPool: ConnectionPool by lazy {
    // Tunnels drop idle sockets quietly; do not keep them for long.
    AppConnections.newPool(ConnectionPool(12, 60, TimeUnit.SECONDS))
}

/** IPv4 first (most tunnels carry no IPv6), cached, with the last good answer if a lookup fails. */
internal object SteadyDns : Dns {
    private class Entry(val settings: NetworkSettings, val addresses: List<InetAddress>, val at: Long)

    private val cache = ConcurrentHashMap<String, Entry>()

    override fun lookup(hostname: String): List<InetAddress> {
        val settings = AppNetwork.current
        val known = cache[hostname]?.takeIf { it.settings == settings }
        if (known != null && System.nanoTime() - known.at < TimeUnit.MINUTES.toNanos(5)) return known.addresses
        return try {
            AppDns.lookup(hostname).sortedBy { it !is Inet4Address }
                .also { cache[hostname] = Entry(settings, it, System.nanoTime()) }
        } catch (e: IOException) {
            if (e is OfflineOnlyException) throw e
            known?.addresses ?: throw e
        }
    }
}

/** Retries a safe request on a fresh connection when the tunnel drops it. */
internal object RecoverInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        var attempt = 0
        while (true) {
            try {
                return chain.proceed(chain.request())
            } catch (e: IOException) {
                val give = e is OfflineOnlyException || e is StaleRouteException ||
                    chain.call().isCanceled() || !isSafe(chain.request()) || attempt >= 2
                if (give) throw e
                sharedPool.evictAll() // idle sockets likely died with the same drop
                Thread.sleep(300L shl (attempt * 2))
                attempt++
            }
        }
    }

    private fun isSafe(request: Request): Boolean =
        request.method == "GET" || request.method == "HEAD" ||
            listOf("player", "next", "browse", "search").any { request.url.encodedPath == "/youtubei/v1/$it" }
}

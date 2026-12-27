package com.magickamy.simplayer.viewModel

internal actual fun Throwable.browserLoginSite(): String {
    val site = stackTrace.firstOrNull { it.className.startsWith("com.magickamy.simplayer.data.browserlogin.") }
    return site?.let { "${it.className}.${it.methodName}:${it.lineNumber}" } ?: "unknown"
}

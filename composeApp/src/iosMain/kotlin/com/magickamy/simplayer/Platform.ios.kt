package com.magickamy.simplayer

actual fun getPlatform(): Platform = Platform.iOS

internal actual fun desktopOsName(): String = "jvm"

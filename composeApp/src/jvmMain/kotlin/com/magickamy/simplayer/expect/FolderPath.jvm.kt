package com.magickamy.simplayer.expect

actual fun getDownloadFolderPath(): String = System.getProperty("user.home") + "/Downloads"
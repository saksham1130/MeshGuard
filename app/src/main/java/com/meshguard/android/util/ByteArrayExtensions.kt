package com.meshguard.android.util

fun ByteArray.toHexString() = joinToString("") { "%02x".format(it) }
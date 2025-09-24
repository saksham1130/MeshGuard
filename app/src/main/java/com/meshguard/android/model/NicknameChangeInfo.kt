package com.meshguard.android.model

data class NicknameChangeInfo(
    val lastChangeTimestamp: Long,
    val changeCountThisWeek: Int,
    val weekStartTimestamp: Long
)
package com.meshguard.android.onboarding

data class PermissionCategory(
    val type: PermissionType,
    val nameValue: String,
    val description: String,
    val systemDescription: String,
    val permissions: List<String>,
    val isGranted: Boolean
)
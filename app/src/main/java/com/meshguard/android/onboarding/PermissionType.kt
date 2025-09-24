package com.meshguard.android.onboarding

enum class PermissionType(val nameValue: String, val description: String) {
    NEARBY_DEVICES("Nearby Devices", "Allows MeshGuard to discover and connect with other devices."),
    PRECISE_LOCATION("Precise Location", "Required for Bluetooth scanning on Android."),
    NOTIFICATIONS("Notifications", "Allows MeshGuard to send you message notifications."),
    BATTERY_OPTIMIZATION("Battery Optimization", "Ensures MeshGuard runs uninterrupted in the background."),
    NFC("NFC", "Allows MeshGuard to discover and connect with nearby devices using NFC."),
    OTHER("Other", "Miscellaneous permissions.")
}
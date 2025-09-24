package com.meshguard.android.onboarding

enum class OnboardingState {
    INITIALIZING,
    PERMISSION_EXPLANATION,
    REQUESTING_PERMISSIONS,
    CHECKING_STATUS,
    COMPLETE,
    FAILED
}
# Walkthrough: Email Verification & Change Email Address

I have successfully implemented email verification and email address updating on the `scentguard-experimental` branch while keeping the backend, Firestore schemas, and ESP32 firmware 100% untouched.

## Changes Made

### 1. Repository & Data Layer
- **[AuthRepository.kt](file:///Users/michaelangelotorre/StudioProjects/ScentGuard_new/app/src/main/java/com/example/scentguard/data/repository/AuthRepository.kt)**:
  - Updated `signUp()` to trigger `sendEmailVerification()` non-blockingly so registration never fails if email delivery experiences network hiccups.
  - Added `sendEmailVerification()`, `reloadUser()` (which reloads auth state and synchronizes email updates into the Firestore profile), and `verifyBeforeUpdateEmail(newEmail)`.
- **[UserRepository.kt](file:///Users/michaelangelotorre/StudioProjects/ScentGuard_new/app/src/main/java/com/example/scentguard/data/repository/UserRepository.kt)**:
  - Added `updateUserEmail(uid, email)` to safely update only the email field in the existing Firestore user document without duplicating records or changing UID, role, or restaurant ID.

### 2. ViewModel & UI Layer
- **[MainViewModel.kt](file:///Users/michaelangelotorre/StudioProjects/ScentGuard_new/app/src/main/java/com/example/scentguard/viewmodel/MainViewModel.kt)**:
  - Added wrapper actions for `sendEmailVerification`, `reloadUserVerification`, and `verifyBeforeUpdateEmail`.
- **[ProfileScreen.kt](file:///Users/michaelangelotorre/StudioProjects/ScentGuard_new/app/src/main/java/com/example/scentguard/ui/screens/profile/ProfileScreen.kt)**:
  - Added `EmailVerificationCard` displaying current email status (Verified / Unverified).
  - Provided **Resend Email** and **Change Email Address** (via a secure dialog using `verifyBeforeUpdateEmail`).
  - Added automatic verification status reloading (`reloadUserVerification`) when the Profile screen opens.

## Verification Results

- **Build**: `./gradlew app:assembleDebug` completed successfully (`BUILD SUCCESSFUL`).
- **Backend Integrity**: No backend code, Cloud Functions, security rules, or Firestore schemas were altered.

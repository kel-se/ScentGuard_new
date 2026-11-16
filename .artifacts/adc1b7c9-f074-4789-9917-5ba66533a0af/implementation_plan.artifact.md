# Implementation Plan: Email Verification & Change Email Address (Updated)

Implement email verification on registration and account settings management (`sendEmailVerification`, `reload()`, `verifyBeforeUpdateEmail`) in the ScentGuard Android app while strictly preserving all backend rules and authentication architecture.

## User Review Required & Additional Requirements

> [!IMPORTANT]
> - **Firestore Synchronization**: After `verifyBeforeUpdateEmail()` is confirmed via `reload()`, update only the email field in the existing Firestore user document without duplicating records or changing UID, role, or restaurant ID.
> - **Non-Blocking Registration**: If `sendEmailVerification()` fails during signup due to network or rate limits, account registration still succeeds and the user accesses ScentGuard normally with an option to resend later.
> - **Automatic Verification Refresh**: Automatically reload user auth state (`reload()`) when the Profile screen becomes active or the app resumes.
> - **Google Sign-In**: Inspect actual Firebase `isEmailVerified` property.
> - **Compatibility**: Firebase Auth BoM 33.10.0 fully supports `verifyBeforeUpdateEmail()`.

## Proposed Changes

### Repository & Data Layer

#### [MODIFY] [AuthRepository.kt](file:///Users/michaelangelotorre/StudioProjects/ScentGuard_new/app/src/main/java/com/example/scentguard/data/repository/AuthRepository.kt)
- In `signUp`, invoke `sendEmailVerification()` non-blockingly (catching any exception so registration is not blocked).
- Add helper methods:
  - `sendEmailVerification()`: Resends verification email with error handling.
  - `reloadUser()`: Reloads user auth state and returns `isEmailVerified`.
  - `verifyBeforeUpdateEmail(newEmail: String)`: Updates email verification via Firebase Auth.
  - `updateFirestoreEmail(email: String)`: Updates the email field in the user's existing Firestore profile (`users/{uid}`) without altering other fields.

### UI & ViewModel Layer

#### [MODIFY] [ProfileScreen.kt](file:///Users/michaelangelotorre/StudioProjects/ScentGuard_new/app/src/main/java/com/example/scentguard/ui/screens/profile/ProfileScreen.kt)
- Add Email Verification & Change Email section card.
- Display current email and Verified / Unverified status badge.
- Provide "Resend Verification" button and "Change Email" dialog.
- Trigger `reloadUser()` on screen entry / resume to auto-refresh verification status.

## Verification Plan

### Automated Tests
- Run `./gradlew app:assembleDebug` to verify compilation.

### Manual Verification
- Register new email/password account and verify registration succeeds even if verification email fails.
- Test resending verification email from Profile screen.
- Test changing email via `verifyBeforeUpdateEmail` and Firestore profile email synchronization.
- Confirm Google Sign-In accounts correctly reflect verification status.

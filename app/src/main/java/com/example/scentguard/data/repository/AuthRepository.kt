package com.example.scentguard.data.repository

import android.util.Log
import com.example.scentguard.data.manager.SessionManager
import com.example.scentguard.data.model.UserSession
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val sessionManager: SessionManager? = null,
    private val userRepository: UserRepository? = null,
    private val authProvider: () -> FirebaseAuth = { FirebaseAuth.getInstance() }
) {
    private val TAG = "AuthRepository"

    private val _userSession = MutableStateFlow<UserSession?>(null)
    val userSession: StateFlow<UserSession?> = sessionManager?.userSession ?: _userSession.asStateFlow()

    private val auth by lazy { 
        try {
            authProvider()
        } catch (e: Exception) {
            Log.e(TAG, "Firebase Auth initialization failed", e)
            null
        }
    }

    val currentUser: FirebaseUser?
        get() = auth?.currentUser

    /**
     * Provides a reactive stream of the current authenticated user.
     * Emits the user whenever the auth state changes (login, logout, session restoration).
     */
    val authStateFlow: Flow<FirebaseUser?> = callbackFlow {
        val firebaseAuth = auth
        if (firebaseAuth == null) {
            Log.w(TAG, "AuthStateFlow: Firebase Auth not initialized")
            trySend(null)
            close()
            return@callbackFlow
        }

        val listener = FirebaseAuth.AuthStateListener {
            Log.d(TAG, "AuthState changed: ${it.currentUser?.uid ?: "No User"}")
            trySend(it.currentUser)
        }
        firebaseAuth.addAuthStateListener(listener)
        
        awaitClose {
            Log.d(TAG, "AuthStateFlow: Removing listener")
            firebaseAuth.removeAuthStateListener(listener)
        }
    }

    suspend fun login(email: String, password: String): Result<FirebaseUser?> {
        Log.d(TAG, "Attempting login for: $email")
        return try {
            val firebaseAuth = auth ?: return Result.failure(Exception("Firebase not initialized"))
            val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val user = result.user
            Log.d(TAG, "Login successful: ${user?.uid}")
            
            // Fetch profile and update session
            if (user != null && userRepository != null && sessionManager != null) {
                val profileResult = userRepository.getUserProfile()
                profileResult.onSuccess { profile ->
                    if (profile != null) {
                        sessionManager.startSession(profile.uid, profile.role, profile.restaurantId)
                    }
                }
            }
            
            Result.success(user)
        } catch (e: Exception) {
            Log.e(TAG, "Login failed for $email", e)
            Result.failure(e)
        }
    }

    suspend fun signUp(email: String, password: String): Result<FirebaseUser?> {
        Log.d(TAG, "Attempting sign up for: $email")
        return try {
            val firebaseAuth = auth ?: return Result.failure(Exception("Firebase not initialized"))
            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user
            Log.d(TAG, "Sign up successful: ${user?.uid}")
            
            try {
                user?.sendEmailVerification()?.await()
                Log.d(TAG, "Verification email sent successfully")
            } catch (e: Exception) {
                Log.w(TAG, "Non-blocking: Failed to send verification email during signup: ${e.message}")
            }
            
            Result.success(user)
        } catch (e: Exception) {
            Log.e(TAG, "Sign up failed for $email", e)
            Result.failure(e)
        }
    }

    suspend fun signInWithGoogle(idToken: String, nonce: String? = null): Result<FirebaseUser?> {
        Log.d(TAG, "Attempting Google Sign-In with Firebase")
        return try {
            val firebaseAuth = auth ?: return Result.failure(Exception("Firebase not initialized"))
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            // Note: If using raw nonce in GetGoogleIdOption, we pass it here if Firebase supported it directly,
            // but Firebase handles the ID token verification which includes the hashed nonce.
            val result = firebaseAuth.signInWithCredential(credential).await()
            val user = result.user
            Log.d(TAG, "Google Sign-In successful: ${user?.uid}")

            // Fetch profile and update session if exists
            if (user != null && userRepository != null && sessionManager != null) {
                val profileResult = userRepository.getUserProfile()
                profileResult.onSuccess { profile ->
                    if (profile != null) {
                        sessionManager.startSession(profile.uid, profile.role, profile.restaurantId)
                    }
                }
            }

            Result.success(user)
        } catch (e: Exception) {
            Log.e(TAG, "Google Sign-In failed", e)
            Result.failure(e)
        }
    }

    fun logout() {
        Log.d(TAG, "Logging out user: ${currentUser?.uid}")
        auth?.signOut()
        sessionManager?.clearSession()
    }

    /**
     * Attempts to restore the session using current Firebase User and Firestore profile.
     */
    suspend fun restoreSession(): Result<Unit> {
        val user = currentUser ?: return Result.failure(Exception("No user logged in"))
        return if (userRepository != null && sessionManager != null) {
            val profileResult = userRepository.getUserProfile()
            profileResult.onSuccess { profile ->
                if (profile != null) {
                    sessionManager.startSession(profile.uid, profile.role, profile.restaurantId)
                }
            }.map { Unit }
        } else {
            Result.failure(Exception("Dependencies missing"))
        }
    }

    suspend fun resetPassword(email: String): Result<Unit> {
        Log.d(TAG, "Requesting password reset for: $email")
        return try {
            val firebaseAuth = auth ?: return Result.failure(Exception("Firebase not initialized"))
            firebaseAuth.sendPasswordResetEmail(email).await()
            Log.d(TAG, "Password reset email sent to: $email")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Password reset failed for $email", e)
            Result.failure(e)
        }
    }

    suspend fun sendEmailVerification(): Result<Unit> {
        Log.d(TAG, "Requesting email verification")
        return try {
            val user = currentUser ?: return Result.failure(Exception("No user logged in"))
            user.sendEmailVerification().await()
            Log.d(TAG, "Verification email sent successfully")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send email verification", e)
            Result.failure(e)
        }
    }

    suspend fun reloadUser(): Result<Boolean> {
        return try {
            val user = currentUser ?: return Result.failure(Exception("No user logged in"))
            user.reload().await()
            
            val updatedEmail = user.email
            if (user.isEmailVerified && updatedEmail != null && userRepository != null) {
                userRepository.updateUserEmail(user.uid, updatedEmail)
            }
            
            Result.success(user.isEmailVerified)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to reload user", e)
            Result.failure(e)
        }
    }

    suspend fun verifyBeforeUpdateEmail(newEmail: String): Result<Unit> {
        Log.d(TAG, "Requesting email update verification for: $newEmail")
        return try {
            val user = currentUser ?: return Result.failure(Exception("No user logged in"))
            user.verifyBeforeUpdateEmail(newEmail).await()
            Log.d(TAG, "Email update verification sent to: $newEmail")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initiate email update verification", e)
            val msg = if (e.message?.contains("sensitive", ignoreCase = true) == true ||
                        e.message?.contains("recent-login", ignoreCase = true) == true ||
                        e.message?.contains("credential", ignoreCase = true) == true) {
                "For your security, changing your email requires recent authentication. Please log out and sign back in, then try again."
            } else {
                e.message ?: "Failed to update email."
            }
            Result.failure(Exception(msg))
        }
    }
}

package com.fred.motocontrolapp.data.auth

import android.content.Context
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.tasks.await

class AuthManager {
    private val auth: FirebaseAuth = Firebase.auth

    suspend fun registerWithEmail(email: String, pass: String): AuthResult {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, pass).await()
            AuthResult.Success(result.user)
        } catch (e: FirebaseAuthException) {
            AuthResult.Error(mapErrorToSpanish(e.errorCode))
        } catch (e: Exception) {
            AuthResult.Error("Error inesperado: ${e.localizedMessage}")
        }
    }

    suspend fun loginWithEmail(email: String, pass: String): AuthResult {
        return try {
            val result = auth.signInWithEmailAndPassword(email, pass).await()
            AuthResult.Success(result.user)
        } catch (e: FirebaseAuthException) {
            AuthResult.Error(mapErrorToSpanish(e.errorCode))
        } catch (e: Exception) {
            AuthResult.Error("Error inesperado: ${e.localizedMessage}")
        }
    }

    suspend fun signInWithGoogle(idToken: String): AuthResult {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = auth.signInWithCredential(credential).await()
            AuthResult.Success(result.user)
        } catch (e: FirebaseAuthException) {
            AuthResult.Error(mapErrorToSpanish(e.errorCode))
        } catch (e: Exception) {
            AuthResult.Error("Error con Google: ${e.localizedMessage}")
        }
    }

    suspend fun resetPassword(email: String): AuthResult {
        return try {
            auth.sendPasswordResetEmail(email).await()
            AuthResult.Success(null)
        } catch (e: FirebaseAuthException) {
            AuthResult.Error(mapErrorToSpanish(e.errorCode))
        } catch (e: Exception) {
            AuthResult.Error("Error al enviar correo: ${e.localizedMessage}")
        }
    }

    private fun mapErrorToSpanish(errorCode: String): String {
        return when (errorCode) {
            "ERROR_INVALID_EMAIL" -> "El formato del correo no es válido."
            "ERROR_WRONG_PASSWORD" -> "La contraseña es incorrecta."
            "ERROR_USER_NOT_FOUND" -> "No hay ningún usuario registrado con este correo."
            "ERROR_USER_DISABLED" -> "Esta cuenta ha sido deshabilitada."
            "ERROR_TOO_MANY_REQUESTS" -> "Demasiados intentos. Inténtalo más tarde."
            "ERROR_OPERATION_NOT_ALLOWED" -> "El inicio de sesión con este método no está permitido."
            "ERROR_EMAIL_ALREADY_IN_USE" -> "Este correo ya está en uso por otra cuenta."
            "ERROR_WEAK_PASSWORD" -> "La contraseña es muy débil. Usa al menos 6 caracteres."
            "ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL" -> "Ya existe una cuenta con este correo pero con otro método de inicio de sesión."
            "ERROR_INVALID_CREDENTIAL" -> "Las credenciales son incorrectas o han expirado."
            else -> "Error de autenticación: $errorCode"
        }
    }

    fun signOut(context: Context) {
        auth.signOut()
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).build()
        GoogleSignIn.getClient(context, gso).signOut()
    }

    fun getCurrentUser() = auth.currentUser
}

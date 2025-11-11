package com.example.avero.model

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await

object Authentication {
    private val auth=Firebase.auth
    private val firestore=Firebase.firestore

    suspend fun registerUser(
        email: String,
        password: String,
        fullname: String,
        phone: String?
    ): Result<String> {
        return try {
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val uid = authResult.user?.uid ?: return Result.failure(Exception("UID null"))

            val userData = hashMapOf(
                "fullName" to fullname,
                "email" to email,
                "phone" to phone,
                "createdAt" to FieldValue.serverTimestamp()
            )

            firestore.collection("users").document(uid).set(userData).await()
            Result.success(uid)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signIn(
        email: String,
        password: String
    ):Result<String>{
        return try {
            val authResult=auth.signInWithEmailAndPassword(email,password).await()
            val uid=authResult.user?.uid ?:return Result.failure(Exception("UID null"))
            Result.success(uid)
        }catch (e:Exception){
            Result.failure(e)
        }
    }
}
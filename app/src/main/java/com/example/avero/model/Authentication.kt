package com.example.avero.model

import android.app.Activity
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

object Authentication {
    private val auth=Firebase.auth
    private val firestore=Firebase.firestore
    private var pendingVerificationId: String? = null
    private var pendingResendToken: PhoneAuthProvider.ForceResendingToken? = null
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
    suspend fun sendPhoneVerificationCode(
        phoneNumber: String,
        activity: Activity,
        onCodeSent: (verificationId: String, resendToken: PhoneAuthProvider.ForceResendingToken) -> Unit,
        onVerificationFailed: (Exception) -> Unit = {},
        onVerificationCompleted: (PhoneAuthCredential) -> Unit = {}
    ): Result<Unit> = suspendCoroutine { cont ->
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                onVerificationCompleted(credential)
                cont.resume(Result.success(Unit))
            }

            override fun onVerificationFailed(e: FirebaseException) {
                onVerificationFailed(e)
                cont.resume(Result.failure(e))
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                onCodeSent(verificationId, token)
                cont.resume(Result.success(Unit))
            }
        }

        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, java.util.concurrent.TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    /**
     * Xác minh OTP và liên kết số điện thoại vào tài khoản hiện tại
     * Đồng thời lưu số điện thoại vào Firestore
     */
    suspend fun linkPhoneWithOtp(
        verificationId: String,
        otpCode: String,
        phoneNumber: String
    ): Result<Unit> {
        val credential = PhoneAuthProvider.getCredential(verificationId, otpCode)
        val currentUser = auth.currentUser

        if (currentUser == null) {
            return Result.failure(Exception("Không có user đang đăng nhập"))
        }

        return try {
            // Liên kết số điện thoại vào tài khoản Firebase Auth
            currentUser.linkWithCredential(credential).await()

            // Cập nhật Firestore
            firestore.collection("users")
                .document(currentUser.uid)
                .update("phone", phoneNumber)
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            when (e) {
                is FirebaseAuthUserCollisionException ->
                    Result.failure(Exception("Số điện thoại đã được dùng bởi tài khoản khác"))
                else ->
                    Result.failure(e)
            }
        }
    }
    /**
     * Gửi lại mã OTP (dùng khi người dùng bấm "Gửi lại")
     */
    suspend fun resendVerificationCode(
        phoneNumber: String,
        activity: Activity,
        resendToken: PhoneAuthProvider.ForceResendingToken,
        onCodeSent: (verificationId: String, token: PhoneAuthProvider.ForceResendingToken) -> Unit
    ): Result<Unit> = suspendCoroutine { cont ->
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                cont.resume(Result.success(Unit))
            }

            override fun onVerificationFailed(e: FirebaseException) {
                cont.resume(Result.failure(e))
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                onCodeSent(verificationId, token)
                cont.resume(Result.success(Unit))
            }
        }

        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, java.util.concurrent.TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .setForceResendingToken(resendToken)
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)
    }
    // Optional: Lấy số điện thoại hiện tại từ Firestore
    suspend fun getCurrentUserPhone(uid: String): String? = try {
        val doc = firestore.collection("users").document(uid).get().await()
        doc.getString("phone")
    } catch (e: Exception) {
        null
    }
    // Trong Authentication.kt – thêm hàm này
    suspend fun signInWithPhoneNumber(
        phoneNumber: String,
        activity: Activity
    ): Result<String> = suspendCoroutine { cont ->
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                // Auto verify (rất hiếm trên emulator)
                auth.signInWithCredential(credential)
                    .addOnSuccessListener {
                        val uid = it.user?.uid ?: return@addOnSuccessListener
                        cont.resume(Result.success(uid))
                    }
                    .addOnFailureListener { cont.resume(Result.failure(it)) }
            }

            override fun onVerificationFailed(e: FirebaseException) {
                cont.resume(Result.failure(e))
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                // Lưu tạm verificationId để dùng sau khi người dùng nhập OTP
                pendingVerificationId = verificationId
                pendingResendToken = token
                cont.resume(Result.success("CODE_SENT"))
            }
        }

        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, java.util.concurrent.TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    // Hàm xác minh OTP và đăng nhập
    suspend fun verifyPhoneOtpAndSignIn(otp: String): Result<String> {
        if (pendingVerificationId == null) {
            return Result.failure(Exception("Chưa gửi mã OTP"))
        }

        return try {
            val credential = PhoneAuthProvider.getCredential(pendingVerificationId!!, otp)
            val result = auth.signInWithCredential(credential).await()
            val uid = result.user?.uid

            if (uid == null) {
                return Result.failure(Exception("UID null"))
            }

            // Reset sau khi thành công
            pendingVerificationId = null
            pendingResendToken = null

            Result.success(uid)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
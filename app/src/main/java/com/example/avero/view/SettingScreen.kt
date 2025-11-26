package com.example.avero.view

import android.app.Activity
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.avero.model.Authentication
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val activity = context as? ComponentActivity
        ?: return // Nếu không phải Activity thì không hiển thị

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // State
    var phoneNumber by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var isOtpSent by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    var verificationId by remember { mutableStateOf<String?>(null) }
    var resendToken by remember { mutableStateOf<PhoneAuthProvider.ForceResendingToken?>(null) }

    // Lấy số điện thoại hiện tại từ Firestore (hiển thị nếu đã có)
    var currentPhone by remember { mutableStateOf<String?>(null) }
    val currentUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser

    LaunchedEffect(currentUser?.uid) {
        currentUser?.uid?.let { uid ->
            currentPhone = Authentication.getCurrentUserPhone(uid)
        }
    }

    // Hàm gửi OTP (bao gồm gửi lại)
    fun sendVerificationCode() {
        if (!phoneNumber.startsWith("+") || phoneNumber.length < 10) {
            scope.launch {
                snackbarHostState.showSnackbar("Vui lòng nhập số điện thoại hợp lệ (+84...)")
            }
            return
        }

        isLoading = true
        scope.launch {
            val result = if (resendToken != null) {
                // Gửi lại mã
                Authentication.resendVerificationCode(
                    phoneNumber = phoneNumber,
                    activity = activity,
                    resendToken = resendToken!!,
                    onCodeSent = { verId, token ->
                        verificationId = verId
                        resendToken = token
                        isOtpSent = true
                    }
                )
            } else {
                // Gửi lần đầu
                Authentication.sendPhoneVerificationCode(
                    phoneNumber = phoneNumber,
                    activity = activity,
                    onCodeSent = { verId, token ->
                        verificationId = verId
                        resendToken = token
                        isOtpSent = true
                    },
                )
            }

            isLoading = false
            result.onFailure {
                snackbarHostState.showSnackbar("Gửi mã thất bại: ${it.message}")
            }
        }
    }

    // Hàm xác minh OTP và liên kết
    fun verifyAndLinkPhone() {
        if (verificationId == null || otpCode.length != 6) return

        isLoading = true
        scope.launch {
            val result = Authentication.linkPhoneWithOtp(
                verificationId = verificationId!!,
                otpCode = otpCode,
                phoneNumber = phoneNumber
            )

            isLoading = false
            result.onSuccess {
                currentPhone = phoneNumber // Cập nhật UI
                snackbarHostState.showSnackbar("Liên kết số điện thoại thành công!")
                // Reset form
                phoneNumber = ""
                otpCode = ""
                isOtpSent = false
                verificationId = null
                resendToken = null
            }.onFailure { exception ->
                val message = when (exception.message) {
                    "Số điện thoại đã được dùng bởi tài khoản khác" -> exception.message
                    else -> "Xác minh thất bại: ${exception.message}"
                }
                snackbarHostState.showSnackbar(message ?: "Lỗi không xác định")
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Cài đặt tài khoản", fontWeight = FontWeight.Bold) }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Thông tin cá nhân",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = "Số điện thoại",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    if (currentPhone != null) {
                        // Đã có số điện thoại
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 16.dp)
                        ) {
                            Text(
                                text = "Đã liên kết: $currentPhone",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    if (!isOtpSent) {
                        OutlinedTextField(
                            value = phoneNumber,
                            onValueChange = { phoneNumber = it },
                            label = { Text("Số điện thoại") },
                            placeholder = { Text("+84912345678") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            enabled = !isLoading && currentPhone == null,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { sendVerificationCode() },
                            enabled = !isLoading && phoneNumber.length >= 10 && currentPhone == null,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Text("Gửi mã OTP")
                        }
                    } else {
                        OutlinedTextField(
                            value = otpCode,
                            onValueChange = {
                                if (it.length <= 6 && it.all { char -> char.isDigit() }) {
                                    otpCode = it
                                }
                            },
                            label = { Text("Nhập mã OTP (6 số)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = {
                                    isOtpSent = false
                                    otpCode = ""
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Thay số")
                            }

                            Button(
                                onClick = { verifyAndLinkPhone() },
                                enabled = !isLoading && otpCode.length == 6,
                                modifier = Modifier.weight(2f)
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Text("Xác nhận")
                            }
                        }

                        TextButton(
                            onClick = { sendVerificationCode() },
                            enabled = !isLoading
                        ) {
                            Text("Gửi lại mã OTP")
                        }
                    }
                }
            }
        }
    }
}
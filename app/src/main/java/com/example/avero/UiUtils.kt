package com.example.avero

import android.app.Activity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.avero.model.Authentication
import kotlinx.coroutines.launch

fun isValidEmail(input: String): Boolean {
    val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$".toRegex()
    return emailRegex.matches(input.trim())
}

@Composable
fun CustomSnackbar(
    message: String,
    isSuccess: Boolean,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(message) {
        if (message.isNotEmpty()) {
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }

    SnackbarHost(hostState = snackbarHostState, modifier = modifier) { data ->
        val backgroundColor = if (isSuccess) Color(0xFF4CAF50) else Color(0xFFE53935) // Xanh lá / Đỏ
        val contentColor = Color.White
        val icon = if (isSuccess) Icons.Default.Check else Icons.Default.Clear

        Snackbar(
            containerColor = backgroundColor,
            contentColor = contentColor,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = data.visuals.message,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun whiteTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    disabledTextColor = Color.White.copy(alpha = 0.7f),
    unfocusedTextColor = Color.White,
    cursorColor = Color.White,
    errorCursorColor = Color.Red,
    focusedLabelColor = Color.White,
    unfocusedLabelColor = Color.White.copy(alpha = 0.8f),
    unfocusedPlaceholderColor = Color.White.copy(alpha = 0.6f),
    errorTextColor = Color.White,
    errorLabelColor = Color.Red
)

@Composable
fun PhoneLoginDialog(
    onDismiss: () -> Unit,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    val context = LocalContext.current as Activity
    var phone by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var isOtpSent by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isOtpSent) "Nhập mã OTP" else "Đăng nhập bằng số điện thoại") },
        text = {
            Column {
                if (!isOtpSent) {
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Số điện thoại") }, placeholder = { Text("+84912345678") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                } else {
                    OutlinedTextField(value = otp, onValueChange = { if (it.length <= 6) otp = it.filter { c -> c.isDigit() } }, label = { Text("Mã OTP") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (!isOtpSent) {
                    // Gửi OTP
                    scope.launch {
                        isLoading = true
                        val result = Authentication.signInWithPhoneNumber(phone, context)
                        isLoading = false
                        result.onSuccess {
                            if (it == "CODE_SENT") isOtpSent = true
                        }.onFailure { onError(it.message ?: "Gửi mã thất bại") }
                    }
                } else {
                    // Xác minh OTP
                    scope.launch {
                        isLoading = true
                        val result = Authentication.verifyPhoneOtpAndSignIn(otp)
                        isLoading = false
                        result.onSuccess { onSuccess() }.onFailure { onError("Mã OTP sai hoặc hết hạn") }
                    }
                }
            }, enabled = !isLoading && (if (isOtpSent) otp.length == 6 else phone.length >= 10)) {
                Text(if (isOtpSent) "Xác nhận" else "Gửi mã OTP")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy") } }
    )
}

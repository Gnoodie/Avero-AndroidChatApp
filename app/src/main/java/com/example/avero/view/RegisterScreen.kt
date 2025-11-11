package com.example.avero.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.avero.CustomSnackbar
import com.example.avero.R
import com.example.avero.isValidEmail
import com.example.avero.model.Authentication
import com.example.avero.whiteTextFieldColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun RegisterScreen(
    onNavigateToLogin: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var fullName by remember { mutableStateOf("") }
    var phoneOrEmail by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var fullNameError by remember { mutableStateOf<String?>(null) }
    var phoneOrEmailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }

    var isLoading by remember { mutableStateOf(false) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }
    var isSuccess by remember { mutableStateOf(true) }

    val scope= rememberCoroutineScope()
    val snackbarHostState= remember{SnackbarHostState()}


    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            snackbarMessage=null
        }
    }
    Scaffold(
        snackbarHost = { CustomSnackbar(
            message = snackbarMessage?:"",
            isSuccess = isSuccess,
            snackbarHostState = snackbarHostState
        ) },
    ) {paddingValue->
        Box(modifier = modifier.fillMaxSize().padding(paddingValue)) {
            // Ảnh nền
            Image(
                painter = painterResource(R.drawable.back_chat),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Lớp phủ xanh (đồng bộ với Login)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF1A3C6D).copy(alpha = 0.6f))
            )

            // Nội dung
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 25.dp)
                    .align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Logo + Tên
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(R.drawable.logo),
                        contentDescription = "Logo",
                        modifier = Modifier.size(80.dp)
                    )
                    Text(
                        text = "Tạo tài khoản",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }

                // Form đăng ký
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Họ và tên") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = whiteTextFieldColors(),
                    isError = fullNameError !=null,
                    supportingText = {fullNameError?.let { Text(it,color=Color.Red) }}
                )

                OutlinedTextField(
                    value = phoneOrEmail,
                    onValueChange = { phoneOrEmail = it },
                    label = { Text("Số điện thoại hoặc email") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = whiteTextFieldColors(),
                    isError = phoneOrEmailError!=null,
                    supportingText = {phoneOrEmailError?.let { Text(it, color = Color.Red) }}
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Mật khẩu") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    isError = passwordError!=null,
                    colors = whiteTextFieldColors(),
                    supportingText = {passwordError?.let { Text(it, color = Color.Red) }}
                )

                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text("Xác nhận mật khẩu") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    isError = confirmPasswordError!=null,
                    colors = whiteTextFieldColors(),
                    supportingText = {confirmPasswordError?.let { Text(it, color = Color.Red) }}
                )

                // Nút Đăng ký
                Button(
                    onClick = {
                        fullNameError = null; phoneOrEmailError = null
                        passwordError = null; confirmPasswordError = null

                        var hasError=false
                        if (fullName.trim().isEmpty()) {
                            fullNameError = "Vui lòng nhập họ tên"
                            hasError = true
                        }

                        if (!isValidEmail(phoneOrEmail)) {
                            phoneOrEmailError = "Email hoặc số điện thoại không hợp lệ"
                            hasError = true
                        }

                        if (password.length < 6) {
                            passwordError = "Mật khẩu phải từ 6 ký tự"
                            hasError = true
                        }

                        if (password != confirmPassword) {
                            confirmPasswordError = "Mật khẩu không khớp"
                            hasError = true
                        }

                        if (hasError) return@Button

                        isLoading=true

                        scope.launch {
                            delay(1500)
                            val result=Authentication.registerUser(
                                email = phoneOrEmail,
                                password = password,
                                fullname = fullName,
                                phone=null
                            )
                            isLoading=false
                            result.onSuccess {
                                snackbarMessage = "Đăng ký thành công!"
                                isSuccess = true
                                delay(1000)
                                onNavigateToLogin()
                            }.onFailure { e->
                                snackbarMessage=when{
                                    e.message?.contains("email-already-in-use") == true ->
                                        "Email đã được sử dụng"
                                    e.message?.contains("network") == true ->
                                        "Lỗi mạng. Vui lòng thử lại"
                                    e.message?.contains("weak-password") == true ->
                                        "Mật khẩu quá yếu (tối thiểu 6 ký tự)"
                                    else ->
                                        "Đăng ký thất bại: ${e.localizedMessage}"
                                }
                                isSuccess=false
                            }
                        }

                    },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF1A3C6D)
                    )
                ) {
                    Text("Đăng ký", fontWeight = FontWeight.Bold)
                }

                // Footer: Đã có tài khoản?
                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Đã có tài khoản? ",
                        color = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.padding(top = 12.dp)
                    )
                    TextButton(onClick = onNavigateToLogin) {
                        Text("Đăng nhập", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

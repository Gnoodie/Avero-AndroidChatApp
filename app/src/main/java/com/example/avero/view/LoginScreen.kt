package com.example.avero.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.avero.CustomSnackbar
import com.example.avero.PhoneLoginDialog
import com.example.avero.R
import com.example.avero.isValidEmail
import com.example.avero.model.Authentication
import com.example.avero.whiteTextFieldColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    onNavigateToRegister: () -> Unit={},
    onNavigateToMain: ()-> Unit={},
    modifier: Modifier = Modifier
) {
    var phoneOrEmail by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    var phoneOrEmailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    var isLoading by remember { mutableStateOf(false) }
    var snackBarMessage by remember { mutableStateOf<String?>(null) }
    var isSuccess by remember { mutableStateOf(true) }

    var showPhoneLoginDialog by remember { mutableStateOf(false) }

    val scope= rememberCoroutineScope()
    val snackbarHostState= remember { SnackbarHostState() }



    LaunchedEffect(snackBarMessage) {
        snackBarMessage?.let {
            snackbarHostState.showSnackbar(it)
            snackBarMessage=null
        }
    }


    if (showPhoneLoginDialog) {
        PhoneLoginDialog(
            onDismiss = { showPhoneLoginDialog = false },
            onSuccess = {
                showPhoneLoginDialog = false
                snackBarMessage = "Đăng nhập thành công bằng số điện thoại!"
                isSuccess = true
                onNavigateToMain()
            },
            onError = { msg ->
                snackBarMessage = msg
                isSuccess = false
            }
        )
    }

    Scaffold(
        snackbarHost = { CustomSnackbar(
            message = snackBarMessage?:"",
            isSuccess = isSuccess,
            snackbarHostState=snackbarHostState
        ) }
    ) {  paddingValue->
        Box(modifier = modifier.fillMaxSize().padding(paddingValue)) {
            // Ảnh nền
            Image(
                painter = painterResource(R.drawable.back_chat),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Lớp phủ xanh
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF1A3C6D).copy(alpha = 0.6f))
            )

            // Nội dung
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 40.dp)
                    .align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Logo + Tên
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(R.drawable.logo),
                        contentDescription = "Logo",
                        modifier = Modifier.size(80.dp)
                    )
                    Text(
                        text = "Avero",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }

                // Form
                OutlinedTextField(
                    value = phoneOrEmail,
                    onValueChange = { phoneOrEmail = it },
                    label = { Text("Số điện thoại hoặc email") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = whiteTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Mật khẩu") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    colors = whiteTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Nút đăng nhập
                Button(
                    onClick = {
                        phoneOrEmailError=null;passwordError=null

                        var hasError=false
                        if(phoneOrEmail.trim().isEmpty()){
                            phoneOrEmailError="Vui lòng nhập số điện thoại hoặc email"
                            hasError=true
                        }
                        if(!isValidEmail(phoneOrEmail)){
                            phoneOrEmailError="Số điện thoại hoặc email không hợp lệ"
                            hasError=true
                        }
                        if(password.trim().isEmpty()){
                            passwordError="Vui lòng nhập mật khẩu"
                            hasError=true
                        }
                        if(hasError) return@Button

                        isLoading=true

                        scope.launch {
                            delay(1500)
                            val result=Authentication.signIn(phoneOrEmail,password)
                            isLoading=false
                            result.onSuccess {
                                snackBarMessage="Đăng nhập thành công !"
                                isSuccess=true
                                delay(1000)
                                onNavigateToMain()
                            }.onFailure {
                                snackBarMessage="Đăng nhập thất bại"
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
                    Text("Đăng nhập", fontWeight = FontWeight.Bold)
                }

                // Nút đăng nhập bằng số điện thoại
                Button(
                    onClick = { showPhoneLoginDialog = true },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50), contentColor = Color.White)
                ) {
                    Text("Đăng nhập bằng số điện thoại", fontWeight = FontWeight.Bold)
                }

                // Footer
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextButton(onClick = { }) {
                        Text("Quên mật khẩu?", color = Color.White.copy(0.8f))
                    }
                    TextButton(onClick = onNavigateToRegister) {
                        Text("Đăng ký", color = Color.White)
                    }
                }
            }
        }
    }
}
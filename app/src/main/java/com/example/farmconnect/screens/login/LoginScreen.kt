package com.example.farmconnect.screens.login

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.farmconnect.data.AuthViewModel
import com.example.farmconnect.navigation.ROUTE_REGISTER
import com.example.farmconnect.screens.register.FarmField
import com.example.farmconnect.screens.splash.FarmBeige
import com.example.farmconnect.screens.splash.FarmGreen
import com.example.farmconnect.screens.splash.Muted

@Composable
fun LoginScreen(navController: NavController) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    val authViewModel: AuthViewModel = viewModel()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FarmBeige)
            .padding(24.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(80.dp))

        Text(
            text = "FarmConnect",
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            color = FarmGreen
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Welcome back! Please sign in",
            fontSize = 14.sp,
            color = Muted
        )

        Spacer(modifier = Modifier.height(48.dp))

        FarmField(
            value = email,
            onValueChange = { email = it.trim() },
            label = "Email Address",
            placeholder = "you@example.com",
            icon = Icons.Default.Email
        )

        Spacer(modifier = Modifier.height(16.dp))

        FarmField(
            value = password,
            onValueChange = { password = it },
            label = "Password",
            placeholder = "Enter your password",
            icon = Icons.Default.Lock,
            isPassword = true
        )

        Spacer(modifier = Modifier.height(32.dp))

        if (isLoading) {
            CircularProgressIndicator(color = FarmGreen)
        } else {
            Button(
                onClick = {
                    isLoading = true
                    authViewModel.login(
                        email = email,
                        password = password,
                        navController = navController,
                        context = context,
                        onComplete = { isLoading = false }
                    )
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FarmGreen)
            ) {
                Text(
                    text = "Sign In",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row {
            Text(text = "Don't have an account? ", fontSize = 14.sp, color = Muted)
            Text(
                text = "Register",
                fontSize = 14.sp,
                color = FarmGreen,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { navController.navigate(ROUTE_REGISTER) }
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LoginScreenPreview() {
    LoginScreen(navController = rememberNavController())
}
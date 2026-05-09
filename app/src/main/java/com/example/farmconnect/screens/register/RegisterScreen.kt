package com.example.farmconnect.screens.register

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.farmconnect.data.AuthViewModel
import com.example.farmconnect.navigation.ROUTE_LOGIN
import com.example.farmconnect.screens.splash.FarmBeige
import com.example.farmconnect.screens.splash.FarmBrown
import com.example.farmconnect.screens.splash.FarmGreen
import com.example.farmconnect.screens.splash.Muted

@Composable
fun RegisterScreen(navController: NavController) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    val authViewModel: AuthViewModel = viewModel()

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> imageUri = uri }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FarmBeige)
            .padding(24.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = "FarmConnect",
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = FarmGreen
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = "Create your account", fontSize = 14.sp, color = Muted)
        Spacer(modifier = Modifier.height(20.dp))

        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(100.dp)) {
            if (imageUri != null) {
                AsyncImage(
                    model = imageUri,
                    contentDescription = "Profile photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .border(2.dp, FarmGreen, CircleShape)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(FarmGreen.copy(alpha = 0.1f))
                        .border(2.dp, FarmGreen, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CameraAlt,
                        contentDescription = null,
                        tint = FarmGreen,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { galleryLauncher.launch("image/*") },
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = FarmBrown)
        ) {
            Text(text = "Choose Photo", fontSize = 12.sp, color = Color.White)
        }
        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "I am a...",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = FarmBrown,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Farmer", "Vet").forEach { role ->
                val isSelected = selectedRole == role
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .border(
                            width = 1.5.dp,
                            color = if (isSelected) FarmGreen else Color.LightGray,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .background(
                            color = if (isSelected) FarmGreen.copy(alpha = 0.1f) else Color.White,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable { selectedRole = role }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = when (role) {
                                "Farmer" -> "👨‍🌾"
                                else -> "👨‍⚕️"
                            },
                            fontSize = 22.sp
                        )
                        Text(
                            text = role,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) FarmGreen else Muted
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))

        FarmField(
            value = name,
            onValueChange = { name = it },
            label = "Full Name",
            placeholder = "e.g. John Kamau",
            icon = Icons.Filled.Person
        )
        Spacer(modifier = Modifier.height(12.dp))
        FarmField(
            value = email,
            onValueChange = { email = it },
            label = "Email Address",
            placeholder = "you@example.com",
            icon = Icons.Filled.Email
        )
        Spacer(modifier = Modifier.height(12.dp))
        FarmField(
            value = phone,
            onValueChange = { phone = it },
            label = "Phone Number",
            placeholder = "+254712345678",
            icon = Icons.Filled.Phone
        )
        Spacer(modifier = Modifier.height(12.dp))
        FarmField(
            value = location,
            onValueChange = { location = it },
            label = "Location",
            placeholder = "e.g. Nakuru, Kenya",
            icon = Icons.Filled.Place
        )
        Spacer(modifier = Modifier.height(12.dp))
        FarmField(
            value = password,
            onValueChange = { password = it },
            label = "Password",
            placeholder = "Create a password",
            icon = Icons.Filled.Lock,
            isPassword = true
        )
        Spacer(modifier = Modifier.height(12.dp))
        FarmField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = "Confirm Password",
            placeholder = "Repeat your password",
            icon = Icons.Filled.Lock,
            isPassword = true
        )
        Spacer(modifier = Modifier.height(24.dp))

        if (isLoading) {
            CircularProgressIndicator(color = FarmGreen)
        } else {
            Button(
                onClick = {
                    isLoading = true
                    authViewModel.register(
                        name = name,
                        email = email,
                        phone = phone,
                        location = location,
                        password = password,
                        confirmPassword = confirmPassword,
                        role = selectedRole,
                        imageUri = imageUri,
                        navController = navController,
                        context = context
                    )
                    isLoading = false
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FarmGreen)
            ) {
                Text(
                    text = "Create Account",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Row {
            Text(text = "Already have an account? ", fontSize = 13.sp, color = Muted)
            Text(
                text = "Sign In",
                fontSize = 13.sp,
                color = FarmGreen,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { navController.navigate(ROUTE_LOGIN) }
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun FarmField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isPassword: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(text = label, fontSize = 13.sp) },
        placeholder = { Text(text = placeholder, color = Muted, fontSize = 13.sp) },
        leadingIcon = {
            Icon(imageVector = icon, contentDescription = label, tint = FarmGreen)
        },
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = FarmGreen,
            unfocusedBorderColor = Color.LightGray,
            focusedLabelColor = FarmGreen,
            cursorColor = FarmGreen,
            focusedLeadingIconColor = FarmGreen,
            unfocusedLabelColor = Muted,
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.Black
        )
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun RegisterScreenPreview() {
    RegisterScreen(navController = rememberNavController())
}
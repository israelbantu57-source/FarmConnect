package com.example.farmconnect.screens.farmer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.farmconnect.models.UserModel
import com.example.farmconnect.screens.splash.FarmBeige
import com.example.farmconnect.screens.splash.FarmBrown
import com.example.farmconnect.screens.splash.FarmGreen
import com.example.farmconnect.screens.splash.Muted
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController) {
    var user by remember { mutableStateOf(UserModel()) }
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val scrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        FirebaseDatabase.getInstance()
            .getReference("Users")
            .child(currentUserId)
            .get()
            .addOnSuccessListener { snapshot ->
                val fetchedUser = snapshot.getValue(UserModel::class.java)
                fetchedUser?.let { user = it }
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Profile", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = FarmGreen)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(FarmBeige)
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            if (user.profileImageUrl.isNotBlank()) {
                AsyncImage(
                    model = user.profileImageUrl,
                    contentDescription = "Profile photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .border(2.dp, FarmGreen, CircleShape)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .background(FarmGreen.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when (user.role) {
                            "Farmer" -> "🧑‍🌾"
                            "Vet" -> "👨‍⚕️"
                            else -> "👤"
                        },
                        fontSize = 40.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = user.name.ifBlank { "Loading..." },
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = FarmBrown
            )

            Text(
                text = user.role,
                fontSize = 13.sp,
                color = FarmGreen,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(28.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("Account Details", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = FarmBrown)
                    ProfileRow(Icons.Filled.Person, "Full Name", user.name.ifBlank { "—" })
                    ProfileRow(Icons.Filled.Email, "Email", user.email.ifBlank { "—" })
                    ProfileRow(Icons.Filled.Phone, "Phone", user.phone.ifBlank { "—" })
                    ProfileRow(Icons.Filled.Place, "Location", user.location.ifBlank { "—" })
                }
            }
        }
    }
}

@Composable
private fun ProfileRow(icon: ImageVector, label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(FarmGreen.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, label, tint = FarmGreen, modifier = Modifier.size(18.dp))
        }
        Column {
            Text(label, fontSize = 11.sp, color = Muted)
            Text(value, fontSize = 14.sp, color = FarmBrown, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ProfileScreenPreview() {
    ProfileScreen(navController = rememberNavController())
}
package com.example.farmconnect.screens.farmer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.farmconnect.data.AuthViewModel
import com.example.farmconnect.navigation.ROUTE_ADD_PROBLEM
import com.example.farmconnect.navigation.ROUTE_PROBLEM_LIST
import com.example.farmconnect.navigation.ROUTE_PROFILE
import com.example.farmconnect.screens.splash.FarmBeige
import com.example.farmconnect.screens.splash.FarmBrown
import com.example.farmconnect.screens.splash.FarmGreen
import com.example.farmconnect.screens.splash.FarmGreenLight
import com.example.farmconnect.screens.splash.FarmOrange
import com.example.farmconnect.screens.splash.Muted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FarmerDashboard(navController: NavController) {
    val scrollState = rememberScrollState()
    val authViewModel: AuthViewModel = viewModel()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "FarmConnect",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                },
                actions = {
                    IconButton(onClick = { authViewModel.logout(navController, context) }) {
                        Icon(
                            imageVector = Icons.Filled.ExitToApp,
                            contentDescription = "Logout",
                            tint = Color.White
                        )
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
                .verticalScroll(scrollState)
        ) {
            Text(
                text = "Good day, Farmer",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = FarmBrown
            )
            Text(
                text = "What's happening on your farm today?",
                fontSize = 13.sp,
                color = Muted
            )
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Quick Actions",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = FarmBrown
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FarmActionCard(
                    icon = Icons.Filled.Add,
                    title = "Post Problem",
                    subtitle = "Report a livestock issue",
                    color = FarmGreen,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        navController.navigate(ROUTE_ADD_PROBLEM) {
                            launchSingleTop = true
                        }
                    }
                )
                FarmActionCard(
                    icon = Icons.Filled.List,
                    title = "My Posts",
                    subtitle = "View your problems",
                    color = FarmBrown,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        navController.navigate(ROUTE_PROBLEM_LIST) {
                            launchSingleTop = true
                        }
                    }
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // ✅ FIXED: Messages card now navigates to My Posts
                FarmActionCard(
                    icon = Icons.Filled.Chat,
                    title = "Messages",
                    subtitle = "View your problems",
                    color = FarmOrange,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        navController.navigate(ROUTE_PROBLEM_LIST) {
                            launchSingleTop = true
                        }
                    }
                )
                FarmActionCard(
                    icon = Icons.Filled.Person,
                    title = "My Profile",
                    subtitle = "View your details",
                    color = FarmGreenLight,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        navController.navigate(ROUTE_PROFILE) {
                            launchSingleTop = true
                        }
                    }
                )
            }
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Farm Tips",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = FarmBrown
            )
            Spacer(modifier = Modifier.height(12.dp))

            listOf(
                "Check your livestock for signs of illness daily",
                "Ensure clean water is always available",
                "Consult a vet early when you notice unusual behavior"
            ).forEach { tip ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Text(
                        text = tip,
                        fontSize = 13.sp,
                        color = FarmBrown,
                        modifier = Modifier.padding(14.dp),
                        lineHeight = 20.sp
                    )
                }
            }
        }
    }
}

@Composable
fun FarmActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = color.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = color,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = FarmBrown
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = Muted
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun FarmerDashboardPreview() {
    FarmerDashboard(navController = rememberNavController())
}
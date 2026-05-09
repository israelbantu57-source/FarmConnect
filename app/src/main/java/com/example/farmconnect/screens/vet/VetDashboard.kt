package com.example.farmconnect.screens.vet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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
import com.example.farmconnect.navigation.*
import com.example.farmconnect.screens.farmer.FarmActionCard
import com.example.farmconnect.screens.splash.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VetDashboard(navController: NavController) {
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
                text = "Welcome, Vet",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = FarmBrown
            )
            Text(
                text = "Browse farmer problems and offer your help",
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
                    icon = Icons.Filled.Search,
                    title = "Browse Problems",
                    subtitle = "Find farmers who need help",
                    color = FarmGreen,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        navController.navigate(ROUTE_BROWSE_PROBLEMS) {
                            launchSingleTop = true
                        }
                    }
                )
                FarmActionCard(
                    icon = Icons.Filled.List,
                    title = "My Jobs",
                    subtitle = "View accepted jobs",
                    color = FarmBrown,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        navController.navigate(ROUTE_MY_JOBS) {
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
                FarmActionCard(
                    icon = Icons.Filled.Chat,
                    title = "Messages",
                    subtitle = "View jobs & chats",
                    color = FarmOrange,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        navController.navigate(ROUTE_MY_JOBS) {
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
                text = "Vet Tips",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = FarmBrown
            )
            Spacer(modifier = Modifier.height(12.dp))

            listOf(
                "Respond quickly to farmer problems to get more jobs",
                "Always ask for clear photos before diagnosing",
                "Keep records of all treatments you have given"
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

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun VetDashboardPreview() {
    VetDashboard(navController = rememberNavController())
}
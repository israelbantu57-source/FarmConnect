package com.example.farmconnect.screens.vet

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.farmconnect.data.ProblemViewModel
import com.example.farmconnect.screens.splash.*
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyJobsScreen(navController: NavController) {
    val viewModel: ProblemViewModel = viewModel()
    val context = LocalContext.current
    val vetId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val problems by viewModel.problems.collectAsState()
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(vetId) {
        if (vetId.isNotBlank()) viewModel.fetchVetJobs(vetId, context)
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Accepted Jobs", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = FarmGreen)
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().background(FarmBeige).padding(padding)) {
            when {
                isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = FarmGreen)
                problems.isEmpty() -> Text("No accepted jobs yet.", modifier = Modifier.align(Alignment.Center), color = Muted, fontSize = 16.sp)
                else -> {
                    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(problems, key = { it.id }) { problem ->
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable {
                                    navController.navigate("chat/${problem.id}/${problem.farmerId}")
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(2.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Farmer: ${problem.farmerName}", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = FarmBrown)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(problem.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = FarmGreen)
                                    Text("Animal: ${problem.animalType}", fontSize = 12.sp, color = Muted)
                                    Text("Status: ${problem.status}", fontSize = 12.sp, color = FarmGreen, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
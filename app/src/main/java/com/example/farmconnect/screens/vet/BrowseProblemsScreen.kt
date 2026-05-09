package com.example.farmconnect.screens.vet

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.farmconnect.data.ProblemViewModel
import com.example.farmconnect.models.ProblemModel
import com.example.farmconnect.screens.splash.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowseProblemsScreen(navController: NavController) {
    val viewModel: ProblemViewModel = viewModel()
    val context = LocalContext.current
    val problems by viewModel.problems.collectAsState()
    var isLoading by remember { mutableStateOf(true) }
    val currentUser = FirebaseAuth.getInstance().currentUser
    val currentUserId = currentUser?.uid ?: ""
    val currentUserName = currentUser?.displayName ?: currentUser?.email ?: "Vet"

    LaunchedEffect(Unit) {
        viewModel.fetchOpenProblems(context)
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Browse Open Problems",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = FarmGreen)
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(FarmBeige)
                .padding(padding)
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = FarmGreen
                    )
                }
                problems.isEmpty() -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "🐄", fontSize = 64.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No open problems available",
                            color = Muted,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(problems, key = { it.id }) { problem ->
                            ProblemCard(
                                problem = problem,
                                currentUserId = currentUserId,
                                currentUserName = currentUserName,
                                context = context,
                                viewModel = viewModel,
                                navController = navController
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProblemCard(
    problem: ProblemModel,
    currentUserId: String,
    currentUserName: String,
    context: android.content.Context,
    viewModel: ProblemViewModel,
    navController: NavController
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (problem.imageUrl.isNotBlank()) {
                AsyncImage(
                    model = problem.imageUrl,
                    contentDescription = "Problem photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            Box(
                modifier = Modifier
                    .background(
                        color = FarmGreen.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(6.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = problem.animalType,
                    fontSize = 11.sp,
                    color = FarmGreen,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = problem.title,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = FarmBrown
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = problem.description,
                color = Muted,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "👨‍🌾 ${problem.farmerName}",
                    fontSize = 12.sp,
                    color = FarmBrown,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "📞 ${problem.farmerPhone}",
                    fontSize = 12.sp,
                    color = Muted
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (problem.status) {
                "open" -> {
                    Button(
                        onClick = {
                            val db = FirebaseDatabase.getInstance().reference
                            val ref = db.child("Problems").child(problem.id)
                            ref.get().addOnSuccessListener { snap ->
                                if (snap.child("status").getValue(String::class.java) == "open") {
                                    ref.updateChildren(mapOf(
                                        "status" to "pending_approval",
                                        "requestedByVetId" to currentUserId,
                                        "requestedByVetName" to currentUserName
                                    ))
                                    Toast.makeText(context, "Job requested!", Toast.LENGTH_SHORT).show()
                                    navController.navigate("chat/${problem.id}/${problem.farmerId}")
                                } else {
                                    Toast.makeText(context, "Job no longer available", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        enabled = true,
                        colors = ButtonDefaults.buttonColors(containerColor = FarmGreen),
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Request Job", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                "pending_approval" -> {
                    if (problem.requestedByVetId == currentUserId) {
                        OutlinedButton(
                            onClick = {},
                            modifier = Modifier.fillMaxWidth().height(44.dp),
                            shape = RoundedCornerShape(10.dp),
                            enabled = false
                        ) {
                            Text("⏳ Waiting for Approval", fontSize = 14.sp, color = FarmBrown)
                        }
                    } else {
                        OutlinedButton(
                            onClick = {},
                            modifier = Modifier.fillMaxWidth().height(44.dp),
                            shape = RoundedCornerShape(10.dp),
                            enabled = false
                        ) {
                            Text("🔒 Requested by Another Vet", fontSize = 13.sp, color = Muted)
                        }
                    }
                }
                "in_progress" -> {
                    Column {
                        Text(
                            text = "✅ Assigned to: ${problem.assignedVetName ?: "Unknown"}",
                            fontSize = 13.sp,
                            color = FarmGreen,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                if (problem.assignedVetId == currentUserId) {
                                    navController.navigate("chat/${problem.id}/${problem.farmerId}")
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(44.dp),
                            shape = RoundedCornerShape(10.dp),
                            enabled = problem.assignedVetId == currentUserId
                        ) {
                            Text(
                                text = if (problem.assignedVetId == currentUserId) "Open Chat" else "Job Assigned",
                                fontSize = 14.sp,
                                color = if (problem.assignedVetId == currentUserId) FarmGreen else Muted
                            )
                        }
                    }
                }
                else -> {
                    Text(
                        text = "🔒 This problem is closed",
                        fontSize = 13.sp,
                        color = Muted,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun BrowseProblemsScreenPreview() {
    BrowseProblemsScreen(navController = rememberNavController())
}
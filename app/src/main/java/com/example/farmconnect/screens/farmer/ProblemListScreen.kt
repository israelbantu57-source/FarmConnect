package com.example.farmconnect.screens.farmer

import android.widget.Toast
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.farmconnect.screens.splash.FarmBeige
import com.example.farmconnect.screens.splash.FarmBrown
import com.example.farmconnect.screens.splash.FarmGreen
import com.example.farmconnect.screens.splash.FarmOrange
import com.example.farmconnect.screens.splash.Muted
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProblemListScreen(navController: NavController) {
    val problemViewModel: ProblemViewModel = viewModel()
    val context = LocalContext.current
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    val problems by problemViewModel.problems.collectAsState()

    LaunchedEffect(Unit) {
        problemViewModel.fetchProblems(context)
    }

    val myProblems = problems.filter { it.farmerId == currentUserId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Posted Problems",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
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
        if (myProblems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(FarmBeige)
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "No problems posted yet", color = Muted, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = "Post your first livestock problem", color = Muted, fontSize = 13.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(FarmBeige)
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(myProblems) { problem ->
                    ProblemCard(
                        problem = problem,
                        currentUserId = currentUserId,
                        onDelete = { problemViewModel.deleteProblem(it, context) },
                        onApprove = { problemViewModel.approveJob(it, context) },
                        onDecline = { problemViewModel.declineJob(it, context) },
                        navController = navController
                    )
                }
            }
        }
    }
}

@Composable
fun ProblemCard(
    problem: ProblemModel,
    currentUserId: String,
    onDelete: (String) -> Unit,
    onApprove: (String) -> Unit,
    onDecline: (String) -> Unit,
    navController: NavController
) {
    val context = LocalContext.current
    var showDialog by remember { mutableStateOf(false) }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Delete Problem?", fontWeight = FontWeight.Bold) },
            text = { Text("This will permanently remove this problem post.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDialog = false
                        onDelete(problem.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) { Text("Delete", color = Color.White) }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDialog = false }) { Text("Cancel") }
            }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            if (problem.imageUrl.isNotBlank()) {
                AsyncImage(
                    model = problem.imageUrl,
                    contentDescription = "Problem image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            Box(
                modifier = Modifier
                    .background(color = FarmGreen.copy(alpha = 0.1f), shape = RoundedCornerShape(6.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(text = problem.animalType, fontSize = 11.sp, color = FarmGreen, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(text = problem.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = FarmBrown)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = problem.description, fontSize = 13.sp, color = Muted, lineHeight = 18.sp)

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = problem.farmerName, fontSize = 12.sp, color = FarmBrown, fontWeight = FontWeight.SemiBold)
                    Text(text = problem.farmerPhone, fontSize = 12.sp, color = Muted)
                }
                Box(
                    modifier = Modifier
                        .background(
                            color = when (problem.status) {
                                "open" -> Color(0xFF4CAF50).copy(alpha = 0.1f)
                                "in_progress" -> Color(0xFFFF9800).copy(alpha = 0.1f)
                                "pending_approval" -> Color(0xFF2196F3).copy(alpha = 0.1f)
                                else -> Color.Gray.copy(alpha = 0.1f)
                            },
                            shape = RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = when (problem.status) {
                            "open" -> "Open"
                            "in_progress" -> "In Progress"
                            "pending_approval" -> "Pending"
                            else -> "Closed"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (problem.status) {
                            "open" -> Color(0xFF4CAF50)
                            "in_progress" -> Color(0xFFFF9800)
                            "pending_approval" -> Color(0xFF2196F3)
                            else -> Color.Gray
                        }
                    )
                }
            }

            if (problem.status == "in_progress" && problem.assignedVetName != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Assigned to: ${problem.assignedVetName}",
                    fontSize = 12.sp,
                    color = FarmBrown.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Medium
                )
            }

            if (problem.status == "pending_approval" && problem.requestedByVetName != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = FarmOrange.copy(alpha = 0.1f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "${problem.requestedByVetName} requested this job",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = FarmBrown
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onApprove(problem.id) },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = FarmGreen),
                                modifier = Modifier.weight(1f).height(40.dp)
                            ) {
                                Text("Approve", fontSize = 12.sp, color = Color.White)
                            }
                            Button(
                                onClick = { onDecline(problem.id) },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                                modifier = Modifier.weight(1f).height(40.dp)
                            ) {
                                Text("Decline", fontSize = 12.sp, color = Color.White)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (problem.farmerId == currentUserId) {
                val showEdit = problem.status == "open"
                val showChat = problem.status == "in_progress" || problem.status == "pending_approval"
                val showDelete = problem.status == "open"

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showEdit) {
                        Button(
                            onClick = { navController.navigate("edit_problem/${problem.id}") },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = FarmOrange)
                        ) {
                            Text("Edit", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Medium, maxLines = 1)
                        }
                    }

                    if (showChat) {
                        Button(
                            onClick = {
                                val targetVetId = if (problem.status == "in_progress") problem.assignedVetId else problem.requestedByVetId
                                if (targetVetId != null) {
                                    navController.navigate("chat/${problem.id}/${targetVetId}")
                                } else {
                                    Toast.makeText(context, "No vet assigned yet", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = FarmGreen),
                            enabled = (problem.status == "in_progress" && problem.assignedVetId != null) ||
                                    (problem.status == "pending_approval" && problem.requestedByVetId != null)
                        ) {
                            Text("Chat", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Medium, maxLines = 1)
                        }
                    }

                    if (showDelete) {
                        IconButton(
                            onClick = { showDialog = true },
                            modifier = Modifier
                                .size(44.dp)
                                .background(Color.Red.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Delete",
                                tint = Color.Red,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProblemListScreenPreview() {
    ProblemListScreen(navController = rememberNavController())
}
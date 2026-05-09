package com.example.farmconnect.screens.farmer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.farmconnect.models.ProblemModel
import com.example.farmconnect.screens.splash.*
import com.google.firebase.database.FirebaseDatabase

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProblemScreen(navController: NavController, problemId: String) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var animal by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val viewModel: ProblemViewModel = viewModel()
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    LaunchedEffect(problemId) {
        if (problemId.isBlank()) return@LaunchedEffect
        FirebaseDatabase.getInstance().getReference("Problems").child(problemId).get().addOnSuccessListener { snap ->
            val p = snap.getValue(ProblemModel::class.java)
            p?.let { title = it.title; desc = it.description; animal = it.animalType }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Problem", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = FarmGreen)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().background(FarmBeige).padding(padding).padding(20.dp).verticalScroll(scrollState)
        ) {
            OutlinedTextField(
                value = title, onValueChange = { title = it }, label = { Text("Title") },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = desc, onValueChange = { desc = it }, label = { Text("Description") },
                modifier = Modifier.fillMaxWidth().height(120.dp), maxLines = 5, shape = RoundedCornerShape(10.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = animal, onValueChange = { animal = it }, label = { Text("Animal Type") },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    isLoading = true
                    viewModel.updateProblem(problemId, title, desc, animal, "", context)
                    isLoading = false
                    navController.navigateUp()
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FarmGreen),
                enabled = !isLoading
            ) {
                if (isLoading) CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp) else Text("Update", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}
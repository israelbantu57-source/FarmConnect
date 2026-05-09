package com.example.farmconnect.screens.farmer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.farmconnect.models.MessageModel
import com.example.farmconnect.screens.splash.FarmBeige
import com.example.farmconnect.screens.splash.FarmBrown
import com.example.farmconnect.screens.splash.FarmGreen
import com.example.farmconnect.screens.splash.Muted
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(navController: NavController, problemId: String, receiverId: String) {
    if (problemId.isBlank() || receiverId.isBlank()) {
        LaunchedEffect(Unit) { navController.navigateUp() }
        return
    }

    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val currentUser = FirebaseAuth.getInstance().currentUser
    val currentUserName = currentUser?.displayName ?: currentUser?.email ?: "User"

    val messages = remember { mutableStateListOf<MessageModel>() }
    var messageText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    val chatRoomId = remember(currentUserId, receiverId, problemId) {
        listOf(currentUserId, receiverId).sorted().joinToString("_") + "_$problemId"
    }

    val messagesRef = remember {
        FirebaseDatabase.getInstance().getReference("Chats").child(chatRoomId).child("messages")
    }

    DisposableEffect(chatRoomId) {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                messages.clear()
                for (child in snapshot.children) {
                    child.getValue(MessageModel::class.java)?.let { messages.add(it) }
                }
                coroutineScope.launch {
                    if (messages.isNotEmpty()) {
                        listState.animateScrollToItem(messages.lastIndex)
                    }
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        }
        messagesRef.orderByChild("timestamp").addValueEventListener(listener)
        onDispose { messagesRef.removeEventListener(listener) }
    }

    fun sendMessage() {
        if (messageText.isBlank()) return
        val ref = messagesRef.push()
        ref.setValue(
            MessageModel(
                id = ref.key ?: "",
                senderId = currentUserId,
                senderName = currentUserName,
                text = messageText.trim(),
                timestamp = System.currentTimeMillis()
            )
        )
        messageText = ""
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Chat", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = FarmGreen)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().background(FarmBeige).padding(padding)) {
            if (messages.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("Start the conversation!", color = Muted, fontSize = 14.sp, textAlign = TextAlign.Center)
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        MessageBubble(msg.text, msg.senderName, msg.senderId == currentUserId)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    placeholder = { Text("Type a message...", color = Muted) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FarmGreen,
                        unfocusedBorderColor = Color.LightGray,
                        cursorColor = FarmGreen
                    ),
                    maxLines = 3
                )
                IconButton(
                    onClick = { sendMessage() },
                    enabled = messageText.isNotBlank(),
                    modifier = Modifier.background(
                        color = if (messageText.isNotBlank()) FarmGreen else Color.LightGray,
                        shape = RoundedCornerShape(50)
                    )
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, "Send", tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun MessageBubble(message: String, senderName: String, isCurrentUser: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isCurrentUser) Arrangement.End else Arrangement.Start
    ) {
        Column(
            horizontalAlignment = if (isCurrentUser) Alignment.End else Alignment.Start,
            modifier = Modifier.widthIn(max = 260.dp)
        ) {
            if (!isCurrentUser) {
                Text(senderName, fontSize = 10.sp, color = Muted, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 4.dp, bottom = 2.dp))
            }
            Box(
                modifier = Modifier
                    .background(
                        color = if (isCurrentUser) FarmGreen else Color.White,
                        shape = RoundedCornerShape(
                            topStart = 16.dp, topEnd = 16.dp,
                            bottomStart = if (isCurrentUser) 16.dp else 4.dp,
                            bottomEnd = if (isCurrentUser) 4.dp else 16.dp
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(message, fontSize = 14.sp, color = if (isCurrentUser) Color.White else FarmBrown, textAlign = TextAlign.Start)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ChatScreenPreview() {
    ChatScreen(
        navController = androidx.navigation.compose.rememberNavController(),
        problemId = "test",
        receiverId = "user"
    )
}
package com.example.farmconnect.screens.farmer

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.farmconnect.screens.splash.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import java.text.SimpleDateFormat
import java.util.*

data class InboxItem(
    val chatId: String,
    val problemId: String,
    val otherUserId: String,
    val otherUserName: String,
    val lastMessage: String,
    val timestamp: Long,
    val problemTitle: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InboxScreen(navController: NavController) {
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val inboxItems = remember { mutableStateListOf<InboxItem>() }

    LaunchedEffect(currentUserId) {
        if (currentUserId.isBlank()) return@LaunchedEffect

        val chatsRef = FirebaseDatabase.getInstance().getReference("Chats")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                inboxItems.clear()
                for (chatSnap in snapshot.children) {
                    val participants = chatSnap.child("participants").value as? Map<*, *> ?: continue
                    if (!participants.containsKey(currentUserId)) continue

                    val problemId = chatSnap.child("problemId").getValue(String::class.java) ?: ""
                    val messagesSnap = chatSnap.child("messages")
                    var lastMessage = ""
                    var lastTimestamp = 0L
                    var senderId = ""
                    var senderName = ""

                    for (msgSnap in messagesSnap.children) {
                        val ts = msgSnap.child("timestamp").getValue(Long::class.java) ?: 0
                        if (ts > lastTimestamp) {
                            lastTimestamp = ts
                            lastMessage = msgSnap.child("message").getValue(String::class.java) ?: ""
                            senderName = msgSnap.child("senderName").getValue(String::class.java) ?: ""
                            senderId = msgSnap.child("senderId").getValue(String::class.java) ?: ""
                        }
                    }

                    val otherUserId = if (senderId == currentUserId) {
                        participants.keys.firstOrNull { it != currentUserId } as? String ?: ""
                    } else {
                        senderId
                    }

                    if (lastMessage.isNotBlank() && otherUserId.isNotBlank()) {
                        inboxItems.add(
                            InboxItem(
                                chatId = chatSnap.key ?: "",
                                problemId = problemId,
                                otherUserId = otherUserId,
                                otherUserName = senderName.split(" (").firstOrNull() ?: "User",
                                lastMessage = lastMessage,
                                timestamp = lastTimestamp,
                                problemTitle = problemId.take(8)
                            )
                        )
                    }
                }
                inboxItems.sortByDescending { it.timestamp }
            }

            override fun onCancelled(error: DatabaseError) {}
        }
        chatsRef.addValueEventListener(listener)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inbox", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = FarmGreen)
            )
        }
    ) { padding ->
        if (inboxItems.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().background(FarmBeige).padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "No messages yet", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Muted)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Conversations will appear here once you start chatting", fontSize = 13.sp, color = Muted)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().background(FarmBeige).padding(padding),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(inboxItems) { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clickable {
                                navController.navigate("chat/${item.problemId}/${item.otherUserId}")
                            },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = item.otherUserName,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = FarmBrown
                                )
                                Text(
                                    text = formatTime(item.timestamp),
                                    fontSize = 11.sp,
                                    color = Muted
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.lastMessage,
                                fontSize = 13.sp,
                                color = FarmBrown.copy(alpha = 0.9f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (item.problemTitle.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Problem #${item.problemTitle}",
                                    fontSize = 11.sp,
                                    color = Muted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatTime(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    return when {
        diff < 60_000 -> "Just now"
        diff < 3_600_000 -> "${diff / 60_000}m ago"
        diff < 86_400_000 -> "${diff / 3_600_000}h ago"
        else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(timestamp))
    }
}
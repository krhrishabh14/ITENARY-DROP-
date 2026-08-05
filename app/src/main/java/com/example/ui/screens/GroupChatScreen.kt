package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.db.GroupMessageEntity
import com.example.ui.theme.BrandAccent
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.LiveSyncGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupChatScreen(
    tripId: Long,
    messages: List<GroupMessageEntity>,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onCreatePoll: (String, List<String>) -> Unit,
    onVotePoll: (GroupMessageEntity, Int) -> Unit
) {
    val context = LocalContext.current
    var textInput by remember { mutableStateOf("") }
    var showPollDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Group Trip Chat", fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Coordinate details & vote on group polls", fontSize = 11.sp, color = Color.White.copy(0.8f))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showPollDialog = true },
                        modifier = Modifier.testTag("create_poll_button")
                    ) {
                        Icon(Icons.Default.Poll, contentDescription = "Create Poll", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BrandPrimary)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Messages List
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    if (msg.isPoll) {
                        PollMessageCard(
                            msg = msg,
                            onVote = { optIdx -> onVotePoll(msg, optIdx) }
                        )
                    } else {
                        MessageBubble(msg = msg)
                    }
                }
            }

            // Input Bar
            Surface(
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = { showPollDialog = true },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Default.Poll, contentDescription = "Poll", tint = BrandAccent)
                    }

                    OutlinedTextField(
                        value = textInput,
                        onValueChange = { textInput = it },
                        placeholder = { Text("Type message or coordinate plans...") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_message_input"),
                        shape = RoundedCornerShape(24.dp),
                        singleLine = true
                    )

                    IconButton(
                        onClick = {
                            if (textInput.isNotBlank()) {
                                onSendMessage(textInput)
                                textInput = ""
                            }
                        },
                        modifier = Modifier
                            .size(42.dp)
                            .background(BrandAccent, CircleShape)
                            .testTag("send_message_button")
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }

    if (showPollDialog) {
        CreatePollDialog(
            onDismiss = { showPollDialog = false },
            onCreate = { q, opts ->
                onCreatePoll(q, opts)
                Toast.makeText(context, "Group poll published!", Toast.LENGTH_SHORT).show()
                showPollDialog = false
            }
        )
    }
}

@Composable
fun MessageBubble(msg: GroupMessageEntity) {
    val isMe = msg.senderName == "You"

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        if (!isMe) {
            AsyncImage(
                model = msg.senderAvatar,
                contentDescription = msg.senderName,
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }

        Column(
            horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
        ) {
            if (!isMe) {
                Text(msg.senderName, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandPrimary)
            }

            Surface(
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = if (isMe) 16.dp else 4.dp,
                    bottomEnd = if (isMe) 4.dp else 16.dp
                ),
                color = if (isMe) BrandAccent else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.widthIn(max = 260.dp)
            ) {
                Text(
                    text = msg.messageText,
                    modifier = Modifier.padding(12.dp),
                    color = if (isMe) Color.White else MaterialTheme.colorScheme.onSurface,
                    fontSize = 14.sp
                )
            }

            Text(
                text = msg.timestamp,
                fontSize = 9.sp,
                color = Color.Gray,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

@Composable
fun PollMessageCard(
    msg: GroupMessageEntity,
    onVote: (Int) -> Unit
) {
    val options = msg.pollOptions.split("|")
    val votes = msg.pollVotes.split("|").map { it.toIntOrNull() ?: 0 }
    val totalVotes = votes.sum().coerceAtLeast(1)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.HowToVote, contentDescription = null, tint = BrandAccent)
                Column {
                    Text("GROUP DECISION POLL", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = BrandAccent, letterSpacing = 0.8.sp)
                    Text(msg.pollQuestion, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }

            options.forEachIndexed { index, option ->
                val count = votes.getOrElse(index) { 0 }
                val fraction = count.toFloat() / totalVotes.toFloat()

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onVote(index) },
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        // Progress Fill
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(fraction)
                                .background(BrandSecondary.copy(alpha = 0.3f))
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(option, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text("$count votes", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandPrimary)
                        }
                    }
                }
            }

            Text("Tap option to cast or update vote • ${votes.sum()} total votes", fontSize = 10.sp, color = Color.Gray)
        }
    }
}

@Composable
fun CreatePollDialog(
    onDismiss: () -> Unit,
    onCreate: (String, List<String>) -> Unit
) {
    var question by remember { mutableStateOf("") }
    var opt1 by remember { mutableStateOf("") }
    var opt2 by remember { mutableStateOf("") }
    var opt3 by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Group Decision Poll", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it },
                    label = { Text("Poll Question") },
                    placeholder = { Text("e.g. Which restaurant for Day 2 dinner?") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = opt1,
                    onValueChange = { opt1 = it },
                    label = { Text("Option 1") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = opt2,
                    onValueChange = { opt2 = it },
                    label = { Text("Option 2") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = opt3,
                    onValueChange = { opt3 = it },
                    label = { Text("Option 3 (Optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val opts = listOf(opt1, opt2, opt3).filter { it.isNotBlank() }
                    if (question.isNotBlank() && opts.size >= 2) {
                        onCreate(question, opts)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandAccent)
            ) {
                Text("Publish Poll")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

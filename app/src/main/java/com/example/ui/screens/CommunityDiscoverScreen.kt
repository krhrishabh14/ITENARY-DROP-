package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.db.CommunityPostEntity
import com.example.ui.theme.BrandAccent
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityDiscoverScreen(
    posts: List<CommunityPostEntity>,
    onBack: () -> Unit,
    onLikePost: (Long) -> Unit,
    onReplicatePost: (CommunityPostEntity) -> Unit,
    onPublishPost: (String, String, String, Int, Double, String, String, String, String) -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedTag by remember { mutableStateOf("All") }
    var showPublishDialog by remember { mutableStateOf(false) }

    val filteredPosts = remember(posts, searchQuery, selectedTag) {
        posts.filter { p ->
            val matchesQuery = p.title.contains(searchQuery, ignoreCase = true) ||
                    p.destination.contains(searchQuery, ignoreCase = true)
            val matchesTag = if (selectedTag == "All") true else p.tags.contains(selectedTag, ignoreCase = true)
            matchesQuery && matchesTag
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Itinerary Drop Feed", fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Discover & replicate top traveler itineraries", fontSize = 11.sp, color = Color.White.copy(0.8f))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BrandPrimary)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showPublishDialog = true },
                icon = { Icon(Icons.Default.Publish, contentDescription = "Post Trip") },
                text = { Text("Post My Itinerary", fontWeight = FontWeight.Bold) },
                containerColor = BrandAccent,
                contentColor = Color.White,
                modifier = Modifier.testTag("publish_post_fab")
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search Bali, Tokyo, Amalfi, Food, Backpacking...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("community_search_input"),
                shape = RoundedCornerShape(16.dp),
                singleLine = true
            )

            // Tags Row
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val tags = listOf("All", "Coastal", "Culinary", "Backpacking", "Tech", "Luxury", "Culture")
                items(tags) { tag ->
                    FilterChip(
                        selected = selectedTag == tag,
                        onClick = { selectedTag = tag },
                        label = { Text(tag) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandAccent,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            // Feed Posts
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredPosts, key = { it.id }) { post ->
                    CommunityPostCard(
                        post = post,
                        onLike = { onLikePost(post.id) },
                        onReplicate = {
                            onReplicatePost(post)
                            Toast.makeText(context, "Itinerary '${post.title}' added to My Trips!", Toast.LENGTH_LONG).show()
                        }
                    )
                }
                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }
    }

    if (showPublishDialog) {
        PublishItineraryDialog(
            onDismiss = { showPublishDialog = false },
            onPublish = { author, title, dest, days, budget, curr, desc, tags, img ->
                onPublishPost(author, title, dest, days, budget, curr, desc, tags, img)
                Toast.makeText(context, "Itinerary Published to Drop Feed!", Toast.LENGTH_SHORT).show()
                showPublishDialog = false
            }
        )
    }
}

@Composable
fun CommunityPostCard(
    post: CommunityPostEntity,
    onLike: () -> Unit,
    onReplicate: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            // Header Image Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                AsyncImage(
                    model = post.imageUrl,
                    contentDescription = post.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f))
                            )
                        )
                )

                // Author Info Overlay Top Left
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AsyncImage(
                        model = post.authorAvatar,
                        contentDescription = post.authorName,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                    )
                    Text(
                        text = post.authorName,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                // Title Overlay Bottom Left
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                ) {
                    Text(
                        text = post.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color.White
                    )
                    Text(
                        text = "📍 ${post.destination} • ${post.durationDays} Days • Est. ${post.estBudget.toInt()} ${post.currency}",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            // Description & Action Row
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = post.description,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                    lineHeight = 18.sp
                )

                // Tags Row
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(post.tags.split(",")) { tag ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = BrandPrimary.copy(alpha = 0.08f)
                        ) {
                            Text(
                                text = "#${tag.trim()}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = BrandPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Divider(modifier = Modifier.padding(vertical = 2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable(onClick = onLike)
                        ) {
                            Icon(Icons.Default.Favorite, contentDescription = "Like", tint = Color.Red, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${post.likesCount}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Download, contentDescription = "Replicates", tint = BrandAccent, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${post.clonesCount} Replicated", fontSize = 12.sp, color = Color.Gray)
                        }
                    }

                    Button(
                        onClick = onReplicate,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandSecondary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("replicate_trip_${post.id}")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Drop to My Trips", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun PublishItineraryDialog(
    onDismiss: () -> Unit,
    onPublish: (String, String, String, Int, Double, String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }
    var durationDays by remember { mutableStateOf("5") }
    var budget by remember { mutableStateOf("1800") }
    var description by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf("Culture, Culinary, Exploration") }
    var imageUrl by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Publish Itinerary to Drop Feed", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Trip Title") },
                    placeholder = { Text("e.g. Secret Hidden Spots of Amalfi") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = destination,
                    onValueChange = { destination = it },
                    label = { Text("Destination") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = durationDays,
                        onValueChange = { durationDays = it },
                        label = { Text("Days") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = budget,
                        onValueChange = { budget = it },
                        label = { Text("Budget (USD)") },
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Itinerary Summary") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tags,
                    onValueChange = { tags = it },
                    label = { Text("Tags (comma separated)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && destination.isNotBlank()) {
                        onPublish(
                            "You",
                            title,
                            destination,
                            durationDays.toIntOrNull() ?: 5,
                            budget.toDoubleOrNull() ?: 1500.0,
                            "USD",
                            description,
                            tags,
                            imageUrl
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandAccent)
            ) {
                Text("Publish to World")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

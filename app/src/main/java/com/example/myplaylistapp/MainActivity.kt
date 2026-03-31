package com.example.myplaylistapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myplaylistapp.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyPlaylistAppTheme {
                PlaylistApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistApp(viewModel: ItemViewModel = viewModel()) {
    val items by viewModel.items.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    var title by remember { mutableStateOf(TextFieldValue()) }
    var artist by remember { mutableStateOf(TextFieldValue()) }
    var genre by remember { mutableStateOf(TextFieldValue()) }

    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            snackbarMessage = it
            kotlinx.coroutines.delay(2000)
            viewModel.clearError()
            snackbarMessage = null
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("🎵 My Playlist", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Purple80),
                actions = {
                    Badge(containerColor = Pink80) { Text("${items.size}") }
                }
            )
        },
        snackbarHost = {
            snackbarMessage?.let { message ->
                Snackbar(modifier = Modifier.padding(16.dp)) {
                    Text(message)
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .background(DarkBackground)
        ) {
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(brush = Brush.horizontalGradient(listOf(Pink80, Purple80))),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🎵", fontSize = 40.sp)
                    Text("My Music Playlist", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("Manage your favorite songs", fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // List title
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("📋 Your Playlist", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextLight)
                Text("${items.size} songs", fontSize = 14.sp, color = TextGray)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Song list
            if (items.isEmpty()) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📭", fontSize = 64.sp)
                        Text("No songs yet!", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextLight)
                        Text("Add your first song above", fontSize = 14.sp, color = TextGray)
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                    items(items, key = { it.id }) { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = CardBackground)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier.size(50.dp).clip(RoundedCornerShape(25.dp))
                                        .background(brush = Brush.horizontalGradient(listOf(Pink80, Purple80))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(item.genreEmoji, fontSize = 24.sp)
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextLight)
                                    Text("🎤 ${item.artist}", fontSize = 13.sp, color = TextGray)
                                    Surface(shape = RoundedCornerShape(10.dp), color = Pink80.copy(alpha = 0.2f)) {
                                        Text(" ${item.genreEmoji} ${item.genre} ", fontSize = 11.sp, color = Pink80)
                                    }
                                }

                                IconButton(
                                    onClick = { viewModel.deleteItem(item.id) },
                                    modifier = Modifier.size(40.dp).clip(RoundedCornerShape(20.dp)).background(DangerRed)
                                ) {
                                    Icon(Icons.Default.Delete, null, tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Add form
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardBackground)) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("🎸 Add New Song", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Pink80)
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Song Title") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(value = artist, onValueChange = { artist = it }, label = { Text("Artist / Band") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(value = genre, onValueChange = { genre = it }, label = { Text("Genre") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            viewModel.addItem(title.text, artist.text, genre.text)
                            if (viewModel.errorMessage.value == null) {
                                title = TextFieldValue()
                                artist = TextFieldValue()
                                genre = TextFieldValue()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Purple80)
                    ) {
                        Icon(Icons.Default.Add, null, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add New Song", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

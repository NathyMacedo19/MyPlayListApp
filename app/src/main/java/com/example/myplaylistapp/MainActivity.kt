package com.example.myplaylistapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myplaylistapp.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyPlaylistAppTheme {
                val navController = rememberNavController()
                val viewModel: ItemViewModel = viewModel()

                NavHost(
                    navController = navController, 
                    startDestination = "playlist",
                    enterTransition = { fadeIn(animationSpec = tween(400)) + slideInHorizontally(initialOffsetX = { 1000 }) },
                    exitTransition = { fadeOut(animationSpec = tween(400)) + slideOutHorizontally(targetOffsetX = { -1000 }) },
                    popEnterTransition = { fadeIn(animationSpec = tween(400)) + slideInHorizontally(initialOffsetX = { -1000 }) },
                    popExitTransition = { fadeOut(animationSpec = tween(400)) + slideOutHorizontally(targetOffsetX = { 1000 }) }
                ) {
                    composable("playlist") {
                        PlaylistApp(navController, viewModel)
                    }
                    composable(
                        "details/{itemId}",
                        arguments = listOf(navArgument("itemId") { type = NavType.IntType })
                    ) { backStackEntry ->
                        val itemId = backStackEntry.arguments?.getInt("itemId")
                        val items by viewModel.items.collectAsState()
                        val item = items.find { it.id == itemId }
                        if (item != null) {
                            DetailScreen(
                                item = item, 
                                onBack = { navController.popBackStack() },
                                onToggleFavorite = { viewModel.toggleFavorite(item.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistApp(navController: NavHostController, viewModel: ItemViewModel) {
    val items by viewModel.items.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    
    var showOnlyFavorites by remember { mutableStateOf(false) }
    val filteredItems = if (showOnlyFavorites) items.filter { it.isFavorite } else items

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
                    IconButton(onClick = { showOnlyFavorites = !showOnlyFavorites }) {
                        Icon(
                            if (showOnlyFavorites) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Filter Favorites",
                            tint = if (showOnlyFavorites) Color.Red else Color.White
                        )
                    }
                    Badge(containerColor = Pink80, modifier = Modifier.padding(end = 8.dp)) { 
                        Text("${filteredItems.size}") 
                    }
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
            // Animated Header
            var headerVisible by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) { headerVisible = true }

            AnimatedVisibility(
                visible = headerVisible,
                enter = fadeIn(tween(800)) + expandVertically(expandFrom = Alignment.Top)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(brush = Brush.horizontalGradient(listOf(Pink80, Purple80))),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("My Music Universe", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(if (showOnlyFavorites) "Viewing Favorites ❤️" else "Discover your tracks", fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Song list with animations
            if (filteredItems.isEmpty()) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (showOnlyFavorites) "💔" else "📭", fontSize = 64.sp)
                        Text(
                            if (showOnlyFavorites) "No favorites yet!" else "No songs yet!", 
                            fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextLight
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp), 
                    modifier = Modifier.weight(1f)
                ) {
                    items(filteredItems, key = { it.id }) { item ->
                        AnimatedSongCard(
                            item = item,
                            onDelete = { viewModel.deleteItem(item.id) },
                            onFavorite = { viewModel.toggleFavorite(item.id) },
                            onClick = { navController.navigate("details/${item.id}") }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Quick Add Form
            Card(
                modifier = Modifier.fillMaxWidth(), 
                shape = RoundedCornerShape(24.dp), 
                colors = CardDefaults.cardColors(containerColor = CardBackground.copy(alpha = 0.9f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AddCircle, contentDescription = null, tint = Pink80)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add to Collection", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Pink80)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = title, 
                            onValueChange = { title = it }, 
                            label = { Text("Title", fontSize = 12.sp) }, 
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = artist, 
                            onValueChange = { artist = it }, 
                            label = { Text("Artist", fontSize = 12.sp) }, 
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = genre, 
                            onValueChange = { genre = it }, 
                            label = { Text("Genre", fontSize = 12.sp) }, 
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                viewModel.addItem(title.text, artist.text, genre.text)
                                if (viewModel.errorMessage.value == null) {
                                    title = TextFieldValue()
                                    artist = TextFieldValue()
                                    genre = TextFieldValue()
                                }
                            },
                            modifier = Modifier.height(56.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Purple80)
                        ) {
                            Icon(Icons.Default.Check, null)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AnimatedSongCard(item: Item, onDelete: () -> Unit, onFavorite: () -> Unit, onClick: () -> Unit) {
    var isVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { isVisible = true }

    AnimatedVisibility(
        visible = isVisible,
        enter = slideInHorizontally(animationSpec = spring(stiffness = Spring.StiffnessLow)) { -it } + fadeIn(),
        exit = shrinkVertically() + fadeOut()
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(brush = Brush.linearGradient(listOf(Pink80, Purple80))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(item.genreEmoji, fontSize = 28.sp)
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(item.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextLight)
                    Text(item.artist, fontSize = 14.sp, color = TextGray)
                }

                // Favorite Heart with Scale Animation
                val favoriteScale by animateFloatAsState(
                    targetValue = if (item.isFavorite) 1.3f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                )

                IconButton(onClick = onFavorite) {
                    Icon(
                        if (item.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (item.isFavorite) Color.Red else Color.Gray,
                        modifier = Modifier.scale(favoriteScale)
                    )
                }

                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = DangerRed.copy(alpha = 0.7f))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(item: Item, onBack: () -> Unit, onToggleFavorite: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onToggleFavorite) {
                        val favoriteScale by animateFloatAsState(if (item.isFavorite) 1.2f else 1f)
                        Icon(
                            if (item.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (item.isFavorite) Color.Red else Color.White,
                            modifier = Modifier.scale(favoriteScale)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Purple80)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(DarkBackground)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            var isLoaded by remember { mutableStateOf(false) }
            val springScale by animateFloatAsState(
                targetValue = if (isLoaded) 1f else 0.3f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
            )
            
            LaunchedEffect(Unit) { isLoaded = true }

            Box(
                modifier = Modifier
                    .size(160.dp)
                    .scale(springScale)
                    .clip(CircleShape)
                    .background(brush = Brush.sweepGradient(listOf(Pink80, Purple80, Pink80))),
                contentAlignment = Alignment.Center
            ) {
                Text(item.genreEmoji, fontSize = 80.sp)
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(item.title, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = TextLight)
            Text(item.artist, fontSize = 20.sp, color = Pink80)

            Spacer(modifier = Modifier.height(24.dp))

            // Description Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("About this track", fontWeight = FontWeight.Bold, color = Purple80, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        item.description ?: "This song is a unique blend of ${item.genre} rhythms and soulful lyrics. A true fan favorite in your collection.",
                        color = TextLight,
                        lineHeight = 22.sp
                    )
                }
            }
        }
    }
}

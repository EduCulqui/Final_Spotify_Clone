package com.example.spotifyclone.Compos

import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.spotifyclone.entities.Cancion
import com.example.spotifyclone.viewmodels.AlbumViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlbumScreen(
    albumId: String,
    albumName: String,
    onBack: () -> Unit,
    viewModel: AlbumViewModel = viewModel()
) {
    val canciones by viewModel.canciones
    val isLoading by viewModel.isLoading
    val ctx = LocalContext.current

    val isPlaying by AudioPlayerManager.isPlaying.collectAsState()
    val currentIndex by AudioPlayerManager.currentIndexFlow.collectAsState()
    val currentPlaylistId by AudioPlayerManager.currentPlaylistFlow.collectAsState()

    // Estado para el diálogo de agregar a playlist
    var showAddToPlaylistDialog by remember { mutableStateOf<Cancion?>(null) }

    LaunchedEffect(albumId) {
        if (albumId.isNotBlank()) {
            viewModel.cargarCanciones(albumId)
        }
    }

    val alphaAnim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        alphaAnim.animateTo(1f, animationSpec = tween(800, easing = LinearOutSlowInEasing))
    }

    // Lógica de reproducción: encapsulada para ser llamada desde el ítem y el menú
    val playSong = { index: Int ->
        val cancion = canciones[index]
        if (cancion.audioUrl.isNotBlank()) {
            val isCurrentSong = currentPlaylistId == albumId && currentIndex == index

            if (isCurrentSong) {
                AudioPlayerManager.playPause()
            } else {
                val urls = canciones.map { it.audioUrl }
                val titles = canciones.map { it.titulo }
                val artists = canciones.map { it.artista }
                val imageUrls = canciones.map { it.imageUrl }

                AudioPlayerManager.setPlaylist(
                    context = ctx,
                    urls = urls,
                    songTitles = titles,
                    artistNames = artists,
                    imageUrls = imageUrls,
                    startIndex = index,
                    playlistId = albumId
                )
            }
        } else {
            Toast.makeText(ctx, "Sin audio disponible", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        albumName,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Atrás")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFF1DB954),
                    titleContentColor = Color.White
                )
            )
        },
        containerColor = Color(0xFF121212) // Fondo oscuro tipo Spotify
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .alpha(alphaAnim.value)
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = Color(0xFF1DB954)
                    )
                }
                canciones.isEmpty() -> {
                    Text(
                        "No hay canciones en este álbum.",
                        modifier = Modifier.align(Alignment.Center),
                        color = Color.Gray
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(canciones) { index, cancion ->
                            val isCurrentSong = currentPlaylistId == albumId && currentIndex == index

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { playSong(index) }
                                    .shadow(if (isCurrentSong) 8.dp else 2.dp, RoundedCornerShape(12.dp)),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isCurrentSong) Color(0xFF1DB954) else Color(0xFF2A2A2A)
                                )
                            )
                            {
                                CancionItem(
                                    cancion = cancion,
                                    isPlaying = isCurrentSong && isPlaying,
                                    onPlayClick = { playSong(index) },
                                    onMenuClick = { showAddToPlaylistDialog = cancion }
                                )
                            }
                        }
                    }
                }
            }
        }
    }


    // Mostramos el diálogo si hay una canción seleccionada
    showAddToPlaylistDialog?.let { cancion ->
        DialogAgregarAPlaylist(
            cancion = cancion,
            onDismiss = { showAddToPlaylistDialog = null },
            onAddToPlaylist = { _, _ -> /* Aquí iría la lógica de Snackbar/notificación */ }
        )
    }
}

// ---------------------------------------------------------------------
// Composables Auxiliares
// ---------------------------------------------------------------------

@Composable
fun CancionItem(
    cancion: Cancion,
    isPlaying: Boolean,
    onPlayClick: () -> Unit,
    onMenuClick: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) } // Estado del DropdownMenu

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(if (isPlaying) 6.dp else 2.dp, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isPlaying) Color(0xFF1DB954) else Color(0xFF2A2A2A)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onPlayClick)
                .padding(vertical = 12.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // 🎵 Mini indicador de reproducción
            if (isPlaying) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Reproduciendo",
                    tint = Color.White,
                    modifier = Modifier
                        .size(24.dp)
                        .padding(end = 8.dp)
                )
            } else {
                Spacer(modifier = Modifier.width(32.dp)) // espacio para alinear títulos
            }

            // Título y artista
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    cancion.titulo,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (isPlaying) Color.White else Color(0xFFF0F0F0),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    cancion.artista,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isPlaying) Color(0xFFDDFFDD) else Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Menú de opciones estilo Spotify
            Box {
                IconButton(
                    onClick = { expanded = true },
                    modifier = Modifier
                        .size(36.dp)
                        .background(
                            color = if (isPlaying) Color(0xFF1DB954).copy(alpha = 0.2f) else Color(0xFF2A2A2A),
                            shape = CircleShape
                        )
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Opciones de Canción",
                        tint = if (isPlaying) Color.White else Color.Gray,
                        modifier = Modifier.size(24.dp)
                    )
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier
                        .background(Color(0xFF2A2A2A)) // Fondo oscuro plano
                        .width(180.dp)
                ){
                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color(0xFF1DB954), modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Reproducir", color = Color.White)
                            }
                        },
                        onClick = {
                            expanded = false
                            onPlayClick()
                        }
                    )

                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.PlaylistAdd, contentDescription = null, tint = Color(0xFF1DB954), modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Agregar a playlist", color = Color.White)
                            }
                        },
                        onClick = {
                            expanded = false
                            onMenuClick()
                        }
                    )

                }
            }

        }
    }
}


@Composable
fun ShimmerPlaceholder() {
    val shimmerColors = listOf(
        Color.LightGray.copy(alpha = 0.9f),
        Color.LightGray.copy(alpha = 0.4f),
        Color.LightGray.copy(alpha = 0.9f)
    )
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1200f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing)), label = "shimmer_anim"
    )
    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset.Zero,
        end = Offset(x = translateAnim, y = translateAnim)
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(70.dp)
            .background(brush, shape = RoundedCornerShape(12.dp))
    )
}
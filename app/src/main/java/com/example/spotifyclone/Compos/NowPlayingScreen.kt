package com.example.spotifyclone.Compos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.spotifyclone.R // Asegúrate de que tu R esté importado

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingScreen(onBack: () -> Unit, onCloseApp: () -> Unit) {
    val currentTitle by AudioPlayerManager.currentTitle.collectAsState()
    val isPlaying by AudioPlayerManager.isPlaying.collectAsState()
    // ✅ 1. ESCUCHAMOS LA URL DE LA IMAGEN ACTUAL
    val currentImageUrl by AudioPlayerManager.currentImageUrl.collectAsState()

    // Estados para la barra de progreso y tiempos
    val currentPosition by AudioPlayerManager.currentPosition.collectAsState()
    val totalDuration by AudioPlayerManager.totalDuration.collectAsState()

    val progress = if (totalDuration > 0) currentPosition.toFloat() / totalDuration.toFloat() else 0f

    val formattedCurrentTime = formatTime(currentPosition)
    val formattedTotalTime = formatTime(totalDuration)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reproduciendo ahora", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Volver", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        AudioPlayerManager.stop()
                        onCloseApp()
                    }) {
                        Icon(Icons.Default.Close, "Cerrar", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black)
            )
        },
        containerColor = Color.Black
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly // Distribuye mejor el espacio
        ) {
            // ✅ 2. CARÁTULA DEL ÁLBUM DINÁMICA
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(currentImageUrl.ifEmpty { R.drawable.default_album_art }) // Usa la URL, o un drawable si está vacía
                    .crossfade(true)
                    .build(),
                placeholder = painterResource(R.drawable.default_album_art),
                error = painterResource(R.drawable.default_album_art),
                contentDescription = "Carátula del álbum",
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f) // Mantiene la proporción cuadrada
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )

            // Título y Artista
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = currentTitle.split(" - ").firstOrNull() ?: "Sin canción", // Extrae el título
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = currentTitle.split(" - ").getOrNull(1) ?: "Artista Desconocido", // Extrae el artista
                    color = Color.LightGray,
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            // Slider de progreso y tiempos
            Column(modifier = Modifier.fillMaxWidth()) {
                Slider(
                    value = progress,
                    onValueChange = { newProgress ->
                        val newPosition = (newProgress * totalDuration).toLong()
                        AudioPlayerManager.seekTo(newPosition)
                    },
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = Color.White,
                        inactiveTrackColor = Color.Gray.copy(alpha = 0.5f)
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = formattedCurrentTime, color = Color.LightGray, fontSize = 12.sp)
                    Text(text = formattedTotalTime, color = Color.LightGray, fontSize = 12.sp)
                }
            }

            // Controles del reproductor
            PlayerControls(
                isPlaying = isPlaying,
                onPlayPause = { AudioPlayerManager.playPause() },
                onNext = { AudioPlayerManager.next() },
                onPrevious = { AudioPlayerManager.previous() },
                onShuffle = { AudioPlayerManager.toggleShuffle() },
                onRepeatModeChange = { AudioPlayerManager.cycleRepeatMode() },
                isShuffle = AudioPlayerManager.isShuffleActive.collectAsState().value,
                repeatMode = AudioPlayerManager.repeatMode.collectAsState().value
            )
        }
    }
}

// Función de ayuda para formatear el tiempo de milisegundos a MM:SS
private fun formatTime(millis: Long): String {
    val totalSeconds = millis / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%02d:%02d", minutes, seconds)
}
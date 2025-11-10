package com.example.spotifyclone.Compos

import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

data class PlaylistSong(
    val id: String = "",
    val titulo: String = "",
    val artista: String = "",
    val audioUrl: String = "",
    val imageUrl: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistScreen(
    uid: String?,
    playlistId: String,
    name: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()
    var canciones by remember { mutableStateOf<List<PlaylistSong>>(emptyList()) }
    var isPublic by remember { mutableStateOf(true) }
    var showDeleteDialog by remember { mutableStateOf<PlaylistSong?>(null) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val isMyPlaylist = uid == currentUserId

    // Carga de canciones y privacidad
    LaunchedEffect(uid, playlistId) {
        if (uid.isNullOrBlank()) return@LaunchedEffect

        db.collection("usuarios").document(uid)
            .collection("playlists").document(playlistId)
            .collection("canciones")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    canciones = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(PlaylistSong::class.java)?.copy(id = doc.id)
                    }
                }
            }

        db.collection("usuarios").document(uid)
            .collection("playlists").document(playlistId)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null && snapshot.exists()) {
                    isPublic = snapshot.getBoolean("isPublic") ?: true
                }
            }
    }

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF121212), Color(0xFF000000))
    )
    val alphaAnim by animateFloatAsState(
        targetValue = if (canciones.isEmpty()) 0.7f else 1f,
        animationSpec = tween(durationMillis = 1000)
    )

    val playSong = { selectedIndex: Int ->
        if (selectedIndex in canciones.indices && canciones[selectedIndex].audioUrl.isNotBlank()) {
            val urls = canciones.map { it.audioUrl }
            val songTitles = canciones.map { it.titulo }
            val artistNames = canciones.map { it.artista }
            val imageUrls = canciones.map { it.imageUrl }

            AudioPlayerManager.setPlaylist(
                context = context,
                urls = urls,
                songTitles = songTitles,
                artistNames = artistNames,
                imageUrls = imageUrls,
                startIndex = selectedIndex,
                playlistId = playlistId
            )
        } else {
            Toast.makeText(context, "Error: Canción sin URL de audio.", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            Surface(shadowElevation = 8.dp, color = Color.Transparent) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(Color(0xFF1DB954), Color(0xFF121212))))
                        .padding(vertical = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Atrás", tint = Color.White)
                        }
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(name, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Text("Tu lista personalizada", color = Color.LightGray, fontSize = 14.sp)
                        }
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.Transparent
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(brush = backgroundBrush)
                .padding(16.dp)
                .alpha(alphaAnim)
        ) {
            // PRIVACIDAD
            if (isMyPlaylist) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(vertical = 8.dp)
                        .fillMaxWidth()
                ) {
                    Text("Privacidad:", color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(8.dp))
                    Switch(
                        checked = isPublic,
                        onCheckedChange = { checked ->
                            isPublic = checked
                            db.collection("usuarios").document(uid!!)
                                .collection("playlists").document(playlistId)
                                .update("isPublic", checked)
                                .addOnSuccessListener {
                                    Toast.makeText(
                                        context,
                                        if (checked) "Playlist pública" else "Playlist privada",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFF1DB954),
                            uncheckedThumbColor = Color.Gray
                        )
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            if (canciones.isEmpty()) {
                Text("No hay canciones en esta playlist", color = Color.Gray)
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(canciones.withIndex().toList()) { (index, cancion) ->
                        var expanded by remember { mutableStateOf(false) }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { playSong(index) },
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF181818)),
                            elevation = CardDefaults.cardElevation(4.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                                    Text(cancion.titulo, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                                    Text(cancion.artista, color = Color(0xFFB3B3B3), fontSize = 14.sp)
                                }

                                Box {
                                    IconButton(onClick = { expanded = true }) {
                                        Icon(Icons.Default.MoreVert, contentDescription = "Opciones", tint = Color.White)
                                    }
                                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                        DropdownMenuItem(
                                            text = { Text("Reproducir") },
                                            onClick = { expanded = false; playSong(index) }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Eliminar canción") },
                                            onClick = { expanded = false; showDeleteDialog = cancion }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteDialog != null) {
        val cancion = showDeleteDialog!!
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            confirmButton = {
                TextButton(onClick = {
                    if (!uid.isNullOrBlank()) {
                        db.collection("usuarios").document(uid)
                            .collection("playlists").document(playlistId)
                            .collection("canciones").document(cancion.id).delete()
                    }
                    showDeleteDialog = null
                    scope.launch { snackbarHostState.showSnackbar("Canción eliminada correctamente") }
                }) { Text("Eliminar", color = Color.Red) }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = null }) { Text("Cancelar", color = Color.White) } },
            title = { Text("Eliminar canción", color = Color.White) },
            text = { Text("¿Deseas eliminar \"${cancion.titulo}\" de la playlist?", color = Color.LightGray) },
            containerColor = Color(0xFF1E1E1E),
            shape = RoundedCornerShape(12.dp)
        )
    }
}


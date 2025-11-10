package com.example.spotifyclone.Compos

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.spotifyclone.viewmodels.UserViewModel
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    onBack: () -> Unit,
    // La firma cambia para aceptar el ID del dueño
    onOpenPlaylist: (playlistId: String, ownerId: String, name: String) -> Unit,
    viewModel: UserViewModel = viewModel()
) {
    val ctx = LocalContext.current
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    // Observamos la nueva lista combinada del ViewModel
    val libraryPlaylists by viewModel.libreriaPlaylists.collectAsState()

    var showDialog by remember { mutableStateOf(false) }
    var newPlaylistName by remember { mutableStateOf("") }

    // Nos aseguramos de que la librería esté cargada al abrir la pantalla
    LaunchedEffect(currentUserId) {
        if (currentUserId.isNotEmpty()) {
            viewModel.cargarLibreria(currentUserId)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tu Biblioteca", color = Color.White) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Atrás", tint = Color.White) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF121212))
            )
        },
        containerColor = Color(0xFF121212),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialog = true },
                containerColor = Color(0xFF1DB954)
            ) {
                Icon(Icons.Default.Add, "Nueva Playlist", tint = Color.White)
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            if (libraryPlaylists.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Tu biblioteca está vacía. ¡Crea o sigue una playlist!", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(libraryPlaylists) { playlistData ->
                        val isOwner = playlistData["isOwner"] as? Boolean ?: false
                        // El ID de la playlist cambia dependiendo de la bandera
                        val playlistId = (if (isOwner) playlistData["id"] else playlistData["playlistId"]) as? String ?: ""
                        val playlistName = playlistData["name"] as? String ?: "Sin nombre"
                        // El dueño también cambia dependiendo de la bandera
                        val ownerId = (if (isOwner) currentUserId else playlistData["ownerId"]) as? String ?: ""

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenPlaylist(playlistId, ownerId, playlistName) }
                                .shadow(4.dp, RoundedCornerShape(12.dp)),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Icono diferente para playlists propias y seguidas
                                Icon(
                                    imageVector = if (isOwner) Icons.Default.QueueMusic else Icons.Default.Person,
                                    contentDescription = if (isOwner) "Mi Playlist" else "Playlist seguida",
                                    tint = Color.LightGray,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(Modifier.width(16.dp))
                                Text(
                                    text = playlistName,
                                    style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.SemiBold)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialogo para crear playlist (ahora llama al ViewModel)
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Nueva Playlist", color = Color.White) },
            text = {
                // ✅ CÓDIGO DEL TEXTFIELD AÑADIDO
                OutlinedTextField(
                    value = newPlaylistName,
                    onValueChange = { newPlaylistName = it },
                    label = { Text("Nombre de la playlist") },
                    textStyle = LocalTextStyle.current.copy(color = Color.White),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF1DB954),
                        unfocusedBorderColor = Color.DarkGray,
                        cursorColor = Color(0xFF1DB954),
                        focusedLabelColor = Color(0xFF1DB954),
                        unfocusedLabelColor = Color.Gray,
                        selectionColors = TextSelectionColors(
                            handleColor = Color(0xFF1DB954),
                            backgroundColor = Color(0xFF1DB954).copy(alpha = 0.3f)
                        )
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newPlaylistName.isNotBlank() && currentUserId.isNotEmpty()) {
                        viewModel.crearNuevaPlaylist(currentUserId, newPlaylistName)
                        Toast.makeText(ctx, "Playlist creada", Toast.LENGTH_SHORT).show()
                        newPlaylistName = ""
                        showDialog = false
                    }
                }) {
                    Text("Crear", color = Color(0xFF1DB954))
                }
            },
            dismissButton = {
                TextButton(onClick = { newPlaylistName = ""; showDialog = false }) {
                    Text("Cancelar", color = Color.Gray)
                }
            },
            containerColor = Color(0xFF1E1E1E)
        )
    }
}
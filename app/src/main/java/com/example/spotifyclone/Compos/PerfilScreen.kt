package com.example.spotifyclone.Compos

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.provider.MediaStore
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.spotifyclone.viewmodels.UserViewModel
import com.google.firebase.auth.FirebaseAuth
import java.io.ByteArrayOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(
    profileUserId: String? = null,
    onBack: () -> Unit,
    onBuscarUsuarios: () -> Unit,
    onVerSeguidores: (List<String>) -> Unit,
    onVerSiguiendo: (List<String>) -> Unit,
    onAbrirPlaylist: (playlistId: String, playlistNombre: String, ownerId: String) -> Unit,
    onEditarUsuario: () -> Unit,
    viewModel: UserViewModel = viewModel()
) {
    val ctx = LocalContext.current
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val isMyProfile = profileUserId == null || profileUserId == currentUserId

    // Función para reducir y comprimir imagen
    fun Bitmap.resizeAndCompress(maxWidth: Int = 500, maxHeight: Int = 500, quality: Int = 80): Bitmap {
        val ratio = minOf(maxWidth.toFloat() / width, maxHeight.toFloat() / height)
        val newWidth = (width * ratio).toInt()
        val newHeight = (height * ratio).toInt()
        return Bitmap.createScaledBitmap(this, newWidth, newHeight, true)
    }

    // Lanzador para elegir imagen de perfil
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val data = result.data?.data
        if (data != null) {
            val inputStream = ctx.contentResolver.openInputStream(data)
            val originalBytes = inputStream?.readBytes()
            if (originalBytes != null) {
                val bitmap = BitmapFactory.decodeByteArray(originalBytes, 0, originalBytes.size)
                val compressedBitmap = bitmap.resizeAndCompress() // Reducimos y comprimimos
                val outputStream = ByteArrayOutputStream()
                compressedBitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
                val finalBytes = outputStream.toByteArray()
                val base64 = Base64.encodeToString(finalBytes, Base64.DEFAULT)
                viewModel.cambiarFotoPerfil(currentUserId, base64)
            }
        }
    }

    // Estados del ViewModel
    val usuarioToShow by (if (isMyProfile) viewModel.usuarioActual else viewModel.usuarioSeleccionado).collectAsState()
    val playlistsToShow by (if (isMyProfile) viewModel.playlistsUsuarioActual else viewModel.playlistsSeleccionado).collectAsState()
    val isLoading by viewModel.cargando.collectAsState()
    val miUsuario by viewModel.usuarioActual.collectAsState()
    val followedPlaylistIds by viewModel.playlistsSeguidasIds.collectAsState()

    // Carga datos al iniciar
    LaunchedEffect(profileUserId) {
        val idToLoad = if (isMyProfile) currentUserId else profileUserId
        if (idToLoad?.isNotBlank() == true) {
            if (isMyProfile) viewModel.cargarUsuarioActual(idToLoad)
            else viewModel.cargarPerfilDeUsuario(idToLoad)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isMyProfile) "Mi Perfil" else "Perfil de Usuario", color = Color.White) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Volver", tint = Color.White) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1DB954))
            )
        },
        containerColor = Color.Black
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            if (isLoading && usuarioToShow == null) {
                CircularProgressIndicator(color = Color(0xFF1DB954))
            } else if (usuarioToShow != null) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 24.dp)
                ) {
                    // --- SECCIÓN PERFIL ---
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp, start = 24.dp, end = 24.dp)
                            .shadow(8.dp, RoundedCornerShape(16.dp))
                            .background(
                                Brush.verticalGradient(listOf(Color(0xFF121212), Color(0xFF1A1A1A))),
                                RoundedCornerShape(16.dp)
                            )
                            .padding(24.dp)
                    ) {
                        // Imagen de perfil Base64 con opción de cambiar
                        Box(
                            contentAlignment = Alignment.BottomEnd,
                            modifier = Modifier.size(100.dp)
                        ) {
                            val painter = rememberAsyncImagePainter(
                                model = usuarioToShow?.fotoPerfil?.let { base64 ->
                                    try {
                                        val bytes = Base64.decode(base64, Base64.DEFAULT)
                                        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                                    } catch (e: Exception) { null }
                                }
                            )
                            Image(
                                painter = painter,
                                contentDescription = "Foto perfil",
                                modifier = Modifier
                                    .size(100.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        if (isMyProfile) {
                                            launcher.launch(Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI))
                                        }
                                    }
                            )
                            if (isMyProfile) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Cambiar foto",
                                    tint = Color.White,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .background(Color(0xFF1DB954), CircleShape)
                                        .padding(2.dp)
                                        .clickable {
                                            launcher.launch(Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI))
                                        }
                                )
                            }
                        }

                        Text(
                            text = "${usuarioToShow?.nombre} ${usuarioToShow?.apellido}".trim(),
                            style = MaterialTheme.typography.titleLarge.copy(color = Color.White)
                        )
                        Text(
                            text = usuarioToShow?.email ?: "",
                            style = MaterialTheme.typography.bodyMedium.copy(color = Color.LightGray)
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(
                                Modifier.clickable { onVerSeguidores(usuarioToShow?.seguidores ?: emptyList()) },
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "${usuarioToShow?.seguidores?.size ?: 0}",
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text("Seguidores", color = Color.Gray)
                            }
                            Column(
                                Modifier.clickable { onVerSiguiendo(usuarioToShow?.siguiendo ?: emptyList()) },
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "${usuarioToShow?.siguiendo?.size ?: 0}",
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text("Siguiendo", color = Color.Gray)
                            }
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    // --- SECCIÓN PLAYLISTS ---
                    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
                        Text(
                            "Playlists",
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        val playlistsVisibles = if (isMyProfile) playlistsToShow
                        else playlistsToShow.filter { it["isPublic"] as? Boolean ?: true }

                        if (playlistsVisibles.isEmpty()) {
                            Text("No hay playlists disponibles.", color = Color.Gray, modifier = Modifier.align(Alignment.CenterHorizontally))
                        } else {
                            playlistsVisibles.forEach { playlist ->
                                val playlistId = playlist["id"] as? String ?: ""
                                val playlistNombre = playlist["name"] as? String ?: "Sin nombre"
                                val isPublic = playlist["isPublic"] as? Boolean ?: true
                                val isFollowed = followedPlaylistIds.contains(playlistId)

                                Card(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp)
                                        .clickable { onAbrirPlaylist(playlistId, playlistNombre, usuarioToShow?.id ?: "") },
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF282828))
                                ) {
                                    Row(
                                        Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.LibraryMusic, "Playlist", tint = Color(0xFF1DB954), modifier = Modifier.size(28.dp))
                                        Spacer(Modifier.width(16.dp))
                                        Text(
                                            playlistNombre,
                                            color = Color.White,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f)
                                        )

                                        if (isMyProfile) {
                                            var checked by remember { mutableStateOf(isPublic) }
                                            Switch(
                                                checked = checked,
                                                onCheckedChange = { newValue ->
                                                    checked = newValue
                                                    viewModel.cambiarPrivacidadPlaylist(currentUserId, playlistId, newValue)
                                                },
                                                colors = SwitchDefaults.colors(
                                                    checkedThumbColor = Color(0xFF1DB954),
                                                    uncheckedThumbColor = Color.Gray
                                                )
                                            )
                                        } else {
                                            IconButton(
                                                enabled = !isFollowed,
                                                onClick = {
                                                    viewModel.seguirPlaylistDeUsuario(
                                                        currentUserId,
                                                        profileUserId!!,
                                                        playlistId,
                                                        playlistNombre
                                                    )
                                                    Toast.makeText(ctx, "Playlist guardada", Toast.LENGTH_SHORT).show()
                                                }
                                            ) {
                                                Icon(
                                                    if (isFollowed) Icons.Default.Check else Icons.Default.Add,
                                                    "Seguir playlist",
                                                    tint = if (isFollowed) Color(0xFF1DB954) else Color.White
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(32.dp))

                    // --- BOTÓN DE ACCIÓN ---
                    if (isMyProfile) {
                        Button(
                            onClick = onBuscarUsuarios,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 56.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954))
                        ) {
                            Icon(Icons.Default.PersonSearch, "Buscar")
                            Spacer(Modifier.width(8.dp))
                            Text("Buscar otros usuarios")
                        }



                    } else {
                        val yoSigoAesteUsuario = miUsuario?.siguiendo?.contains(profileUserId) == true
                        Button(
                            onClick = {
                                if (yoSigoAesteUsuario) viewModel.dejarDeSeguirUsuario(currentUserId, profileUserId!!)
                                else viewModel.seguirUsuario(currentUserId, profileUserId!!)
                            },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 56.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = if (yoSigoAesteUsuario) Color.Gray else Color(0xFF1DB954))
                        ) {
                            Text(if (yoSigoAesteUsuario) "Dejar de seguir" else "Seguir")
                        }
                    }
                    Button(
                        onClick = onEditarUsuario,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954))
                    ) {
                        Icon(Icons.Default.Edit, "Editar usuario")
                        Spacer(Modifier.width(8.dp))
                        Text("Editar usuario")
                    }
                }
            }
        }
    }
}

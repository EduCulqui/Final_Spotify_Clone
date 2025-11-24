package com.example.spotifyclone.Compos

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.spotifyclone.entities.Usuario
import com.example.spotifyclone.viewmodels.UserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuscarUsuariosScreen(
    miId: String,
    onBack: () -> Unit,
    onUsuarioClick: (String) -> Unit,
    onEditarPerfil: () -> Unit,
    viewModel: UserViewModel = viewModel()
) {
    var query by remember { mutableStateOf("") }

    val usuarios by viewModel.usuarios.collectAsState()
    val miUsuario by viewModel.usuarioActual.collectAsState()
    val isLoading by viewModel.cargando.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.cargarUsuarios(miId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Buscar Usuarios", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Atrás", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1DB954))
            )
        },
        containerColor = Color.Black
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = {
                    query = it
                    viewModel.buscarUsuarios(it)
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Buscar por nombre, apellido o email") },
                singleLine = true,
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = {
                            query = ""
                            viewModel.cargarUsuarios(miId)
                        }) {
                            Icon(Icons.Default.Clear, "Limpiar")
                        }
                    }
                },
                colors = TextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = Color(0xFF1DB954),
                    focusedIndicatorColor = Color(0xFF1DB954),
                    unfocusedIndicatorColor = Color.Gray,
                    focusedContainerColor = Color.DarkGray.copy(alpha = 0.5f),
                    unfocusedContainerColor = Color.DarkGray.copy(alpha = 0.5f)
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF1DB954))
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(usuarios.filter { it.id != miId }) { usuario ->
                        val siguiendo = miUsuario?.siguiendo?.contains(usuario.id) == true
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onUsuarioClick(usuario.id ?: "") },
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF282828))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // --- Imagen de perfil Base64 ---
                                Image(
                                    painter = rememberAsyncImagePainter(
                                        model = usuario.fotoPerfil?.let { base64 ->
                                            try {
                                                val bytes = android.util.Base64.decode(base64, android.util.Base64.DEFAULT)
                                                android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                                            } catch (e: Exception) {
                                                null
                                            }
                                        }
                                    ),
                                    contentDescription = "Foto de perfil",
                                    modifier = Modifier.size(50.dp)
                                )

                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        "${usuario.nombre} ${usuario.apellido}".trim(),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        usuario.email ?: "Email no disponible",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.LightGray
                                    )
                                }

                                Button(
                                    onClick = {
                                        if (siguiendo) {
                                            viewModel.dejarDeSeguirUsuario(miId, usuario.id!!)
                                        } else {
                                            viewModel.seguirUsuario(miId, usuario.id!!)
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (siguiendo) Color.Gray else Color(0xFF1DB954)
                                    )
                                ) {
                                    Text(if (siguiendo) "Siguiendo" else "Seguir")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

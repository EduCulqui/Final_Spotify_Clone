package com.example.spotifyclone.Compos

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.spotifyclone.entities.Usuario // Asegúrate de que este import sea correcto
import com.example.spotifyclone.viewmodels.UserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaUsuariosScreen(
    userIds: List<String>,
    titulo: String,
    onBack: () -> Unit,
    onUsuarioClick: (String) -> Unit, // Para navegar al perfil del usuario
    viewModel: UserViewModel = viewModel()
) {
    var userList by remember { mutableStateOf<List<Usuario>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    // Cuando la pantalla recibe la lista de IDs, le pide al ViewModel que busque los datos
    LaunchedEffect(userIds) {
        isLoading = true
        userList = viewModel.obtenerUsuariosPorIds(userIds)
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(titulo, color = Color.White) },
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
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = Color(0xFF1DB954))
            } else if (userList.isEmpty()) {
                Text(
                    "No hay usuarios para mostrar.",
                    color = Color.Gray,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(userList) { usuario ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onUsuarioClick(usuario.id ?: "") }, // Al hacer clic, navega al perfil
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF282828))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = rememberAsyncImagePainter(model = usuario.fotoPerfil ?: ""),
                                    contentDescription = "Foto de perfil",
                                    modifier = Modifier.size(50.dp)
                                )
                                Spacer(Modifier.width(16.dp))
                                Column {
                                    Text(
                                        "${usuario.nombre} ${usuario.apellido}".trim(),
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        usuario.email ?: "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.LightGray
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
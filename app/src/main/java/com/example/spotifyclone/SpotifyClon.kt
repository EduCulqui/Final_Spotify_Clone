package com.example.spotifyclone

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.spotifyclone.Compos.*
import com.example.spotifyclone.repository.UserRepository
import com.example.spotifyclone.viewmodels.AlbumViewModel
import com.example.spotifyclone.viewmodels.UserViewModel
import com.example.spotifyclone.viewmodels.UserViewModelFactory
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
class SpotifyClon : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val auth = FirebaseAuth.getInstance()
        val isLoggedIn = auth.currentUser != null
        setContent {
            MaterialTheme {
                SpotifyCloneApp(isLoggedIn)
            }
        }
    }
}

private enum class Screen {
    Login, Register, Home, Album, Buscar, Config, Perfil, Biblioteca,
    Playlist, BuscarUsuarios, ListaSeguidores, ListaSiguiendo,
    NowPlaying, EditarUsuario
}

@Composable
private fun SpotifyCloneApp(isLoggedIn: Boolean) {
    val context = LocalContext.current

    // Inicializar reproductor
    LaunchedEffect(Unit) { AudioPlayerManager.initPlayer(context) }
    DisposableEffect(Unit) { onDispose { AudioPlayerManager.release() } }

    var current by rememberSaveable {
        mutableStateOf(if (isLoggedIn) Screen.Home else Screen.Login)
    }

    // Estados
    var selectedAlbumId by rememberSaveable { mutableStateOf("") }
    var selectedAlbumName by rememberSaveable { mutableStateOf("") }
    val selectedPlaylistId = remember { mutableStateOf("") }
    val selectedPlaylistName = remember { mutableStateOf("") }
    val selectedPlaylistOwnerId = remember { mutableStateOf("") }
    var playlistOrigin by rememberSaveable { mutableStateOf(Screen.Home) }
    var selectedProfileUserId by rememberSaveable { mutableStateOf<String?>(null) }
    var profileOrigin by rememberSaveable { mutableStateOf(Screen.Home) }
    var mainScreenOrigin by rememberSaveable { mutableStateOf(Screen.Home) }
    var userIdsForListScreen by remember { mutableStateOf<List<String>>(emptyList()) }

    // ViewModels
    val albumVm: AlbumViewModel = viewModel()
    val userViewModel: UserViewModel = viewModel(factory = UserViewModelFactory(UserRepository()))

    // MiniPlayer
    val currentTitle by AudioPlayerManager.currentTitle.collectAsState()
    val currentArtist by AudioPlayerManager.currentArtistName.collectAsState()
    val currentImage by AudioPlayerManager.currentImageUrl.collectAsState()
    val isPlaying by AudioPlayerManager.isPlaying.collectAsState()

    // Cargar datos iniciales
    LaunchedEffect(Unit) {
        FirebaseAuth.getInstance().currentUser?.uid?.let {
            userViewModel.cargarUsuarioActual(it)
        }
        albumVm.seedData()
    }

    Scaffold(
        bottomBar = {
            if (current != Screen.NowPlaying) {
                Column {
                    MiniPlayer(
                        songImage = currentImage,
                        songTitle = currentTitle,
                        songArtist = currentArtist,
                        isPlaying = isPlaying,
                        onPlayPause = { AudioPlayerManager.playPause() },
                        onPlayerClick = { current = Screen.NowPlaying }
                    )
                    BottomNavigationBar(current = current, onNavigate = { pantalla ->
                        current = pantalla
                    })

                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {

            when (current) {

                Screen.Login ->
                    LoginScreen(
                        onLogin = { current = Screen.Home },
                        onGoRegister = { current = Screen.Register }
                    )

                Screen.Register ->
                    RegisterScreen(
                        onRegistered = { current = Screen.Login },
                        onLogin = { current = Screen.Login }
                    )

                Screen.Home ->
                    HomeScreen(
                        onAlbumClick = { id, name ->
                            selectedAlbumId = id
                            selectedAlbumName = name
                            current = Screen.Album
                        },
                        onConfigClick = { current = Screen.Config },
                        onPerfilClick = {
                            selectedProfileUserId = null
                            mainScreenOrigin = Screen.Home
                            profileOrigin = Screen.Home
                            current = Screen.Perfil
                        }
                    )

                Screen.Album ->
                    AlbumScreen(
                        albumId = selectedAlbumId,
                        albumName = selectedAlbumName,
                        onBack = { current = Screen.Home }
                    )

                Screen.Buscar ->
                    BuscarScreen(onBack = { current = Screen.Home })

                Screen.Config ->
                    ConfigScreen(
                        onBack = { current = Screen.Home },
                        onLogout = { current = Screen.Login },
                        onGoPerfil = {
                            selectedProfileUserId = null
                            mainScreenOrigin = Screen.Config
                            profileOrigin = Screen.Config
                            current = Screen.Perfil
                        }
                    )

                Screen.Perfil ->
                    PerfilScreen(
                        profileUserId = selectedProfileUserId,
                        onBack = {
                            selectedProfileUserId = null
                            current = profileOrigin
                        },
                        onBuscarUsuarios = { current = Screen.BuscarUsuarios },
                        onVerSeguidores = { userIds ->
                            userIdsForListScreen = userIds
                            current = Screen.ListaSeguidores
                        },
                        onVerSiguiendo = { userIds ->
                            userIdsForListScreen = userIds
                            current = Screen.ListaSiguiendo
                        },
                        onAbrirPlaylist = { playlistId, nombre, ownerId ->
                            selectedPlaylistId.value = playlistId
                            selectedPlaylistName.value = nombre
                            selectedPlaylistOwnerId.value = ownerId
                            playlistOrigin = Screen.Perfil
                            current = Screen.Playlist
                        },
                        onEditarUsuario = {
                            current = Screen.EditarUsuario
                        }
                    )

                Screen.Biblioteca ->
                    LibraryScreen(
                        onBack = { current = Screen.Home },
                        onOpenPlaylist = { playlistId, ownerId, name ->
                            selectedPlaylistId.value = playlistId
                            selectedPlaylistOwnerId.value = ownerId
                            selectedPlaylistName.value = name
                            playlistOrigin = Screen.Biblioteca
                            current = Screen.Playlist
                        }
                    )

                Screen.BuscarUsuarios ->
                    BuscarUsuariosScreen(
                        miId = FirebaseAuth.getInstance().currentUser?.uid ?: "",
                        onBack = {
                            selectedProfileUserId = null
                            profileOrigin = mainScreenOrigin
                            current = Screen.Perfil
                        },
                        onUsuarioClick = { userId ->
                            selectedProfileUserId = userId
                            profileOrigin = Screen.BuscarUsuarios
                            current = Screen.Perfil
                        },
                        onEditarPerfil = {
                            current = Screen.EditarUsuario
                        }
                    )

                Screen.Playlist ->
                    PlaylistScreen(
                        uid = selectedPlaylistOwnerId.value.ifEmpty {
                            FirebaseAuth.getInstance().currentUser?.uid ?: ""
                        },
                        playlistId = selectedPlaylistId.value,
                        name = selectedPlaylistName.value,
                        onBack = { current = playlistOrigin }
                    )

                Screen.ListaSeguidores, Screen.ListaSiguiendo ->
                    ListaUsuariosScreen(
                        userIds = userIdsForListScreen,
                        titulo = if (current == Screen.ListaSeguidores) "Seguidores" else "Siguiendo",
                        onBack = {
                            profileOrigin = mainScreenOrigin
                            current = Screen.Perfil
                        },
                        onUsuarioClick = { userId ->
                            selectedProfileUserId = userId
                            profileOrigin = current
                            current = Screen.Perfil
                        }
                    )

                Screen.NowPlaying ->
                    NowPlayingScreen(
                        onBack = { current = playlistOrigin },
                        onCloseApp = {
                            AudioPlayerManager.stop()
                            current = Screen.Home
                        }
                    )

                Screen.EditarUsuario ->
                    EditarUsuarioScreen(
                        userViewModel = userViewModel,
                        onBack = { current = Screen.Perfil },
                        onEditarUsuario = {
                            current = Screen.Perfil
                        }
                    )

                else -> Text("Pantalla no implementada")
            }
        }
    }
}

@Composable
private fun BottomNavigationBar(current: Screen, onNavigate: (Screen) -> Unit) {
    NavigationBar(containerColor = Color.Black) {
        NavigationBarItem(
            selected = current == Screen.Home,
            onClick = { onNavigate(Screen.Home) },
            icon = { Icon(Icons.Default.Home, "Inicio") },
            label = { Text("Inicio") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color.White,
                unselectedIconColor = Color.Gray,
                selectedTextColor = Color.White,
                unselectedTextColor = Color.Gray,
                indicatorColor = Color.DarkGray
            )
        )
        NavigationBarItem(
            selected = current == Screen.Buscar,
            onClick = { onNavigate(Screen.Buscar) },
            icon = { Icon(Icons.Default.Search, "Buscar") },
            label = { Text("Buscar") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color.White,
                unselectedIconColor = Color.Gray,
                selectedTextColor = Color.White,
                unselectedTextColor = Color.Gray,
                indicatorColor = Color.DarkGray
            )
        )
        NavigationBarItem(
            selected = current == Screen.Biblioteca,
            onClick = { onNavigate(Screen.Biblioteca) },
            icon = { Icon(Icons.Filled.LibraryMusic, "Biblioteca") },
            label = { Text("Biblioteca") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color.White,
                unselectedIconColor = Color.Gray,
                selectedTextColor = Color.White,
                unselectedTextColor = Color.Gray,
                indicatorColor = Color.DarkGray
            )
        )
    }
}

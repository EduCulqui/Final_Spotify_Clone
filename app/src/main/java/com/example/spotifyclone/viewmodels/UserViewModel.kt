package com.example.spotifyclone.viewmodels

import android.graphics.Bitmap
import android.util.Base64
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spotifyclone.entities.Usuario
import com.example.spotifyclone.repository.UserRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.io.ByteArrayOutputStream

class UserViewModel(private val repository: UserRepository) : ViewModel() {

    // --- Estados para el usuario ACTUAL ---
    private val _usuarioActual = MutableStateFlow<Usuario?>(null)
    val usuarioActual: StateFlow<Usuario?> = _usuarioActual.asStateFlow()

    private val _playlistsUsuarioActual = MutableStateFlow<List<Map<String, Any>>>(emptyList())
    val playlistsUsuarioActual: StateFlow<List<Map<String, Any>>> = _playlistsUsuarioActual.asStateFlow()

    private val _playlistsSeguidasIds = MutableStateFlow<Set<String>>(emptySet())
    val playlistsSeguidasIds: StateFlow<Set<String>> = _playlistsSeguidasIds.asStateFlow()

    private val _libreriaPlaylists = MutableStateFlow<List<Map<String, Any>>>(emptyList())
    val libreriaPlaylists: StateFlow<List<Map<String, Any>>> = _libreriaPlaylists.asStateFlow()

    private val _usuarioSeleccionado = MutableStateFlow<Usuario?>(null)
    val usuarioSeleccionado: StateFlow<Usuario?> = _usuarioSeleccionado.asStateFlow()

    private val _playlistsSeleccionado = MutableStateFlow<List<Map<String, Any>>>(emptyList())
    val playlistsSeleccionado: StateFlow<List<Map<String, Any>>> = _playlistsSeleccionado.asStateFlow()

    private val _usuarios = MutableStateFlow<List<Usuario>>(emptyList())
    val usuarios: StateFlow<List<Usuario>> = _usuarios.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()


    fun cargarUsuarioActual(id: String) {
        viewModelScope.launch {
            _cargando.value = true
            try {
                val userDeferred = launch { _usuarioActual.value = repository.obtenerUsuarioPorId(id) }
                val playlistsDeferred = launch { _playlistsUsuarioActual.value = repository.obtenerPlaylistsDeUsuario(id) }
                val seguidasIdsDeferred = launch { _playlistsSeguidasIds.value = repository.obtenerPlaylistsSeguidasIds(id) }

                userDeferred.join()
                playlistsDeferred.join()
                seguidasIdsDeferred.join()

                cargarLibreria(id)
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _cargando.value = false
            }
        }
    }

    fun cargarLibreria(userId: String) {
        viewModelScope.launch {
            try {
                val misPlaylists = repository.obtenerPlaylistsDeUsuario(userId).map { it + ("isOwner" to true) }
                val playlistsSeguidas = repository.obtenerPlaylistsSeguidas(userId).map { it + ("isOwner" to false) }
                _libreriaPlaylists.value = (misPlaylists + playlistsSeguidas).sortedBy { it["name"] as? String }
            } catch (e: Exception) {
                _error.value = "Error al cargar la biblioteca: ${e.message}"
            }
        }
    }

    fun cargarPerfilDeUsuario(id: String) {
        viewModelScope.launch {
            _cargando.value = true
            try {
                _usuarioSeleccionado.value = repository.obtenerUsuarioPorId(id)
                _playlistsSeleccionado.value = repository.obtenerPlaylistsDeUsuario(id)
            } catch (e: Exception) { _error.value = e.message }
            finally { _cargando.value = false }
        }
    }

    fun seguirPlaylistDeUsuario(currentUserId: String, ownerId: String, playlistId: String, playlistName: String) {
        viewModelScope.launch {
            try {
                repository.seguirPlaylist(currentUserId, ownerId, playlistId, playlistName)
                _playlistsSeguidasIds.value = _playlistsSeguidasIds.value + playlistId
                cargarLibreria(currentUserId)
            } catch (e: Exception) { _error.value = e.message }
        }
    }

    fun crearNuevaPlaylist(userId: String, playlistName: String) {
        viewModelScope.launch {
            try {
                val db = FirebaseFirestore.getInstance()
                val playlistData = mapOf("name" to playlistName)
                db.collection("usuarios").document(userId)
                    .collection("playlists").add(playlistData).await()
                cargarLibreria(userId)
            } catch(e: Exception) {
                _error.value = "No se pudo crear la playlist: ${e.message}"
            }
        }
    }

    fun seguirUsuario(idActual: String, idOtro: String) {
        viewModelScope.launch {
            try {
                repository.seguirUsuario(idActual, idOtro)
                cargarUsuarioActual(idActual)
                cargarPerfilDeUsuario(idOtro)
            } catch (e: Exception) { _error.value = e.message }
        }
    }

    fun dejarDeSeguirUsuario(idActual: String, idOtro: String) {
        viewModelScope.launch {
            try {
                repository.dejarDeSeguirUsuario(idActual, idOtro)
                cargarUsuarioActual(idActual)
                cargarPerfilDeUsuario(idOtro)
            } catch (e: Exception) { _error.value = e.message }
        }
    }

    fun cargarUsuarios(idActual: String?) {
        viewModelScope.launch {
            _cargando.value = true
            try {
                val lista = repository.obtenerTodosLosUsuarios()
                _usuarios.value = if (idActual != null) lista.filter { it.id != idActual } else lista
            } catch (e: Exception) {
                _error.value = e.message
            } finally { _cargando.value = false }
        }
    }

    fun buscarUsuarios(query: String) {
        viewModelScope.launch {
            if (query.isBlank()) {
                cargarUsuarios(usuarioActual.value?.id)
                return@launch
            }
            _cargando.value = true
            try {
                val todos = repository.obtenerTodosLosUsuarios()
                _usuarios.value = todos.filter { usuario ->
                    listOfNotNull(usuario.nombre, usuario.apellido, usuario.email)
                        .any { campo -> campo.contains(query, ignoreCase = true) }
                }
            } catch (e: Exception) {
                _error.value = e.message
            } finally { _cargando.value = false }
        }
    }

    suspend fun obtenerUsuariosPorIds(listaIds: List<String>): List<Usuario> {
        if (listaIds.isEmpty()) return emptyList()
        return try {
            repository.obtenerUsuariosPorIds(listaIds)
        } catch (e: Exception) {
            _error.value = e.message
            emptyList()
        }
    }

    // ✅ NUEVA FUNCIÓN: Cambiar foto de perfil (Base64)
    fun cambiarFotoPerfil(userId: String, fotoBase64: String) {
        viewModelScope.launch {
            try {
                val db = FirebaseFirestore.getInstance()
                db.collection("usuarios").document(userId)
                    .update("fotoPerfil", fotoBase64).await()

                // Actualizamos el estado local
                val actual = _usuarioActual.value
                if (actual != null && actual.id == userId) {
                    _usuarioActual.value = actual.copy(fotoPerfil = fotoBase64)
                }

                val seleccionado = _usuarioSeleccionado.value
                if (seleccionado != null && seleccionado.id == userId) {
                    _usuarioSeleccionado.value = seleccionado.copy(fotoPerfil = fotoBase64)
                }
            } catch (e: Exception) {
                _error.value = "No se pudo actualizar la foto: ${e.message}"
            }
        }
    }

    // ✅ NUEVA FUNCIÓN: Cambiar privacidad de playlist
    fun cambiarPrivacidadPlaylist(userId: String, playlistId: String, isPublic: Boolean) {
        viewModelScope.launch {
            try {
                val db = FirebaseFirestore.getInstance()
                db.collection("usuarios").document(userId)
                    .collection("playlists").document(playlistId)
                    .update("isPublic", isPublic).await()

                // Actualizamos la lista local
                _playlistsUsuarioActual.value = _playlistsUsuarioActual.value.map {
                    if (it["id"] == playlistId) it + ("isPublic" to isPublic) else it
                }
                cargarLibreria(userId)
            } catch (e: Exception) {
                _error.value = "No se pudo cambiar la privacidad: ${e.message}"
            }
        }
    }
    fun bitmapToBase64(bitmap: Bitmap, quality: Int = 50): String {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream) // reduce calidad
        val bytes = outputStream.toByteArray()
        return Base64.encodeToString(bytes, Base64.DEFAULT)
    }

}

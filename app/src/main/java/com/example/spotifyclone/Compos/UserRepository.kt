package com.example.spotifyclone.repository

import com.example.spotifyclone.entities.Usuario
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class UserRepository {

    private val db = FirebaseFirestore.getInstance()
    private val usuariosRef = db.collection("usuarios")

    // 🔹 Obtener todos los usuarios
    suspend fun obtenerTodosLosUsuarios(): List<Usuario> {
        return try {
            val snapshot = usuariosRef.get().await()
            snapshot.documents.mapNotNull { doc ->
                val user = doc.toObject(Usuario::class.java)
                user?.copy(
                    id = doc.id,
                    seguidores = user?.seguidores ?: emptyList(),
                    siguiendo = user?.siguiendo ?: emptyList()
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    // 🔹 Obtener un usuario por su ID
    suspend fun obtenerUsuarioPorId(id: String): Usuario {
        val doc = usuariosRef.document(id).get().await()
        val user = doc.toObject(Usuario::class.java)
        return user?.copy(
            id = doc.id,
            seguidores = user.seguidores ?: emptyList(),
            siguiendo = user.siguiendo ?: emptyList()
        ) ?: Usuario(id = id, nombre = "Desconocido", seguidores = emptyList(), siguiendo = emptyList())
    }

    // 🔹 Obtener múltiples usuarios por una lista de IDs
    suspend fun obtenerUsuariosPorIds(ids: List<String>): List<Usuario> {
        if (ids.isEmpty()) return emptyList()
        return try {
            val snapshot = usuariosRef.whereIn(com.google.firebase.firestore.FieldPath.documentId(), ids).get().await()
            snapshot.documents.mapNotNull { doc ->
                val user = doc.toObject(Usuario::class.java)
                user?.copy(
                    id = doc.id,
                    seguidores = user.seguidores ?: emptyList(),
                    siguiendo = user.siguiendo ?: emptyList()
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    // 🔹 Seguir a un usuario
    suspend fun seguirUsuario(idActual: String, idOtro: String) {
        val usuarioActualRef = usuariosRef.document(idActual)
        val otroUsuarioRef = usuariosRef.document(idOtro)

        db.runTransaction { transaction ->
            val docActual = transaction.get(usuarioActualRef)
            val docOtro = transaction.get(otroUsuarioRef)

            val siguiendo = (docActual.get("siguiendo") as? List<String>)?.toMutableList() ?: mutableListOf()
            val seguidores = (docOtro.get("seguidores") as? List<String>)?.toMutableList() ?: mutableListOf()

            if (!siguiendo.contains(idOtro)) siguiendo.add(idOtro)
            if (!seguidores.contains(idActual)) seguidores.add(idActual)

            transaction.update(usuarioActualRef, "siguiendo", siguiendo)
            transaction.update(otroUsuarioRef, "seguidores", seguidores)
        }.await()
    }

    // 🔹 Dejar de seguir a un usuario
    suspend fun dejarDeSeguirUsuario(idActual: String, idOtro: String) {
        val usuarioActualRef = usuariosRef.document(idActual)
        val otroUsuarioRef = usuariosRef.document(idOtro)

        db.runTransaction { transaction ->
            val docActual = transaction.get(usuarioActualRef)
            val docOtro = transaction.get(otroUsuarioRef)

            val siguiendo = (docActual.get("siguiendo") as? List<String>)?.toMutableList() ?: mutableListOf()
            val seguidores = (docOtro.get("seguidores") as? List<String>)?.toMutableList() ?: mutableListOf()

            siguiendo.remove(idOtro)
            seguidores.remove(idActual)

            transaction.update(usuarioActualRef, "siguiendo", siguiendo)
            transaction.update(otroUsuarioRef, "seguidores", seguidores)
        }.await()
    }

    // 🔹 Obtener todas las playlists de un usuario
    suspend fun obtenerPlaylistsDeUsuario(userId: String): List<Map<String, Any>> {
        return try {
            val snapshot = usuariosRef.document(userId)
                .collection("playlists")
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                val data = doc.data ?: return@mapNotNull null
                data + ("id" to doc.id)
            }
        } catch (e: Exception) {
            println("Error al obtener playlists: ${e.message}")
            emptyList()
        }
    }

    // ➕ NUEVA FUNCIÓN PARA SEGUIR (GUARDAR) UNA PLAYLIST
    suspend fun seguirPlaylist(
        currentUserId: String, // Quién la guarda
        ownerId: String,       // De quién es la playlist
        playlistId: String,    // Qué playlist es
        playlistName: String   // Cómo se llama
    ) {
        try {
            // Guardamos la playlist en una nueva subcolección en tu perfil
            // para no mezclarla con las que tú creaste.
            val playlistRef = usuariosRef.document(currentUserId)
                .collection("playlists_seguidas") // Nueva subcolección
                .document(playlistId) // Usamos el ID original para evitar duplicados

            val playlistData = mapOf(
                "ownerId" to ownerId,
                "playlistId" to playlistId,
                "name" to playlistName
            )

            // .set() crea el documento si no existe o lo actualiza si ya lo seguías
            playlistRef.set(playlistData).await()
        } catch (e: Exception) {
            println("Error al seguir la playlist: ${e.message}")
            throw e // Propagamos el error para que el ViewModel lo maneje
        }
    }
    // ➕ NUEVA FUNCIÓN PARA OBTENER LOS DATOS DE LAS PLAYLISTS QUE SIGUES

    suspend fun obtenerPlaylistsSeguidas(currentUserId: String): List<Map<String, Any>> {
        return try {
            val snapshot = usuariosRef.document(currentUserId)
                .collection("playlists_seguidas")
                .get()
                .await()

            // Convertimos cada documento en un mapa de datos
            snapshot.documents.mapNotNull { doc -> doc.data }
        } catch (e: Exception) {
            println("Error al obtener playlists seguidas: ${e.message}")
            emptyList()
        }
    }
    // ➕ NUEVA FUNCIÓN PARA OBTENER LOS IDs DE LAS PLAYLISTS QUE SIGUES
    suspend fun obtenerPlaylistsSeguidasIds(currentUserId: String): Set<String> {
        return try {
            val snapshot = usuariosRef.document(currentUserId)
                .collection("playlists_seguidas")
                .get()
                .await()
            // Usamos un Set para que la búsqueda sea súper rápida después
            snapshot.documents.map { it.id }.toSet()
        } catch (e: Exception) {
            println("Error al obtener IDs de playlists seguidas: ${e.message}")
            emptySet() // Devolvemos un conjunto vacío si hay un error
        }
    }}
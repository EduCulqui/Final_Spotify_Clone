package com.example.spotifyclone.viewmodels

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.spotifyclone.entities.Cancion
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale

private data class SongSeed(val titulo: String, val artista: String, val audioUrl: String, val imageUrl: String)

class AlbumViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    var canciones = mutableStateOf<List<Cancion>>(emptyList())
        private set
    var isLoading = mutableStateOf(false)
        private set

    fun cargarCanciones(albumId: String) {
        isLoading.value = true
        db.collection("album").document(albumId)
            .collection("canciones").get()
            .addOnSuccessListener { snapshot ->
                canciones.value = snapshot.toObjects(Cancion::class.java).mapIndexed { index, cancion ->
                    cancion.copy(id = snapshot.documents[index].id)
                }
                isLoading.value = false
            }
            .addOnFailureListener { isLoading.value = false }
    }



        fun seedData() {
            // === Audios de prueba (solo 4) ===
            val creepAudio = "https://files.catbox.moe/g5rm9u.mp3"
            val comoQuisieraAudio = "https://files.catbox.moe/89na10.mp3"
            val noSeraLoMismoAudio = "https://files.catbox.moe/rr7fpc.mp3"
            val enAlgunLugarAudio = "https://files.catbox.moe/kydbek.mp3"

            val albums = mapOf(
                "top_peru" to Pair(
                    "https://i.postimg.cc/NLqfkW46/topPeru.jpg", listOf(
                        SongSeed(
                            "La Colegiala",
                            "Rodrigo",
                            creepAudio,
                            "https://i.postimg.cc/NLqfkW46/topPeru.jpg"
                        ),
                        SongSeed(
                            "Hawái",
                            "Maluma",
                            comoQuisieraAudio,
                            "https://i.postimg.cc/NLqfkW46/topPeru.jpg"
                        ),
                        SongSeed(
                            "Motor y Motivo",
                            "Grupo 5",
                            noSeraLoMismoAudio,
                            "https://i.postimg.cc/NLqfkW46/topPeru.jpg"
                        ),
                        SongSeed(
                            "Contigo Perú",
                            "Zambo Cavero",
                            enAlgunLugarAudio,
                            "https://i.postimg.cc/NLqfkW46/topPeru.jpg"
                        ),
                        SongSeed("Te Vas", "Amén", creepAudio, "https://i.postimg.cc/NLqfkW46/topPeru.jpg"),
                        SongSeed(
                            "Mix Cumbia Peruana",
                            "Armonía 10",
                            comoQuisieraAudio,
                            "https://i.postimg.cc/NLqfkW46/topPeru.jpg"
                        ),
                        SongSeed(
                            "Ya te olvidé",
                            "Armonía 10",
                            noSeraLoMismoAudio,
                            "https://i.postimg.cc/NLqfkW46/topPeru.jpg"
                        )
                    )
                ),

                "descubrimiento_semanal" to Pair(
                    "https://i.postimg.cc/6q1C65B9/desc-Semanal.jpg", listOf(
                        SongSeed(
                            "Flowers",
                            "Miley Cyrus",
                            enAlgunLugarAudio,
                            "https://i.postimg.cc/6q1C65B9/desc-Semanal.jpg"
                        ),
                        SongSeed(
                            "As It Was",
                            "Harry Styles",
                            creepAudio,
                            "https://i.postimg.cc/6q1C65B9/desc-Semanal.jpg"
                        ),
                        SongSeed(
                            "Vampire",
                            "Olivia Rodrigo",
                            comoQuisieraAudio,
                            "https://i.postimg.cc/6q1C65B9/desc-Semanal.jpg"
                        ),
                        SongSeed(
                            "Dance The Night",
                            "Dua Lipa",
                            noSeraLoMismoAudio,
                            "https://i.postimg.cc/6q1C65B9/desc-Semanal.jpg"
                        ),
                        SongSeed(
                            "Lose Control",
                            "Teddy Swims",
                            creepAudio,
                            "https://i.postimg.cc/6q1C65B9/desc-Semanal.jpg"
                        ),
                        SongSeed(
                            "Daylight",
                            "David Kushner",
                            comoQuisieraAudio,
                            "https://i.postimg.cc/6q1C65B9/desc-Semanal.jpg"
                        ),
                        SongSeed(
                            "Greedy",
                            "Tate McRae",
                            noSeraLoMismoAudio,
                            "https://i.postimg.cc/6q1C65B9/desc-Semanal.jpg"
                        )
                    )
                ),

                "exitos_globales" to Pair(
                    "https://i.postimg.cc/sXxXjPxh/global-Music.png", listOf(
                        SongSeed(
                            "Blinding Lights",
                            "The Weeknd",
                            creepAudio,
                            "https://i.postimg.cc/sXxXjPxh/global-Music.png"
                        ),
                        SongSeed(
                            "Shape of You",
                            "Ed Sheeran",
                            comoQuisieraAudio,
                            "https://i.postimg.cc/sXxXjPxh/global-Music.png"
                        ),
                        SongSeed(
                            "Uptown Funk",
                            "Mark Ronson ft. Bruno Mars",
                            noSeraLoMismoAudio,
                            "https://i.postimg.cc/sXxXjPxh/global-Music.png"
                        ),
                        SongSeed(
                            "Happy",
                            "Pharrell Williams",
                            enAlgunLugarAudio,
                            "https://i.postimg.cc/sXxXjPxh/global-Music.png"
                        ),
                        SongSeed(
                            "Shallow",
                            "Lady Gaga & Bradley Cooper",
                            creepAudio,
                            "https://i.postimg.cc/sXxXjPxh/global-Music.png"
                        ),
                        SongSeed(
                            "Counting Stars",
                            "OneRepublic",
                            comoQuisieraAudio,
                            "https://i.postimg.cc/sXxXjPxh/global-Music.png"
                        ),
                        SongSeed(
                            "See You Again",
                            "Wiz Khalifa ft. Charlie Puth",
                            noSeraLoMismoAudio,
                            "https://i.postimg.cc/sXxXjPxh/global-Music.png"
                        )
                    )
                ),

                "rock" to Pair(
                    "https://postimg.cc/N9NjDQnB", listOf(
                        SongSeed("Creep", "Radiohead", creepAudio, "https://postimg.cc/N9NjDQnB"),
                        SongSeed(
                            "Lovers Rock",
                            "The Clash",
                            comoQuisieraAudio,
                            "https://postimg.cc/N9NjDQnB"
                        ),
                        SongSeed(
                            "Smells Like Teen Spirit",
                            "Nirvana",
                            noSeraLoMismoAudio,
                            "https://postimg.cc/N9NjDQnB"
                        ),
                        SongSeed(
                            "Bohemian Rhapsody",
                            "Queen",
                            enAlgunLugarAudio,
                            "https://postimg.cc/N9NjDQnB"
                        ),
                        SongSeed(
                            "Back In Black",
                            "AC/DC",
                            creepAudio,
                            "https://postimg.cc/N9NjDQnB"
                        ),
                        SongSeed(
                            "Hotel California",
                            "Eagles",
                            comoQuisieraAudio,
                            "https://postimg.cc/N9NjDQnB"
                        ),
                        SongSeed(
                            "Sweet Child O’ Mine",
                            "Guns N’ Roses",
                            noSeraLoMismoAudio,
                            "https://postimg.cc/N9NjDQnB"
                        )
                    )
                ),

                "novedades_latinas" to Pair(
                    "https://i.postimg.cc/pXfn1ZFW/Music-Latin.jpg", listOf(
                        SongSeed(
                            "QLONA",
                            "Karol G ft. Peso Pluma",
                            enAlgunLugarAudio,
                            "https://i.postimg.cc/pXfn1ZFW/Music-Latin.jpg"
                        ),
                        SongSeed(
                            "LALA",
                            "Myke Towers",
                            creepAudio,
                            "https://i.postimg.cc/pXfn1ZFW/Music-Latin.jpg"
                        ),
                        SongSeed(
                            "Mi Ex Tenía Razón",
                            "Karol G",
                            comoQuisieraAudio,
                            "https://i.postimg.cc/pXfn1ZFW/Music-Latin.jpg"
                        ),
                        SongSeed(
                            "Frío",
                            "Feid",
                            noSeraLoMismoAudio,
                            "https://i.postimg.cc/pXfn1ZFW/Music-Latin.jpg"
                        ),
                        SongSeed(
                            "BZRP Music Sessions #55",
                            "Bizarrap ft. Peso Pluma",
                            creepAudio,
                            "https://i.postimg.cc/pXfn1ZFW/Music-Latin.jpg"
                        ),
                        SongSeed(
                            "Coco Loco",
                            "Maluma",
                            comoQuisieraAudio,
                            "https://i.postimg.cc/pXfn1ZFW/Music-Latin.jpg"
                        ),
                        SongSeed(
                            "Según Quién",
                            "Maluma ft. Carin León",
                            noSeraLoMismoAudio,
                            "https://i.postimg.cc/pXfn1ZFW/Music-Latin.jpg"
                        )
                    )
                ),

                "dj_mix" to Pair(
                    "https://i.postimg.cc/v8LQJS3N/djMix.png", listOf(
                        SongSeed(
                            "Titanium",
                            "David Guetta ft. Sia",
                            creepAudio,
                            "https://i.postimg.cc/v8LQJS3N/djMix.png"
                        ),
                        SongSeed(
                            "Animals",
                            "Martin Garrix",
                            comoQuisieraAudio,
                            "https://i.postimg.cc/v8LQJS3N/djMix.png"
                        ),
                        SongSeed(
                            "Levels",
                            "Avicii",
                            noSeraLoMismoAudio,
                            "https://i.postimg.cc/v8LQJS3N/djMix.png"
                        ),
                        SongSeed(
                            "Wake Me Up",
                            "Avicii",
                            enAlgunLugarAudio,
                            "https://i.postimg.cc/v8LQJS3N/djMix.png"
                        ),
                        SongSeed(
                            "Don’t You Worry Child",
                            "Swedish House Mafia",
                            creepAudio,
                            "https://i.postimg.cc/v8LQJS3N/djMix.png"
                        ),
                        SongSeed(
                            "Turn Down For What",
                            "DJ Snake & Lil Jon",
                            comoQuisieraAudio,
                            "https://i.postimg.cc/v8LQJS3N/djMix.png"
                        ),
                        SongSeed(
                            "Lean On",
                            "Major Lazer & DJ Snake",
                            noSeraLoMismoAudio,
                            "https://i.postimg.cc/v8LQJS3N/djMix.png"
                        )
                    )
                ),

                "baladas" to Pair(
                    "https://i.postimg.cc/jjXc0Tnj/balad.jpg", listOf(
                        SongSeed(
                            "All of Me",
                            "John Legend",
                            enAlgunLugarAudio,
                            "https://i.postimg.cc/jjXc0Tnj/balad.jpg"
                        ),
                        SongSeed(
                            "Someone Like You",
                            "Adele",
                            creepAudio,
                            "https://i.postimg.cc/jjXc0Tnj/balad.jpg"
                        ),
                        SongSeed(
                            "When I Was Your Man",
                            "Bruno Mars",
                            comoQuisieraAudio,
                            "https://i.postimg.cc/jjXc0Tnj/balad.jpg"
                        ),
                        SongSeed(
                            "Perfect",
                            "Ed Sheeran",
                            noSeraLoMismoAudio,
                            "https://i.postimg.cc/jjXc0Tnj/balad.jpg"
                        ),
                        SongSeed(
                            "Let Her Go",
                            "Passenger",
                            creepAudio,
                            "https://i.postimg.cc/jjXc0Tnj/balad.jpg"
                        ),
                        SongSeed(
                            "Say Something",
                            "A Great Big World",
                            comoQuisieraAudio,
                            "https://i.postimg.cc/jjXc0Tnj/balad.jpg"
                        ),
                        SongSeed(
                            "Photograph",
                            "Ed Sheeran",
                            noSeraLoMismoAudio,
                            "https://i.postimg.cc/jjXc0Tnj/balad.jpg"
                        )
                    )
                ),

                "reggaeton_2023" to Pair(
                    "https://i.postimg.cc/59ZRmxBc/reggaeton.jpg", listOf(
                        SongSeed(
                            "Tití Me Preguntó",
                            "Bad Bunny",
                            creepAudio,
                            "https://i.postimg.cc/59ZRmxBc/reggaeton.jpg"
                        ),
                        SongSeed(
                            "Me Porto Bonito",
                            "Bad Bunny ft. Chencho Corleone",
                            comoQuisieraAudio,
                            "https://i.postimg.cc/59ZRmxBc/reggaeton.jpg"
                        ),
                        SongSeed(
                            "Felices los 4",
                            "Maluma",
                            noSeraLoMismoAudio,
                            "https://i.postimg.cc/59ZRmxBc/reggaeton.jpg"
                        ),
                        SongSeed(
                            "Despacito",
                            "Luis Fonsi ft. Daddy Yankee",
                            enAlgunLugarAudio,
                            "https://i.postimg.cc/59ZRmxBc/reggaeton.jpg"
                        ),
                        SongSeed(
                            "Ella y Yo",
                            "Don Omar ft. Aventura",
                            creepAudio,
                            "https://i.postimg.cc/59ZRmxBc/reggaeton.jpg"
                        ),
                        SongSeed(
                            "Pepas",
                            "Farruko",
                            comoQuisieraAudio,
                            "https://i.postimg.cc/59ZRmxBc/reggaeton.jpg"
                        ),
                        SongSeed(
                            "X Última Vez",
                            "Daddy Yankee ft. Bad Bunny",
                            noSeraLoMismoAudio,
                            "https://i.postimg.cc/59ZRmxBc/reggaeton.jpg"
                        )
                    )
                ),

                "pop" to Pair(
                    "https://i.postimg.cc/765KgcbY/pop.jpg", listOf(
                        SongSeed(
                            "Bad Romance",
                            "Lady Gaga",
                            enAlgunLugarAudio,
                            "https://i.postimg.cc/765KgcbY/pop.jpg"
                        ),
                        SongSeed(
                            "Levitating",
                            "Dua Lipa",
                            creepAudio,
                            "https://i.postimg.cc/765KgcbY/pop.jpg"
                        ),
                        SongSeed(
                            "Positions",
                            "Ariana Grande",
                            comoQuisieraAudio,
                            "https://i.postimg.cc/765KgcbY/pop.jpg"
                        ),
                        SongSeed(
                            "Viva La Vida",
                            "Coldplay",
                            noSeraLoMismoAudio,
                            "https://i.postimg.cc/765KgcbY/pop.jpg"
                        ),
                        SongSeed(
                            "Shake It Off",
                            "Taylor Swift",
                            creepAudio,
                            "https://i.postimg.cc/765KgcbY/pop.jpg"
                        ),
                        SongSeed(
                            "Call Me Maybe",
                            "Carly Rae Jepsen",
                            comoQuisieraAudio,
                            "https://i.postimg.cc/765KgcbY/pop.jpg"
                        ),
                        SongSeed(
                            "Counting Stars",
                            "OneRepublic",
                            noSeraLoMismoAudio,
                            "https://i.postimg.cc/765KgcbY/pop.jpg"
                        )
                    )
                ),

                "cumbia" to Pair(
                    "https://i.postimg.cc/rFNNtcgN/cumbia.jpg", listOf(
                        SongSeed(
                            "Nunca Es Suficiente",
                            "Los Ángeles Azules",
                            creepAudio,
                            "https://i.postimg.cc/rFNNtcgN/cumbia.jpg"
                        ),
                        SongSeed(
                            "El Listón de Tu Pelo",
                            "Los Ángeles Azules",
                            comoQuisieraAudio,
                            "https://i.postimg.cc/rFNNtcgN/cumbia.jpg"
                        ),
                        SongSeed(
                            "Cómo Te Voy a Olvidar",
                            "Los Ángeles Azules",
                            noSeraLoMismoAudio,
                            "https://i.postimg.cc/rFNNtcgN/cumbia.jpg"
                        ),
                        SongSeed(
                            "Cumbia Sobre el Río",
                            "Celso Piña",
                            enAlgunLugarAudio,
                            "https://i.postimg.cc/rFNNtcgN/cumbia.jpg"
                        ),
                        SongSeed(
                            "17 Años",
                            "Los Ángeles Azules",
                            creepAudio,
                            "https://i.postimg.cc/rFNNtcgN/cumbia.jpg"
                        ),
                        SongSeed(
                            "Oye Mujer",
                            "Raymix",
                            comoQuisieraAudio,
                            "https://i.postimg.cc/rFNNtcgN/cumbia.jpg"
                        ),
                        SongSeed(
                            "Amor de Mis Amores",
                            "La Sonora Dinamita",
                            noSeraLoMismoAudio,
                            "https://i.postimg.cc/rFNNtcgN/cumbia.jpg"
                        )
                    )
                ),

                "clasicos" to Pair(
                    "https://i.postimg.cc/L5zw170g/clasico.jpg", listOf(
                        SongSeed(
                            "Hotel California",
                            "Eagles",
                            enAlgunLugarAudio,
                            "https://i.postimg.cc/L5zw170g/clasico.jpg"
                        ),
                        SongSeed(
                            "Imagine",
                            "John Lennon",
                            creepAudio,
                            "https://i.postimg.cc/L5zw170g/clasico.jpg"
                        ),
                        SongSeed(
                            "Let It Be",
                            "The Beatles",
                            comoQuisieraAudio,
                            "https://i.postimg.cc/L5zw170g/clasico.jpg"
                        ),
                        SongSeed(
                            "Yesterday",
                            "The Beatles",
                            noSeraLoMismoAudio,
                            "https://i.postimg.cc/L5zw170g/clasico.jpg"
                        ),
                        SongSeed(
                            "Billie Jean",
                            "Michael Jackson",
                            creepAudio,
                            "https://i.postimg.cc/L5zw170g/clasico.jpg"
                        ),
                        SongSeed(
                            "Stayin’ Alive",
                            "Bee Gees",
                            comoQuisieraAudio,
                            "https://i.postimg.cc/L5zw170g/clasico.jpg"
                        ),
                        SongSeed(
                            "Superstition",
                            "Stevie Wonder",
                            noSeraLoMismoAudio,
                            "https://i.postimg.cc/L5zw170g/clasico.jpg"
                        )
                    )
                ),

                "salsa" to Pair(
                    "https://i.postimg.cc/cJgD32v1/salsa.jpg", listOf(
                        SongSeed(
                            "Idilio",
                            "Willie Colón",
                            creepAudio,
                            "https://i.postimg.cc/cJgD32v1/salsa.jpg"
                        ),
                        SongSeed(
                            "Pedro Navaja",
                            "Rubén Blades",
                            comoQuisieraAudio,
                            "https://i.postimg.cc/cJgD32v1/salsa.jpg"
                        ),
                        SongSeed(
                            "Llorarás",
                            "Oscar D’León",
                            noSeraLoMismoAudio,
                            "https://i.postimg.cc/cJgD32v1/salsa.jpg"
                        ),
                        SongSeed(
                            "Mi Gente",
                            "Héctor Lavoe",
                            enAlgunLugarAudio,
                            "https://i.postimg.cc/cJgD32v1/salsa.jpg"
                        ),
                        SongSeed(
                            "Quítate Tú",
                            "Fania All-Stars",
                            creepAudio,
                            "https://i.postimg.cc/cJgD32v1/salsa.jpg"
                        ),
                        SongSeed(
                            "Vivir Lo Nuestro",
                            "Marc Anthony & La India",
                            comoQuisieraAudio,
                            "https://i.postimg.cc/cJgD32v1/salsa.jpg"
                        ),
                        SongSeed(
                            "Gitana",
                            "Willie Colón",
                            noSeraLoMismoAudio,
                            "https://i.postimg.cc/cJgD32v1/salsa.jpg"
                        )
                    )
                ),

                "pachanga" to Pair(
                    "https://i.postimg.cc/QNkfcpd7/pachanga.jpg", listOf(
                        SongSeed(
                            "La Vida es un Carnaval",
                            "Celia Cruz",
                            enAlgunLugarAudio,
                            "https://i.postimg.cc/QNkfcpd7/pachanga.jpg"
                        ),
                        SongSeed(
                            "Suavemente",
                            "Elvis Crespo",
                            creepAudio,
                            "https://i.postimg.cc/QNkfcpd7/pachanga.jpg"
                        ),
                        SongSeed(
                            "La Gozadera",
                            "Gente de Zona ft. Marc Anthony",
                            comoQuisieraAudio,
                            "https://i.postimg.cc/QNkfcpd7/pachanga.jpg"
                        ),
                        SongSeed(
                            "Carnaval",
                            "Maluma",
                            noSeraLoMismoAudio,
                            "https://i.postimg.cc/QNkfcpd7/pachanga.jpg"
                        ),
                        SongSeed(
                            "Danza Kuduro",
                            "Don Omar ft. Lucenzo",
                            creepAudio,
                            "https://i.postimg.cc/QNkfcpd7/pachanga.jpg"
                        ),
                        SongSeed(
                            "Bailando",
                            "Enrique Iglesias",
                            comoQuisieraAudio,
                            "https://i.postimg.cc/QNkfcpd7/pachanga.jpg"
                        ),
                        SongSeed(
                            "Vivir Mi Vida",
                            "Marc Anthony",
                            noSeraLoMismoAudio,
                            "https://i.postimg.cc/QNkfcpd7/pachanga.jpg"
                        )
                    )
                ),

                "perreo" to Pair(
                    "https://i.postimg.cc/TwTDxWv8/perreo.jpg", listOf(
                        SongSeed(
                            "Gasolina",
                            "Daddy Yankee",
                            creepAudio,
                            "https://i.postimg.cc/TwTDxWv8/perreo.jpg"
                        ),
                        SongSeed(
                            "Dákiti",
                            "Bad Bunny & Jhay Cortez",
                            comoQuisieraAudio,
                            "https://i.postimg.cc/TwTDxWv8/perreo.jpg"
                        ),
                        SongSeed(
                            "Bichota",
                            "Karol G",
                            noSeraLoMismoAudio,
                            "https://i.postimg.cc/TwTDxWv8/perreo.jpg"
                        ),
                        SongSeed(
                            "Poblado",
                            "Crissin ft. Totoy El Frío",
                            enAlgunLugarAudio,
                            "https://i.postimg.cc/TwTDxWv8/perreo.jpg"
                        ),
                        SongSeed(
                            "Tusa",
                            "Karol G & Nicki Minaj",
                            creepAudio,
                            "https://i.postimg.cc/TwTDxWv8/perreo.jpg"
                        ),
                        SongSeed(
                            "Te Boté",
                            "Nio García ft. Casper Mágico",
                            comoQuisieraAudio,
                            "https://i.postimg.cc/TwTDxWv8/perreo.jpg"
                        ),
                        SongSeed(
                            "MIA",
                            "Bad Bunny ft. Drake",
                            noSeraLoMismoAudio,
                            "https://i.postimg.cc/TwTDxWv8/perreo.jpg"
                        )
                    )
                )
            )

            albums.forEach { (albumId, albumData) ->
                val albumImageUrl = albumData.first
                val cancionesList = albumData.second
                val albumRef = db.collection("album").document(albumId)

                val albumName = albumId.replace("_", " ")
                    .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
                albumRef.set(mapOf("imageUrl" to albumImageUrl, "name" to albumName))

                albumRef.collection("canciones").get().addOnSuccessListener { snapshot ->
                    if (snapshot.isEmpty) {
                        cancionesList.forEach { song ->
                            val nuevaCancion = hashMapOf(
                                "titulo" to song.titulo,
                                "artista" to song.artista,
                                "audioUrl" to song.audioUrl,
                                "imageUrl" to song.imageUrl
                            )
                            albumRef.collection("canciones").add(nuevaCancion)
                        }
                    }
                }
            }

        }
    }

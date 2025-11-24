package com.example.spotifyclone.Compos

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth

// -------------------------------------------------------
//            🎵 CONFIG SCREEN PRINCIPAL
// -------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfigScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    onGoPerfil: () -> Unit
) {
    var currentView by remember { mutableStateOf("main") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when (currentView) {
                            "language" -> "Idioma"
                            "notifications" -> "Notificaciones"
                            "downloads" -> "Descargas"
                            "help" -> "Ayuda"
                            "about" -> "Acerca de"
                            "theme" -> "Cambiar Tema"
                            else -> "Configuración"
                        },
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (currentView == "main") onBack()
                            else currentView = "main"
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Black,
                    titleContentColor = Color.White
                )
            )
        },
        containerColor = Color.Black
    ) { padding ->

        when (currentView) {

            "main" -> MainConfigScreen(
                padding,
                onGoPerfil,
                onLogout,
                goLanguage = { currentView = "language" },
                goNotifications = { currentView = "notifications" },
                goDownloads = { currentView = "downloads" },
                goHelp = { currentView = "help" },
                goAbout = { currentView = "about" },
                goTheme = { currentView = "theme" }
            )

            "language" -> LanguageView()
            "notifications" -> NotificationsView()
            "downloads" -> DownloadsView()
            "help" -> HelpView()
            "about" -> AboutView()
            "theme" -> ThemeView()
        }
    }
}

// -------------------------------------------------------
//            LISTA PRINCIPAL DE CONFIGURACIONES
// -------------------------------------------------------

@Composable
private fun MainConfigScreen(
    padding: PaddingValues,
    onGoPerfil: () -> Unit,
    onLogout: () -> Unit,
    goLanguage: () -> Unit,
    goNotifications: () -> Unit,
    goDownloads: () -> Unit,
    goHelp: () -> Unit,
    goAbout: () -> Unit,
    goTheme: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        AnimatedSettingRow(Icons.Default.AccountCircle, "Perfil") { onGoPerfil() }
        AnimatedSettingRow(Icons.Default.Language, "Idioma") { goLanguage() }
        AnimatedSettingRow(Icons.Default.Notifications, "Notificaciones") { goNotifications() }
        AnimatedSettingRow(Icons.Default.Download, "Descargas") { goDownloads() }
        AnimatedSettingRow(Icons.Default.Help, "Ayuda") { goHelp() }
        AnimatedSettingRow(Icons.Default.Info, "Acerca de") { goAbout() }
        AnimatedSettingRow(Icons.Default.Brightness6, "Cambiar tema") { goTheme() }

        AnimatedSettingRow(
            icon = Icons.Default.ExitToApp,
            text = "Cerrar sesión",
            textColor = Color(0xFFFF5555)
        ) {
            FirebaseAuth.getInstance().signOut()
            onLogout()
        }
    }
}

// -------------------------------------------------------
//            ELEMENTO ANIMADO (REUTILIZADO)
// -------------------------------------------------------

@Composable
private fun AnimatedSettingRow(
    icon: ImageVector,
    text: String,
    textColor: Color = Color.White,
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (pressed) 0.96f else 1f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        try { awaitRelease() } finally { pressed = false }
                    },
                    onTap = { onClick() }
                )
            }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = text, tint = Color.White)
        Spacer(Modifier.width(12.dp))
        Text(text, color = textColor, style = MaterialTheme.typography.bodyLarge)
    }
}

// -------------------------------------------------------
//            PANTALLA: IDIOMA
// -------------------------------------------------------

@Composable
fun LanguageView() {
    var selected by remember { mutableStateOf("Español") }

    Column(Modifier.padding(20.dp)) {
        Text("Selecciona un idioma", color = Color.White, fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(20.dp))

        LanguageOption("Español", selected) { selected = "Español" }
        LanguageOption("Inglés", selected) { selected = "Inglés" }
    }
}

@Composable
fun LanguageOption(text: String, selected: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected == text,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = Color.Green,       // cuando está seleccionado
                unselectedColor = Color.White      // cuando NO está seleccionado
            )
        )

        Text(
            text = text,
            color = Color.White,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}


// -------------------------------------------------------
//            PANTALLA: NOTIFICACIONES
// -------------------------------------------------------

@Composable
fun NotificationsView() {
    var enabled by remember { mutableStateOf(true) }

    Column(Modifier.padding(20.dp)) {
        Text("Notificaciones", color = Color.White, fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(20.dp))

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Activar notificaciones", color = Color.White)
            Switch(checked = enabled, onCheckedChange = { enabled = it })
        }
    }
}

// -------------------------------------------------------
//            PANTALLA: DESCARGAS
// -------------------------------------------------------

@Composable
fun DownloadsView() {
    Column(Modifier.padding(20.dp)) {
        Text("Descargas", color = Color.White, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(20.dp))
        Text("Aquí aparecerán tus descargas cuando la función esté lista.",
            color = Color.Gray)
    }
}

// -------------------------------------------------------
//            PANTALLA: AYUDA
// -------------------------------------------------------

@Composable
fun HelpView() {
    Column(Modifier.padding(20.dp)) {
        Text("Ayuda", color = Color.White, fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(20.dp))

        HelpItem("¿Cómo usar la app?", "Explora música, playlists y tu biblioteca.")
        HelpItem("¿Cómo descargo canciones?", "Pronto estará disponible.")
        HelpItem("¿Por qué no reproduce?", "Revisa tu conexión a Internet.")
    }
}

@Composable
fun HelpItem(question: String, answer: String) {
    Column(Modifier.padding(vertical = 10.dp)) {
        Text(question, color = Color.White, fontWeight = FontWeight.SemiBold)
        Text(answer, color = Color.Gray, modifier = Modifier.padding(top = 4.dp))
    }
}

// -------------------------------------------------------
//            PANTALLA: ACERCA DE
// -------------------------------------------------------

@Composable
fun AboutView() {
    Column(Modifier.padding(20.dp)) {
        Text("Acerca de la app", color = Color.White, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(20.dp))
        Text(
            "Esta es una app clon del estilo de Spotify creada para fines educativos. " +
                    "Incluye navegación, animaciones, autenticación y Firestore.",
            color = Color.Gray
        )
    }
}

// -------------------------------------------------------
//            PANTALLA: CAMBIAR TEMA
// -------------------------------------------------------

@Composable
fun ThemeView() {
    var dark by remember { mutableStateOf(true) }

    Column(Modifier.padding(20.dp)) {
        Text("Cambiar tema", color = Color.White, fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(20.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Modo oscuro", color = Color.White)
            Switch(checked = dark, onCheckedChange = { dark = it })
        }
    }
}

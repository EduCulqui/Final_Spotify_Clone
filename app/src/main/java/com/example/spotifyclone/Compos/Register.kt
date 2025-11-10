package com.example.spotifyclone.Compos

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.R
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore


/* ---------------- REGISTRO  ---------------- */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onRegistered: () -> Unit,
    onLogin: () -> Unit
) {
    val ctx = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()

    var nombre by rememberSaveable { mutableStateOf("") }
    var apellido by rememberSaveable { mutableStateOf("") }
    var telefono by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    // Colores personalizados para el botón
    val buttonColors = ButtonDefaults.buttonColors(
        containerColor = Color(0xFF1DB954),
        contentColor = Color.Black
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Crear cuenta") },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFF1DB954),
                    titleContentColor = Color.White
                )
            )
        },
        containerColor = Color(0xFF121212) // fondo oscuro
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(com.example.spotifyclone.R.drawable.spotify_logo_2014)
                    .build(),
                contentDescription = "Logo",
                modifier = Modifier
                    .size(150.dp)
                    .padding(bottom = 24.dp)
            )


            // Función para reutilizar campos con diseño
            @Composable
            fun StyledTextField(
                value: String,
                onValueChange: (String) -> Unit,
                label: String,
                keyboardType: KeyboardType = KeyboardType.Text,
                visualTransformation: VisualTransformation = VisualTransformation.None
            ) {
                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    label = { Text(label) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                    visualTransformation = visualTransformation,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = Color(0xFF2A2A2A),
                        unfocusedContainerColor = Color(0xFF2A2A2A),
                        focusedIndicatorColor = Color(0xFF1DB954),
                        unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = Color(0xFF1DB954),
                        focusedLabelColor = Color.White,
                        unfocusedLabelColor = Color.Gray
                    )
                )
                Spacer(Modifier.height(12.dp))
            }

            // Campos de registro con estilo
            StyledTextField(nombre, { nombre = it }, "Nombre")
            StyledTextField(apellido, { apellido = it }, "Apellido")
            StyledTextField(telefono, { telefono = it }, "Teléfono (9 dígitos)", KeyboardType.Phone)
            StyledTextField(email, { email = it }, "Correo", KeyboardType.Email)
            StyledTextField(password, { password = it }, "Contraseña", KeyboardType.Password, PasswordVisualTransformation())

            Spacer(Modifier.height(24.dp))

            // Botón principal
            Button(
                onClick = { /* lógica existente */ },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(50),
                colors = buttonColors
            ) {
                Text(
                    "Registrar",
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(16.dp))

            // Texto secundario opcional (por ejemplo "¿Ya tienes cuenta? Iniciar sesión")
            TextButton(
                onClick = { onLogin()},
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    "¿Ya tienes cuenta? Iniciar sesión",
                    color = Color(0xFF1DB954),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}



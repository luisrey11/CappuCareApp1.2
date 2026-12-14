package com.example.cappucareapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaRegistroUsuario(
    isLoading: Boolean,
    errorMensaje: String?,
    onLimpiarError: () -> Unit,
    onCrearUsuario: (username: String, pin: String, nombreCompleto: String, rol: String) -> Unit,
    onVolver: () -> Unit
) {
    var nombreCompleto by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var rol by remember { mutableStateOf("") }
    var validacionLocal by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Crear Usuario") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = nombreCompleto,
                onValueChange = {
                    nombreCompleto = it
                    validacionLocal = null
                    onLimpiarError()
                },
                label = { Text("Nombre completo (ej. Diego Pérez)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = username,
                onValueChange = {
                    username = it
                    validacionLocal = null
                    onLimpiarError()
                },
                label = { Text("Usuario para iniciar sesión (ej. diego)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = pin,
                onValueChange = {
                    pin = it.filter { ch -> ch.isDigit() }
                    validacionLocal = null
                    onLimpiarError()
                },
                label = { Text("PIN numérico (ej. 4567)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = rol,
                onValueChange = {
                    rol = it
                    validacionLocal = null
                    onLimpiarError()
                },
                label = { Text("Rol / Área (ej. Enfermería, Bodega)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            val mensajeMostrar = validacionLocal ?: errorMensaje
            if (!mensajeMostrar.isNullOrBlank()) {
                Text(
                    text = mensajeMostrar,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (nombreCompleto.isBlank() || username.isBlank() || pin.isBlank()) {
                        validacionLocal = "Completa nombre completo, usuario y PIN."
                    } else {
                        onCrearUsuario(username, pin, nombreCompleto, rol)
                    }
                },
                enabled = !isLoading,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Registrar y entrar")
                }
            }
        }
    }
}
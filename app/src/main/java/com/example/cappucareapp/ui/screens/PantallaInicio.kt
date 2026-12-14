package com.example.cappucareapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.cappucareapp.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaInicio(
    nombreUsuario: String?,
    rolUsuario: String?,
    onNavegarALista: () -> Unit,
    onNavegarARegistro: () -> Unit,
    onNavegarACamara: () -> Unit,
    onNavegarAMovimientos: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Cappucare - Gestión Médica") },
                actions = {
                    IconButton(onClick = onCerrarSesion) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Cerrar sesión"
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
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            Image(
                painter = painterResource(id = R.drawable.logo_corazon),
                contentDescription = "Logotipo de CappuCare",
                modifier = Modifier
                    .size(105.dp)
                    .padding(bottom = 8.dp)
            )

            Text(
                text = if (!nombreUsuario.isNullOrBlank()) {
                    "¡Hola, $nombreUsuario!"
                } else {
                    "¡Bienvenido a Cappucare!"
                },
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            if (!rolUsuario.isNullOrBlank()) {
                Text(
                    text = "Rol: $rolUsuario",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = "Sistema de Control e Inventario de Insumos Médicos",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Selecciona una opción:",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OpcionMenuCard(
                titulo = "Ver Insumos Médicos",
                subtitulo = "Consulta el stock disponible y las alertas de estado",
                icono = Icons.Default.Inventory,
                onClick = onNavegarALista
            )

            Spacer(modifier = Modifier.height(10.dp))

            OpcionMenuCard(
                titulo = "Registrar Nuevo Insumo",
                subtitulo = "Añade nuevos productos mediante el formulario",
                icono = Icons.Default.Add,
                onClick = onNavegarARegistro
            )

            Spacer(modifier = Modifier.height(10.dp))

            OpcionMenuCard(
                titulo = "Historial de Movimientos",
                subtitulo = "Revisa entradas, salidas y ventas registradas",
                icono = Icons.Default.History,
                onClick = onNavegarAMovimientos
            )

            Spacer(modifier = Modifier.height(10.dp))

            OpcionMenuCard(
                titulo = "Escáner con Cámara",
                subtitulo = "Accede a la cámara del dispositivo para escanear",
                icono = Icons.Default.CameraAlt,
                onClick = onNavegarACamara
            )
        }
    }
}

@Composable
private fun OpcionMenuCard(
    titulo: String,
    subtitulo: String,
    icono: ImageVector,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitulo,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
package com.example.cappucareapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.cappucareapp.ui.screens.PantallaInicio
import com.example.cappucareapp.ui.screens.PantallaListaProductos
import com.example.cappucareapp.ui.screens.PantallaLogin
import com.example.cappucareapp.ui.screens.PantallaMovimientos
import com.example.cappucareapp.ui.screens.PantallaRecursoNativo
import com.example.cappucareapp.ui.screens.PantallaRegistroProducto
import com.example.cappucareapp.ui.screens.PantallaRegistroUsuario
import com.example.cappucareapp.ui.theme.CappucareTheme
import com.example.cappucareapp.viewmodel.InventarioViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CappucareTheme {
                val navController = rememberNavController()
                val inventarioViewModel: InventarioViewModel = viewModel()

                val usuarioActual by inventarioViewModel.usuarioActual.collectAsState()
                val loginCargando by inventarioViewModel.loginCargando.collectAsState()
                val loginError by inventarioViewModel.loginError.collectAsState()
                val productosFiltrados by inventarioViewModel.productosFiltrados.collectAsState()
                val textoBusqueda by inventarioViewModel.textoBusqueda.collectAsState()
                val soloStockCritico by inventarioViewModel.soloStockCritico.collectAsState()
                val movimientos by inventarioViewModel.listaMovimientos.collectAsState()

                NavHost(
                    navController = navController,
                    startDestination = "login"
                ) {
                    composable(route = "login") {
                        PantallaLogin(
                            isLoading = loginCargando,
                            errorMensaje = loginError,
                            onLimpiarError = { inventarioViewModel.limpiarErrorLogin() },
                            onIniciarSesion = { user, pin ->
                                inventarioViewModel.iniciarSesion(user, pin) {
                                    navController.navigate("inicio") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                }
                            },
                            onIrARegistro = { navController.navigate("registro_usuario") }
                        )
                    }

                    composable(route = "registro_usuario") {
                        PantallaRegistroUsuario(
                            isLoading = loginCargando,
                            errorMensaje = loginError,
                            onLimpiarError = { inventarioViewModel.limpiarErrorLogin() },
                            onCrearUsuario = { user, pin, nombre, rol ->
                                inventarioViewModel.registrarNuevoUsuario(user, pin, nombre, rol) { ok, _ ->
                                    if (ok) {
                                        navController.navigate("inicio") {
                                            popUpTo("login") { inclusive = true }
                                        }
                                    }
                                }
                            },
                            onVolver = { navController.popBackStack() }
                        )
                    }

                    composable(route = "inicio") {
                        PantallaInicio(
                            nombreUsuario = usuarioActual?.nombreCompleto,
                            rolUsuario = usuarioActual?.rol,
                            onNavegarALista = { navController.navigate("lista_productos") },
                            onNavegarARegistro = { navController.navigate("registro_producto") },
                            onNavegarACamara = { navController.navigate("camara") },
                            onNavegarAMovimientos = { navController.navigate("movimientos") },
                            onCerrarSesion = {
                                inventarioViewModel.cerrarSesion()
                                navController.navigate("login") {
                                    popUpTo("inicio") { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(route = "lista_productos") {
                        PantallaListaProductos(
                            productos = productosFiltrados,
                            textoBusqueda = textoBusqueda,
                            soloStockCritico = soloStockCritico,
                            onCambiarBusqueda = { inventarioViewModel.actualizarBusqueda(it) },
                            onAlternarFiltroCritico = { inventarioViewModel.alternarFiltroCritico() },
                            onGuardarNuevoStock = { codigo, nuevoStock ->
                                inventarioViewModel.modificarStockProducto(codigo, nuevoStock)
                            },
                            onEliminarProducto = { codigo ->
                                inventarioViewModel.eliminarProducto(codigo)
                            },
                            onNavegarARegistro = { navController.navigate("registro_producto") },
                            onNavegarACamara = { navController.navigate("camara") },
                            onVolver = { navController.popBackStack() }
                        )
                    }

                    composable(route = "registro_producto") {
                        PantallaRegistroProducto(
                            onGuardarProducto = { codigo, nombre, categoria, stock, stockMin, unidadMedida, ubicacion ->
                                inventarioViewModel.agregarProducto(
                                    codigo = codigo,
                                    nombre = nombre,
                                    categoria = categoria,
                                    stock = stock,
                                    stockMin = stockMin,
                                    unidadMedida = unidadMedida,
                                    ubicacion = ubicacion
                                )
                                navController.popBackStack()
                            },
                            onVolver = { navController.popBackStack() }
                        )
                    }

                    composable(route = "movimientos") {
                        PantallaMovimientos(
                            movimientos = movimientos,
                            onVolver = { navController.popBackStack() }
                        )
                    }

                    composable(route = "camara") {
                        PantallaRecursoNativo(
                            onVolver = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
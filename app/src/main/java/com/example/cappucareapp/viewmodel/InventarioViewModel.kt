package com.example.cappucareapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cappucareapp.model.Movimiento
import com.example.cappucareapp.model.Producto
import com.example.cappucareapp.network.CrearUsuarioRequest
import com.example.cappucareapp.network.LoginRequest
import com.example.cappucareapp.network.RetrofitClient
import com.example.cappucareapp.network.UsuarioDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

class InventarioViewModel : ViewModel() {

    private val _usuarioActual = MutableStateFlow<UsuarioDto?>(null)
    val usuarioActual: StateFlow<UsuarioDto?> = _usuarioActual.asStateFlow()

    private val _loginCargando = MutableStateFlow(false)
    val loginCargando: StateFlow<Boolean> = _loginCargando.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    private val _listaProductos = MutableStateFlow<List<Producto>>(emptyList())
    val listaProductos: StateFlow<List<Producto>> = _listaProductos.asStateFlow()

    private val _listaMovimientos = MutableStateFlow<List<Movimiento>>(emptyList())
    val listaMovimientos: StateFlow<List<Movimiento>> = _listaMovimientos.asStateFlow()

    private val _textoBusqueda = MutableStateFlow("")
    val textoBusqueda: StateFlow<String> = _textoBusqueda.asStateFlow()

    private val _soloStockCritico = MutableStateFlow(false)
    val soloStockCritico: StateFlow<Boolean> = _soloStockCritico.asStateFlow()

    val productosFiltrados: StateFlow<List<Producto>> = combine(
        _listaProductos,
        _textoBusqueda,
        _soloStockCritico
    ) { lista, query, critico ->
        var resultado = lista

        if (critico) {
            resultado = resultado.filter { it.stock <= it.stockMinimo }
        }

        if (query.isNotBlank()) {
            resultado = resultado.filter {
                it.nombre.contains(query, ignoreCase = true) ||
                        it.codigo.contains(query, ignoreCase = true) ||
                        it.categoria.contains(query, ignoreCase = true)
            }
        }

        resultado
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        cargarProductosIniciales()
    }

    private fun cargarProductosIniciales() {
        _listaProductos.value = listOf(
            Producto(
                codigo = "P001",
                nombre = "Mascarillas Quirúrgicas (Caja x50)",
                categoria = "Protección",
                stock = 12,
                stockMinimo = 15,
                unidadMedida = "Cajas",
                ubicacion = "Estante A1",
                ingresadoPor = "Camila Rojas"
            ),
            Producto(
                codigo = "P002",
                nombre = "Guantes de Nitrilo (Caja x100)",
                categoria = "Protección",
                stock = 8,
                stockMinimo = 10,
                unidadMedida = "Cajas",
                ubicacion = "Estante A2",
                ingresadoPor = "Camila Rojas"
            ),
            Producto(
                codigo = "P003",
                nombre = "Alcohol Gel 1 Litro",
                categoria = "Desinfección",
                stock = 25,
                stockMinimo = 5,
                unidadMedida = "Litros",
                ubicacion = "Bodega Central",
                ingresadoPor = "Luis Herrera"
            ),
            Producto(
                codigo = "P004",
                nombre = "Jeringas 5ml (Caja x100)",
                categoria = "Insumos Clínicos",
                stock = 6,
                stockMinimo = 10,
                unidadMedida = "Cajas",
                ubicacion = "Estante B3",
                ingresadoPor = "Valentina Soto"
            )
        )
    }

    private fun nombreResponsableActual(): String {
        return _usuarioActual.value?.nombreCompleto
            ?.takeIf { it.isNotBlank() }
            ?: "Usuario"
    }

    fun limpiarErrorLogin() {
        _loginError.value = null
    }

    fun iniciarSesion(username: String, pin: String, onExito: () -> Unit) {
        viewModelScope.launch {
            _loginCargando.value = true
            _loginError.value = null
            try {
                val response = RetrofitClient.usuarioApi.login(
                    LoginRequest(
                        username = username.trim(),
                        pin = pin.trim()
                    )
                )
                if (response.isSuccessful && response.body() != null) {
                    _usuarioActual.value = response.body()
                    onExito()
                } else {
                    _loginError.value = "Usuario o PIN incorrecto"
                }
            } catch (_: Exception) {
                _loginError.value = "No se pudo conectar con el servidor"
            } finally {
                _loginCargando.value = false
            }
        }
    }

    fun registrarNuevoUsuario(
        username: String,
        pin: String,
        nombreCompleto: String,
        rol: String,
        onResultado: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            _loginCargando.value = true
            _loginError.value = null
            try {
                val response = RetrofitClient.usuarioApi.crearUsuario(
                    CrearUsuarioRequest(
                        username = username.trim(),
                        pin = pin.trim(),
                        nombreCompleto = nombreCompleto.trim(),
                        rol = rol.trim().ifBlank { "Personal Clínico" }
                    )
                )
                if (response.isSuccessful && response.body() != null) {
                    _usuarioActual.value = response.body()
                    onResultado(true, "Usuario creado correctamente")
                } else {
                    val msg = if (response.code() == 409) {
                        "Ese usuario ya existe"
                    } else {
                        "No se pudo crear el usuario"
                    }
                    _loginError.value = msg
                    onResultado(false, msg)
                }
            } catch (_: Exception) {
                val msg = "No se pudo conectar con el servidor"
                _loginError.value = msg
                onResultado(false, msg)
            } finally {
                _loginCargando.value = false
            }
        }
    }

    fun cerrarSesion() {
        _usuarioActual.value = null
        _loginError.value = null
    }

    fun agregarProducto(
        codigo: String,
        nombre: String,
        categoria: String,
        stock: Int,
        stockMin: Int,
        unidadMedida: String = "Unidades",
        ubicacion: String = "Bodega"
    ) {
        val responsable = nombreResponsableActual()
        val stockValidado = if (stock >= 0) stock else 0
        val minValidado = if (stockMin >= 0) stockMin else 0

        val nuevoProducto = Producto(
            codigo = codigo.trim(),
            nombre = nombre.trim(),
            categoria = categoria.trim().ifBlank { "General" },
            stock = stockValidado,
            stockMinimo = minValidado,
            unidadMedida = unidadMedida.trim().ifBlank { "Unidades" },
            ubicacion = ubicacion.trim().ifBlank { "Bodega" },
            ingresadoPor = responsable
        )

        _listaProductos.value = _listaProductos.value + nuevoProducto

        registrarMovimientoInterno(
            codigo = nuevoProducto.codigo,
            nombre = nuevoProducto.nombre,
            tipo = "ENTRADA",
            cantidad = nuevoProducto.stock,
            motivo = "Ingreso por $responsable"
        )
    }

    fun modificarStockProducto(codigo: String, nuevoStock: Int) {
        val stockValidado = if (nuevoStock >= 0) nuevoStock else 0
        val responsable = nombreResponsableActual()

        _listaProductos.value = _listaProductos.value.map { producto ->
            if (producto.codigo == codigo) {
                val diferencia = stockValidado - producto.stock
                if (diferencia != 0) {
                    val tipoMovimiento = if (diferencia > 0) "ENTRADA" else "SALIDA"
                    registrarMovimientoInterno(
                        codigo = producto.codigo,
                        nombre = producto.nombre,
                        tipo = tipoMovimiento,
                        cantidad = abs(diferencia),
                        motivo = "Ajuste de stock por $responsable"
                    )
                }
                producto.copy(stock = stockValidado)
            } else {
                producto
            }
        }
    }

    fun eliminarProducto(codigo: String) {
        val eliminado = _listaProductos.value.find { it.codigo == codigo }
        val responsable = nombreResponsableActual()

        _listaProductos.value = _listaProductos.value.filterNot { it.codigo == codigo }

        eliminado?.let { prod ->
            registrarMovimientoInterno(
                codigo = prod.codigo,
                nombre = prod.nombre,
                tipo = "SALIDA",
                cantidad = prod.stock,
                motivo = "Eliminación por $responsable"
            )
        }
    }

    private fun registrarMovimientoInterno(
        codigo: String,
        nombre: String,
        tipo: String,
        cantidad: Int,
        motivo: String
    ) {
        val fechaActual = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        val nuevoMovimiento = Movimiento(
            id = "M${System.currentTimeMillis()}",
            codigoProducto = codigo,
            nombreProducto = nombre,
            tipo = tipo,
            cantidad = cantidad,
            motivo = motivo,
            fecha = fechaActual
        )
        _listaMovimientos.value = listOf(nuevoMovimiento) + _listaMovimientos.value
    }

    fun actualizarBusqueda(nuevoTexto: String) {
        _textoBusqueda.value = nuevoTexto
    }

    fun alternarFiltroCritico() {
        _soloStockCritico.value = !_soloStockCritico.value
    }
}
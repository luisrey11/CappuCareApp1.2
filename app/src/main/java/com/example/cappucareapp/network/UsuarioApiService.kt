package com.example.cappucareapp.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

data class LoginRequest(
    val username: String,
    val pin: String
)

data class CrearUsuarioRequest(
    val username: String,
    val pin: String,
    val nombreCompleto: String,
    val rol: String
)

data class UsuarioDto(
    val id: Long,
    val username: String,
    val nombreCompleto: String,
    val rol: String
)

interface UsuarioApiService {
    @POST("usuarios/login")
    suspend fun login(@Body request: LoginRequest): Response<UsuarioDto>

    @POST("usuarios")
    suspend fun crearUsuario(@Body request: CrearUsuarioRequest): Response<UsuarioDto>
}
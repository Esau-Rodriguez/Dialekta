package com.dialekta.app.data.repository

import com.dialekta.app.data.local.DialektaApp
import com.dialekta.app.data.remote.dto.AuthResponseDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface AuthRepository {
    suspend fun login(email: String, password: String): Result<AuthResponseDto>
    suspend fun register(name: String, email: String, password: String): Result<AuthResponseDto>
}

class AuthRepositoryImpl : AuthRepository {
    override suspend fun login(email: String, password: String) = withContext(Dispatchers.IO) {
        runCatching { AuthResponseDto(DialektaApp.store.login(email,password)) }
    }
    override suspend fun register(name: String,email: String,password: String) = withContext(Dispatchers.IO) {
        runCatching { AuthResponseDto(DialektaApp.store.registrar(name,email,password)) }
    }
}

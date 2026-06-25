package com.example.proyecto.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto.data.api.SimpleResponse  // ← Importante
import com.example.proyecto.data.model.User
import com.example.proyecto.data.repository.AuthRepository
import com.example.proyecto.utils.SessionManager
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    private val repo = AuthRepository()

    private val _loginResult = MutableLiveData<Result<User?>>()
    val loginResult: LiveData<Result<User?>> = _loginResult

    private val _registerResult = MutableLiveData<Result<Boolean>>()
    val registerResult: LiveData<Result<Boolean>> = _registerResult

    fun login(email: String, password: String) {
        viewModelScope.launch {
            try {
                val response = repo.login(email, password)
                if (response.success) {
                    _loginResult.value = Result.success(response.user)
                } else {
                    _loginResult.value = Result.failure(Exception(response.message ?: "Error de autenticación"))
                }
            } catch (e: Exception) {
                _loginResult.value = Result.failure(e)
            }
        }
    }

    fun register(nombre: String, email: String, password: String) {
        viewModelScope.launch {
            try {
                val response: SimpleResponse = repo.register(nombre, email, password)
                if (response.success) {
                    _registerResult.value = Result.success(true)
                } else {
                    _registerResult.value = Result.failure(Exception(response.message ?: "Error al registrar"))
                }
            } catch (e: Exception) {
                _registerResult.value = Result.failure(e)
            }
        }
    }

    fun registerAdmin(nombre: String, email: String, password: String, codigo: String) {
        viewModelScope.launch {
            try {
                val response: SimpleResponse = repo.registerAdmin(nombre, email, password, codigo)
                if (response.success) {
                    _registerResult.value = Result.success(true)
                } else {
                    _registerResult.value = Result.failure(Exception(response.message ?: "Error al crear administrador"))
                }
            } catch (e: Exception) {
                _registerResult.value = Result.failure(e)
            }
        }
    }

    fun logout(sessionManager: SessionManager) {
        sessionManager.clear()
    }
}
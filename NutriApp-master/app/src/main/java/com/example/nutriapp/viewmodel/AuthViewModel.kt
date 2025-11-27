package com.example.nutriapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutriapp.data.remote.SupabaseClient
import com.example.nutriapp.data.remote.UserProfile
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val userProfile: UserProfile? = null,
    val error: String? = null
)

class AuthViewModel : ViewModel() {
    private val _authState = MutableStateFlow(AuthState())
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    init {
        checkSession()
    }

    private fun checkSession() = viewModelScope.launch {
        try {
            val session = SupabaseClient.client.auth.currentSessionOrNull()
            if (session != null) {
                loadUserProfile(session.user?.id ?: "")
            }
        } catch (e: Exception) {
            _authState.value = _authState.value.copy(error = e.message)
        }
    }

    fun login(email: String, password: String) = viewModelScope.launch {
        try {
            _authState.value = _authState.value.copy(isLoading = true, error = null)
            
            SupabaseClient.client.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
            
            val userId = SupabaseClient.client.auth.currentUserOrNull()?.id ?: ""
            loadUserProfile(userId)
            
        } catch (e: Exception) {
            _authState.value = _authState.value.copy(
                isLoading = false,
                error = "Error de login: ${e.message}"
            )
        }
    }

    fun signUp(email: String, password: String) = viewModelScope.launch {
        try {
            _authState.value = _authState.value.copy(isLoading = true, error = null)
            
            SupabaseClient.client.auth.signUpWith(Email) {
                this.email = email
                this.password = password
            }
            
            val userId = SupabaseClient.client.auth.currentUserOrNull()?.id ?: ""
            
            // Crear perfil de usuario (por defecto no es admin)
            SupabaseClient.client.from("user_profiles").insert(
                UserProfile(
                    id = userId,
                    email = email,
                    isAdmin = false
                )
            )
            
            loadUserProfile(userId)
            
        } catch (e: Exception) {
            _authState.value = _authState.value.copy(
                isLoading = false,
                error = "Error al registrar: ${e.message}"
            )
        }
    }

    fun createUserAccount(email: String, password: String, isAdmin: Boolean) = viewModelScope.launch {
        try {
            _authState.value = _authState.value.copy(isLoading = true, error = null)
            
            // Solo el admin puede crear cuentas
            if (_authState.value.userProfile?.isAdmin != true) {
                _authState.value = _authState.value.copy(
                    isLoading = false,
                    error = "No tienes permisos para crear cuentas"
                )
                return@launch
            }

            // Crear usuario (esto requiere configuración especial en Supabase)
            // Por simplicidad, creamos el perfil directamente
            SupabaseClient.client.from("user_profiles").insert(
                mapOf(
                    "email" to email,
                    "is_admin" to isAdmin
                )
            )
            
            _authState.value = _authState.value.copy(
                isLoading = false,
                error = null
            )
            
        } catch (e: Exception) {
            _authState.value = _authState.value.copy(
                isLoading = false,
                error = "Error al crear cuenta: ${e.message}"
            )
        }
    }

    private suspend fun loadUserProfile(userId: String) {
        try {
            val profile = SupabaseClient.client
                .from("user_profiles")
                .select {
                    filter {
                        eq("id", userId)
                    }
                }
                .decodeSingle<UserProfile>()
            
            _authState.value = _authState.value.copy(
                isLoading = false,
                isLoggedIn = true,
                userProfile = profile,
                error = null
            )
        } catch (e: Exception) {
            _authState.value = _authState.value.copy(
                isLoading = false,
                error = "Error al cargar perfil: ${e.message}"
            )
        }
    }

    fun logout() = viewModelScope.launch {
        try {
            SupabaseClient.client.auth.signOut()
            _authState.value = AuthState()
        } catch (e: Exception) {
            _authState.value = _authState.value.copy(error = e.message)
        }
    }

    fun clearError() {
        _authState.value = _authState.value.copy(error = null)
    }
}

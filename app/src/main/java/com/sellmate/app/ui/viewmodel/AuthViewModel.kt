package com.sellmate.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sellmate.app.data.local.entity.UserEntity
import com.sellmate.app.data.repository.SellmateRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repository: SellmateRepository
) : ViewModel() {

    val defaultAdminEmail: String = SellmateRepository.DEFAULT_ADMIN_EMAIL
    val defaultAdminPassword: String = SellmateRepository.DEFAULT_ADMIN_PASSWORD

    private val _isBootstrapped = MutableStateFlow(false)
    val isBootstrapped: StateFlow<Boolean> = _isBootstrapped.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun bootstrap() {
        if (_isBootstrapped.value) return
        viewModelScope.launch {
            _isLoading.value = true
            runCatching { repository.bootstrapDefaults() }
                .onSuccess {
                    _error.value = null
                    _isBootstrapped.value = true
                }
                .onFailure {
                    _error.value = it.message ?: "Erreur d'initialisation locale"
                }
            _isLoading.value = false
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            runCatching { repository.login(email, password) }
                .onSuccess { user ->
                    if (user == null) {
                        _error.value = "Identifiants invalides"
                    } else {
                        _error.value = null
                        _currentUser.value = user
                    }
                }
                .onFailure {
                    _error.value = it.message ?: "Erreur de connexion"
                }
            _isLoading.value = false
        }
    }

    fun logout() {
        _currentUser.value = null
    }
}

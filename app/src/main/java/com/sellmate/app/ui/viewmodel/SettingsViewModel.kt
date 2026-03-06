package com.sellmate.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sellmate.app.data.local.entity.CategoryEntity
import com.sellmate.app.data.local.entity.UserEntity
import com.sellmate.app.data.repository.SellmateRepository
import com.sellmate.app.domain.model.UserRole
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val repository: SellmateRepository
) : ViewModel() {

    val categories: StateFlow<List<CategoryEntity>> = repository.observeAllCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val users: StateFlow<List<UserEntity>> = repository.observeUsers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun saveCategory(code: String, label: String) {
        viewModelScope.launch {
            runCatching { repository.saveCategory(code, label) }
                .onSuccess {
                    _message.value = "Catégorie enregistrée"
                    _error.value = null
                }
                .onFailure { _error.value = it.message }
        }
    }

    fun disableOrDeleteCategory(code: String) {
        viewModelScope.launch {
            runCatching { repository.disableOrDeleteCategory(code) }
                .onSuccess {
                    _message.value = "Catégorie supprimée/désactivée"
                    _error.value = null
                }
                .onFailure { _error.value = it.message }
        }
    }

    fun createUser(email: String, password: String, role: UserRole) {
        viewModelScope.launch {
            runCatching { repository.createUser(email, password, role) }
                .onSuccess {
                    _message.value = "Utilisateur créé (${role.name})"
                    _error.value = null
                }
                .onFailure { _error.value = it.message }
        }
    }
}

package com.sellmate.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sellmate.app.data.local.ArticleWithRelations
import com.sellmate.app.data.local.entity.LotEntity
import com.sellmate.app.data.repository.SellmateRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LotViewModel(
    private val repository: SellmateRepository
) : ViewModel() {

    val lots: StateFlow<List<LotEntity>> = repository.observeLots()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val articles: StateFlow<List<ArticleWithRelations>> = repository.observeCatalog(
        searchText = "",
        categoryCode = null,
        status = null,
        publishedOn = null,
        minTargetPriceCents = null,
        maxTargetPriceCents = null
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun createLot(name: String, totalCostCents: Int, quantity: Int) {
        viewModelScope.launch {
            runCatching { repository.createLot(name, totalCostCents, quantity) }
                .onSuccess {
                    _message.value = "Lot créé"
                    _error.value = null
                }
                .onFailure { _error.value = it.message }
        }
    }

    fun allocateAutomatically(lotId: Long, articleIds: List<Long>) {
        viewModelScope.launch {
            runCatching { repository.allocateLotAutomatically(lotId, articleIds) }
                .onSuccess {
                    _message.value = "Allocation automatique appliquée"
                    _error.value = null
                }
                .onFailure { _error.value = it.message }
        }
    }

    fun allocateManually(lotId: Long, allocations: Map<Long, Int>) {
        viewModelScope.launch {
            runCatching { repository.allocateLotManually(lotId, allocations) }
                .onSuccess {
                    _message.value = "Allocation manuelle appliquée"
                    _error.value = null
                }
                .onFailure { _error.value = it.message }
        }
    }
}

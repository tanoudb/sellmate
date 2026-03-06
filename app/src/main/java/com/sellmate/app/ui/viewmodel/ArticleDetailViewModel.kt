package com.sellmate.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sellmate.app.data.local.ArticleWithRelations
import com.sellmate.app.data.repository.SellmateRepository
import com.sellmate.app.domain.model.ArticleStatus
import com.sellmate.app.domain.model.Platform
import com.sellmate.app.domain.model.labelFr
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ArticleDetailViewModel(
    private val repository: SellmateRepository
) : ViewModel() {

    private val articleId = MutableStateFlow<Long?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val article: StateFlow<ArticleWithRelations?> = articleId
        .filterNotNull()
        .flatMapLatest { id -> repository.observeArticleById(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun setArticleId(id: Long) {
        if (id > 0) articleId.value = id
    }

    fun updateStatus(status: ArticleStatus) {
        val id = articleId.value ?: return
        viewModelScope.launch {
            runCatching { repository.updateArticleStatus(id, status) }
                .onSuccess {
                    _message.value = "Statut mis à jour: ${status.labelFr()}"
                    _error.value = null
                }
                .onFailure { _error.value = it.message }
        }
    }

    fun republish(platform: Platform, priceCents: Int) {
        val id = articleId.value ?: return
        viewModelScope.launch {
            runCatching { repository.registerPublication(id, platform, priceCents) }
                .onSuccess {
                    _message.value = "Annonce republiée sur ${platform.labelFr()}"
                    _error.value = null
                }
                .onFailure { _error.value = it.message }
        }
    }

    fun markSold(platform: Platform, soldPriceCents: Int) {
        val id = articleId.value ?: return
        viewModelScope.launch {
            runCatching { repository.registerSale(id, soldPriceCents, platform) }
                .onSuccess {
                    _message.value = "Article marqué vendu (${platform.labelFr()})"
                    _error.value = null
                }
                .onFailure { _error.value = it.message }
        }
    }

    fun archiveOrDelete() {
        val id = articleId.value ?: return
        viewModelScope.launch {
            runCatching { repository.archiveOrDeleteArticle(id) }
                .onSuccess {
                    _message.value = "Article supprimé/archivé selon règle métier"
                    _error.value = null
                }
                .onFailure { _error.value = it.message }
        }
    }
}

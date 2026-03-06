package com.sellmate.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sellmate.app.data.local.ArticleWithRelations
import com.sellmate.app.data.local.entity.CategoryEntity
import com.sellmate.app.data.repository.SellmateRepository
import com.sellmate.app.domain.model.ArticleCondition
import com.sellmate.app.domain.model.ArticleStatus
import com.sellmate.app.domain.model.Platform
import com.sellmate.app.domain.model.labelFr
import com.sellmate.app.domain.usecase.ExportPayload
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class CatalogSort {
    DATE_DESC,
    TARGET_PRICE_DESC,
    MARGIN_DESC,
    STATUS
}

data class CatalogFilters(
    val searchText: String = "",
    val categoryCode: String? = null,
    val status: ArticleStatus? = null,
    val publishedOn: Platform? = null,
    val minTargetPriceCents: Int? = null,
    val maxTargetPriceCents: Int? = null,
    val sortBy: CatalogSort = CatalogSort.DATE_DESC
)

class CatalogViewModel(
    private val repository: SellmateRepository
) : ViewModel() {

    private val filters = MutableStateFlow(CatalogFilters())

    val categories: StateFlow<List<CategoryEntity>> = repository.observeCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val articles: StateFlow<List<ArticleWithRelations>> = filters
        .flatMapLatest { current ->
            repository.observeCatalog(
                searchText = current.searchText,
                categoryCode = current.categoryCode,
                status = current.status,
                publishedOn = current.publishedOn,
                minTargetPriceCents = current.minTargetPriceCents,
                maxTargetPriceCents = current.maxTargetPriceCents
            )
                .map { rows ->
                    when (current.sortBy) {
                        CatalogSort.DATE_DESC -> rows
                        CatalogSort.TARGET_PRICE_DESC -> rows.sortedByDescending {
                            it.listingPrices.maxOfOrNull { lp -> lp.targetPriceCents } ?: 0
                        }
                        CatalogSort.MARGIN_DESC -> rows.sortedByDescending {
                            val bestPrice = it.listingPrices.maxOfOrNull { lp -> lp.targetPriceCents } ?: 0
                            bestPrice - it.article.purchasePriceCents
                        }
                        CatalogSort.STATUS -> rows.sortedBy { it.article.status.name }
                    }
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _exportPreview = MutableStateFlow<ExportPayload?>(null)
    val exportPreview: StateFlow<ExportPayload?> = _exportPreview.asStateFlow()

    private val _exportInfo = MutableStateFlow<String?>(null)
    val exportInfo: StateFlow<String?> = _exportInfo.asStateFlow()

    private val _bulkExportText = MutableStateFlow<String?>(null)
    val bulkExportText: StateFlow<String?> = _bulkExportText.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _createdArticleId = MutableStateFlow<Long?>(null)
    val createdArticleId: StateFlow<Long?> = _createdArticleId.asStateFlow()

    fun updateSearch(value: String) {
        filters.value = filters.value.copy(searchText = value)
    }

    fun updateCategory(value: String?) {
        filters.value = filters.value.copy(categoryCode = value)
    }

    fun updateStatus(value: ArticleStatus?) {
        filters.value = filters.value.copy(status = value)
    }

    fun updatePublishedOn(value: Platform?) {
        filters.value = filters.value.copy(publishedOn = value)
    }

    fun updateMinTargetPrice(valueCents: Int?) {
        filters.value = filters.value.copy(minTargetPriceCents = valueCents)
    }

    fun updateMaxTargetPrice(valueCents: Int?) {
        filters.value = filters.value.copy(maxTargetPriceCents = valueCents)
    }

    fun updateSort(value: CatalogSort) {
        filters.value = filters.value.copy(sortBy = value)
    }

    fun createArticle(
        title: String,
        description: String,
        categoryCode: String,
        condition: ArticleCondition,
        internalNotes: String,
        purchasePriceCents: Int,
        photoUris: List<String>
    ) {
        viewModelScope.launch {
            runCatching {
                repository.createArticle(
                    SellmateRepository.NewArticleInput(
                        title = title,
                        description = description,
                        categoryCode = categoryCode,
                        condition = condition,
                        internalNotes = internalNotes,
                        purchasePriceCents = purchasePriceCents,
                        photoUris = photoUris
                    )
                )
            }.onSuccess {
                _error.value = null
                _createdArticleId.value = it
            }.onFailure {
                _error.value = it.message
            }
        }
    }

    fun consumeCreatedArticle() {
        _createdArticleId.value = null
    }

    fun setPrices(articleId: Long, lebc: Int?, ebay: Int?, vinted: Int?) {
        viewModelScope.launch {
            val map = buildMap {
                lebc?.let { put(Platform.LEBONCOIN, it) }
                ebay?.let { put(Platform.EBAY, it) }
                vinted?.let { put(Platform.VINTED, it) }
            }
            repository.upsertListingPrices(articleId, map)
        }
    }

    fun buildExport(articleId: Long, platform: Platform) {
        viewModelScope.launch {
            runCatching { repository.buildExportPreview(articleId, platform) }
                .onSuccess {
                    _exportPreview.value = it.payload
                    _exportInfo.value = "Marge brute: ${it.marginGrossCents / 100.0}€ (${"%.1f".format(it.marginPercent)}%)"
                    _error.value = null
                }
                .onFailure {
                    _error.value = it.message
                    _exportPreview.value = null
                    _exportInfo.value = null
                }
        }
    }

    fun buildBulkExport(articleIds: List<Long>, platform: Platform) {
        if (articleIds.isEmpty()) {
            _error.value = "Aucun article sélectionné"
            return
        }

        viewModelScope.launch {
            val blocks = mutableListOf<String>()
            var ok = 0
            var ko = 0

            articleIds.forEach { id ->
                runCatching { repository.buildExportPreview(id, platform) }
                    .onSuccess {
                        ok += 1
                        blocks += buildString {
                            appendLine("=== ARTICLE #$id ===")
                            appendLine(it.payload.title)
                            appendLine()
                            appendLine(it.payload.description)
                            appendLine()
                            appendLine("Catégorie: ${it.payload.categoryNativeHint}")
                            appendLine("Prix: ${it.payload.priceLabel}")
                            appendLine("Photos:")
                            it.payload.photoUris.forEach { uri -> appendLine(uri) }
                        }
                    }
                    .onFailure {
                        ko += 1
                        blocks += "=== ARTICLE #$id ===\nErreur: ${it.message}"
                    }
            }

            _bulkExportText.value = blocks.joinToString("\n\n")
            _exportInfo.value = "Export lot terminé: $ok ok, $ko en erreur"
            _error.value = null
        }
    }

    fun markAsPublished(articleId: Long, platform: Platform, priceCents: Int) {
        viewModelScope.launch {
            runCatching {
                repository.registerPublication(articleId, platform, priceCents)
            }.onSuccess {
                _exportInfo.value = "Annonce marquée comme publiée sur ${platform.labelFr()}"
                _error.value = null
            }.onFailure {
                _error.value = it.message
            }
        }
    }

    fun markManyAsPublished(articleIds: List<Long>, platform: Platform, priceCents: Int) {
        if (articleIds.isEmpty()) {
            _error.value = "Aucun article sélectionné"
            return
        }

        viewModelScope.launch {
            var ok = 0
            var ko = 0
            articleIds.forEach { id ->
                runCatching { repository.registerPublication(id, platform, priceCents) }
                    .onSuccess { ok += 1 }
                    .onFailure { ko += 1 }
            }
            _exportInfo.value = "Publication lot: $ok ok, $ko erreur(s)"
            _error.value = null
        }
    }

    fun markAsSold(articleId: Long, platform: Platform, priceCents: Int) {
        viewModelScope.launch {
            runCatching {
                repository.registerSale(articleId, priceCents, platform)
            }.onSuccess {
                _exportInfo.value = "Vente enregistrée sur ${platform.labelFr()}"
                _error.value = null
            }.onFailure {
                _error.value = it.message
            }
        }
    }

    fun markManyAsSold(articleIds: List<Long>, platform: Platform, soldPriceCents: Int) {
        if (articleIds.isEmpty()) {
            _error.value = "Aucun article sélectionné"
            return
        }

        viewModelScope.launch {
            var ok = 0
            var ko = 0
            articleIds.forEach { id ->
                runCatching { repository.registerSale(id, soldPriceCents, platform) }
                    .onSuccess { ok += 1 }
                    .onFailure { ko += 1 }
            }
            _exportInfo.value = "Vente lot: $ok ok, $ko erreur(s)"
            _error.value = null
        }
    }
}

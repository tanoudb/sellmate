package com.sellmate.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sellmate.app.data.local.StatsSnapshot
import com.sellmate.app.data.repository.SellmateRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StatsViewModel(
    private val repository: SellmateRepository
) : ViewModel() {

    private val _snapshot = MutableStateFlow(
        StatsSnapshot(
            inStockCount = 0,
            publishedCount = 0,
            soldCount = 0,
            archivedCount = 0,
            totalCount = 0,
            totalInvestedCents = 0,
            totalSoldAfterNegoCents = 0,
            estimatedNetProfitCents = 0,
            totalListedBeforeNegoCents = 0,
            negotiationDeltaCents = 0,
            negotiatedSalesCount = 0
        )
    )
    val snapshot: StateFlow<StatsSnapshot> = _snapshot.asStateFlow()

    fun refresh() {
        viewModelScope.launch {
            _snapshot.value = repository.statsSnapshot()
        }
    }
}

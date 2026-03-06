package com.sellmate.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sellmate.app.data.local.DashboardSnapshot
import com.sellmate.app.data.repository.SellmateRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val repository: SellmateRepository
) : ViewModel() {

    private val _snapshot = MutableStateFlow(
        DashboardSnapshot(
            totalInvestedCents = 0,
            totalSoldCents = 0,
            estimatedNetProfitCents = 0,
            stockRotationRate = 0.0
        )
    )
    val snapshot: StateFlow<DashboardSnapshot> = _snapshot.asStateFlow()

    fun refresh() {
        viewModelScope.launch {
            _snapshot.value = repository.dashboardSnapshot()
        }
    }
}

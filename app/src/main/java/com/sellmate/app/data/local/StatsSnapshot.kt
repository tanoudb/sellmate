package com.sellmate.app.data.local

data class StatsSnapshot(
    val inStockCount: Long,
    val publishedCount: Long,
    val soldCount: Long,
    val archivedCount: Long,
    val totalCount: Long,
    val totalInvestedCents: Long,
    val totalSoldAfterNegoCents: Long,
    val estimatedNetProfitCents: Long,
    val totalListedBeforeNegoCents: Long,
    val negotiationDeltaCents: Long,
    val negotiatedSalesCount: Long
)

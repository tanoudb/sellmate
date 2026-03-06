package com.sellmate.app.data.local

data class DashboardSnapshot(
    val totalInvestedCents: Long,
    val totalSoldCents: Long,
    val estimatedNetProfitCents: Long,
    val stockRotationRate: Double
)

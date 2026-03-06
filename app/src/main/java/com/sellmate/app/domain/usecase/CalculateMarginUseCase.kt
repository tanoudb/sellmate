package com.sellmate.app.domain.usecase

class CalculateMarginUseCase {

    data class MarginResult(
        val grossMarginCents: Int,
        val marginPercent: Double
    )

    fun execute(purchasePriceCents: Int, salePriceCents: Int): MarginResult {
        if (purchasePriceCents <= 0) {
            return MarginResult(
                grossMarginCents = salePriceCents,
                marginPercent = 0.0
            )
        }

        val gross = salePriceCents - purchasePriceCents
        val percent = (gross.toDouble() / purchasePriceCents.toDouble()) * 100.0

        return MarginResult(
            grossMarginCents = gross,
            marginPercent = percent
        )
    }
}

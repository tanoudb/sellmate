package com.sellmate.app.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Test

class CalculateMarginUseCaseTest {

    private val useCase = CalculateMarginUseCase()

    @Test
    fun `computes gross and percent margin`() {
        val result = useCase.execute(purchasePriceCents = 2000, salePriceCents = 3500)
        assertEquals(1500, result.grossMarginCents)
        assertEquals(75.0, result.marginPercent, 0.001)
    }

    @Test
    fun `handles zero purchase without division crash`() {
        val result = useCase.execute(purchasePriceCents = 0, salePriceCents = 2000)
        assertEquals(2000, result.grossMarginCents)
        assertEquals(0.0, result.marginPercent, 0.001)
    }
}

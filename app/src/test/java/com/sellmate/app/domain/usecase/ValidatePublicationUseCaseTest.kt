package com.sellmate.app.domain.usecase

import org.junit.Assert.assertTrue
import org.junit.Test

class ValidatePublicationUseCaseTest {

    private val useCase = ValidatePublicationUseCase()

    @Test
    fun `accepts zero purchase price`() {
        val result = useCase.execute(purchasePriceCents = 0, photoCount = 2)
        assertTrue(result is ValidatePublicationUseCase.Result.Valid)
    }

    @Test
    fun `rejects negative purchase price`() {
        val result = useCase.execute(purchasePriceCents = -1, photoCount = 2)
        assertTrue(result is ValidatePublicationUseCase.Result.Invalid)
    }

    @Test
    fun `rejects article without photo`() {
        val result = useCase.execute(purchasePriceCents = 1000, photoCount = 0)
        assertTrue(result is ValidatePublicationUseCase.Result.Invalid)
    }

    @Test
    fun `accepts valid export inputs`() {
        val result = useCase.execute(purchasePriceCents = 1000, photoCount = 1)
        assertTrue(result is ValidatePublicationUseCase.Result.Valid)
    }
}

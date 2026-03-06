package com.sellmate.app.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Test

class GenerateReferenceUseCaseTest {

    private val useCase = GenerateReferenceUseCase()

    @Test
    fun `creates first sequence when empty`() {
        val result = useCase.execute("LIV", emptyList())
        assertEquals("LIV001", result)
    }

    @Test
    fun `increments highest known reference`() {
        val result = useCase.execute("VET", listOf("VET001", "VET007", "VET003"))
        assertEquals("VET008", result)
    }
}

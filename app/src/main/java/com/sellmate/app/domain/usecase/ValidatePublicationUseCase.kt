package com.sellmate.app.domain.usecase

class ValidatePublicationUseCase {

    sealed class Result {
        data object Valid : Result()
        data class Invalid(val reason: String) : Result()
    }

    fun execute(purchasePriceCents: Int, photoCount: Int): Result {
        if (purchasePriceCents < 0) {
            return Result.Invalid("Prix d'achat invalide")
        }

        if (photoCount < 1) {
            return Result.Invalid("Minimum 1 photo requise pour l'export")
        }

        return Result.Valid
    }
}

package com.sellmate.app.domain.usecase

class GenerateReferenceUseCase {

    fun execute(categoryCode: String, existingReferences: List<String>): String {
        val prefix = categoryCode.trim().uppercase()
        val nextSequence = (existingReferences
            .mapNotNull { reference -> extractSequence(reference, prefix) }
            .maxOrNull() ?: 0) + 1

        return "$prefix${nextSequence.toString().padStart(3, '0')}"
    }

    private fun extractSequence(reference: String, prefix: String): Int? {
        val normalized = reference.trim().uppercase()
        val escapedPrefix = Regex.escape(prefix)
        val regex = Regex("^$escapedPrefix\\s*-?\\s*(\\d+)$")
        val match = regex.matchEntire(normalized)
        return match?.groupValues?.get(1)?.toIntOrNull()
    }
}

package com.sellmate.app.domain.usecase

import com.sellmate.app.domain.model.Platform

data class ExportPayload(
    val title: String,
    val description: String,
    val categoryNativeHint: String,
    val priceLabel: String,
    val photoUris: List<String>
)

class FormatExportUseCase {

    fun execute(
        platform: Platform,
        title: String,
        description: String,
        categoryCode: String,
        priceCents: Int,
        photoUris: List<String>
    ): ExportPayload {
        val maxTitleLength = when (platform) {
            Platform.LEBONCOIN -> 70
            Platform.EBAY -> 80
            Platform.VINTED -> 70
        }

        return ExportPayload(
            title = title.take(maxTitleLength),
            description = description.trim(),
            categoryNativeHint = mapCategory(platform, categoryCode),
            priceLabel = formatPrice(priceCents),
            photoUris = photoUris
        )
    }

    private fun mapCategory(platform: Platform, code: String): String {
        return when (platform) {
            Platform.LEBONCOIN -> "LBC::$code"
            Platform.EBAY -> "EBAY::$code"
            Platform.VINTED -> "VINTED::$code"
        }
    }

    private fun formatPrice(priceCents: Int): String {
        val euros = priceCents / 100
        val cents = (priceCents % 100).toString().padStart(2, '0')
        return "$euros,$cents €"
    }
}

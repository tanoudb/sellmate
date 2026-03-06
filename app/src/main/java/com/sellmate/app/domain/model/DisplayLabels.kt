package com.sellmate.app.domain.model

fun Platform.labelFr(): String {
    return when (this) {
        Platform.LEBONCOIN -> "LeBonCoin"
        Platform.EBAY -> "eBay"
        Platform.VINTED -> "Vinted"
    }
}

fun ArticleStatus.labelFr(): String {
    return when (this) {
        ArticleStatus.IN_STOCK -> "En stock"
        ArticleStatus.PUBLISHED -> "Publié"
        ArticleStatus.SOLD -> "Vendu"
        ArticleStatus.ARCHIVED -> "Archivé"
    }
}

fun ArticleCondition.labelFr(): String {
    return when (this) {
        ArticleCondition.NEW -> "Neuf"
        ArticleCondition.LIKE_NEW -> "Comme neuf"
        ArticleCondition.GOOD -> "Bon état"
        ArticleCondition.FAIR -> "État correct"
        ArticleCondition.POOR -> "État usé"
    }
}

fun UserRole.labelFr(): String {
    return when (this) {
        UserRole.ADMIN -> "Admin"
        UserRole.SELLER -> "Vendeur"
    }
}

package com.sellmate.app.data.local

import androidx.room.Embedded
import androidx.room.Relation
import com.sellmate.app.data.local.entity.ArticleEntity
import com.sellmate.app.data.local.entity.ListingPriceEntity
import com.sellmate.app.data.local.entity.PhotoEntity
import com.sellmate.app.data.local.entity.PublicationEntity

data class ArticleWithRelations(
    @Embedded val article: ArticleEntity,
    @Relation(parentColumn = "id", entityColumn = "articleId")
    val photos: List<PhotoEntity>,
    @Relation(parentColumn = "id", entityColumn = "articleId")
    val listingPrices: List<ListingPriceEntity>,
    @Relation(parentColumn = "id", entityColumn = "articleId")
    val publications: List<PublicationEntity>
)

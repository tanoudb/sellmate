package com.sellmate.app.data.local

import androidx.room.TypeConverter
import com.sellmate.app.domain.model.ArticleCondition
import com.sellmate.app.domain.model.ArticleStatus
import com.sellmate.app.domain.model.Platform
import com.sellmate.app.domain.model.UserRole

class EnumConverters {

    @TypeConverter
    fun toArticleStatus(value: String): ArticleStatus = ArticleStatus.valueOf(value)

    @TypeConverter
    fun fromArticleStatus(value: ArticleStatus): String = value.name

    @TypeConverter
    fun toUserRole(value: String): UserRole = UserRole.valueOf(value)

    @TypeConverter
    fun fromUserRole(value: UserRole): String = value.name

    @TypeConverter
    fun toPlatform(value: String): Platform = Platform.valueOf(value)

    @TypeConverter
    fun fromPlatform(value: Platform): String = value.name

    @TypeConverter
    fun toArticleCondition(value: String): ArticleCondition = ArticleCondition.valueOf(value)

    @TypeConverter
    fun fromArticleCondition(value: ArticleCondition): String = value.name
}

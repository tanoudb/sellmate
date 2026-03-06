package com.sellmate.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.sellmate.app.data.local.dao.ArticleDao
import com.sellmate.app.data.local.dao.CategoryDao
import com.sellmate.app.data.local.dao.ListingPriceDao
import com.sellmate.app.data.local.dao.LotDao
import com.sellmate.app.data.local.dao.PhotoDao
import com.sellmate.app.data.local.dao.PublicationDao
import com.sellmate.app.data.local.dao.UserDao
import com.sellmate.app.data.local.entity.ArticleEntity
import com.sellmate.app.data.local.entity.CategoryEntity
import com.sellmate.app.data.local.entity.ListingPriceEntity
import com.sellmate.app.data.local.entity.LotAllocationEntity
import com.sellmate.app.data.local.entity.LotEntity
import com.sellmate.app.data.local.entity.PhotoEntity
import com.sellmate.app.data.local.entity.PublicationEntity
import com.sellmate.app.data.local.entity.UserEntity

@Database(
    entities = [
        CategoryEntity::class,
        ArticleEntity::class,
        PhotoEntity::class,
        LotEntity::class,
        LotAllocationEntity::class,
        ListingPriceEntity::class,
        PublicationEntity::class,
        UserEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(EnumConverters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun categoryDao(): CategoryDao
    abstract fun articleDao(): ArticleDao
    abstract fun photoDao(): PhotoDao
    abstract fun listingPriceDao(): ListingPriceDao
    abstract fun publicationDao(): PublicationDao
    abstract fun lotDao(): LotDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sellmate.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

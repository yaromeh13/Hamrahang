package ir.hamrahang.tv.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import ir.hamrahang.tv.data.local.entity.HomeFeedCacheEntity
import ir.hamrahang.tv.data.local.entity.HomeFeedItemEntity

@Dao
interface HomeFeedDao {

    @Query("SELECT * FROM home_feed_items WHERE feedKey = :feedKey ORDER BY position ASC")
    suspend fun getItems(feedKey: String): List<HomeFeedItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<HomeFeedItemEntity>)

    @Query("DELETE FROM home_feed_items WHERE feedKey = :feedKey")
    suspend fun deleteItems(feedKey: String)

    @Query("SELECT * FROM home_feed_cache WHERE feedKey = :feedKey LIMIT 1")
    suspend fun getCache(feedKey: String): HomeFeedCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putCache(cache: HomeFeedCacheEntity)

    @Transaction
    suspend fun replaceFeed(
        feedKey: String,
        items: List<HomeFeedItemEntity>,
        cache: HomeFeedCacheEntity
    ) {
        deleteItems(feedKey)
        if (items.isNotEmpty()) insertItems(items)
        putCache(cache)
    }
}

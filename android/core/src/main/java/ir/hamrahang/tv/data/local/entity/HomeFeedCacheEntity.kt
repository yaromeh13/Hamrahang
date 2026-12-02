package ir.hamrahang.tv.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "home_feed_cache")
data class HomeFeedCacheEntity(
    @PrimaryKey val feedKey: String,
    val lastFetchedAt: Long
)

package ir.hamrahang.tv.data.local.entity

import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "home_feed_items",
    primaryKeys = ["feedKey", "position"],
    indices = [Index(value = ["feedKey"])]
)
data class HomeFeedItemEntity(
    val feedKey: String,
    val position: Int,
    val type: String,
    val contentId: String
)

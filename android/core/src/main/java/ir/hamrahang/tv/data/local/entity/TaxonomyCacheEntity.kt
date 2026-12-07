package ir.hamrahang.tv.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "taxonomy_cache")
data class TaxonomyCacheEntity(
    @PrimaryKey val key: String,
    val data: String,
    val lastFetchedAt: Long
)

package ir.hamrahang.tv.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import ir.hamrahang.tv.data.local.entity.TaxonomyCacheEntity

@Dao
interface TaxonomyCacheDao {
    @Query("SELECT * FROM taxonomy_cache WHERE key = :key LIMIT 1")
    suspend fun get(key: String): TaxonomyCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(entity: TaxonomyCacheEntity)

    @Query("DELETE FROM taxonomy_cache")
    suspend fun clear()
}

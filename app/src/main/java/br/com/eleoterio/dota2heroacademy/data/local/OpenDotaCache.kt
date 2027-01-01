package br.com.eleoterio.dota2heroacademy.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase

@Entity(tableName = "opendota_cache")
data class CachedOpenDotaResponse(
    @PrimaryKey val cacheKey: String,
    val json: String,
    val fetchedAtMillis: Long
)

@Dao
interface OpenDotaCacheDao {
    @Query("SELECT * FROM opendota_cache WHERE cacheKey = :key")
    suspend fun get(key: String): CachedOpenDotaResponse?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(response: CachedOpenDotaResponse)
}

@Database(entities = [CachedOpenDotaResponse::class], version = 1, exportSchema = false)
abstract class OpenDotaDatabase : RoomDatabase() {
    abstract fun cacheDao(): OpenDotaCacheDao
}

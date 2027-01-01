package br.com.eleoterio.dota2heroacademy.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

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

@Entity(tableName = "user_state")
data class UserStateEntity(
    @PrimaryKey val key: String,
    val dataJson: String
)

@Dao
interface UserStateDao {
    @Query("SELECT * FROM user_state WHERE `key` = 'profile'")
    fun observeProfile(): Flow<UserStateEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(state: UserStateEntity)
}

@Database(
    entities = [CachedOpenDotaResponse::class, UserStateEntity::class],
    version = 2,
    exportSchema = false
)
abstract class OpenDotaDatabase : RoomDatabase() {
    abstract fun cacheDao(): OpenDotaCacheDao
    abstract fun userStateDao(): UserStateDao
}

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL(
            "CREATE TABLE IF NOT EXISTS `user_state` (`key` TEXT NOT NULL, `dataJson` TEXT NOT NULL, PRIMARY KEY(`key`))"
        )
    }
}

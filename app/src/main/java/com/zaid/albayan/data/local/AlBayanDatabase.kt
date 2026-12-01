package com.zaid.albayan.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: String, // "{surahId}:{ayahNumber}"
    val surahId: Int,
    val surahNameAr: String,
    val ayahNumber: Int,
    val ayahText: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorite_surahs")
data class FavoriteSurahEntity(
    @PrimaryKey val surahId: Int,
    val surahNameAr: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorite_hadiths")
data class FavoriteHadithEntity(
    @PrimaryKey val hadithId: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "recent_activity")
data class RecentActivityEntity(
    @PrimaryKey val id: String, // "AUDIO_{surahId}" or "READ_{surahId}"
    val titleAr: String,
    val subtitleAr: String,
    val surahId: Int,
    val isAudio: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "adhkar_progress")
data class AdhkarProgressEntity(
    @PrimaryKey val dhikrId: Int,
    val currentCount: Int,
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface AlBayanDao {
    @Query("SELECT * FROM bookmarks ORDER BY timestamp DESC")
    fun getAllBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks ORDER BY timestamp DESC")
    suspend fun getAllBookmarksOnce(): List<BookmarkEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmark(id: String)

    @Query("SELECT * FROM favorite_surahs ORDER BY surahId ASC")
    fun getAllFavoriteSurahs(): Flow<List<FavoriteSurahEntity>>

    @Query("SELECT * FROM favorite_surahs ORDER BY surahId ASC")
    suspend fun getAllFavoriteSurahsOnce(): List<FavoriteSurahEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavoriteSurah(entity: FavoriteSurahEntity)

    @Query("DELETE FROM favorite_surahs WHERE surahId = :surahId")
    suspend fun deleteFavoriteSurah(surahId: Int)

    @Query("SELECT * FROM favorite_hadiths")
    fun getAllFavoriteHadiths(): Flow<List<FavoriteHadithEntity>>

    @Query("SELECT * FROM favorite_hadiths")
    suspend fun getAllFavoriteHadithsOnce(): List<FavoriteHadithEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavoriteHadith(entity: FavoriteHadithEntity)

    @Query("DELETE FROM favorite_hadiths WHERE hadithId = :hadithId")
    suspend fun deleteFavoriteHadith(hadithId: Int)

    @Query("SELECT * FROM recent_activity ORDER BY timestamp DESC LIMIT 10")
    fun getRecentActivities(): Flow<List<RecentActivityEntity>>

    @Query("SELECT * FROM recent_activity ORDER BY timestamp DESC LIMIT 20")
    suspend fun getRecentActivitiesOnce(): List<RecentActivityEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecentActivity(activity: RecentActivityEntity)

    @Query("SELECT * FROM adhkar_progress")
    fun getAllAdhkarProgress(): Flow<List<AdhkarProgressEntity>>

    @Query("SELECT * FROM adhkar_progress")
    suspend fun getAllAdhkarProgressOnce(): List<AdhkarProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAdhkarProgress(progress: AdhkarProgressEntity)

    @Query("DELETE FROM adhkar_progress")
    suspend fun resetAllAdhkarProgress()

    @Query("DELETE FROM bookmarks")
    suspend fun clearBookmarks()

    @Query("DELETE FROM favorite_surahs")
    suspend fun clearFavoriteSurahs()

    @Query("DELETE FROM favorite_hadiths")
    suspend fun clearFavoriteHadiths()

    @Query("DELETE FROM recent_activity")
    suspend fun clearRecentActivities()
}

@Database(
    entities = [
        BookmarkEntity::class,
        FavoriteSurahEntity::class,
        FavoriteHadithEntity::class,
        RecentActivityEntity::class,
        AdhkarProgressEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AlBayanDatabase : RoomDatabase() {
    abstract fun dao(): AlBayanDao

    companion object {
        @Volatile
        private var INSTANCE: AlBayanDatabase? = null

        fun getDatabase(context: Context): AlBayanDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AlBayanDatabase::class.java,
                    "al_bayan_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}

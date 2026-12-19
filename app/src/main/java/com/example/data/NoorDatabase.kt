package com.example.data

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
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "favorite_surahs")
data class FavoriteSurahEntity(
  @PrimaryKey val surahNumber: Int,
  val addedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "favorite_reciters")
data class FavoriteReciterEntity(
  @PrimaryKey val reciterId: String,
  val addedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "queue_items")
data class QueueItemEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val surahNumber: Int,
  val reciterId: String,
  val position: Int,
  val offlinePath: String? = null,
  val isDownloaded: Boolean = false,
  val addedAt: Long = System.currentTimeMillis(),
)

@Dao
interface NoorDao {
  @Query("SELECT * FROM favorite_surahs ORDER BY surahNumber ASC")
  fun observeFavoriteSurahs(): Flow<List<FavoriteSurahEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertFavoriteSurah(entity: FavoriteSurahEntity)

  @Query("DELETE FROM favorite_surahs WHERE surahNumber = :surahNumber")
  suspend fun deleteFavoriteSurah(surahNumber: Int)

  @Query("SELECT * FROM favorite_reciters ORDER BY addedAt DESC")
  fun observeFavoriteReciters(): Flow<List<FavoriteReciterEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertFavoriteReciter(entity: FavoriteReciterEntity)

  @Query("DELETE FROM favorite_reciters WHERE reciterId = :reciterId")
  suspend fun deleteFavoriteReciter(reciterId: String)

  @Query("SELECT * FROM queue_items ORDER BY position ASC, id ASC")
  fun observeQueue(): Flow<List<QueueItemEntity>>

  @Query("SELECT * FROM queue_items ORDER BY position ASC, id ASC")
  suspend fun getQueueSnapshot(): List<QueueItemEntity>

  @Query("SELECT * FROM queue_items WHERE surahNumber = :surahNumber AND reciterId = :reciterId LIMIT 1")
  suspend fun findQueueItem(surahNumber: Int, reciterId: String): QueueItemEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertQueueItem(item: QueueItemEntity): Long

  @Update
  suspend fun updateQueueItems(items: List<QueueItemEntity>)

  @Query("UPDATE queue_items SET offlinePath = :path, isDownloaded = :downloaded WHERE id = :id")
  suspend fun updateDownloadState(id: Long, path: String?, downloaded: Boolean)

  @Query("UPDATE queue_items SET offlinePath = :path, isDownloaded = :downloaded WHERE surahNumber = :surahNumber AND reciterId = :reciterId")
  suspend fun updateDownloadStateByTrack(surahNumber: Int, reciterId: String, path: String?, downloaded: Boolean)

  @Query("DELETE FROM queue_items WHERE id = :id")
  suspend fun deleteQueueItem(id: Long)

  @Query("DELETE FROM queue_items")
  suspend fun clearQueue()

  @Transaction
  suspend fun reorderQueue(orderedIds: List<Long>) {
    val current = getQueueSnapshot().associateBy { it.id }
    val updated = orderedIds.mapIndexedNotNull { index, id ->
      current[id]?.copy(position = index)
    }
    if (updated.isNotEmpty()) {
      updateQueueItems(updated)
    }
  }
}

@Database(
  entities = [FavoriteSurahEntity::class, FavoriteReciterEntity::class, QueueItemEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class NoorDatabase : RoomDatabase() {
  abstract fun noorDao(): NoorDao

  companion object {
    @Volatile
    private var INSTANCE: NoorDatabase? = null

    fun getInstance(context: Context): NoorDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          NoorDatabase::class.java,
          "noorglass.db",
        ).build().also { INSTANCE = it }
      }
    }
  }
}

class NoorRepository(private val dao: NoorDao) {
  val favoriteSurahs: Flow<List<FavoriteSurahEntity>> = dao.observeFavoriteSurahs()
  val favoriteReciters: Flow<List<FavoriteReciterEntity>> = dao.observeFavoriteReciters()
  val queue: Flow<List<QueueItemEntity>> = dao.observeQueue()

  suspend fun toggleFavoriteSurah(surahNumber: Int, currentlyFavorite: Boolean) {
    if (currentlyFavorite) {
      dao.deleteFavoriteSurah(surahNumber)
    } else {
      dao.insertFavoriteSurah(FavoriteSurahEntity(surahNumber))
    }
  }

  suspend fun toggleFavoriteReciter(reciterId: String, currentlyFavorite: Boolean) {
    if (currentlyFavorite) {
      dao.deleteFavoriteReciter(reciterId)
    } else {
      dao.insertFavoriteReciter(FavoriteReciterEntity(reciterId))
    }
  }

  suspend fun addToQueue(surahNumber: Int, reciterId: String, localPathIfExists: String? = null): Boolean {
    val existing = dao.findQueueItem(surahNumber, reciterId)
    if (existing != null) return false
    val current = dao.getQueueSnapshot()
    dao.insertQueueItem(
      QueueItemEntity(
        surahNumber = surahNumber,
        reciterId = reciterId,
        position = current.size,
        offlinePath = localPathIfExists,
        isDownloaded = localPathIfExists != null,
      )
    )
    return true
  }

  suspend fun removeFromQueue(id: Long) {
    dao.deleteQueueItem(id)
  }

  suspend fun clearQueue() {
    dao.clearQueue()
  }

  suspend fun reorderQueue(orderedIds: List<Long>) {
    dao.reorderQueue(orderedIds)
  }

  suspend fun markDownloaded(surahNumber: Int, reciterId: String, localPath: String) {
    val existing = dao.findQueueItem(surahNumber, reciterId)
    if (existing != null) {
      dao.updateDownloadState(existing.id, localPath, true)
    } else {
      val current = dao.getQueueSnapshot()
      dao.insertQueueItem(
        QueueItemEntity(
          surahNumber = surahNumber,
          reciterId = reciterId,
          position = current.size,
          offlinePath = localPath,
          isDownloaded = true,
        )
      )
    }
  }

  suspend fun clearDownload(surahNumber: Int, reciterId: String) {
    dao.updateDownloadStateByTrack(surahNumber, reciterId, null, false)
  }
}

package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CmsDao {
    @Query("SELECT * FROM cms_announcements ORDER BY updatedAtMillis DESC")
    fun observeAllAnnouncements(): Flow<List<CmsAnnouncementEntity>>

    @Query("SELECT COUNT(*) FROM cms_announcements")
    suspend fun countAnnouncements(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncements(items: List<CmsAnnouncementEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAnnouncement(item: CmsAnnouncementEntity)

    @Query("DELETE FROM cms_announcements WHERE id = :id")
    suspend fun deleteAnnouncement(id: String)

    @Query("SELECT * FROM cms_games ORDER BY isFlagship DESC, updatedAtMillis DESC")
    fun observeAllGames(): Flow<List<CmsGameEntity>>

    @Query("SELECT COUNT(*) FROM cms_games")
    suspend fun countGames(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGames(items: List<CmsGameEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGame(item: CmsGameEntity)

    @Query("DELETE FROM cms_games WHERE id = :id")
    suspend fun deleteGame(id: String)

    @Query("SELECT * FROM cms_faqs ORDER BY sortOrder ASC, updatedAtMillis DESC")
    fun observeAllFaqs(): Flow<List<CmsFaqEntity>>

    @Query("SELECT COUNT(*) FROM cms_faqs")
    suspend fun countFaqs(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFaqs(items: List<CmsFaqEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFaq(item: CmsFaqEntity)

    @Query("DELETE FROM cms_faqs WHERE id = :id")
    suspend fun deleteFaq(id: String)

    @Query("SELECT * FROM cms_pages ORDER BY slug ASC")
    fun observeAllPages(): Flow<List<CmsPageEntity>>

    @Query("SELECT COUNT(*) FROM cms_pages")
    suspend fun countPages(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPages(items: List<CmsPageEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPage(item: CmsPageEntity)

    @Query("SELECT * FROM cms_media ORDER BY createdAtMillis DESC")
    fun observeAllMedia(): Flow<List<MediaAssetEntity>>

    @Query("SELECT COUNT(*) FROM cms_media")
    suspend fun countMedia(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMediaList(items: List<MediaAssetEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMedia(item: MediaAssetEntity)

    @Query("DELETE FROM cms_media WHERE id = :id")
    suspend fun deleteMedia(id: String)
}

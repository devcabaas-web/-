package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactInquiryDao {
    @Query("SELECT * FROM contact_inquiries ORDER BY createdAtMillis DESC")
    fun observeAllInquiries(): Flow<List<ContactInquiryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInquiry(inquiry: ContactInquiryEntity)
}

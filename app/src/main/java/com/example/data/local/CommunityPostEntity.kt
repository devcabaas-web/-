package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "community_posts")
data class CommunityPostEntity(
    @PrimaryKey val id: String,
    val authorName: String,
    val topic: String,
    val title: String,
    val message: String,
    val likesCount: Int,
    val createdAtMillis: Long,
    val isStudioNotice: Boolean
)

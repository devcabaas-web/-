package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contact_inquiries")
data class ContactInquiryEntity(
    @PrimaryKey val id: String,
    val senderName: String,
    val senderEmail: String,
    val topic: String,
    val message: String,
    val createdAtMillis: Long
)

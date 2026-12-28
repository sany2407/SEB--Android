package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "attachments")
data class Attachment(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val parentId: String, // billId or meterReadingId
    val fileName: String,
    val fileUri: String,
    val fileType: String = "image/jpeg",
    val fileSize: Long = 0L,
    val attachmentType: String, // "EB_BILL", "METER_PHOTO", "PAYMENT_RECEIPT", "PAYMENT_SCREENSHOT", "OTHER"
    val uploadedAt: Long = System.currentTimeMillis()
)

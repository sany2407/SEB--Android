package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "meters")
data class Meter(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val homeId: String? = null, // null for the Main EB meter
    val meterNumber: String,
    val type: String, // "MAIN" or "SUB"
    val isMain: Boolean = false,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

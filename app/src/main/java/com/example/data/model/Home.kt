package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "homes")
data class Home(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val occupantName: String,
    val meterNumber: String,
    val isActive: Boolean = true,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

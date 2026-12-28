package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "meter_readings")
data class MeterReading(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val meterId: String,
    val homeId: String? = null, // null for main meter
    val billingMonth: String, // e.g. "2026-10"
    val monthLabel: String,   // e.g. "Oct 2026"
    val previousReading: Double,
    val currentReading: Double,
    val consumption: Double, // calculated: currentReading - previousReading
    val readingDate: Long = System.currentTimeMillis(),
    val isReset: Boolean = false,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

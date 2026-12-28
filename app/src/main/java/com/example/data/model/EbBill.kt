package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "eb_bills")
data class EbBill(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val billingMonth: String, // e.g. "2026-10"
    val monthLabel: String,   // e.g. "Oct 2026"
    val billNumber: String,
    val prevMainReading: Double,
    val currMainReading: Double,
    val mainConsumption: Double,
    val totalSubConsumption: Double,
    val commonConsumption: Double,
    val billAmount: Double,
    val billDate: String,
    val dueDate: String,
    val paymentStatus: String = "PENDING", // "PENDING", "PAID", "PARTIALLY_PAID"
    val paymentDate: String? = null,
    val paymentMethod: String? = null,
    val splitMethod: String = "USAGE_BASED", // "USAGE_BASED", "EQUAL", "PERCENTAGE"
    val commonSplitOption: String = "EQUAL", // "EQUAL", "ASSIGN_HOME"
    val commonAssignedHomeId: String? = null,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

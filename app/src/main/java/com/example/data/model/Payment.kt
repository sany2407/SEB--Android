package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "payments")
data class Payment(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val billId: String,
    val homeId: String? = null, // null if full bill payment
    val amountPaid: Double,
    val paymentDate: String,
    val paymentMethod: String = "UPI", // "UPI", "Net Banking", "Cash", "Card"
    val transactionRef: String? = null,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

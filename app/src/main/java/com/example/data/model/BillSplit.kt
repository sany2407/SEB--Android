package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "bill_splits")
data class BillSplit(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val billId: String,
    val homeId: String,
    val homeName: String,
    val units: Double,
    val percentage: Double,
    val amount: Double,
    val notes: String? = null
)

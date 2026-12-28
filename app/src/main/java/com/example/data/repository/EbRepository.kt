package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.EbDao
import com.example.data.local.SeedData
import com.example.data.model.Attachment
import com.example.data.model.BillSplit
import com.example.data.model.EbBill
import com.example.data.model.Home
import com.example.data.model.Meter
import com.example.data.model.MeterReading
import com.example.data.model.Payment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext

class EbRepository(
    private val database: AppDatabase
) {
    private val dao: EbDao = database.ebDao()

    val allHomes: Flow<List<Home>> = dao.getAllHomes()
    val activeHomes: Flow<List<Home>> = dao.getActiveHomes()
    val allMeters: Flow<List<Meter>> = dao.getAllMeters()
    val mainMeter: Flow<Meter?> = dao.getMainMeter()
    val allBills: Flow<List<EbBill>> = dao.getAllBills()
    val latestBill: Flow<EbBill?> = dao.getLatestBill()
    val recentBills: Flow<List<EbBill>> = dao.getRecentBills()
    val allReadings: Flow<List<MeterReading>> = dao.getAllReadings()
    val allSplits: Flow<List<BillSplit>> = dao.getAllSplits()
    val allPayments: Flow<List<Payment>> = dao.getAllPayments()
    val allAttachments: Flow<List<Attachment>> = dao.getAllAttachments()

    suspend fun initializeIfEmpty() = withContext(Dispatchers.IO) {
        val existingHomes = dao.getAllHomes().firstOrNull()
        if (existingHomes.isNullOrEmpty()) {
            resetDemoData()
        }
    }

    suspend fun resetDemoData() = withContext(Dispatchers.IO) {
        dao.clearAttachments()
        dao.clearPayments()
        dao.clearSplits()
        dao.clearReadings()
        dao.clearBills()
        dao.clearMeters()
        dao.clearHomes()

        val seedBundle = SeedData.generateSeedData()
        dao.insertHomes(seedBundle.homes)
        dao.insertMeters(seedBundle.meters)
        dao.insertReadings(seedBundle.readings)
        dao.insertBills(seedBundle.bills)
        dao.insertSplits(seedBundle.splits)
        dao.insertPayments(seedBundle.payments)
    }

    // Home CRUD
    suspend fun insertHome(home: Home) = withContext(Dispatchers.IO) {
        dao.insertHome(home)
    }

    suspend fun updateHome(home: Home) = withContext(Dispatchers.IO) {
        dao.updateHome(home)
    }

    suspend fun deleteHome(home: Home) = withContext(Dispatchers.IO) {
        dao.deleteHome(home)
    }

    suspend fun getHomeById(id: String): Home? = withContext(Dispatchers.IO) {
        dao.getHomeById(id)
    }

    // Meter CRUD
    suspend fun insertMeter(meter: Meter) = withContext(Dispatchers.IO) {
        dao.insertMeter(meter)
    }

    suspend fun updateMeter(meter: Meter) = withContext(Dispatchers.IO) {
        dao.updateMeter(meter)
    }

    suspend fun getMainMeterSync(): Meter? = withContext(Dispatchers.IO) {
        dao.getMainMeterSync()
    }

    // Reading CRUD
    suspend fun insertReading(reading: MeterReading) = withContext(Dispatchers.IO) {
        dao.insertReading(reading)
    }

    suspend fun deleteReading(reading: MeterReading) = withContext(Dispatchers.IO) {
        dao.deleteReading(reading)
    }

    fun getReadingsByHome(homeId: String): Flow<List<MeterReading>> = dao.getReadingsByHome(homeId)
    fun getReadingsByMonth(billingMonth: String): Flow<List<MeterReading>> = dao.getReadingsByMonth(billingMonth)
    suspend fun getLatestReadingForMeter(meterId: String): MeterReading? = withContext(Dispatchers.IO) {
        dao.getLatestReadingForMeter(meterId)
    }

    // Bill CRUD
    fun getBillById(id: String): Flow<EbBill?> = dao.getBillById(id)
    suspend fun getBillByIdSync(id: String): EbBill? = withContext(Dispatchers.IO) {
        dao.getBillByIdSync(id)
    }
    suspend fun getBillByMonthSync(billingMonth: String): EbBill? = withContext(Dispatchers.IO) {
        dao.getBillByMonthSync(billingMonth)
    }

    suspend fun insertBill(
        bill: EbBill,
        splits: List<BillSplit>,
        readings: List<MeterReading> = emptyList(),
        attachments: List<Attachment> = emptyList()
    ) = withContext(Dispatchers.IO) {
        dao.insertBill(bill)
        if (readings.isNotEmpty()) {
            dao.insertReadings(readings)
        }
        dao.deleteSplitsForBill(bill.id)
        if (splits.isNotEmpty()) {
            dao.insertSplits(splits)
        }
        if (attachments.isNotEmpty()) {
            dao.insertAttachments(attachments)
        }
    }

    suspend fun updateBill(bill: EbBill) = withContext(Dispatchers.IO) {
        dao.updateBill(bill)
    }

    suspend fun deleteBill(bill: EbBill) = withContext(Dispatchers.IO) {
        dao.deleteSplitsForBill(bill.id)
        dao.deleteBill(bill)
    }

    // Splits
    fun getSplitsForBill(billId: String): Flow<List<BillSplit>> = dao.getSplitsForBill(billId)
    suspend fun getSplitsForBillSync(billId: String): List<BillSplit> = withContext(Dispatchers.IO) {
        dao.getSplitsForBillSync(billId)
    }
    fun getSplitsForHome(homeId: String): Flow<List<BillSplit>> = dao.getSplitsForHome(homeId)
    suspend fun getSplitsForHomeSync(homeId: String): List<BillSplit> = withContext(Dispatchers.IO) {
        dao.getSplitsForHomeSync(homeId)
    }

    // Payments
    fun getPaymentsForBill(billId: String): Flow<List<Payment>> = dao.getPaymentsForBill(billId)
    suspend fun insertPayment(payment: Payment) = withContext(Dispatchers.IO) {
        dao.insertPayment(payment)
        // Also update bill status if paid
        val bill = dao.getBillByIdSync(payment.billId)
        if (bill != null) {
            val allPayments = dao.getAllPayments().firstOrNull()?.filter { it.billId == bill.id } ?: listOf(payment)
            val totalPaid = allPayments.sumOf { it.amountPaid }
            val newStatus = when {
                totalPaid >= bill.billAmount -> "PAID"
                totalPaid > 0 -> "PARTIALLY_PAID"
                else -> "PENDING"
            }
            dao.updateBill(bill.copy(
                paymentStatus = newStatus,
                paymentDate = payment.paymentDate,
                paymentMethod = payment.paymentMethod,
                updatedAt = System.currentTimeMillis()
            ))
        }
    }

    // Attachments
    fun getAttachmentsForParent(parentId: String): Flow<List<Attachment>> = dao.getAttachmentsForParent(parentId)
    suspend fun insertAttachment(attachment: Attachment) = withContext(Dispatchers.IO) {
        dao.insertAttachment(attachment)
    }
    suspend fun deleteAttachment(attachment: Attachment) = withContext(Dispatchers.IO) {
        dao.deleteAttachment(attachment)
    }
}

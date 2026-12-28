package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.Attachment
import com.example.data.model.BillSplit
import com.example.data.model.EbBill
import com.example.data.model.Home
import com.example.data.model.Meter
import com.example.data.model.MeterReading
import com.example.data.model.Payment
import kotlinx.coroutines.flow.Flow

@Dao
interface EbDao {

    // --- Homes ---
    @Query("SELECT * FROM homes ORDER BY name ASC")
    fun getAllHomes(): Flow<List<Home>>

    @Query("SELECT * FROM homes WHERE isActive = 1 ORDER BY name ASC")
    fun getActiveHomes(): Flow<List<Home>>

    @Query("SELECT * FROM homes WHERE id = :id LIMIT 1")
    suspend fun getHomeById(id: String): Home?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHome(home: Home)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHomes(homes: List<Home>)

    @Update
    suspend fun updateHome(home: Home)

    @Delete
    suspend fun deleteHome(home: Home)

    // --- Meters ---
    @Query("SELECT * FROM meters ORDER BY isMain DESC, meterNumber ASC")
    fun getAllMeters(): Flow<List<Meter>>

    @Query("SELECT * FROM meters WHERE isMain = 1 LIMIT 1")
    fun getMainMeter(): Flow<Meter?>

    @Query("SELECT * FROM meters WHERE isMain = 1 LIMIT 1")
    suspend fun getMainMeterSync(): Meter?

    @Query("SELECT * FROM meters WHERE homeId = :homeId LIMIT 1")
    suspend fun getMeterByHomeId(homeId: String): Meter?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeter(meter: Meter)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeters(meters: List<Meter>)

    @Update
    suspend fun updateMeter(meter: Meter)

    // --- Meter Readings ---
    @Query("SELECT * FROM meter_readings ORDER BY readingDate DESC, createdAt DESC")
    fun getAllReadings(): Flow<List<MeterReading>>

    @Query("SELECT * FROM meter_readings WHERE billingMonth = :billingMonth")
    fun getReadingsByMonth(billingMonth: String): Flow<List<MeterReading>>

    @Query("SELECT * FROM meter_readings WHERE billingMonth = :billingMonth")
    suspend fun getReadingsByMonthSync(billingMonth: String): List<MeterReading>

    @Query("SELECT * FROM meter_readings WHERE homeId = :homeId ORDER BY billingMonth DESC")
    fun getReadingsByHome(homeId: String): Flow<List<MeterReading>>

    @Query("SELECT * FROM meter_readings WHERE meterId = :meterId ORDER BY billingMonth DESC LIMIT 1")
    suspend fun getLatestReadingForMeter(meterId: String): MeterReading?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReading(reading: MeterReading)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReadings(readings: List<MeterReading>)

    @Delete
    suspend fun deleteReading(reading: MeterReading)

    // --- EB Bills ---
    @Query("SELECT * FROM eb_bills ORDER BY billingMonth DESC, createdAt DESC")
    fun getAllBills(): Flow<List<EbBill>>

    @Query("SELECT * FROM eb_bills WHERE id = :id LIMIT 1")
    fun getBillById(id: String): Flow<EbBill?>

    @Query("SELECT * FROM eb_bills WHERE id = :id LIMIT 1")
    suspend fun getBillByIdSync(id: String): EbBill?

    @Query("SELECT * FROM eb_bills WHERE billingMonth = :billingMonth LIMIT 1")
    suspend fun getBillByMonthSync(billingMonth: String): EbBill?

    @Query("SELECT * FROM eb_bills ORDER BY billingMonth DESC LIMIT 1")
    fun getLatestBill(): Flow<EbBill?>

    @Query("SELECT * FROM eb_bills ORDER BY billingMonth DESC LIMIT 5")
    fun getRecentBills(): Flow<List<EbBill>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBill(bill: EbBill)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBills(bills: List<EbBill>)

    @Update
    suspend fun updateBill(bill: EbBill)

    @Delete
    suspend fun deleteBill(bill: EbBill)

    // --- Bill Splits ---
    @Query("SELECT * FROM bill_splits WHERE billId = :billId ORDER BY homeName ASC")
    fun getSplitsForBill(billId: String): Flow<List<BillSplit>>

    @Query("SELECT * FROM bill_splits WHERE billId = :billId ORDER BY homeName ASC")
    suspend fun getSplitsForBillSync(billId: String): List<BillSplit>

    @Query("SELECT * FROM bill_splits ORDER BY homeName ASC")
    fun getAllSplits(): Flow<List<BillSplit>>

    @Query("SELECT * FROM bill_splits WHERE homeId = :homeId ORDER BY billId DESC")
    fun getSplitsForHome(homeId: String): Flow<List<BillSplit>>

    @Query("SELECT * FROM bill_splits WHERE homeId = :homeId ORDER BY billId DESC")
    suspend fun getSplitsForHomeSync(homeId: String): List<BillSplit>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSplits(splits: List<BillSplit>)

    @Query("DELETE FROM bill_splits WHERE billId = :billId")
    suspend fun deleteSplitsForBill(billId: String)

    // --- Payments ---
    @Query("SELECT * FROM payments WHERE billId = :billId ORDER BY createdAt DESC")
    fun getPaymentsForBill(billId: String): Flow<List<Payment>>

    @Query("SELECT * FROM payments ORDER BY createdAt DESC")
    fun getAllPayments(): Flow<List<Payment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: Payment)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayments(payments: List<Payment>)

    @Delete
    suspend fun deletePayment(payment: Payment)

    // --- Attachments ---
    @Query("SELECT * FROM attachments WHERE parentId = :parentId ORDER BY uploadedAt DESC")
    fun getAttachmentsForParent(parentId: String): Flow<List<Attachment>>

    @Query("SELECT * FROM attachments ORDER BY uploadedAt DESC")
    fun getAllAttachments(): Flow<List<Attachment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttachment(attachment: Attachment)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttachments(attachments: List<Attachment>)

    @Delete
    suspend fun deleteAttachment(attachment: Attachment)

    // --- Clear all for reset ---
    @Query("DELETE FROM homes")
    suspend fun clearHomes()

    @Query("DELETE FROM meters")
    suspend fun clearMeters()

    @Query("DELETE FROM meter_readings")
    suspend fun clearReadings()

    @Query("DELETE FROM eb_bills")
    suspend fun clearBills()

    @Query("DELETE FROM bill_splits")
    suspend fun clearSplits()

    @Query("DELETE FROM payments")
    suspend fun clearPayments()

    @Query("DELETE FROM attachments")
    suspend fun clearAttachments()
}

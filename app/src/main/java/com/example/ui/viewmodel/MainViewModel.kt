package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.Attachment
import com.example.data.model.BillSplit
import com.example.data.model.EbBill
import com.example.data.model.Home
import com.example.data.model.Meter
import com.example.data.model.MeterReading
import com.example.data.model.Payment
import com.example.data.repository.EbRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: EbRepository

    init {
        val db = AppDatabase.getDatabase(application)
        repository = EbRepository(db)
        viewModelScope.launch {
            repository.initializeIfEmpty()
        }
    }

    val homes: StateFlow<List<Home>> = repository.allHomes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeHomes: StateFlow<List<Home>> = repository.activeHomes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val meters: StateFlow<List<Meter>> = repository.allMeters
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mainMeter: StateFlow<Meter?> = repository.mainMeter
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val bills: StateFlow<List<EbBill>> = repository.allBills
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val latestBill: StateFlow<EbBill?> = repository.latestBill
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val recentBills: StateFlow<List<EbBill>> = repository.recentBills
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val readings: StateFlow<List<MeterReading>> = repository.allReadings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val splits: StateFlow<List<BillSplit>> = repository.allSplits
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val payments: StateFlow<List<Payment>> = repository.allPayments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val attachments: StateFlow<List<Attachment>> = repository.allAttachments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI Feedback events
    private val _userMessage = MutableSharedFlow<String>()
    val userMessage: SharedFlow<String> = _userMessage.asSharedFlow()

    // Selected bill for detail view
    private val _selectedBill = MutableStateFlow<EbBill?>(null)
    val selectedBill: StateFlow<EbBill?> = _selectedBill.asStateFlow()

    fun selectBill(bill: EbBill?) {
        _selectedBill.value = bill
    }

    // Selected home for home history view
    private val _selectedHome = MutableStateFlow<Home?>(null)
    val selectedHome: StateFlow<Home?> = _selectedHome.asStateFlow()

    fun selectHome(home: Home?) {
        _selectedHome.value = home
    }

    fun saveMonthlyBill(
        bill: EbBill,
        splitsList: List<BillSplit>,
        readingsList: List<MeterReading>,
        attachmentsList: List<Attachment>
    ) {
        viewModelScope.launch {
            try {
                repository.insertBill(
                    bill = bill,
                    splits = splitsList,
                    readings = readingsList,
                    attachments = attachmentsList
                )
                _userMessage.emit("Bill for ${bill.monthLabel} saved successfully!")
            } catch (e: Exception) {
                _userMessage.emit("Error saving bill: ${e.message}")
            }
        }
    }

    fun recordPayment(
        billId: String,
        amount: Double,
        date: String,
        method: String,
        ref: String?,
        notes: String?,
        attachmentsList: List<Attachment> = emptyList()
    ) {
        viewModelScope.launch {
            try {
                val payment = Payment(
                    billId = billId,
                    amountPaid = amount,
                    paymentDate = date,
                    paymentMethod = method,
                    transactionRef = ref,
                    notes = notes
                )
                repository.insertPayment(payment)
                attachmentsList.forEach { att ->
                    repository.insertAttachment(att.copy(parentId = billId))
                }
                _userMessage.emit("Payment of ₹$amount recorded!")
            } catch (e: Exception) {
                _userMessage.emit("Error recording payment: ${e.message}")
            }
        }
    }

    fun addHome(
        name: String,
        occupantName: String,
        meterNumber: String,
        notes: String?
    ) {
        viewModelScope.launch {
            try {
                val home = Home(
                    name = name,
                    occupantName = occupantName,
                    meterNumber = meterNumber,
                    notes = notes
                )
                val meter = Meter(
                    homeId = home.id,
                    meterNumber = meterNumber,
                    type = "SUB",
                    isMain = false,
                    notes = "Sub meter for $name"
                )
                repository.insertHome(home)
                repository.insertMeter(meter)
                _userMessage.emit("$name added successfully!")
            } catch (e: Exception) {
                _userMessage.emit("Error adding home: ${e.message}")
            }
        }
    }

    fun updateHome(home: Home) {
        viewModelScope.launch {
            try {
                repository.updateHome(home.copy(updatedAt = System.currentTimeMillis()))
                _userMessage.emit("${home.name} updated!")
            } catch (e: Exception) {
                _userMessage.emit("Error updating home: ${e.message}")
            }
        }
    }

    fun toggleHomeActive(home: Home) {
        viewModelScope.launch {
            val updated = home.copy(isActive = !home.isActive, updatedAt = System.currentTimeMillis())
            repository.updateHome(updated)
            _userMessage.emit("${home.name} is now ${if (updated.isActive) "Active" else "Inactive"}")
        }
    }

    fun deleteHome(home: Home) {
        viewModelScope.launch {
            repository.deleteHome(home)
            _userMessage.emit("${home.name} deleted")
        }
    }

    fun recordMeterReading(
        reading: MeterReading,
        attachmentsList: List<Attachment> = emptyList()
    ) {
        viewModelScope.launch {
            try {
                repository.insertReading(reading)
                attachmentsList.forEach { att ->
                    repository.insertAttachment(att.copy(parentId = reading.id))
                }
                _userMessage.emit("Reading saved (${reading.consumption} units)")
            } catch (e: Exception) {
                _userMessage.emit("Error saving reading: ${e.message}")
            }
        }
    }

    fun deleteBill(bill: EbBill) {
        viewModelScope.launch {
            try {
                repository.deleteBill(bill)
                if (_selectedBill.value?.id == bill.id) {
                    _selectedBill.value = null
                }
                _userMessage.emit("Bill for ${bill.monthLabel} deleted")
            } catch (e: Exception) {
                _userMessage.emit("Error deleting bill: ${e.message}")
            }
        }
    }

    fun resetDemoData() {
        viewModelScope.launch {
            try {
                repository.resetDemoData()
                _selectedBill.value = null
                _selectedHome.value = null
                _userMessage.emit("Sample demo data restored successfully!")
            } catch (e: Exception) {
                _userMessage.emit("Error restoring demo data: ${e.message}")
            }
        }
    }

    // Helper to get last current reading for a meter
    suspend fun getLatestReading(meterId: String): Double? {
        return repository.getLatestReadingForMeter(meterId)?.currentReading
    }
}

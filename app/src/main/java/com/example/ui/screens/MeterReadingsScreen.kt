package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ElectricMeter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.Attachment
import com.example.data.model.Home
import com.example.data.model.Meter
import com.example.data.model.MeterReading
import com.example.ui.components.PhotoPickerRow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeterReadingsScreen(
    readings: List<MeterReading>,
    homes: List<Home>,
    meters: List<Meter>,
    onSaveReading: (MeterReading, List<Attachment>) -> Unit,
    onDeleteReading: (MeterReading) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedFilterHomeId by remember { mutableStateOf<String?>("ALL") }

    val filteredReadings = remember(readings, selectedFilterHomeId) {
        when (selectedFilterHomeId) {
            "MAIN" -> readings.filter { it.homeId == null }
            "ALL" -> readings
            else -> readings.filter { it.homeId == selectedFilterHomeId }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("readings_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Meter Readings",
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Sub-meter & Main meter audit log",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("record_reading_action_button")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Reading")
                }
            }
        }

        // Filter chips for homes
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = selectedFilterHomeId == "ALL",
                    onClick = { selectedFilterHomeId = "ALL" },
                    label = { Text("All (${readings.size})") }
                )
                FilterChip(
                    selected = selectedFilterHomeId == "MAIN",
                    onClick = { selectedFilterHomeId = "MAIN" },
                    label = { Text("Main Meter") }
                )
                homes.forEach { home ->
                    FilterChip(
                        selected = selectedFilterHomeId == home.id,
                        onClick = { selectedFilterHomeId = home.id },
                        label = { Text(home.name) }
                    )
                }
            }
        }

        // Readings list
        if (filteredReadings.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "No readings found for this filter")
                    }
                }
            }
        } else {
            items(filteredReadings) { reading ->
                val homeName = if (reading.homeId == null) "Main EB Meter" else (homes.find { it.id == reading.homeId }?.name ?: "Home")
                val occupantName = homes.find { it.id == reading.homeId }?.occupantName

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (reading.homeId == null) MaterialTheme.colorScheme.secondaryContainer
                                        else MaterialTheme.colorScheme.primaryContainer
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (reading.homeId == null) Icons.Default.Bolt else Icons.Default.ElectricMeter,
                                    contentDescription = null,
                                    tint = if (reading.homeId == null) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "$homeName (${reading.monthLabel})",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "Reading: ${reading.previousReading.toInt()} → ${reading.currentReading.toInt()} ${if (occupantName != null) "• $occupantName" else ""}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (reading.isReset) {
                                    Text(
                                        text = "⚠️ Meter Reset",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${reading.consumption.toInt()} units",
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "kWh",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddReadingDialog(
            homes = homes,
            meters = meters,
            onDismiss = { showAddDialog = false },
            onSave = { reading, atts ->
                onSaveReading(reading, atts)
                showAddDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddReadingDialog(
    homes: List<Home>,
    meters: List<Meter>,
    onDismiss: () -> Unit,
    onSave: (MeterReading, List<Attachment>) -> Unit
) {
    val defaultMonth = remember { SimpleDateFormat("MMM yyyy", Locale.getDefault()).format(Date()) }
    val defaultCode = remember { SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date()) }

    var monthLabel by remember { mutableStateOf(defaultMonth) }
    var monthCode by remember { mutableStateOf(defaultCode) }
    var selectedTargetId by remember { mutableStateOf("MAIN") } // "MAIN" or homeId
    var prevReadingInput by remember { mutableStateOf("") }
    var currReadingInput by remember { mutableStateOf("") }
    var isReset by remember { mutableStateOf(false) }
    var notesInput by remember { mutableStateOf("") }
    var readingAttachments by remember { mutableStateOf(listOf<Attachment>()) }

    val prev = prevReadingInput.toDoubleOrNull() ?: 0.0
    val curr = currReadingInput.toDoubleOrNull() ?: prev
    val consumption = if (curr >= prev || isReset) (curr - prev).coerceAtLeast(0.0) else 0.0

    val isValid = currReadingInput.isNotBlank() && (curr >= prev || isReset)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(20.dp)
                .clip(RoundedCornerShape(24.dp)),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Record Meter Reading",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = monthLabel,
                    onValueChange = { monthLabel = it },
                    label = { Text("Billing Month") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(text = "Select Meter / Home:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedTargetId == "MAIN",
                        onClick = { selectedTargetId = "MAIN" },
                        label = { Text("Main Meter") }
                    )
                    homes.forEach { home ->
                        FilterChip(
                            selected = selectedTargetId == home.id,
                            onClick = { selectedTargetId = home.id },
                            label = { Text(home.name) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = prevReadingInput,
                        onValueChange = { prevReadingInput = it },
                        label = { Text("Previous Reading") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = currReadingInput,
                        onValueChange = { currReadingInput = it },
                        label = { Text("Current Reading") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Consumption: ${consumption.toInt()} units",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 14.sp
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isReset, onCheckedChange = { isReset = it })
                        Text(text = "Meter Reset", fontSize = 12.sp)
                    }
                }

                if (curr < prev && !isReset && currReadingInput.isNotBlank()) {
                    Text(
                        text = "⚠️ Current reading is lower than previous! Check 'Meter Reset' if replaced.",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 11.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                PhotoPickerRow(
                    title = "Meter Photo Proof",
                    attachmentType = "METER_PHOTO",
                    attachments = readingAttachments,
                    onAddAttachment = { readingAttachments = readingAttachments + it },
                    onRemoveAttachment = { readingAttachments = readingAttachments - it }
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val isMain = selectedTargetId == "MAIN"
                            val meterId = if (isMain) "main-meter-001" else (homes.find { it.id == selectedTargetId }?.meterNumber ?: "MTR001")
                            val reading = MeterReading(
                                id = UUID.randomUUID().toString(),
                                meterId = meterId,
                                homeId = if (isMain) null else selectedTargetId,
                                billingMonth = monthCode,
                                monthLabel = monthLabel,
                                previousReading = prev,
                                currentReading = curr,
                                consumption = consumption,
                                isReset = isReset,
                                notes = notesInput.ifBlank { null }
                            )
                            onSave(reading, readingAttachments)
                        },
                        enabled = isValid
                    ) {
                        Text("Save Reading")
                    }
                }
            }
        }
    }
}

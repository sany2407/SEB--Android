package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ElectricMeter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.Attachment
import com.example.data.model.BillSplit
import com.example.data.model.EbBill
import com.example.data.model.Home
import com.example.data.model.Meter
import com.example.data.model.MeterReading
import com.example.domain.calculator.BillSplitCalculator
import com.example.domain.calculator.HomeConsumptionInput
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@Composable
fun NewBillWizardDialog(
    activeHomes: List<Home>,
    mainMeter: Meter?,
    latestReadingsMap: Map<String, Double>, // meterId -> last current reading
    onDismiss: () -> Unit,
    onSave: (
        bill: EbBill,
        splits: List<BillSplit>,
        readings: List<MeterReading>,
        attachments: List<Attachment>
    ) -> Unit
) {
    // Current date defaults
    val currentDateStr = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }
    val defaultMonthCode = remember {
        SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())
    }
    val defaultMonthLabel = remember {
        SimpleDateFormat("MMM yyyy", Locale.getDefault()).format(Date())
    }

    var billingMonthCode by remember { mutableStateOf(defaultMonthCode) }
    var billingMonthLabel by remember { mutableStateOf(defaultMonthLabel) }
    var billNumber by remember { mutableStateOf("EB-${billingMonthCode.replace("-", "")}-001") }
    var billAmountInput by remember { mutableStateOf("") }
    var billDate by remember { mutableStateOf(currentDateStr) }
    var dueDate by remember { mutableStateOf(currentDateStr) }

    // Main meter readings
    val lastMainReading = mainMeter?.let { latestReadingsMap[it.id] } ?: 2895.0
    var mainPrevReadingInput by remember { mutableStateOf(lastMainReading.toString()) }
    var mainCurrReadingInput by remember { mutableStateOf("") }
    var isMainReset by remember { mutableStateOf(false) }

    // Home readings state
    // Map of homeId -> (prevReadingStr, currReadingStr, isReset)
    class HomeReadingState(prev: String, curr: String = "", reset: Boolean = false) {
        var prevStr by mutableStateOf(prev)
        var currStr by mutableStateOf(curr)
        var reset by mutableStateOf(reset)
    }

    val homeStates = remember {
        mutableStateMapOf<String, HomeReadingState>().apply {
            activeHomes.forEach { home ->
                val prev = latestReadingsMap[home.id]?.toString() ?: "1000.0"
                put(home.id, HomeReadingState(prev = prev))
            }
        }
    }

    // Split method & common options
    var splitMethod by remember { mutableStateOf(BillSplitCalculator.METHOD_USAGE_BASED) }
    var commonDistribution by remember { mutableStateOf(BillSplitCalculator.COMMON_SPLIT_EQUAL) }
    var assignedHomeIdForCommon by remember { mutableStateOf(activeHomes.firstOrNull()?.id) }

    // Attachments
    var billAttachments by remember { mutableStateOf(listOf<Attachment>()) }

    // Calculations derived
    val mainPrev = mainPrevReadingInput.toDoubleOrNull() ?: 0.0
    val mainCurr = mainCurrReadingInput.toDoubleOrNull() ?: mainPrev
    val mainConsumption = if (mainCurr >= mainPrev || isMainReset) {
        (mainCurr - mainPrev).coerceAtLeast(0.0)
    } else 0.0

    val billAmount = billAmountInput.toDoubleOrNull() ?: 0.0

    val homeInputs = remember(homeStates.values.map { it.currStr to it.prevStr }, activeHomes) {
        activeHomes.map { home ->
            val state = homeStates[home.id]
            val prev = state?.prevStr?.toDoubleOrNull() ?: 0.0
            val curr = state?.currStr?.toDoubleOrNull() ?: prev
            val units = if (curr >= prev || state?.reset == true) (curr - prev).coerceAtLeast(0.0) else 0.0
            HomeConsumptionInput(
                homeId = home.id,
                homeName = home.name,
                units = units
            )
        }
    }

    val calculationSummary by remember(
        mainConsumption,
        billAmount,
        homeInputs,
        splitMethod,
        commonDistribution,
        assignedHomeIdForCommon
    ) {
        derivedStateOf {
            BillSplitCalculator.calculate(
                mainUnits = mainConsumption,
                totalBillAmount = billAmount,
                homeInputs = homeInputs,
                splitMethod = splitMethod,
                commonDistribution = commonDistribution,
                commonAssignedHomeId = assignedHomeIdForCommon
            )
        }
    }

    // Validation
    val isFormValid by remember(billAmount, mainCurrReadingInput, homeStates.values.map { it.currStr }) {
        derivedStateOf {
            billAmount > 0.0 &&
                    mainCurrReadingInput.isNotBlank() &&
                    (mainCurr >= mainPrev || isMainReset) &&
                    homeStates.values.all { it.currStr.isNotBlank() }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .padding(vertical = 24.dp)
                .clip(RoundedCornerShape(24.dp)),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ReceiptLong,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "New Monthly Bill",
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Quick 2-minute split wizard",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(16.dp))

                // Section 1: Bill Details
                Text(
                    text = "1. EB Bill Information",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = billingMonthLabel,
                        onValueChange = { billingMonthLabel = it },
                        label = { Text("Billing Month") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("billing_month_input"),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = billNumber,
                        onValueChange = { billNumber = it },
                        label = { Text("Bill Number") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("bill_number_input"),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = billAmountInput,
                    onValueChange = { billAmountInput = it },
                    label = { Text("Total EB Bill Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bill_amount_input"),
                    leadingIcon = { Text("₹", fontWeight = FontWeight.Bold) },
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Section 2: Main Meter Reading
                Text(
                    text = "2. Main EB Meter Reading",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "TANGEDCO Meter: ${mainMeter?.meterNumber ?: "EB-MAIN-889"}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = mainPrevReadingInput,
                        onValueChange = { mainPrevReadingInput = it },
                        label = { Text("Previous Reading") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("main_prev_reading_input"),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = mainCurrReadingInput,
                        onValueChange = { mainCurrReadingInput = it },
                        label = { Text("Current Reading") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("main_curr_reading_input"),
                        singleLine = true
                    )
                }

                // Calculated Main Consumption badge
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Main Consumption: ${mainConsumption.toInt()} units",
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 13.sp
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = isMainReset,
                            onCheckedChange = { isMainReset = it }
                        )
                        Text(text = "Meter Reset", fontSize = 12.sp)
                    }
                }

                if (mainCurr < mainPrev && !isMainReset && mainCurrReadingInput.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Current reading is lower than previous! Check 'Meter Reset' if replaced.",
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Section 3: Sub-meter Readings
                Text(
                    text = "3. Individual Sub-meter Readings",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Enter current reading for each household",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))

                activeHomes.forEach { home ->
                    val state = homeStates.getOrPut(home.id) { HomeReadingState("0.0") }
                    val prevVal = state.prevStr.toDoubleOrNull() ?: 0.0
                    val currVal = state.currStr.toDoubleOrNull() ?: prevVal
                    val consumed = if (currVal >= prevVal || state.reset) (currVal - prevVal).coerceAtLeast(0.0) else 0.0

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Home,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${home.name} (${home.occupantName})",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                                Text(
                                    text = "${consumed.toInt()} units",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 14.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = state.prevStr,
                                    onValueChange = { state.prevStr = it },
                                    label = { Text("Prev") },
                                    modifier = Modifier.weight(1f),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = state.currStr,
                                    onValueChange = { state.currStr = it },
                                    label = { Text("Curr") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("reading_curr_${home.name.replace(" ", "_")}"),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Section 4: Split Method & Common Electricity
                Text(
                    text = "4. Split Method & Common Usage",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = splitMethod == BillSplitCalculator.METHOD_USAGE_BASED,
                        onClick = { splitMethod = BillSplitCalculator.METHOD_USAGE_BASED },
                        label = { Text("Usage Proportional") },
                        modifier = Modifier.testTag("chip_usage_based")
                    )
                    FilterChip(
                        selected = splitMethod == BillSplitCalculator.METHOD_EQUAL,
                        onClick = { splitMethod = BillSplitCalculator.METHOD_EQUAL },
                        label = { Text("Equal Split") },
                        modifier = Modifier.testTag("chip_equal_split")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Common / Unmetered:",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "${calculationSummary.commonUnits.toInt()} units (₹${calculationSummary.commonCost})",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary,
                                fontSize = 13.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Main Meter (${mainConsumption.toInt()}u) - Sub Meters (${calculationSummary.totalSubUnits.toInt()}u) = ${calculationSummary.commonUnits.toInt()} units",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = commonDistribution == BillSplitCalculator.COMMON_SPLIT_EQUAL,
                                onClick = { commonDistribution = BillSplitCalculator.COMMON_SPLIT_EQUAL },
                                label = { Text("Share Equally", fontSize = 11.sp) }
                            )
                            FilterChip(
                                selected = commonDistribution == BillSplitCalculator.COMMON_SPLIT_ASSIGN_HOME,
                                onClick = { commonDistribution = BillSplitCalculator.COMMON_SPLIT_ASSIGN_HOME },
                                label = { Text("Assign to Home", fontSize = 11.sp) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Section 5: Live Split Calculation Result
                Text(
                    text = "5. Live Split Preview",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        calculationSummary.splits.forEach { split ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = split.homeName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "${split.units.toInt()} units (${split.percentage}%)",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "₹${split.amount}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Total Allocated:",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "₹${calculationSummary.splits.sumOf { it.amount }} / ₹$billAmount",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Section 6: Attachments
                com.example.ui.components.PhotoPickerRow(
                    title = "Bill & Meter Photo Proof",
                    attachmentType = "EB_BILL",
                    attachments = billAttachments,
                    onAddAttachment = { billAttachments = billAttachments + it },
                    onRemoveAttachment = { billAttachments = billAttachments - it }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val billId = UUID.randomUUID().toString()
                            val ebBill = EbBill(
                                id = billId,
                                billingMonth = billingMonthCode,
                                monthLabel = billingMonthLabel,
                                billNumber = billNumber,
                                prevMainReading = mainPrev,
                                currMainReading = mainCurr,
                                mainConsumption = mainConsumption,
                                totalSubConsumption = calculationSummary.totalSubUnits,
                                commonConsumption = calculationSummary.commonUnits,
                                billAmount = billAmount,
                                billDate = billDate,
                                dueDate = dueDate,
                                paymentStatus = "PENDING",
                                splitMethod = splitMethod,
                                commonSplitOption = commonDistribution,
                                commonAssignedHomeId = assignedHomeIdForCommon
                            )

                            // Readings list
                            val newReadings = mutableListOf<MeterReading>()
                            // Main reading
                            mainMeter?.let { m ->
                                newReadings.add(
                                    MeterReading(
                                        meterId = m.id,
                                        homeId = null,
                                        billingMonth = billingMonthCode,
                                        monthLabel = billingMonthLabel,
                                        previousReading = mainPrev,
                                        currentReading = mainCurr,
                                        consumption = mainConsumption,
                                        isReset = isMainReset
                                    )
                                )
                            }
                            // Home readings
                            activeHomes.forEach { h ->
                                val st = homeStates[h.id]
                                val prev = st?.prevStr?.toDoubleOrNull() ?: 0.0
                                val curr = st?.currStr?.toDoubleOrNull() ?: prev
                                val consumed = if (curr >= prev || st?.reset == true) (curr - prev).coerceAtLeast(0.0) else 0.0
                                newReadings.add(
                                    MeterReading(
                                        meterId = h.meterNumber,
                                        homeId = h.id,
                                        billingMonth = billingMonthCode,
                                        monthLabel = billingMonthLabel,
                                        previousReading = prev,
                                        currentReading = curr,
                                        consumption = consumed,
                                        isReset = st?.reset ?: false
                                    )
                                )
                            }

                            // Splits list
                            val newSplits = calculationSummary.splits.map { s ->
                                BillSplit(
                                    billId = billId,
                                    homeId = s.homeId,
                                    homeName = s.homeName,
                                    units = s.units,
                                    percentage = s.percentage,
                                    amount = s.amount
                                )
                            }

                            // Attachments linked to this bill
                            val linkedAttachments = billAttachments.map { it.copy(parentId = billId) }

                            onSave(ebBill, newSplits, newReadings, linkedAttachments)
                        },
                        enabled = isFormValid,
                        modifier = Modifier.testTag("save_bill_button")
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Calculate & Save")
                    }
                }
            }
        }
    }
}

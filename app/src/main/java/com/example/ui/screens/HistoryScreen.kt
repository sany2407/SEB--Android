package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BillSplit
import com.example.data.model.EbBill
import com.example.ui.components.StatusBadge

@Composable
fun HistoryScreen(
    bills: List<EbBill>,
    splits: List<BillSplit>,
    onSelectBill: (EbBill) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedStatusFilter by remember { mutableStateOf("ALL") }

    val filteredBills = remember(bills, selectedStatusFilter) {
        when (selectedStatusFilter) {
            "PAID" -> bills.filter { it.paymentStatus.equals("PAID", ignoreCase = true) }
            "PENDING" -> bills.filter { it.paymentStatus.equals("PENDING", ignoreCase = true) }
            else -> bills
        }
    }

    val totalUnits = remember(filteredBills) { filteredBills.sumOf { it.mainConsumption } }
    val totalExpense = remember(filteredBills) { filteredBills.sumOf { it.billAmount } }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("history_screen"),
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
                        text = "Billing History",
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Historical records & multi-home splits",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Share latest bill summary
                OutlinedButton(
                    onClick = {
                        val latest = bills.firstOrNull()
                        if (latest != null) {
                            val billSplits = splits.filter { it.billId == latest.id }
                            val shareText = buildString {
                                appendLine("⚡ *EB BILL SPLIT - ${latest.monthLabel}* ⚡")
                                appendLine("Main Meter: ${latest.mainConsumption.toInt()} units")
                                appendLine("Total Bill: ₹${latest.billAmount}")
                                appendLine("Status: ${latest.paymentStatus}")
                                appendLine("-----------------------------")
                                billSplits.forEach { s ->
                                    appendLine("🏠 ${s.homeName}: ${s.units.toInt()} units (${s.percentage}%) = ₹${s.amount}")
                                }
                                appendLine("💡 Common / Unmetered: ${latest.commonConsumption.toInt()} units")
                                appendLine("-----------------------------")
                                appendLine("Due Date: ${latest.dueDate}")
                            }
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, shareText)
                                type = "text/plain"
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Share Bill Split"))
                        }
                    },
                    modifier = Modifier.testTag("share_summary_button")
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share Split")
                }
            }
        }

        // Aggregate summary metrics
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Total Recorded", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text = "${filteredBills.size} months", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Total Units", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text = "${totalUnits.toInt()} u", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Total Amount", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text = "₹${totalExpense.toInt()}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        // Filters
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = selectedStatusFilter == "ALL",
                    onClick = { selectedStatusFilter = "ALL" },
                    label = { Text("All Bills") }
                )
                FilterChip(
                    selected = selectedStatusFilter == "PAID",
                    onClick = { selectedStatusFilter = "PAID" },
                    label = { Text("Paid Only") }
                )
                FilterChip(
                    selected = selectedStatusFilter == "PENDING",
                    onClick = { selectedStatusFilter = "PENDING" },
                    label = { Text("Pending Only") }
                )
            }
        }

        // History items
        items(filteredBills) { bill ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectBill(bill) },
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
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = bill.monthLabel,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            StatusBadge(status = bill.paymentStatus)
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Main: ${bill.mainConsumption.toInt()} u  |  Sub: ${bill.totalSubConsumption.toInt()} u  |  Common: ${bill.commonConsumption.toInt()} u",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "₹${bill.billAmount.toInt()}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "View Breakdown →",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

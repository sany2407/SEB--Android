package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.EbBill
import kotlin.math.max

@Composable
fun MonthlyConsumptionChart(
    bills: List<EbBill>,
    modifier: Modifier = Modifier
) {
    if (bills.isEmpty()) {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No consumption history recorded yet",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    // Sort chronologically ascending for the chart
    val sortedBills = remember(bills) {
        bills.sortedBy { it.billingMonth }.takeLast(8)
    }

    val maxUnits = remember(sortedBills) {
        max(100.0, sortedBills.maxOfOrNull { it.mainConsumption } ?: 100.0) * 1.15
    }

    var selectedIndex by remember { mutableStateOf(sortedBills.size - 1) }
    val selectedBill = sortedBills.getOrNull(selectedIndex)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Monthly Consumption",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Main vs Sub-meter Units (kWh)",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (selectedBill != null) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${selectedBill.mainConsumption.toInt()} units",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = selectedBill.monthLabel,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bar chart canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            ) {
                val primaryColor = MaterialTheme.colorScheme.primary
                val commonColor = MaterialTheme.colorScheme.secondary
                val outlineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height - 24.dp.toPx() // leave room for labels
                    val barCount = sortedBills.size
                    val slotWidth = width / barCount
                    val barWidth = (slotWidth * 0.55f).coerceAtMost(36.dp.toPx())

                    // Draw subtle grid lines
                    val gridSteps = 3
                    for (i in 1..gridSteps) {
                        val y = height * (1f - (i.toFloat() / gridSteps))
                        drawLine(
                            color = outlineColor,
                            start = Offset(0f, y),
                            end = Offset(width, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    sortedBills.forEachIndexed { index, bill ->
                        val centerX = slotWidth * index + (slotWidth / 2f)
                        val barLeft = centerX - (barWidth / 2f)

                        val mainHeight = ((bill.mainConsumption / maxUnits) * height).toFloat()
                        val subHeight = ((bill.totalSubConsumption / maxUnits) * height).toFloat()
                        val commonHeight = (mainHeight - subHeight).coerceAtLeast(0f)

                        val isSelected = index == selectedIndex
                        val alpha = if (isSelected) 1f else 0.75f

                        // Main bar (Sub-meter portion)
                        drawRoundRect(
                            color = primaryColor.copy(alpha = alpha),
                            topLeft = Offset(barLeft, height - subHeight),
                            size = Size(barWidth, subHeight),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )

                        // Common consumption top portion
                        if (commonHeight > 2f) {
                            drawRoundRect(
                                color = commonColor.copy(alpha = alpha),
                                topLeft = Offset(barLeft, height - mainHeight),
                                size = Size(barWidth, commonHeight),
                                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                            )
                        }

                        // Selection indicator
                        if (isSelected) {
                            drawCircle(
                                color = primaryColor,
                                radius = 3.dp.toPx(),
                                center = Offset(centerX, height - mainHeight - 8.dp.toPx())
                            )
                        }
                    }
                }

                // Month labels below the chart
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .height(24.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    sortedBills.forEachIndexed { index, bill ->
                        val shortMonth = bill.monthLabel.split(" ").firstOrNull() ?: bill.billingMonth
                        Text(
                            text = shortMonth,
                            fontSize = 11.sp,
                            fontWeight = if (index == selectedIndex) FontWeight.Bold else FontWeight.Normal,
                            color = if (index == selectedIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedIndex = index }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Sub-meters",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.width(16.dp))

                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondary)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Common/Unmetered",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun MonthlyCostChart(
    bills: List<EbBill>,
    modifier: Modifier = Modifier
) {
    if (bills.isEmpty()) return

    val sortedBills = remember(bills) {
        bills.sortedBy { it.billingMonth }.takeLast(8)
    }

    val maxAmount = remember(sortedBills) {
        max(1000.0, sortedBills.maxOfOrNull { it.billAmount } ?: 1000.0) * 1.15
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Monthly Bill Amount",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Total EB Bill in ₹",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                val primaryColor = Color(0xFF0F766E)
                val outlineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height - 24.dp.toPx()
                    val barCount = sortedBills.size
                    val slotWidth = width / barCount
                    val barWidth = (slotWidth * 0.5f).coerceAtMost(32.dp.toPx())

                    drawLine(
                        color = outlineColor,
                        start = Offset(0f, height),
                        end = Offset(width, height),
                        strokeWidth = 1.dp.toPx()
                    )

                    sortedBills.forEachIndexed { index, bill ->
                        val centerX = slotWidth * index + (slotWidth / 2f)
                        val barLeft = centerX - (barWidth / 2f)
                        val barHeight = ((bill.billAmount / maxAmount) * height).toFloat()

                        drawRoundRect(
                            color = primaryColor,
                            topLeft = Offset(barLeft, height - barHeight),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .height(24.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    sortedBills.forEach { bill ->
                        val shortMonth = bill.monthLabel.split(" ").firstOrNull() ?: bill.billingMonth
                        Text(
                            text = shortMonth,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

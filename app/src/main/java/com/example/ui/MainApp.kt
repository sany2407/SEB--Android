package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ElectricMeter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.BillDetailsDialog
import com.example.ui.screens.BillsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomesScreen
import com.example.ui.screens.MeterReadingsScreen
import com.example.ui.screens.NewBillWizardDialog
import com.example.ui.screens.SettingsScreen
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.flow.collectLatest

enum class AppScreen(val title: String, val icon: ImageVector, val tag: String) {
    DASHBOARD("Dashboard", Icons.Default.Speed, "nav_dashboard"),
    BILLS("Bills", Icons.Default.Receipt, "nav_bills"),
    READINGS("Readings", Icons.Default.ElectricMeter, "nav_readings"),
    HOMES("Homes", Icons.Default.Home, "nav_homes"),
    HISTORY("History", Icons.Default.History, "nav_history"),
    SETTINGS("Settings", Icons.Default.Settings, "nav_settings")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    var currentScreen by remember { mutableStateOf(AppScreen.DASHBOARD) }
    var showNewBillWizard by remember { mutableStateOf(false) }

    val homes by viewModel.homes.collectAsStateWithLifecycle()
    val activeHomes by viewModel.activeHomes.collectAsStateWithLifecycle()
    val meters by viewModel.meters.collectAsStateWithLifecycle()
    val mainMeter by viewModel.mainMeter.collectAsStateWithLifecycle()
    val bills by viewModel.bills.collectAsStateWithLifecycle()
    val latestBill by viewModel.latestBill.collectAsStateWithLifecycle()
    val recentBills by viewModel.recentBills.collectAsStateWithLifecycle()
    val readings by viewModel.readings.collectAsStateWithLifecycle()
    val splits by viewModel.splits.collectAsStateWithLifecycle()
    val payments by viewModel.payments.collectAsStateWithLifecycle()
    val attachments by viewModel.attachments.collectAsStateWithLifecycle()
    val selectedBill by viewModel.selectedBill.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel.userMessage) {
        viewModel.userMessage.collectLatest { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Handle back button: if on sub-screen, return to DASHBOARD
    BackHandler(enabled = currentScreen != AppScreen.DASHBOARD) {
        currentScreen = AppScreen.DASHBOARD
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWideScreen = maxWidth > 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            // Adaptive Navigation Rail on wide screens (tablets)
            if (isWideScreen) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    header = {
                        FloatingActionButton(
                            onClick = { showNewBillWizard = true },
                            modifier = Modifier
                                .padding(vertical = 12.dp)
                                .testTag("fab_new_bill_rail")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "New Bill")
                        }
                    }
                ) {
                    AppScreen.values().forEach { screen ->
                        NavigationRailItem(
                            selected = currentScreen == screen,
                            onClick = { currentScreen = screen },
                            icon = { Icon(screen.icon, contentDescription = screen.title) },
                            label = { Text(screen.title, fontSize = 11.sp) },
                            modifier = Modifier.testTag(screen.tag)
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                text = currentScreen.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            )
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                },
                bottomBar = {
                    if (!isWideScreen) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 8.dp
                        ) {
                            AppScreen.values().forEach { screen ->
                                NavigationBarItem(
                                    selected = currentScreen == screen,
                                    onClick = { currentScreen = screen },
                                    icon = { Icon(screen.icon, contentDescription = screen.title) },
                                    label = { Text(screen.title, fontSize = 10.sp, maxLines = 1) },
                                    modifier = Modifier.testTag(screen.tag)
                                )
                            }
                        }
                    }
                },
                floatingActionButton = {
                    if (!isWideScreen && currentScreen != AppScreen.SETTINGS) {
                        FloatingActionButton(
                            onClick = { showNewBillWizard = true },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.testTag("fab_new_bill")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "New Monthly Bill")
                        }
                    }
                }
            ) { innerPadding ->
                val contentModifier = Modifier.padding(innerPadding)

                when (currentScreen) {
                    AppScreen.DASHBOARD -> {
                        DashboardScreen(
                            latestBill = latestBill,
                            recentBills = recentBills,
                            allBills = bills,
                            homes = homes,
                            splits = splits,
                            onOpenNewBill = { showNewBillWizard = true },
                            onSelectBill = { viewModel.selectBill(it) },
                            onSelectHome = {
                                viewModel.selectHome(it)
                                currentScreen = AppScreen.HOMES
                            },
                            modifier = contentModifier
                        )
                    }

                    AppScreen.BILLS -> {
                        BillsScreen(
                            bills = bills,
                            onSelectBill = { viewModel.selectBill(it) },
                            onOpenNewBill = { showNewBillWizard = true },
                            modifier = contentModifier
                        )
                    }

                    AppScreen.READINGS -> {
                        MeterReadingsScreen(
                            readings = readings,
                            homes = homes,
                            meters = meters,
                            onSaveReading = { reading, atts -> viewModel.recordMeterReading(reading, atts) },
                            onDeleteReading = {},
                            modifier = contentModifier
                        )
                    }

                    AppScreen.HOMES -> {
                        HomesScreen(
                            homes = homes,
                            mainMeter = mainMeter,
                            splits = splits,
                            readings = readings,
                            onAddHome = { name, occ, mtr, notes -> viewModel.addHome(name, occ, mtr, notes) },
                            onUpdateHome = { viewModel.updateHome(it) },
                            onToggleActive = { viewModel.toggleHomeActive(it) },
                            onDeleteHome = { viewModel.deleteHome(it) },
                            modifier = contentModifier
                        )
                    }

                    AppScreen.HISTORY -> {
                        HistoryScreen(
                            bills = bills,
                            splits = splits,
                            onSelectBill = { viewModel.selectBill(it) },
                            modifier = contentModifier
                        )
                    }

                    AppScreen.SETTINGS -> {
                        SettingsScreen(
                            onResetDemoData = { viewModel.resetDemoData() },
                            modifier = contentModifier
                        )
                    }
                }
            }
        }
    }

    // New Monthly Bill Wizard Dialog (<2 min workflow)
    if (showNewBillWizard) {
        val latestReadingsMap = remember(readings, activeHomes, mainMeter) {
            val map = mutableMapOf<String, Double>()
            mainMeter?.let { m ->
                readings.firstOrNull { it.meterId == m.id || it.homeId == null }?.let {
                    map[m.id] = it.currentReading
                }
            }
            activeHomes.forEach { h ->
                readings.firstOrNull { it.homeId == h.id }?.let {
                    map[h.id] = it.currentReading
                }
            }
            map
        }

        NewBillWizardDialog(
            activeHomes = activeHomes,
            mainMeter = mainMeter,
            latestReadingsMap = latestReadingsMap,
            onDismiss = { showNewBillWizard = false },
            onSave = { bill, splitsList, readingsList, atts ->
                viewModel.saveMonthlyBill(bill, splitsList, readingsList, atts)
                showNewBillWizard = false
            }
        )
    }

    // Bill Details Dialog
    if (selectedBill != null) {
        val bill = selectedBill!!
        val billSplits = remember(bill, splits) { splits.filter { it.billId == bill.id } }
        val billPayments = remember(bill, payments) { payments.filter { it.billId == bill.id } }
        val billAttachments = remember(bill, attachments) { attachments.filter { it.parentId == bill.id } }

        BillDetailsDialog(
            bill = bill,
            splits = billSplits,
            payments = billPayments,
            attachments = billAttachments,
            onDismiss = { viewModel.selectBill(null) },
            onRecordPayment = { amt, date, method, ref, notes, atts ->
                viewModel.recordPayment(bill.id, amt, date, method, ref, notes, atts)
            },
            onDeleteBill = {
                viewModel.deleteBill(bill)
            }
        )
    }
}

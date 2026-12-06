package dev.money.ledger.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.PieChartOutline
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.money.ledger.data.db.TransactionEntity
import dev.money.ledger.data.settings.AppearanceSettings
import dev.money.ledger.ui.components.CategoryManagerDialog
import dev.money.ledger.ui.components.TransactionEditorDialog
import dev.money.ledger.ui.screens.LedgerScreen
import dev.money.ledger.ui.screens.SettingsScreen
import dev.money.ledger.ui.screens.StatsScreen

private enum class AppTab(val label: String) {
    LEDGER("明细"),
    STATS("统计"),
    SETTINGS("设置"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoneyApp(
    viewModel: MainViewModel,
    appearance: AppearanceSettings,
) {
    var selectedTab by rememberSaveable { mutableStateOf(AppTab.LEDGER) }
    var showTransactionEditor by rememberSaveable { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var showCategoryManager by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val categoryUsage by viewModel.categoryUsage.collectAsStateWithLifecycle()
    val monthPageData by viewModel.monthPage.collectAsStateWithLifecycle()
    val statsPageData by viewModel.statsPage.collectAsStateWithLifecycle()
    val statsType by viewModel.currentStatsType.collectAsStateWithLifecycle()
    val categoryStats by viewModel.categoryStats.collectAsStateWithLifecycle()
    val amountsVisible by viewModel.amountsVisible.collectAsStateWithLifecycle()
    val syncConfig by viewModel.syncConfig.collectAsStateWithLifecycle()
    val syncStatus by viewModel.syncStatus.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (selectedTab) {
                            AppTab.LEDGER -> "简账"
                            AppTab.STATS -> "分类统计"
                            AppTab.SETTINGS -> "设置"
                        },
                    )
                },
                actions = {
                    if (selectedTab != AppTab.SETTINGS) {
                        IconButton(onClick = viewModel::toggleAmountsVisible) {
                            Icon(
                                imageVector = if (amountsVisible) {
                                    Icons.Rounded.Visibility
                                } else {
                                    Icons.Rounded.VisibilityOff
                                },
                                contentDescription = if (amountsVisible) "隐藏金额" else "显示金额",
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                ),
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                AppTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = {
                            Icon(
                                imageVector = when (tab) {
                                    AppTab.LEDGER -> Icons.AutoMirrored.Outlined.ReceiptLong
                                    AppTab.STATS -> Icons.Outlined.PieChartOutline
                                    AppTab.SETTINGS -> Icons.Outlined.Settings
                                },
                                contentDescription = tab.label,
                            )
                        },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
        floatingActionButton = {
            if (selectedTab == AppTab.LEDGER) {
                FloatingActionButton(
                    onClick = {
                        editingTransaction = null
                        showTransactionEditor = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "记一笔")
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        when (selectedTab) {
            AppTab.LEDGER -> LedgerScreen(
                modifier = Modifier.padding(innerPadding),
                month = monthPageData.month,
                transactions = monthPageData.transactions,
                categories = categories,
                amountsVisible = amountsVisible,
                onPreviousMonth = { viewModel.shiftMonth(-1) },
                onNextMonth = { viewModel.shiftMonth(1) },
                onSelectMonth = viewModel::selectMonth,
                onEditTransaction = {
                    editingTransaction = it
                    showTransactionEditor = true
                },
                onDeleteTransaction = viewModel::deleteTransaction,
            )

            AppTab.STATS -> StatsScreen(
                modifier = Modifier.padding(innerPadding),
                period = statsPageData.period,
                anchor = statsPageData.anchor,
                range = statsPageData.range,
                transactions = statsPageData.transactions,
                categoryStats = categoryStats,
                selectedType = statsType,
                amountsVisible = amountsVisible,
                    onSelectPeriod = viewModel::selectStatsPeriod,
                    onSelectType = viewModel::selectStatsType,
                    onPrevious = { viewModel.shiftStats(-1) },
                    onNext = { viewModel.shiftStats(1) },
                    onSelectDate = viewModel::selectStatsDate,
            )

            AppTab.SETTINGS -> SettingsScreen(
                modifier = Modifier.padding(innerPadding),
                categories = categories,
                appearance = appearance,
                syncConfig = syncConfig,
                syncStatus = syncStatus,
                onOpenCategories = { showCategoryManager = true },
                onSelectTheme = viewModel::selectTheme,
                onSelectThemeMode = viewModel::selectThemeMode,
                onImportBackup = viewModel::importBackup,
                onExportBackup = viewModel::exportBackup,
                onExportCsv = viewModel::exportCsv,
                onSaveSyncConfig = viewModel::saveSyncConfig,
                onSyncNow = viewModel::syncNow,
            )
        }
    }

    if (showTransactionEditor) {
        TransactionEditorDialog(
            categories = categories,
            categoryUsage = categoryUsage,
            initialTransaction = editingTransaction,
            onDismiss = {
                showTransactionEditor = false
                editingTransaction = null
            },
            onSave = { type, amountMinor, categoryId, note, date ->
                val current = editingTransaction
                if (current == null) {
                    viewModel.addTransaction(
                        type = type,
                        amountMinor = amountMinor,
                        categoryId = categoryId,
                        note = note,
                        date = date,
                        onSaved = { showTransactionEditor = false },
                    )
                } else {
                    viewModel.updateTransaction(
                        transaction = current,
                        type = type,
                        amountMinor = amountMinor,
                        categoryId = categoryId,
                        note = note,
                        date = date,
                        onSaved = {
                            showTransactionEditor = false
                            editingTransaction = null
                        },
                    )
                }
            },
        )
    }

    if (showCategoryManager) {
        CategoryManagerDialog(
            categories = categories,
            onDismiss = { showCategoryManager = false },
            onAddCategory = viewModel::addCategory,
            onUpdateCategory = viewModel::updateCategory,
            onDeleteCategory = viewModel::deleteCategory,
        )
    }
}


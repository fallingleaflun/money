package dev.money.ledger.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.money.ledger.data.db.CategoryEntity
import dev.money.ledger.data.db.DEFAULT_CATEGORY_ICON
import dev.money.ledger.data.db.EntryType
import dev.money.ledger.data.db.TransactionEntity
import dev.money.ledger.domain.CalculatorEngine
import dev.money.ledger.domain.StatsCalculator
import dev.money.ledger.ui.components.CategoryIconBadge
import dev.money.ledger.ui.components.MoneyDatePickerDialog
import dev.money.ledger.ui.components.periodSwipe
import dev.money.ledger.ui.components.periodSlideTransition
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

private data class LedgerTransitionPage(
    val month: LocalDate,
    val transactions: List<TransactionEntity>,
    val categories: List<CategoryEntity>,
    val amountsVisible: Boolean,
)

@Composable
fun LedgerScreen(
    modifier: Modifier,
    month: LocalDate,
    transactions: List<TransactionEntity>,
    categories: List<CategoryEntity>,
    amountsVisible: Boolean,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectMonth: (LocalDate) -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
) {
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    val page = LedgerTransitionPage(
        month = month,
        transactions = transactions,
        categories = categories,
        amountsVisible = amountsVisible,
    )
    Column(
        modifier = modifier
            .fillMaxSize()
            .periodSwipe(
                onPrevious = onPreviousMonth,
                onNext = onNextMonth,
            ),
    ) {
        MonthNavigator(
            month = month,
            onPrevious = onPreviousMonth,
            onNext = onNextMonth,
            onPickDate = { showDatePicker = true },
        )
        AnimatedContent(
            targetState = page,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            transitionSpec = {
                periodSlideTransition(
                    initialStart = initialState.month.withDayOfMonth(1),
                    targetStart = targetState.month.withDayOfMonth(1),
                )
            },
            contentKey = { it.month.withDayOfMonth(1) },
            label = "ledger-content",
        ) { target ->
            LedgerPeriodBody(
                page = target,
                onEditTransaction = onEditTransaction,
                onDeleteTransaction = onDeleteTransaction,
            )
        }
    }

    if (showDatePicker) {
        MoneyDatePickerDialog(
            initialDate = month,
            title = "选择月份",
            description = "选择该月中的任意一天，明细会切换到对应月份。",
            confirmLabel = "查看此月",
            onDateSelected = {
                onSelectMonth(it)
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false },
        )
    }
}

@Composable
private fun LedgerPeriodBody(
    page: LedgerTransitionPage,
    onEditTransaction: (TransactionEntity) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
) {
    val categoryById = remember(page.categories) {
        page.categories.associateBy { it.id }
    }
    val expense = page.transactions
        .filter { it.type == EntryType.EXPENSE }
        .sumOf { it.amountMinor }
    val income = page.transactions
        .filter { it.type == EntryType.INCOME }
        .sumOf { it.amountMinor }
    val grouped = remember(page.transactions) {
        page.transactions.groupBy { LocalDate.ofEpochDay(it.occurredOnEpochDay) }
            .toSortedMap(compareByDescending { it })
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 20.dp,
            end = 20.dp,
            bottom = 104.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            SummaryCard(
                expense = expense,
                income = income,
                visible = page.amountsVisible,
            )
        }
        if (page.transactions.isEmpty()) {
            item {
                EmptyLedger()
            }
        } else {
            grouped.forEach { (date, rows) ->
                item(key = "date-$date") {
                    DailyTotalHeader(
                        date = date,
                        expense = rows
                            .filter { it.type == EntryType.EXPENSE }
                            .sumOf { it.amountMinor },
                        income = rows
                            .filter { it.type == EntryType.INCOME }
                            .sumOf { it.amountMinor },
                        visible = page.amountsVisible,
                    )
                }
                items(rows, key = { it.id }) { transaction ->
                    TransactionRow(
                        transaction = transaction,
                        category = categoryById[transaction.categoryId],
                        amountsVisible = page.amountsVisible,
                        onEdit = { onEditTransaction(transaction) },
                        onDelete = { onDeleteTransaction(transaction) },
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyTotalHeader(
    date: LocalDate,
    expense: Long,
    income: Long,
    visible: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = dateLabel(date),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "支出 ${if (visible) CalculatorEngine.formatMoney(expense) else "¥••••"}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
            if (income > 0) {
                Text(
                    text = "收入 ${if (visible) CalculatorEngine.formatMoney(income) else "¥••••"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun MonthNavigator(
    month: LocalDate,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onPickDate: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onPrevious) {
            Icon(Icons.Rounded.ChevronLeft, contentDescription = "上个月")
        }
        AnimatedContent(
            targetState = month,
            modifier = Modifier.weight(1f),
            transitionSpec = {
                periodSlideTransition(
                    initialStart = initialState.withDayOfMonth(1),
                    targetStart = targetState.withDayOfMonth(1),
                )
            },
            contentKey = { it.withDayOfMonth(1) },
            label = "ledger-month-label",
        ) { targetMonth ->
            Text(
                text = StatsCalculator.monthLabel(targetMonth),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onPickDate),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
        IconButton(onClick = onNext) {
            Icon(Icons.Rounded.ChevronRight, contentDescription = "下个月")
        }
    }
}

@Composable
private fun SummaryCard(
    expense: Long,
    income: Long,
    visible: Boolean,
) {
    val colorScheme = MaterialTheme.colorScheme
    val usesDarkContainers = colorScheme.primary.luminance() > 0.55f
    val startColor = if (usesDarkContainers) colorScheme.primaryContainer else colorScheme.primary
    val endColor = if (usesDarkContainers) colorScheme.tertiaryContainer else colorScheme.tertiary
    val contentColor = if (usesDarkContainers) {
        colorScheme.onPrimaryContainer
    } else {
        colorScheme.onPrimary
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = Color.Transparent,
        shadowElevation = 0.dp,
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(startColor, endColor),
                    ),
                )
                .padding(horizontal = 24.dp, vertical = 22.dp),
        ) {
            Column {
                Text(
                    text = "本月支出",
                    style = MaterialTheme.typography.labelLarge,
                    color = contentColor.copy(alpha = 0.78f),
                )
                Spacer(Modifier.height(7.dp))
                Text(
                    text = if (visible) CalculatorEngine.formatMoney(expense) else "¥ ••••",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                )
                Spacer(Modifier.height(22.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    SummaryPair("收入", income, visible, contentColor)
                    SummaryPair("结余", income - expense, visible, contentColor)
                }
            }
        }
    }
}

@Composable
private fun SummaryPair(
    label: String,
    amount: Long,
    visible: Boolean,
    contentColor: Color,
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor.copy(alpha = 0.68f),
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = if (visible) CalculatorEngine.formatMoney(amount) else "¥ ••••",
            style = MaterialTheme.typography.titleMedium,
            color = contentColor,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun TransactionRow(
    transaction: TransactionEntity,
    category: CategoryEntity?,
    amountsVisible: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (category != null) {
                CategoryIconBadge(
                    category = category,
                    modifier = Modifier.size(42.dp),
                    iconSize = 22.dp,
                )
            } else {
                CategoryIconBadge(
                    iconKey = DEFAULT_CATEGORY_ICON,
                    colorHex = "#8D99AE",
                    modifier = Modifier.size(42.dp),
                    iconSize = 22.dp,
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
            ) {
                Text(
                    text = category?.name ?: "未分类",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                )
                if (transaction.note.isNotBlank()) {
                    Text(
                        text = transaction.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
            Text(
                text = if (amountsVisible) {
                    val prefix = if (transaction.type == EntryType.EXPENSE) "-" else "+"
                    "$prefix${CalculatorEngine.formatMoney(transaction.amountMinor)}"
                } else {
                    "¥ ••••"
                },
                color = if (transaction.type == EntryType.INCOME) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        Icons.Rounded.MoreVert,
                        contentDescription = "账目操作",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    DropdownMenuItem(
                        text = { Text("编辑这笔账") },
                        onClick = {
                            menuExpanded = false
                            onEdit()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("删除这笔账") },
                        onClick = {
                            menuExpanded = false
                            confirmDelete = true
                        },
                    )
                }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("删除这笔账？") },
            text = { Text("删除后仍可通过 GitHub 同步到其他设备。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        onDelete()
                    },
                ) {
                    Text("删除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text("取消")
                }
            },
        )
    }
}

@Composable
private fun EmptyLedger() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "静待第一笔记录",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "点击右下角的 +，记下一笔收支。",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

private fun dateLabel(date: LocalDate): String {
    val today = LocalDate.now()
    return when (date) {
        today -> "今天 · ${date.monthValue}月${date.dayOfMonth}日"
        today.minusDays(1) -> "昨天 · ${date.monthValue}月${date.dayOfMonth}日"
        else -> {
            val weekday = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.SIMPLIFIED_CHINESE)
            "${date.monthValue}月${date.dayOfMonth}日 · $weekday"
        }
    }
}

internal fun parseColor(hex: String): Color =
    runCatching { Color(android.graphics.Color.parseColor(hex)) }
        .getOrDefault(Color(0xFF8D99AE))

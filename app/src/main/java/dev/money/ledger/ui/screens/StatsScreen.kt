package dev.money.ledger.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.money.ledger.data.db.EntryType
import dev.money.ledger.data.db.TransactionEntity
import dev.money.ledger.domain.CalculatorEngine
import dev.money.ledger.domain.CategoryStat
import dev.money.ledger.domain.StatsPeriod
import dev.money.ledger.domain.StatsRange
import dev.money.ledger.ui.components.CategoryIconBadge
import dev.money.ledger.ui.components.MoneyDatePickerDialog
import dev.money.ledger.ui.components.periodSwipe
import dev.money.ledger.ui.components.periodSlideTransition
import java.time.LocalDate

private data class StatsTransitionPage(
    val period: StatsPeriod,
    val range: StatsRange,
    val transactions: List<TransactionEntity>,
    val categoryStats: List<CategoryStat>,
    val selectedType: EntryType,
    val amountsVisible: Boolean,
)

@Composable
fun StatsScreen(
    modifier: Modifier,
    period: StatsPeriod,
    anchor: LocalDate,
    range: StatsRange,
    transactions: List<TransactionEntity>,
    categoryStats: List<CategoryStat>,
    selectedType: EntryType,
    amountsVisible: Boolean,
    onSelectPeriod: (StatsPeriod) -> Unit,
    onSelectType: (EntryType) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
) {
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    val page = StatsTransitionPage(
        period = period,
        range = range,
        transactions = transactions,
        categoryStats = categoryStats,
        selectedType = selectedType,
        amountsVisible = amountsVisible,
    )
    Column(
        modifier = modifier
            .fillMaxSize()
            .periodSwipe(
                onPrevious = onPrevious,
                onNext = onNext,
            )
            .padding(horizontal = 20.dp),
    ) {
        PeriodSelector(
            selected = period,
            onSelect = onSelectPeriod,
        )
        Spacer(Modifier.height(14.dp))
        RangeNavigator(
            range = range,
            onPrevious = onPrevious,
            onNext = onNext,
            onPickDate = { showDatePicker = true },
        )
        Spacer(Modifier.height(14.dp))
        TypeSelector(
            selected = selectedType,
            onSelect = onSelectType,
        )
        Spacer(Modifier.height(14.dp))
        AnimatedContent(
            targetState = page,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            transitionSpec = {
                periodSlideTransition(
                    initialStart = initialState.range.start,
                    targetStart = targetState.range.start,
                )
            },
            contentKey = { it.period to it.range.start },
            label = "stats-content",
        ) { target ->
            StatsPeriodBody(page = target)
        }
    }

    if (showDatePicker) {
        val (title, description, confirmLabel) = when (period) {
            StatsPeriod.DAY -> Triple("选择日期", "选择要查看的具体一天。", "查看此日")
            StatsPeriod.WEEK -> Triple("选择周", "选择该周内的任意一天。", "查看此周")
            StatsPeriod.MONTH -> Triple("选择月份", "选择该月内的任意一天。", "查看此月")
            StatsPeriod.YEAR -> Triple("选择年份", "选择该年内的任意一天。", "查看此年")
        }
        MoneyDatePickerDialog(
            initialDate = anchor,
            title = title,
            description = description,
            confirmLabel = confirmLabel,
            onDateSelected = {
                onSelectDate(it)
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false },
        )
    }
}

@Composable
private fun StatsPeriodBody(page: StatsTransitionPage) {
    val expense = remember(page.transactions) {
        page.transactions.filter { it.type == EntryType.EXPENSE }.sumOf { it.amountMinor }
    }
    val income = remember(page.transactions) {
        page.transactions.filter { it.type == EntryType.INCOME }.sumOf { it.amountMinor }
    }
    val selectedTotal = page.categoryStats.sumOf { it.amountMinor }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MiniSummary(
                    modifier = Modifier.weight(1f),
                    label = "支出",
                    amount = expense,
                    visible = page.amountsVisible,
                )
                MiniSummary(
                    modifier = Modifier.weight(1f),
                    label = "收入",
                    amount = income,
                    visible = page.amountsVisible,
                )
            }
        }
        item {
            CategoryOverview(
                stats = page.categoryStats,
                total = selectedTotal,
                type = page.selectedType,
                amountsVisible = page.amountsVisible,
            )
        }
        if (page.categoryStats.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 44.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "这个周期还没有${if (page.selectedType == EntryType.EXPENSE) "支出" else "收入"}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "记录几笔后，这里会按分类汇总。",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            item {
                Text(
                    text = "分类明细",
                    modifier = Modifier.padding(top = 6.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            items(page.categoryStats, key = { it.categoryId }) { stat ->
                CategoryDetailRow(
                    stat = stat,
                    total = selectedTotal,
                    visible = page.amountsVisible,
                )
            }
        }
    }
}

@Composable
private fun PeriodSelector(
    selected: StatsPeriod,
    onSelect: (StatsPeriod) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            StatsPeriod.entries.forEach { period ->
                val isSelected = period == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.surface else androidx.compose.ui.graphics.Color.Transparent,
                        )
                        .clickable { onSelect(period) }
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = period.label,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    )
                }
            }
        }
    }
}

@Composable
private fun RangeNavigator(
    range: StatsRange,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onPickDate: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onPrevious) {
            Icon(Icons.Rounded.ChevronLeft, contentDescription = "上一周期")
        }
        AnimatedContent(
            targetState = range,
            modifier = Modifier.weight(1f),
            transitionSpec = {
                periodSlideTransition(
                    initialStart = initialState.start,
                    targetStart = targetState.start,
                )
            },
            contentKey = { it.start },
            label = "stats-range-label",
        ) { targetRange ->
            Text(
                text = targetRange.label,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onPickDate),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
        IconButton(onClick = onNext) {
            Icon(Icons.Rounded.ChevronRight, contentDescription = "下一周期")
        }
    }
}

@Composable
private fun MiniSummary(
    modifier: Modifier,
    label: String,
    amount: Long,
    visible: Boolean,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = if (visible) CalculatorEngine.formatMoney(amount) else "¥ ••••",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun TypeSelector(
    selected: EntryType,
    onSelect: (EntryType) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = selected == EntryType.EXPENSE,
            onClick = { onSelect(EntryType.EXPENSE) },
            label = { Text("支出分类") },
        )
        FilterChip(
            selected = selected == EntryType.INCOME,
            onClick = { onSelect(EntryType.INCOME) },
            label = { Text("收入分类") },
        )
    }
}

@Composable
private fun CategoryOverview(
    stats: List<CategoryStat>,
    total: Long,
    type: EntryType,
    amountsVisible: Boolean,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(contentAlignment = Alignment.Center) {
                DonutChart(
                    stats = stats,
                    total = total,
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (type == EntryType.EXPENSE) "总支出" else "总收入",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (amountsVisible) {
                            CalculatorEngine.formatMoney(total)
                        } else {
                            "¥ ••••"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun DonutChart(
    stats: List<CategoryStat>,
    total: Long,
) {
    val emptyColor = MaterialTheme.colorScheme.surfaceVariant
    val colors = remember(stats) {
        stats.map { parseColor(it.colorHex) }
    }
    Canvas(modifier = Modifier.size(192.dp)) {
        val strokeWidth = 25.dp.toPx()
        drawArc(
            color = emptyColor,
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
            size = size.copy(
                width = size.width - strokeWidth,
                height = size.height - strokeWidth,
            ),
            style = Stroke(width = strokeWidth),
        )
        if (total <= 0) return@Canvas
        var startAngle = -90f
        stats.forEachIndexed { index, stat ->
            val sweep = stat.amountMinor.toFloat() / total.toFloat() * 360f
            if (sweep > 0.2f) {
                drawArc(
                    color = colors[index],
                    startAngle = startAngle + 1.5f,
                    sweepAngle = (sweep - 3f).coerceAtLeast(0.5f),
                    useCenter = false,
                    topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
                    size = size.copy(
                        width = size.width - strokeWidth,
                        height = size.height - strokeWidth,
                    ),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                )
            }
            startAngle += sweep
        }
    }
}

@Composable
private fun CategoryDetailRow(
    stat: CategoryStat,
    total: Long,
    visible: Boolean,
) {
    val color = parseColor(stat.colorHex)
    val fraction = if (total > 0) stat.amountMinor.toFloat() / total else 0f
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CategoryIconBadge(
                iconKey = stat.iconKey,
                colorHex = stat.colorHex,
                modifier = Modifier.size(34.dp),
                iconSize = 18.dp,
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stat.name,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = if (visible) CalculatorEngine.formatMoney(stat.amountMinor) else "¥ ••••",
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape),
                    color = color,
                    trackColor = color.copy(alpha = 0.12f),
                )
            }
            Text(
                text = "${(fraction * 100).toInt()}%",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

package dev.money.ledger.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import dev.money.ledger.data.db.CategoryEntity
import dev.money.ledger.data.db.CategoryUsage
import dev.money.ledger.data.db.EntryType
import dev.money.ledger.domain.CalculatorEngine
import dev.money.ledger.domain.rankCategories
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun TransactionEditorDialog(
    categories: List<CategoryEntity>,
    categoryUsage: List<CategoryUsage>,
    initialTransaction: dev.money.ledger.data.db.TransactionEntity? = null,
    onDismiss: () -> Unit,
    onSave: (EntryType, Long, String, String, LocalDate) -> Unit,
) {
    var type by remember(initialTransaction?.id) {
        mutableStateOf(initialTransaction?.type ?: EntryType.EXPENSE)
    }
    var selectedCategoryId by remember(initialTransaction?.id) {
        mutableStateOf(initialTransaction?.categoryId.orEmpty())
    }
    var date by remember(initialTransaction?.id) {
        mutableStateOf(
            initialTransaction?.let { LocalDate.ofEpochDay(it.occurredOnEpochDay) }
                ?: LocalDate.now(),
        )
    }
    var note by remember(initialTransaction?.id) {
        mutableStateOf(initialTransaction?.note.orEmpty())
    }
    var expression by remember(initialTransaction?.id) {
        mutableStateOf(
            initialTransaction?.let {
                java.math.BigDecimal.valueOf(it.amountMinor, 2)
                    .stripTrailingZeros()
                    .toPlainString()
            }.orEmpty(),
        )
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var showCategoryPicker by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val navigationBarHeight = WindowInsets.navigationBars
        .asPaddingValues()
        .calculateBottomPadding()
    val bottomClearance = if (navigationBarHeight > 48.dp) {
        navigationBarHeight
    } else {
        48.dp
    }
    val rankedCategories = remember(categories, categoryUsage, type) {
        rankCategories(categories, categoryUsage, type)
    }
    val visibleCategories = rankedCategories.take(7)
    val evaluated = remember(expression) { CalculatorEngine.evaluate(expression) }
    val amountMinor = evaluated?.let(CalculatorEngine::toMinorUnits)

    LaunchedEffect(type, rankedCategories) {
        if (rankedCategories.none { it.id == selectedCategoryId }) {
            selectedCategoryId = rankedCategories.firstOrNull()?.id.orEmpty()
        }
    }

    fun appendDigit(value: String) {
        focusManager.clearFocus()
        if (expression == "0") {
            expression = value.trimStart('0').ifBlank { "0" }
            return
        }
        expression += value
    }

    fun appendDecimal() {
        focusManager.clearFocus()
        val currentNumber = expression.takeLastWhile { it.isDigit() || it == '.' }
        if ('.' in currentNumber) return
        expression = when {
            expression.isBlank() -> "0."
            expression.last() in "+−×÷" -> expression + "0."
            else -> expression + "."
        }
    }

    fun appendOperator(operator: String) {
        focusManager.clearFocus()
        if (expression.isBlank()) return
        expression = when {
            expression.last() in "+−×÷" -> expression.dropLast(1) + operator
            expression.endsWith(".") -> expression + "0$operator"
            else -> expression + operator
        }
    }

    fun openDatePicker() {
        showDatePicker = true
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(
                        WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
                    ),
                )
                .imePadding(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "关闭")
                    }
                    Text(
                        text = if (initialTransaction == null) "记一笔" else "编辑账目",
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.width(48.dp))
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clipToBounds()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                ) {
                    TypeToggle(
                        selected = type,
                        onSelect = { type = it },
                    )
                    Spacer(Modifier.height(18.dp))
                    AmountDisplay(
                        expression = expression,
                        evaluated = evaluated,
                    )
                    Spacer(Modifier.height(18.dp))
                    Text(
                        text = "分类",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    if (rankedCategories.isEmpty()) {
                        Text(
                            text = "还没有可用分类，请先在设置中创建。",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    } else {
                        CategoryQuickGrid(
                            categories = visibleCategories,
                            selectedCategoryId = selectedCategoryId,
                            onSelect = { selectedCategoryId = it.id },
                            onMore = { showCategoryPicker = true },
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(2f)
                                .height(56.dp)
                                .clickable(onClick = ::openDatePicker),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                            ),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = date.format(DateTimeFormatter.ofPattern("M月d日")),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                )
                            }
                        }
                        OutlinedTextField(
                            value = note,
                            onValueChange = { note = it.take(80) },
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp),
                            placeholder = { Text("备注") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                        )
                        Button(
                            onClick = {
                                val categoryId = selectedCategoryId
                                val minor = amountMinor
                                if (minor != null && categoryId.isNotBlank()) {
                                    onSave(type, minor, categoryId, note, date)
                                }
                            },
                            enabled = amountMinor != null && selectedCategoryId.isNotBlank(),
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                        ) {
                            Text(
                                text = if (initialTransaction == null) "确认" else "保存",
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    CalculatorKeys(
                        onDigit = ::appendDigit,
                        onDecimal = ::appendDecimal,
                        onOperator = ::appendOperator,
                        onBackspace = {
                            expression = expression.dropLast(1)
                        },
                    )
                    Spacer(Modifier.height(10.dp))
                }
                Spacer(Modifier.height(bottomClearance))
            }
        }
    }

    if (showCategoryPicker) {
        CategoryPickerDialog(
            categories = rankedCategories,
            type = type,
            selectedCategoryId = selectedCategoryId,
            onSelect = { category ->
                selectedCategoryId = category.id
                showCategoryPicker = false
            },
            onDismiss = { showCategoryPicker = false },
        )
    }

    if (showDatePicker) {
        MoneyDatePickerDialog(
            initialDate = date,
            title = "选择记账日期",
            confirmLabel = "使用此日期",
            onDateSelected = {
                date = it
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false },
        )
    }
}

@Composable
private fun TypeToggle(
    selected: EntryType,
    onSelect: (EntryType) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
        ) {
            listOf(
                EntryType.EXPENSE to "支出",
                EntryType.INCOME to "收入",
            ).forEach { (value, label) ->
                val active = value == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (active) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.58f)
                            } else {
                                Color.Transparent
                            },
                        )
                        .clickable { onSelect(value) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        color = if (active) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                    )
                }
            }
        }
    }
}

@Composable
private fun AmountDisplay(
    expression: String,
    evaluated: java.math.BigDecimal?,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.46f),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
        ),
    ) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
            Text(
                text = expression.ifBlank { "0" },
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End,
                style = MaterialTheme.typography.headlineSmall,
                color = if (evaluated == null) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 2,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = evaluated?.let(CalculatorEngine::displayValue) ?: " ",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun CategoryQuickGrid(
    categories: List<CategoryEntity>,
    selectedCategoryId: String,
    onSelect: (CategoryEntity) -> Unit,
    onMore: () -> Unit,
) {
    val selectedOutsideQuickGrid = categories.none { it.id == selectedCategoryId }
    val slots = buildList {
        addAll(categories.map(QuickCategorySlot::Category))
        add(QuickCategorySlot.More)
    }
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        slots.chunked(4).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                repeat(4) { index ->
                    when (val slot = row.getOrNull(index)) {
                        is QuickCategorySlot.Category -> QuickCategoryTile(
                            category = slot.category,
                            selected = slot.category.id == selectedCategoryId,
                            modifier = Modifier.weight(1f),
                            onClick = { onSelect(slot.category) },
                        )
                        QuickCategorySlot.More -> MoreCategoriesTile(
                            modifier = Modifier.weight(1f),
                            selected = selectedOutsideQuickGrid,
                            onClick = onMore,
                        )
                        null -> Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

private sealed interface QuickCategorySlot {
    data class Category(val category: CategoryEntity) : QuickCategorySlot
    data object More : QuickCategorySlot
}

@Composable
private fun QuickCategoryTile(
    category: CategoryEntity,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val color = parseCategoryColor(category.colorHex)
    Surface(
        modifier = modifier
            .height(44.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(13.dp),
        color = if (selected) {
            color.copy(alpha = 0.16f)
        } else {
            MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
        },
        border = BorderStroke(
            width = if (selected) 1.2.dp else 1.dp,
            color = if (selected) {
                color
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
            },
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            CategoryIconBadge(
                category = category,
                modifier = Modifier.size(18.dp),
                iconSize = 12.dp,
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = categoryDisplayName(category.name),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (selected) color else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun MoreCategoriesTile(
    modifier: Modifier,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = modifier
            .height(44.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(13.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        },
        border = BorderStroke(
            width = if (selected) 1.2.dp else 1.dp,
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
            },
        ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                Icons.Rounded.Apps,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = "更多",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun CalculatorKeys(
    modifier: Modifier = Modifier,
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (String) -> Unit,
    onBackspace: () -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        CalculatorRow {
            CalculatorKey("×", Modifier.weight(1f), { onOperator("×") }, accent = true)
            CalculatorKey("7", Modifier.weight(1f), { onDigit("7") })
            CalculatorKey("8", Modifier.weight(1f), { onDigit("8") })
            CalculatorKey("9", Modifier.weight(1f), { onDigit("9") })
        }
        CalculatorRow {
            CalculatorKey("÷", Modifier.weight(1f), { onOperator("÷") }, accent = true)
            CalculatorKey("4", Modifier.weight(1f), { onDigit("4") })
            CalculatorKey("5", Modifier.weight(1f), { onDigit("5") })
            CalculatorKey("6", Modifier.weight(1f), { onDigit("6") })
        }
        CalculatorRow {
            CalculatorKey("−", Modifier.weight(1f), { onOperator("−") }, accent = true)
            CalculatorKey("1", Modifier.weight(1f), { onDigit("1") })
            CalculatorKey("2", Modifier.weight(1f), { onDigit("2") })
            CalculatorKey("3", Modifier.weight(1f), { onDigit("3") })
        }
        CalculatorRow {
            CalculatorKey("+", Modifier.weight(1f), { onOperator("+") }, accent = true)
            CalculatorKey(".", Modifier.weight(1f), onDecimal)
            CalculatorKey("0", Modifier.weight(1f), { onDigit("0") })
            CalculatorKey(
                content = {
                    Icon(
                        Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = "退格",
                    )
                },
                modifier = Modifier.weight(1f),
                onClick = onBackspace,
                danger = true,
            )
        }
    }
}

@Composable
private fun CalculatorRow(content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        content = content,
    )
}

@Composable
private fun CalculatorKey(
    label: String,
    modifier: Modifier,
    onClick: () -> Unit,
    accent: Boolean = false,
    danger: Boolean = false,
) {
    CalculatorKey(
        content = { Text(label, style = MaterialTheme.typography.titleMedium) },
        modifier = modifier,
        onClick = onClick,
        accent = accent,
        danger = danger,
    )
}

@Composable
private fun CalculatorKey(
    content: @Composable () -> Unit,
    modifier: Modifier,
    onClick: () -> Unit,
    accent: Boolean = false,
    danger: Boolean = false,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(15.dp),
        color = when {
            danger -> MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
            accent -> MaterialTheme.colorScheme.primaryContainer
            else -> MaterialTheme.colorScheme.surface
        },
        contentColor = when {
            danger -> MaterialTheme.colorScheme.error
            accent -> MaterialTheme.colorScheme.onPrimaryContainer
            else -> MaterialTheme.colorScheme.onSurface
        },
        border = BorderStroke(
            width = 1.dp,
            color = when {
                danger -> MaterialTheme.colorScheme.error.copy(alpha = 0.35f)
                accent -> MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
            },
        ),
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}


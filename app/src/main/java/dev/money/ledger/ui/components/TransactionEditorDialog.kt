package dev.money.ledger.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import dev.money.ledger.data.db.CategoryEntity
import dev.money.ledger.data.db.EntryType
import dev.money.ledger.domain.CalculatorEngine
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun TransactionEditorDialog(
    categories: List<CategoryEntity>,
    onDismiss: () -> Unit,
    onSave: (EntryType, Long, String, String, LocalDate) -> Unit,
) {
    var type by remember { mutableStateOf(EntryType.EXPENSE) }
    var selectedCategoryId by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(LocalDate.now()) }
    var note by remember { mutableStateOf("") }
    var expression by remember { mutableStateOf("") }
    var justCalculated by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val categoryScroll = rememberScrollState()
    val visibleCategories = categories.filter { it.type == type }
    val evaluated = remember(expression) { CalculatorEngine.evaluate(expression) }
    val amountMinor = evaluated?.let(CalculatorEngine::toMinorUnits)

    LaunchedEffect(type, categories) {
        if (visibleCategories.none { it.id == selectedCategoryId }) {
            selectedCategoryId = visibleCategories.firstOrNull()?.id.orEmpty()
        }
    }

    fun appendDigit(value: String) {
        focusManager.clearFocus()
        if (justCalculated || expression == "0") {
            expression = value.trimStart('0').ifBlank { "0" }
            justCalculated = false
            return
        }
        expression += value
        justCalculated = false
    }

    fun appendDecimal() {
        focusManager.clearFocus()
        if (justCalculated) {
            expression = "0."
            justCalculated = false
            return
        }
        val currentNumber = expression.takeLastWhile { it.isDigit() || it == '.' }
        if ('.' in currentNumber) return
        expression = when {
            expression.isBlank() -> "0."
            expression.last() in "+−×÷" -> expression + "0."
            else -> expression + "."
        }
        justCalculated = false
    }

    fun appendOperator(operator: String) {
        focusManager.clearFocus()
        justCalculated = false
        if (expression.isBlank()) return
        expression = when {
            expression.last() in "+−×÷" -> expression.dropLast(1) + operator
            expression.endsWith(".") -> expression + "0$operator"
            else -> expression + operator
        }
    }

    fun openDatePicker() {
        android.app.DatePickerDialog(
            context,
            { _, year, month, day ->
                date = LocalDate.of(year, month + 1, day)
            },
            date.year,
            date.monthValue - 1,
            date.dayOfMonth,
        ).show()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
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
                        text = "记一笔",
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    TextButton(
                        onClick = {
                            val categoryId = selectedCategoryId
                            val minor = amountMinor
                            if (minor != null && categoryId.isNotBlank()) {
                                onSave(type, minor, categoryId, note, date)
                            }
                        },
                        enabled = amountMinor != null && selectedCategoryId.isNotBlank(),
                    ) {
                        Text(
                            text = "记下",
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                ) {
                    TypeToggle(
                        selected = type,
                        onSelect = {
                            type = it
                            justCalculated = false
                        },
                    )
                    Spacer(Modifier.height(18.dp))
                    AmountDisplay(
                        expression = expression,
                        evaluated = evaluated,
                        onClear = {
                            expression = ""
                            justCalculated = false
                        },
                        onBackspace = {
                            expression = expression.dropLast(1)
                            justCalculated = false
                        },
                    )
                    Spacer(Modifier.height(18.dp))
                    Text(
                        text = "分类",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(categoryScroll),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        visibleCategories.forEach { category ->
                            CategoryChip(
                                category = category,
                                selected = category.id == selectedCategoryId,
                                onClick = { selectedCategoryId = category.id },
                            )
                        }
                    }
                    if (visibleCategories.isEmpty()) {
                        Text(
                            text = "还没有可用分类，请先在设置中创建。",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable(onClick = ::openDatePicker),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Spacer(Modifier.padding(horizontal = 5.dp))
                                Text(
                                    text = date.format(DateTimeFormatter.ofPattern("M月d日")),
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                        OutlinedTextField(
                            value = note,
                            onValueChange = { note = it.take(80) },
                            modifier = Modifier.weight(1.45f),
                            placeholder = { Text("备注（可选）") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    CalculatorKeys(
                        onDigit = ::appendDigit,
                        onDecimal = ::appendDecimal,
                        onOperator = ::appendOperator,
                    )
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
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
                            if (active) MaterialTheme.colorScheme.surface else Color.Transparent,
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
    onClear: () -> Unit,
    onBackspace: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable(onClick = onClear),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "C",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Spacer(Modifier.padding(horizontal = 4.dp))
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable(onClick = onBackspace),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = "退格",
                        modifier = Modifier.size(18.dp),
                    )
                }
                Text(
                    text = expression.ifBlank { "0" },
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp),
                    textAlign = TextAlign.End,
                    style = MaterialTheme.typography.headlineSmall,
                    color = if (evaluated == null) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 2,
                )
            }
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
private fun CategoryChip(
    category: CategoryEntity,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val color = runCatching {
        Color(android.graphics.Color.parseColor(category.colorHex))
    }.getOrDefault(MaterialTheme.colorScheme.primary)
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) color.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surface,
        border = if (selected) {
            androidx.compose.foundation.BorderStroke(1.dp, color)
        } else {
            null
        },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(color)
                    .padding(4.dp),
            )
            Spacer(Modifier.padding(horizontal = 3.dp))
            Text(
                text = category.name,
                color = if (selected) color else MaterialTheme.colorScheme.onSurface,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            )
        }
    }
}

@Composable
private fun CalculatorKeys(
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        listOf(
            listOf("7", "8", "9") to "÷",
            listOf("4", "5", "6") to "×",
            listOf("1", "2", "3") to "−",
        ).forEach { (row, operator) ->
            CalculatorRow {
                row.forEach { digit ->
                    CalculatorKey(digit, Modifier.weight(1f), { onDigit(digit) })
                }
                CalculatorKey(operator, Modifier.weight(1f), { onOperator(operator) }, accent = true)
            }
        }
        CalculatorRow {
            CalculatorKey("0", Modifier.weight(2f), { onDigit("0") })
            CalculatorKey("00", Modifier.weight(1f), { onDigit("00") })
            CalculatorKey(".", Modifier.weight(1f), onDecimal)
            CalculatorKey("+", Modifier.weight(1f), { onOperator("+") }, accent = true)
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
) {
    CalculatorKey(
        content = { Text(label, style = MaterialTheme.typography.titleMedium) },
        modifier = modifier,
        onClick = onClick,
        accent = accent,
    )
}

@Composable
private fun CalculatorKey(
    content: @Composable () -> Unit,
    modifier: Modifier,
    onClick: () -> Unit,
    accent: Boolean = false,
) {
    Surface(
        onClick = onClick,
            modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(15.dp),
        color = if (accent) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        contentColor = if (accent) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        },
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}


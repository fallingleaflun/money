package dev.money.ledger.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import dev.money.ledger.data.db.CategoryEntity
import dev.money.ledger.data.db.DEFAULT_CATEGORY_ICON
import dev.money.ledger.data.db.EntryType

private val categoryPalette = listOf(
    "#DB4437",
    "#F57C00",
    "#F9A825",
    "#34A853",
    "#00897B",
    "#00ACC1",
    "#4285F4",
    "#3F51B5",
    "#8E24AA",
    "#D81B60",
    "#6D4C41",
    "#546E7A",
)

@Composable
fun CategoryManagerDialog(
    categories: List<CategoryEntity>,
    onDismiss: () -> Unit,
    onAddCategory: (String, EntryType, String, String) -> Unit,
    onUpdateCategory: (CategoryEntity, String, String, String) -> Unit,
    onDeleteCategory: (CategoryEntity) -> Unit,
) {
    var type by remember { mutableStateOf(EntryType.EXPENSE) }
    var showCategoryEditor by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<CategoryEntity?>(null) }
    var pendingDelete by remember { mutableStateOf<CategoryEntity?>(null) }
    val filtered = categories.filter { it.type == type }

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
                ),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "返回")
                    }
                    Text(
                        text = "分类管理",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    IconButton(
                        onClick = {
                            editingCategory = null
                            showCategoryEditor = true
                        },
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "新建分类")
                    }
                }

                Row(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = type == EntryType.EXPENSE,
                        onClick = { type = EntryType.EXPENSE },
                        label = { Text("支出分类") },
                    )
                    FilterChip(
                        selected = type == EntryType.INCOME,
                        onClick = { type = EntryType.INCOME },
                        label = { Text("收入分类") },
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clipToBounds(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        horizontal = 20.dp,
                        vertical = 16.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    items(filtered, key = { it.id }) { category ->
                        CategoryManagerRow(
                            category = category,
                            onEdit = {
                                editingCategory = category
                                showCategoryEditor = true
                            },
                            onDelete = { pendingDelete = category },
                        )
                    }
                    item(key = "category-bottom-spacer") {
                        Spacer(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(62.dp),
                        )
                    }
                }
            }
        }
    }

    if (showCategoryEditor) {
        CategoryEditorDialog(
            defaultType = type,
            initialCategory = editingCategory,
            onDismiss = { showCategoryEditor = false },
            onSave = { name, selectedType, color, icon ->
                val current = editingCategory
                if (current == null) {
                    onAddCategory(name, selectedType, color, icon)
                } else {
                    onUpdateCategory(current, name, color, icon)
                }
                showCategoryEditor = false
            },
        )
    }

    pendingDelete?.let { category ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("删除“${category.name}”？") },
            text = {
                Text("已有账目使用的分类无法删除，避免历史统计丢失。该操作会通过同步传递到其他设备。")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteCategory(category)
                        pendingDelete = null
                    },
                ) {
                    Text("删除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("取消")
                }
            },
        )
    }
}

@Composable
private fun CategoryManagerRow(
    category: CategoryEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CategoryIconBadge(
                category = category,
                modifier = Modifier.size(42.dp),
                iconSize = 22.dp,
            )
            Text(
                text = category.name,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
                style = MaterialTheme.typography.bodyLarge,
            )
            IconButton(onClick = onEdit) {
                Icon(
                    Icons.Rounded.Edit,
                    contentDescription = "编辑分类",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Rounded.DeleteOutline,
                    contentDescription = "删除分类",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun CategoryEditorDialog(
    defaultType: EntryType,
    initialCategory: CategoryEntity?,
    onDismiss: () -> Unit,
    onSave: (String, EntryType, String, String) -> Unit,
) {
    var name by remember { mutableStateOf(initialCategory?.name.orEmpty()) }
    var selectedType by remember { mutableStateOf(initialCategory?.type ?: defaultType) }
    var selectedColor by remember {
        mutableStateOf(initialCategory?.colorHex ?: categoryPalette.first())
    }
    var selectedIcon by remember {
        mutableStateOf(initialCategory?.iconKey ?: DEFAULT_CATEGORY_ICON)
    }
    val isEditing = initialCategory != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEditing) "编辑分类" else "新建分类") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CategoryIconBadge(
                        iconKey = selectedIcon,
                        colorHex = selectedColor,
                        modifier = Modifier.size(48.dp),
                        iconSize = 25.dp,
                    )
                    Text(
                        text = name.ifBlank { "分类预览" },
                        modifier = Modifier.padding(start = 12.dp),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(12) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("分类名称") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                )
                Spacer(Modifier.height(10.dp))
                if (isEditing) {
                    Text(
                        text = if (selectedType == EntryType.EXPENSE) "支出分类" else "收入分类",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedType == EntryType.EXPENSE,
                            onClick = { selectedType = EntryType.EXPENSE },
                            label = { Text("支出") },
                        )
                        FilterChip(
                            selected = selectedType == EntryType.INCOME,
                            onClick = { selectedType = EntryType.INCOME },
                            label = { Text("收入") },
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Material 图标",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                categoryIconOptions.chunked(6).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        row.forEach { option ->
                            CategoryIconOptionTile(
                                option = option,
                                colorHex = selectedColor,
                                selected = selectedIcon == option.key,
                                modifier = Modifier.weight(1f),
                                onClick = { selectedIcon = option.key },
                            )
                        }
                        repeat(6 - row.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "图标颜色",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                categoryPalette.chunked(6).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        row.forEach { hex ->
                            Surface(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clickable { selectedColor = hex },
                                shape = CircleShape,
                                color = Color(android.graphics.Color.parseColor(hex)),
                                border = if (selectedColor == hex) {
                                    BorderStroke(2.dp, MaterialTheme.colorScheme.onSurface)
                                } else {
                                    null
                                },
                            ) {}
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, selectedType, selectedColor, selectedIcon) },
                enabled = name.trim().isNotEmpty(),
            ) {
                Text(if (isEditing) "保存" else "创建")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        },
    )
}

@Composable
private fun CategoryIconOptionTile(
    option: CategoryIconOption,
    colorHex: String,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val color = parseCategoryColor(colorHex)
    Surface(
        modifier = modifier
            .height(42.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) {
            color.copy(alpha = 0.16f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        },
        border = if (selected) BorderStroke(1.2.dp, color) else null,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = option.icon,
                contentDescription = option.label,
                modifier = Modifier.size(21.dp),
                tint = if (selected) color else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

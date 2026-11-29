package dev.money.ledger.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Redeem
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.money.ledger.data.db.CategoryEntity
import dev.money.ledger.data.db.DEFAULT_CATEGORY_ICON

data class CategoryIconOption(
    val key: String,
    val label: String,
    val icon: ImageVector,
)

val categoryIconOptions: List<CategoryIconOption> = listOf(
    CategoryIconOption("category", "通用", Icons.Outlined.Category),
    CategoryIconOption("restaurant", "餐饮", Icons.Outlined.Restaurant),
    CategoryIconOption("directions_bus", "交通", Icons.Outlined.DirectionsBus),
    CategoryIconOption("shopping_bag", "购物", Icons.Outlined.ShoppingBag),
    CategoryIconOption("home", "居住", Icons.Outlined.Home),
    CategoryIconOption("sports_esports", "娱乐", Icons.Outlined.SportsEsports),
    CategoryIconOption("local_hospital", "医疗", Icons.Outlined.LocalHospital),
    CategoryIconOption("school", "教育", Icons.Outlined.School),
    CategoryIconOption("work", "工作", Icons.Outlined.Work),
    CategoryIconOption("redeem", "礼物", Icons.Outlined.Redeem),
    CategoryIconOption("savings", "储蓄", Icons.Outlined.Savings),
    CategoryIconOption("payments", "收入", Icons.Outlined.Payments),
    CategoryIconOption("local_cafe", "咖啡", Icons.Outlined.LocalCafe),
    CategoryIconOption("pets", "宠物", Icons.Outlined.Pets),
    CategoryIconOption("fitness_center", "健身", Icons.Outlined.FitnessCenter),
    CategoryIconOption("flight", "旅行", Icons.Outlined.Flight),
    CategoryIconOption("smartphone", "数码", Icons.Outlined.Smartphone),
    CategoryIconOption("credit_card", "信用卡", Icons.Outlined.CreditCard),
)

private val iconByKey = categoryIconOptions.associateBy { it.key }

fun categoryIconFor(key: String): ImageVector =
    iconByKey[key]?.icon ?: iconByKey.getValue(DEFAULT_CATEGORY_ICON).icon

@Composable
fun CategoryIconBadge(
    category: CategoryEntity,
    modifier: Modifier = Modifier.size(38.dp),
    iconSize: Dp = 20.dp,
) {
    CategoryIconBadge(
        iconKey = category.iconKey,
        colorHex = category.colorHex,
        modifier = modifier,
        iconSize = iconSize,
    )
}

@Composable
fun CategoryIconBadge(
    iconKey: String,
    colorHex: String,
    modifier: Modifier = Modifier.size(38.dp),
    iconSize: Dp = 20.dp,
) {
    val color = parseCategoryColor(colorHex)
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = categoryIconFor(iconKey),
            contentDescription = null,
            modifier = Modifier.size(iconSize),
            tint = color,
        )
    }
}

internal fun parseCategoryColor(colorHex: String): Color =
    runCatching {
        Color(android.graphics.Color.parseColor(colorHex))
    }.getOrDefault(Color(0xFF8D99AE))

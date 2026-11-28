package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.RepairJob
import com.example.data.Sale
import com.example.data.ShopFormatters
import com.example.data.ShopReportSummary
import com.example.data.ShopUser
import com.example.ui.components.ResponsiveScreenContainer
import com.example.ui.components.SectionCard
import com.example.ui.components.ShopAccessBlockedCard
import com.example.ui.components.ShopTopBar
import com.example.ui.components.StatusPill
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning

@Composable
fun DashboardScreen(
    user: ShopUser?,
    summary: ShopReportSummary,
    recentSales: List<Sale>,
    activeRepairs: List<RepairJob>,
    onOpenScanner: () -> Unit,
    onAddPhone: () -> Unit,
    onAddSale: () -> Unit,
    onAddRepair: () -> Unit,
    onAddExpense: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenDataBackup: () -> Unit,
    onOpenAccount: () -> Unit,
    onOpenUpdateApp: () -> Unit,
    onOpenWebPortal: () -> Unit,
    onOpenSaleDetail: (String) -> Unit,
    onOpenRepairDetail: (String) -> Unit
) {
    Scaffold(
        topBar = {
            ShopTopBar(
                title = "Katawazai GSM",
                subtitle = user?.partner?.ifBlank { "Katawazai GSM" } ?: "Shop Command Center",
                onScanClick = onOpenScanner,
                actions = {
                    IconButton(
                        onClick = onOpenAccount,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("dashboard_account_button")
                    ) {
                        Icon(Icons.Filled.ManageAccounts, contentDescription = "Account & Backup")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (user != null && !user.shopAccess) {
            Box(modifier = Modifier.padding(innerPadding)) {
                ShopAccessBlockedCard(
                    partner = user.partner,
                    onOpenAccountSettings = onOpenAccount
                )
            }
            return@Scaffold
        }

        ResponsiveScreenContainer(modifier = Modifier.padding(innerPadding)) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Net Shop Position",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                StatusPill(
                                    text = if (user?.shopAccess == false) "Access: No" else "Access: Active",
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = ShopFormatters.formatAfn(summary.netProfitAfn),
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily
                                ),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Sales profit + repair collections minus expenses",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KpiMiniCard(
                            title = "In Stock",
                            value = "${summary.inStockCount} units",
                            subtitle = ShopFormatters.formatAfn(summary.inventoryAskingAfn),
                            accent = StatusInfo,
                            modifier = Modifier.weight(1f)
                        )
                        KpiMiniCard(
                            title = "Sales Revenue",
                            value = ShopFormatters.formatAfn(summary.totalSalesRevenueAfn),
                            subtitle = "${summary.totalSalesCount} sales",
                            accent = StatusSuccess,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KpiMiniCard(
                            title = "Active Repairs",
                            value = "${summary.activeRepairsCount} jobs",
                            subtitle = "Paid: ${ShopFormatters.formatAfn(summary.repairCollectedAfn)}",
                            accent = StatusWarning,
                            modifier = Modifier.weight(1f)
                        )
                        KpiMiniCard(
                            title = "Expenses",
                            value = ShopFormatters.formatAfn(summary.totalExpensesAfn),
                            subtitle = "Total shop spend",
                            accent = StatusDanger,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    Text(
                        text = "Quick Actions",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickActionButton(
                            icon = Icons.Filled.QrCodeScanner,
                            label = "Scan IMEI",
                            testTag = "quick_scan_button",
                            onClick = onOpenScanner,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionButton(
                            icon = Icons.Filled.PhoneAndroid,
                            label = "+ Phone",
                            testTag = "quick_add_phone_button",
                            onClick = onAddPhone,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionButton(
                            icon = Icons.Filled.PointOfSale,
                            label = "+ Sale",
                            testTag = "quick_add_sale_button",
                            onClick = onAddSale,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickActionButton(
                            icon = Icons.Filled.Build,
                            label = "+ Repair",
                            testTag = "quick_add_repair_button",
                            onClick = onAddRepair,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionButton(
                            icon = Icons.AutoMirrored.Filled.ReceiptLong,
                            label = "+ Expense",
                            testTag = "quick_add_expense_button",
                            onClick = onAddExpense,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionButton(
                            icon = Icons.Filled.Assessment,
                            label = "Reports",
                            testTag = "quick_reports_button",
                            onClick = onOpenReports,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    SectionCard {
                        Text(
                            text = "Tools, Web Portal & System",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledTonalButton(
                                onClick = onOpenDataBackup,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("dashboard_backup_button")
                            ) {
                                Icon(Icons.Filled.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Backup", maxLines = 1)
                            }
                            FilledTonalButton(
                                onClick = onOpenWebPortal,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("dashboard_web_portal_button")
                            ) {
                                Icon(Icons.Filled.Language, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Web (4)", maxLines = 1)
                            }
                            FilledTonalButton(
                                onClick = onOpenUpdateApp,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("dashboard_update_button")
                            ) {
                                Icon(Icons.Filled.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Updates", maxLines = 1)
                            }
                        }
                    }
                }

                item {
                    SectionCard {
                        Text(
                            text = "Recent Sales (${recentSales.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        if (recentSales.isEmpty()) {
                            Text(
                                text = "No sales recorded yet. Tap + Sale to record a sale in AFN.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            recentSales.take(3).forEach { sale ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenSaleDetail(sale.id) }
                                        .padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = sale.phoneSummary,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${sale.saleDate} • ${sale.paymentMethod}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = ShopFormatters.formatAfn(sale.priceAfn),
                                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    SectionCard {
                        Text(
                            text = "Active Repair Queue (${activeRepairs.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        if (activeRepairs.isEmpty()) {
                            Text(
                                text = "No open repair jobs right now.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            activeRepairs.take(3).forEach { job ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenRepairDetail(job.id) }
                                        .padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${job.model} — ${job.customer}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = job.problem,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    StatusPill(
                                        text = job.status,
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiMiniCard(
    title: String,
    value: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    SectionCard(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickActionButton(
    icon: ImageVector,
    label: String,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag(testTag),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ReportsScreen(
    user: ShopUser?,
    summary: ShopReportSummary,
    onBack: () -> Unit,
    onOpenAccountSettings: () -> Unit
) {
    BackHandler(onBack = onBack)

    Scaffold(
        topBar = {
            ShopTopBar(
                title = "Reports & Analytics",
                subtitle = "Katawazai GSM • AFN Summary",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        if (user != null && !user.shopAccess) {
            Box(modifier = Modifier.padding(innerPadding)) {
                ShopAccessBlockedCard(
                    partner = user.partner,
                    onOpenAccountSettings = onOpenAccountSettings
                )
            }
            return@Scaffold
        }

        ResponsiveScreenContainer(modifier = Modifier.padding(innerPadding)) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    SectionCard {
                        Text(
                            text = "Cashflow Comparison (AFN)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        val bars = listOf(
                            Triple("Sales Rev", summary.totalSalesRevenueAfn, StatusInfo),
                            Triple("Sales Profit", maxOf(0.0, summary.totalSalesProfitAfn), StatusSuccess),
                            Triple("Repairs Paid", summary.repairCollectedAfn, StatusWarning),
                            Triple("Expenses", summary.totalExpensesAfn, StatusDanger)
                        )
                        val maxVal = bars.maxOf { it.second }.coerceAtLeast(1.0)
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                        ) {
                            val barCount = bars.size
                            val slotW = size.width / barCount
                            val barW = slotW * 0.55f
                            bars.forEachIndexed { index, (_, amount, color) ->
                                val ratio = (amount / maxVal).toFloat().coerceIn(0f, 1f)
                                val barH = maxOf(6f, size.height * ratio)
                                val left = index * slotW + (slotW - barW) / 2f
                                drawRoundRect(
                                    color = color,
                                    topLeft = Offset(left, size.height - barH),
                                    size = Size(barW, barH),
                                    cornerRadius = CornerRadius(12f, 12f)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        bars.forEach { (label, amount, color) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(label, style = MaterialTheme.typography.bodyMedium, color = color)
                                Text(
                                    ShopFormatters.formatAfn(amount),
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily)
                                )
                            }
                        }
                    }
                }

                item {
                    BreakdownCard(
                        title = "Inventory by Stock Status",
                        items = summary.stockByStatus.map { it.key to "${it.value} units" },
                        emptyLabel = "No inventory phones recorded yet."
                    )
                }

                item {
                    BreakdownCard(
                        title = "Repair Jobs by Status",
                        items = summary.repairsByStatus.map { it.key to "${it.value} jobs" },
                        emptyLabel = "No repair jobs recorded yet."
                    )
                }

                item {
                    BreakdownCard(
                        title = "Sales by Payment Method",
                        items = summary.salesByPaymentMethod.map { it.key to ShopFormatters.formatAfn(it.value) },
                        emptyLabel = "No sales recorded yet."
                    )
                }

                item {
                    BreakdownCard(
                        title = "Expenses by Category",
                        items = summary.expensesByCategory.map { it.key to ShopFormatters.formatAfn(it.value) },
                        emptyLabel = "No expenses recorded yet."
                    )
                }
            }
        }
    }
}

@Composable
private fun BreakdownCard(
    title: String,
    items: List<Pair<String, String>>,
    emptyLabel: String
) {
    SectionCard {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        if (items.isEmpty()) {
            Text(
                text = emptyLabel,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            items.forEach { (label, value) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(label, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        value,
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

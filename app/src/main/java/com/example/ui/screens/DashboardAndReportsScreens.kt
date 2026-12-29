package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.ui.components.ExecutiveHeroCard
import com.example.ui.components.IconBadge
import com.example.ui.components.KatawazaiBrandBanner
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
    onOpenWallet: () -> Unit = {},
    onOpenLoans: () -> Unit = {},
    onOpenLedger: () -> Unit = {},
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
                showBrandLogo = true,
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
                    KatawazaiBrandBanner(
                        subtitle = "Buy • Repair • Upgrade",
                        badgeText = user?.partner?.ifBlank { "TRUSTED PARTNER" }?.uppercase() ?: "TRUSTED PARTNER",
                        compact = true
                    )
                }

                item {
                    ExecutiveHeroCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.TrendingUp,
                                    contentDescription = null,
                                    tint = Color(0xFFFCA5A5),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "EXECUTIVE REVENUE • SALES + REPAIRS",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFFECACA)
                                )
                            }
                            StatusPill(
                                text = if (user?.shopAccess == false) "Access: No" else "3 Accounts Live",
                                containerColor = Color(0xFFEF4444).copy(alpha = 0.28f),
                                contentColor = Color(0xFFFEE2E2)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = ShopFormatters.formatAfn(summary.totalAllRevenueAfn),
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Treasury: ${ShopFormatters.formatAfn(summary.allLiquidCashAfn)}  •  Net Worth: ${ShopFormatters.formatAfn(summary.totalBusinessValueAfn)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.80f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.16f))
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HeroMetricInline(
                                label = "Net Profit",
                                value = ShopFormatters.formatAfn(summary.netProfitAfn),
                                color = if (summary.netProfitAfn < 0) Color(0xFFFCA5A5) else Color(0xFF86EFAC)
                            )
                            HeroMetricInline(
                                label = "Sales Total",
                                value = ShopFormatters.formatAfn(summary.totalSalesRevenueAfn),
                                color = Color(0xFF93C5FD)
                            )
                            HeroMetricInline(
                                label = "Repairs Paid",
                                value = ShopFormatters.formatAfn(summary.repairCollectedAfn),
                                color = Color(0xFFFDE68A)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable(onClick = onOpenScanner)
                                    .testTag("hero_scan_button"),
                                color = Color.White.copy(alpha = 0.14f),
                                contentColor = Color.White
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Quick Scan IMEI", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SeparatedAccountCard(
                            icon = Icons.Filled.PointOfSale,
                            title = "Mobile Shop",
                            subtitle = "Dedicated Sales Account",
                            primaryLabel = "Available Cash",
                            primaryValue = ShopFormatters.formatAfn(summary.availableSalesMoneyAfn),
                            detailLine1 = "Sales: ${ShopFormatters.formatAfn(summary.totalSalesRevenueAfn)} • Exp: -${ShopFormatters.formatAfn(summary.expensesFromShopAfn)}",
                            detailLine2 = "Profit: ${ShopFormatters.formatAfn(summary.totalSalesProfitAfn)} • Due: ${ShopFormatters.formatAfn(summary.pendingSalesRevenueAfn)}",
                            accent = StatusSuccess,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dashboard_store_money_card")
                        )
                        SeparatedAccountCard(
                            icon = Icons.Filled.Build,
                            title = "Repair Lab",
                            subtitle = "Dedicated Service Account",
                            primaryLabel = "Available Cash",
                            primaryValue = ShopFormatters.formatAfn(summary.availableRepairMoneyAfn),
                            detailLine1 = "Paid: ${ShopFormatters.formatAfn(summary.repairCollectedAfn)} • Exp: -${ShopFormatters.formatAfn(summary.expensesFromRepairAfn)}",
                            detailLine2 = "Exp: ${ShopFormatters.formatAfn(summary.repairExpectedTotalAfn)} • Due: ${ShopFormatters.formatAfn(summary.repairDueAfn)}",
                            accent = StatusWarning,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dashboard_repair_money_card")
                        )
                    }
                }

                item {
                    SectionCard(
                        borderColor = StatusInfo.copy(alpha = 0.45f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenWallet)
                            .testTag("dashboard_wallet_card")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconBadge(
                                icon = Icons.Filled.AccountBalanceWallet,
                                tint = StatusInfo,
                                size = 44.dp,
                                iconSize = 22.dp,
                                contentDescription = "Shop Wallet"
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Main Cash Box (Wallet)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = ShopFormatters.formatAfn(summary.walletBalanceAfn),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (summary.walletBalanceAfn < 0) StatusDanger else StatusInfo
                                )
                                Text(
                                    text = "Treasury: ${ShopFormatters.formatAfn(summary.allLiquidCashAfn)} • Exp: -${ShopFormatters.formatAfn(summary.expensesFromCashBoxAfn)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            FilledTonalButton(
                                onClick = onOpenWallet,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("dashboard_wallet_manage_button")
                            ) {
                                Text("Manage", maxLines = 1)
                            }
                        }
                    }
                }

                item {
                    SectionCard(
                        borderColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.40f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenLoans)
                            .testTag("dashboard_loans_card")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconBadge(
                                icon = Icons.Filled.Handshake,
                                tint = MaterialTheme.colorScheme.tertiary,
                                size = 44.dp,
                                iconSize = 22.dp,
                                contentDescription = "Udhaar / Qarz Ledger"
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Udhaar / Qarz Center",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Receive: ${ShopFormatters.formatAfn(summary.totalLoanReceivableAfn)}  •  Pay: ${ShopFormatters.formatAfn(summary.totalLoanPayableAfn)}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${summary.openLoansCount} active agreements • Net: ${ShopFormatters.formatAfn(summary.netLoanPositionAfn)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (summary.netLoanPositionAfn < 0) StatusDanger else StatusSuccess,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            FilledTonalButton(
                                onClick = onOpenLoans,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("dashboard_loans_open_button")
                            ) {
                                Text("Open", maxLines = 1)
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KpiMiniCard(
                            icon = Icons.Filled.PhoneAndroid,
                            title = "In Stock",
                            value = "${summary.inStockCount} / ${summary.totalPhones}",
                            subtitle = "Asking: ${ShopFormatters.formatAfn(summary.inventoryAskingAfn)}",
                            accent = StatusInfo,
                            modifier = Modifier.weight(1f)
                        )
                        KpiMiniCard(
                            icon = Icons.Filled.PointOfSale,
                            title = "Sales Revenue",
                            value = ShopFormatters.formatAfn(summary.totalSalesRevenueAfn),
                            subtitle = "${summary.totalSalesCount} closed deals",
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
                            icon = Icons.Filled.Build,
                            title = "Active Repairs",
                            value = "${summary.activeRepairsCount} open",
                            subtitle = "Total: ${summary.totalRepairsCount} tickets",
                            accent = StatusWarning,
                            modifier = Modifier.weight(1f)
                        )
                        KpiMiniCard(
                            icon = Icons.AutoMirrored.Filled.ReceiptLong,
                            title = "Expenses",
                            value = ShopFormatters.formatAfn(summary.totalExpensesAfn),
                            subtitle = "Shop overhead",
                            accent = StatusDanger,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    val stockReadyRatio = if (summary.totalPhones > 0) {
                        summary.inStockCount.toFloat() / summary.totalPhones.toFloat()
                    } else 0f
                    val repairCollectRatio = if (summary.repairExpectedTotalAfn > 0) {
                        (summary.repairCollectedAfn / summary.repairExpectedTotalAfn).toFloat().coerceIn(0f, 1f)
                    } else 0f

                    SectionCard {
                        Text(
                            text = "Shop Operations Health",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OperationProgressRow(
                            label = "Ready Inventory Ratio",
                            percentText = "${(stockReadyRatio * 100).toInt()}%",
                            progress = stockReadyRatio,
                            color = StatusInfo
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OperationProgressRow(
                            label = "Repair Fee Collection",
                            percentText = "${(repairCollectRatio * 100).toInt()}%",
                            progress = repairCollectRatio,
                            color = StatusSuccess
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
                            tint = MaterialTheme.colorScheme.primary,
                            testTag = "quick_scan_button",
                            onClick = onOpenScanner,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionButton(
                            icon = Icons.Filled.PhoneAndroid,
                            label = "+ Phone",
                            tint = StatusInfo,
                            testTag = "quick_add_phone_button",
                            onClick = onAddPhone,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionButton(
                            icon = Icons.Filled.PointOfSale,
                            label = "+ Sale",
                            tint = StatusSuccess,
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
                            tint = StatusWarning,
                            testTag = "quick_add_repair_button",
                            onClick = onAddRepair,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionButton(
                            icon = Icons.AutoMirrored.Filled.ReceiptLong,
                            label = "+ Expense",
                            tint = StatusDanger,
                            testTag = "quick_add_expense_button",
                            onClick = onAddExpense,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionButton(
                            icon = Icons.Filled.Handshake,
                            label = "Udhaar",
                            tint = MaterialTheme.colorScheme.tertiary,
                            testTag = "quick_loans_button",
                            onClick = onOpenLoans,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    SectionCard {
                        Text(
                            text = "Accounting Suite, Reports & System",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledTonalButton(
                                onClick = onOpenLedger,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("dashboard_ledger_button")
                            ) {
                                Icon(Icons.Filled.AccountBalance, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Cashbook", maxLines = 1)
                            }
                            FilledTonalButton(
                                onClick = onOpenWallet,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("dashboard_wallet_tool_button")
                            ) {
                                Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Cash Box", maxLines = 1)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledTonalButton(
                                onClick = onOpenReports,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("dashboard_reports_button")
                            ) {
                                Icon(Icons.Filled.Assessment, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Reports", maxLines = 1)
                            }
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
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Recent Sales",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            StatusPill(
                                text = "${recentSales.size} total",
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        if (recentSales.isEmpty()) {
                            Text(
                                text = "No sales recorded yet. Tap + Sale to record a sale in AFN.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            recentSales.take(3).forEachIndexed { index, sale ->
                                if (index > 0) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenSaleDetail(sale.id) }
                                        .padding(vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconBadge(
                                        icon = Icons.Filled.PointOfSale,
                                        tint = StatusSuccess,
                                        size = 36.dp,
                                        iconSize = 18.dp
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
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
                                    Icon(
                                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    SectionCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Active Repair Queue",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            StatusPill(
                                text = "${activeRepairs.size} open",
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        if (activeRepairs.isEmpty()) {
                            Text(
                                text = "No open repair jobs right now.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            activeRepairs.take(3).forEachIndexed { index, job ->
                                if (index > 0) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenRepairDetail(job.id) }
                                        .padding(vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconBadge(
                                        icon = Icons.Filled.Build,
                                        tint = StatusWarning,
                                        size = 36.dp,
                                        iconSize = 18.dp
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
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
private fun HeroMetricInline(label: String, value: String, color: Color) {
    Column {
        Text(label, style = MaterialTheme.typography.bodySmall, color = Color(0xFFFECACA))
        Text(
            value,
            style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
            color = color
        )
    }
}

@Composable
private fun OperationProgressRow(
    label: String,
    percentText: String,
    progress: Float,
    color: Color
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                percentText,
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                color = color
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = color,
            trackColor = color.copy(alpha = 0.16f)
        )
    }
}

@Composable
private fun KpiMiniCard(
    icon: ImageVector,
    title: String,
    value: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    SectionCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            IconBadge(
                icon = icon,
                tint = accent,
                size = 30.dp,
                iconSize = 16.dp
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onSurface,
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
private fun SeparatedAccountCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    primaryLabel: String,
    primaryValue: String,
    detailLine1: String,
    detailLine2: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    SectionCard(
        borderColor = accent.copy(alpha = 0.40f),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconBadge(
                icon = icon,
                tint = accent,
                size = 32.dp,
                iconSize = 17.dp
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = primaryLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = primaryValue,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(6.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = detailLine1,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = detailLine2,
            style = MaterialTheme.typography.labelSmall,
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
    tint: Color,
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
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            IconBadge(
                icon = icon,
                tint = tint,
                size = 38.dp,
                iconSize = 20.dp,
                contentDescription = label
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

        val salesMarginRatio = if (summary.totalSalesRevenueAfn > 0) {
            (summary.totalSalesProfitAfn / summary.totalSalesRevenueAfn).toFloat().coerceIn(0f, 1f)
        } else 0f
        val repairCollectRatio = if (summary.repairExpectedTotalAfn > 0) {
            (summary.repairCollectedAfn / summary.repairExpectedTotalAfn).toFloat().coerceIn(0f, 1f)
        } else 0f

        ResponsiveScreenContainer(modifier = Modifier.padding(innerPadding)) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    SectionCard {
                        Text(
                            text = "3-Account Balance Sheet (AFN)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        ReportBucketRow("All Revenue (Sales + Repairs)", summary.totalAllRevenueAfn, MaterialTheme.colorScheme.primary)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))
                        ReportBucketRow("Main Cash Box Balance", summary.walletBalanceAfn, StatusInfo)
                        ReportBucketRow("  • Deposits / Withdrawals", summary.walletDepositsAfn - summary.walletWithdrawalsAfn, StatusInfo)
                        ReportBucketRow("  • Expenses from Cash Box", -summary.expensesFromCashBoxAfn, StatusDanger)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))
                        ReportBucketRow("Mobile Shop Account Cash", summary.availableSalesMoneyAfn, StatusSuccess)
                        ReportBucketRow("  • Paid Sales Revenue", summary.paidSalesRevenueAfn, StatusSuccess)
                        ReportBucketRow("  • Expenses from Shop", -summary.expensesFromShopAfn, StatusDanger)
                        ReportBucketRow("  • Store Sales Profit", summary.totalSalesProfitAfn, StatusSuccess)
                        ReportBucketRow("  • Store Pending Due", summary.pendingSalesRevenueAfn, StatusWarning)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))
                        ReportBucketRow("Repair Lab Account Cash", summary.availableRepairMoneyAfn, StatusWarning)
                        ReportBucketRow("  • Repair Fees Collected", summary.repairCollectedAfn, StatusWarning)
                        ReportBucketRow("  • Expenses from Repair", -summary.expensesFromRepairAfn, StatusDanger)
                        ReportBucketRow("  • Repair Pending Due", summary.repairDueAfn, StatusDanger)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))
                        ReportBucketRow("Loans Receivable (Given)", summary.totalLoanReceivableAfn, StatusSuccess)
                        ReportBucketRow("Loans Payable (Taken)", -summary.totalLoanPayableAfn, StatusDanger)
                        ReportBucketRow("All Liquid Treasury (3 Accounts)", summary.allLiquidCashAfn, StatusInfo)
                        ReportBucketRow("True Net Worth (+Stock +Loans)", summary.totalBusinessValueAfn, MaterialTheme.colorScheme.secondary)
                        ReportBucketRow("Net Operating Profit", summary.netProfitAfn, if (summary.netProfitAfn < 0) StatusDanger else StatusSuccess)
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RingGaugeCard(
                            title = "Sales Margin",
                            ratio = salesMarginRatio,
                            color = StatusSuccess,
                            subtitle = ShopFormatters.formatAfn(summary.totalSalesProfitAfn),
                            modifier = Modifier.weight(1f)
                        )
                        RingGaugeCard(
                            title = "Repair Collected",
                            ratio = repairCollectRatio,
                            color = StatusWarning,
                            subtitle = ShopFormatters.formatAfn(summary.repairCollectedAfn),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    SectionCard {
                        Text(
                            text = "Cashflow Comparison (AFN)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        val bars = listOf(
                            Triple("All Money", summary.totalAllRevenueAfn, MaterialTheme.colorScheme.primary),
                            Triple("Store Sales", summary.totalSalesRevenueAfn, StatusSuccess),
                            Triple("Repair Paid", summary.repairCollectedAfn, StatusWarning),
                            Triple("Wallet Cash", maxOf(0.0, summary.walletBalanceAfn), StatusInfo),
                            Triple("Expenses", summary.totalExpensesAfn, StatusDanger),
                            Triple("Net Profit", maxOf(0.0, summary.netProfitAfn), Color(0xFF10B981))
                        )
                        val maxVal = bars.maxOf { it.second }.coerceAtLeast(1.0)
                        val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                        ) {
                            val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                            listOf(0.25f, 0.5f, 0.75f, 1f).forEach { yRatio ->
                                val y = size.height * (1f - yRatio)
                                drawLine(
                                    color = gridColor,
                                    start = Offset(0f, y),
                                    end = Offset(size.width, y),
                                    strokeWidth = 1.dp.toPx(),
                                    pathEffect = dash
                                )
                            }
                            val barCount = bars.size
                            val slotW = size.width / barCount
                            val barW = slotW * 0.52f
                            bars.forEachIndexed { index, (_, amount, color) ->
                                val ratio = (amount / maxVal).toFloat().coerceIn(0f, 1f)
                                val barH = maxOf(8f, size.height * ratio)
                                val left = index * slotW + (slotW - barW) / 2f
                                drawRoundRect(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(color, color.copy(alpha = 0.55f))
                                    ),
                                    topLeft = Offset(left, size.height - barH),
                                    size = Size(barW, barH),
                                    cornerRadius = CornerRadius(14f, 14f)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        bars.forEach { (label, amount, color) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(color)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(label, style = MaterialTheme.typography.bodyMedium)
                                }
                                Text(
                                    ShopFormatters.formatAfn(amount),
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = color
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
                        title = "Stock Funded By",
                        items = summary.phonesByFundingSource.map { it.key to ShopFormatters.formatAfn(it.value) },
                        emptyLabel = "No funded phone purchases recorded yet."
                    )
                }

                item {
                    BreakdownCard(
                        title = "Expenses by Account",
                        items = summary.expensesByAccount.map { it.key to ShopFormatters.formatAfn(it.value) },
                        emptyLabel = "No account-tagged expenses yet."
                    )
                }

                item {
                    BreakdownCard(
                        title = "Udhaar / Qarz Summary",
                        items = listOf(
                            "Receivable (Given)" to ShopFormatters.formatAfn(summary.totalLoanReceivableAfn),
                            "Payable (Taken)" to ShopFormatters.formatAfn(summary.totalLoanPayableAfn),
                            "Net Loan Position" to ShopFormatters.formatAfn(summary.netLoanPositionAfn),
                            "Open / Partial Loans" to "${summary.openLoansCount} records"
                        ),
                        emptyLabel = "No loans recorded yet."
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
private fun ReportBucketRow(label: String, amount: Double, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = ShopFormatters.formatAfn(amount),
            style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
private fun RingGaugeCard(
    title: String,
    ratio: Float,
    color: Color,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    SectionCard(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(84.dp),
                contentAlignment = Alignment.Center
            ) {
                val track = color.copy(alpha = 0.16f)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeW = 9.dp.toPx()
                    drawArc(
                        color = track,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokeW)
                    )
                    drawArc(
                        color = color,
                        startAngle = -90f,
                        sweepAngle = 360f * ratio.coerceIn(0f, 1f),
                        useCenter = false,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = "${(ratio * 100).toInt()}%",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = color
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.labelLarge)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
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
            items.forEachIndexed { idx, (label, value) ->
                if (idx > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 7.dp),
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

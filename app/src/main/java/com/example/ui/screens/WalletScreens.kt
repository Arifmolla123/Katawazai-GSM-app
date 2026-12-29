package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.FundingSource
import com.example.data.Phone
import com.example.data.ShopFormatters
import com.example.data.ShopReportSummary
import com.example.data.ShopUser
import com.example.data.WalletEntry
import com.example.data.WalletEntryType
import com.example.ui.components.EmptyStateBanner
import com.example.ui.components.ExecutiveHeroCard
import com.example.ui.components.IconBadge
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
fun WalletScreen(
    user: ShopUser?,
    summary: ShopReportSummary,
    entries: List<WalletEntry>,
    phones: List<Phone>,
    defaultPartner: String,
    onSaveEntry: (WalletEntry, () -> Unit) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onOpenPhone: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var showEntryForm by remember { mutableStateOf(false) }
    var entryType by remember { mutableStateOf(WalletEntryType.DEPOSIT.label) }
    var amountText by remember { mutableStateOf("") }
    var dateText by remember { mutableStateOf(ShopFormatters.todayIso()) }
    var noteText by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }

    val fundedPhones = remember(phones) {
        phones.filter { it.purchasePriceAfn > 0 }
    }

    Scaffold(
        topBar = {
            ShopTopBar(
                title = "Main Cash Box & Accounts",
                subtitle = "3 Separate Accounting Buckets (AFN)",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        if (user != null && !user.shopAccess) {
            Box(modifier = Modifier.padding(innerPadding)) {
                ShopAccessBlockedCard(
                    partner = user.partner,
                    onOpenAccountSettings = onBack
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
                    ExecutiveHeroCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = Color(0xFFFCA5A5),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "TOTAL LIQUID TREASURY",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFFECACA)
                                )
                            }
                            StatusPill(
                                text = "3 Live Accounts",
                                containerColor = Color(0xFFEF4444).copy(alpha = 0.25f),
                                contentColor = Color(0xFFFEE2E2)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = ShopFormatters.formatAfn(summary.allLiquidCashAfn),
                            style = MaterialTheme.typography.displaySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Expenses & Loans automatically deducted from each account",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.16f))
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            WalletHeroMini("Cash Box", summary.walletBalanceAfn, Color(0xFF93C5FD))
                            WalletHeroMini("Mobile Shop", summary.availableSalesMoneyAfn, Color(0xFF86EFAC))
                            WalletHeroMini("Repair Lab", summary.availableRepairMoneyAfn, Color(0xFFFDE68A))
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                entryType = WalletEntryType.DEPOSIT.label
                                formError = null
                                showEntryForm = true
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StatusSuccess,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("wallet_add_deposit_button")
                        ) {
                            Icon(Icons.Filled.ArrowDownward, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Cash")
                        }
                        OutlinedButton(
                            onClick = {
                                entryType = WalletEntryType.WITHDRAWAL.label
                                formError = null
                                showEntryForm = true
                            },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, StatusDanger.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusDanger),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("wallet_add_withdraw_button")
                        ) {
                            Icon(Icons.Filled.ArrowUpward, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Withdraw")
                        }
                    }
                }

                if (showEntryForm) {
                    item {
                        SectionCard(
                            borderColor = if (entryType == WalletEntryType.DEPOSIT.label) {
                                StatusSuccess.copy(alpha = 0.6f)
                            } else {
                                StatusDanger.copy(alpha = 0.6f)
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (entryType == WalletEntryType.DEPOSIT.label) {
                                        "Deposit Cash to Wallet"
                                    } else {
                                        "Withdraw Cash from Wallet"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                StatusPill(
                                    text = entryType,
                                    containerColor = (if (entryType == WalletEntryType.DEPOSIT.label) StatusSuccess else StatusDanger).copy(alpha = 0.14f),
                                    contentColor = if (entryType == WalletEntryType.DEPOSIT.label) StatusSuccess else StatusDanger
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = amountText,
                                    onValueChange = { amountText = it },
                                    label = { Text("Amount (AFN) *") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("wallet_amount_input")
                                )
                                OutlinedTextField(
                                    value = dateText,
                                    onValueChange = { dateText = it },
                                    label = { Text("Date *") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("wallet_date_input")
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(
                                value = noteText,
                                onValueChange = { noteText = it },
                                label = { Text("Note (e.g. Opening capital, owner cash)") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("wallet_note_input")
                            )
                            if (!formError.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(formError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { showEntryForm = false; formError = null },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Text("Cancel")
                                }
                                Button(
                                    onClick = {
                                        val amt = amountText.toDoubleOrNull() ?: -1.0
                                        val cleanDate = dateText.trim()
                                        when {
                                            amt <= 0.0 -> formError = "Enter a valid AFN amount greater than 0."
                                            cleanDate.isEmpty() -> formError = "Date is required."
                                            else -> {
                                                formError = null
                                                onSaveEntry(
                                                    WalletEntry(
                                                        partner = defaultPartner,
                                                        entryDate = cleanDate,
                                                        type = entryType,
                                                        amountAfn = amt,
                                                        note = noteText.trim().ifEmpty { null }
                                                    )
                                                ) {
                                                    amountText = ""
                                                    noteText = ""
                                                    showEntryForm = false
                                                }
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("wallet_save_entry_button")
                                ) {
                                    Text("Save")
                                }
                            }
                        }
                    }
                }

                item {
                    SectionCard {
                        Text(
                            text = "Fund Bucket Breakdown",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        FundBreakdownRow(
                            icon = Icons.Filled.AccountBalanceWallet,
                            tint = StatusInfo,
                            title = "Main Cash Box (Wallet)",
                            detail = "In: ${ShopFormatters.formatAfn(summary.walletDepositsAfn)} • Out: ${ShopFormatters.formatAfn(summary.walletWithdrawalsAfn)} • Phones: ${ShopFormatters.formatAfn(summary.phonesBoughtFromWalletAfn)} • Exp: ${ShopFormatters.formatAfn(summary.expensesFromCashBoxAfn)} • Loan Net: ${ShopFormatters.formatAfn(summary.loanCashNetCashBoxAfn)}",
                            balance = summary.walletBalanceAfn
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                        )
                        FundBreakdownRow(
                            icon = Icons.Filled.PointOfSale,
                            tint = StatusSuccess,
                            title = "Mobile Shop Account",
                            detail = "Paid Sales: ${ShopFormatters.formatAfn(summary.paidSalesRevenueAfn)} • Phones: ${ShopFormatters.formatAfn(summary.phonesBoughtFromSalesAfn)} • Exp: ${ShopFormatters.formatAfn(summary.expensesFromShopAfn)} • Loan Net: ${ShopFormatters.formatAfn(summary.loanCashNetShopAfn)}",
                            balance = summary.availableSalesMoneyAfn
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                        )
                        FundBreakdownRow(
                            icon = Icons.Filled.Build,
                            tint = StatusWarning,
                            title = "Mobile Repairing Account",
                            detail = "Collected: ${ShopFormatters.formatAfn(summary.repairCollectedAfn)} • Phones: ${ShopFormatters.formatAfn(summary.phonesBoughtFromRepairAfn)} • Exp: ${ShopFormatters.formatAfn(summary.expensesFromRepairAfn)} • Loan Net: ${ShopFormatters.formatAfn(summary.loanCashNetRepairAfn)}",
                            balance = summary.availableRepairMoneyAfn
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Wallet Deposits & Withdrawals",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        StatusPill(
                            text = "${entries.size} entries",
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (entries.isEmpty()) {
                    item {
                        EmptyStateBanner(
                            icon = Icons.Filled.AccountBalanceWallet,
                            title = "No Wallet Cash Entries Yet",
                            subtitle = "Add your starting shop cash or owner deposits to track every phone bought from Wallet vs Sales Money.",
                            actionLabel = "Add Cash to Wallet",
                            onAction = {
                                entryType = WalletEntryType.DEPOSIT.label
                                showEntryForm = true
                            }
                        )
                    }
                } else {
                    items(entries, key = { it.id }) { entry ->
                        val isDeposit = WalletEntryType.fromRaw(entry.type) == WalletEntryType.DEPOSIT
                        val accent = if (isDeposit) StatusSuccess else StatusDanger
                        SectionCard(modifier = Modifier.testTag("wallet_entry_${entry.id}")) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconBadge(
                                    icon = if (isDeposit) Icons.Filled.ArrowDownward else Icons.Filled.ArrowUpward,
                                    tint = accent,
                                    size = 42.dp,
                                    iconSize = 20.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.note?.ifBlank { entry.type } ?: entry.type,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${entry.entryDate} • ${entry.type}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "${if (isDeposit) "+" else "-"}${ShopFormatters.formatAfn(entry.amountAfn)}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    fontWeight = FontWeight.Bold,
                                    color = accent
                                )
                                IconButton(
                                    onClick = { onDeleteEntry(entry.id) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("delete_wallet_entry_${entry.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = "Delete wallet entry",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }

                if (fundedPhones.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Recent Stock Purchases by Source",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(fundedPhones.take(10), key = { "fund_${it.id}" }) { phone ->
                        val fund = FundingSource.fromRaw(phone.fundingSource)
                        val fundColor = when (fund) {
                            FundingSource.SALES_MONEY -> StatusSuccess
                            FundingSource.REPAIR_MONEY -> StatusWarning
                            FundingSource.WALLET -> StatusInfo
                            FundingSource.EXTERNAL -> MaterialTheme.colorScheme.outline
                        }
                        Surface(
                            onClick = { onOpenPhone(phone.id) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconBadge(
                                    icon = Icons.Filled.PhoneAndroid,
                                    tint = fundColor,
                                    size = 38.dp,
                                    iconSize = 18.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${phone.brand} ${phone.model}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Paid from ${fund.label}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = fundColor
                                    )
                                }
                                Text(
                                    text = "-${ShopFormatters.formatAfn(phone.purchasePriceAfn)}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WalletHeroMini(label: String, amount: Double, color: Color) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
        Text(
            text = ShopFormatters.formatAfn(amount),
            style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
            fontWeight = FontWeight.Bold,
            color = if (amount < 0) Color(0xFFFCA5A5) else color,
            maxLines = 1
        )
    }
}

@Composable
private fun FundBreakdownRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    title: String,
    detail: String,
    balance: Double
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconBadge(icon = icon, tint = tint, size = 38.dp, iconSize = 18.dp)
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            Text(
                detail,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = ShopFormatters.formatAfn(balance),
            style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
            fontWeight = FontWeight.Bold,
            color = if (balance < 0) StatusDanger else tint
        )
    }
}

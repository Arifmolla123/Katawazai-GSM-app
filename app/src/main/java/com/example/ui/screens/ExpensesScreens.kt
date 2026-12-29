package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.Expense
import com.example.data.ExpenseAccount
import com.example.data.ExpenseCategory
import com.example.data.ShopFormatters
import com.example.data.ShopReportSummary
import com.example.data.ShopUser
import com.example.ui.components.EmptyStateBanner
import com.example.ui.components.IconBadge
import com.example.ui.components.OptionChipSelector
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
fun ExpensesScreen(
    user: ShopUser?,
    expenses: List<Expense>,
    summary: ShopReportSummary = ShopReportSummary(),
    onOpenExpense: (String) -> Unit,
    onAddExpense: () -> Unit,
    onOpenAccountSettings: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedAccount by remember { mutableStateOf("All") }
    var selectedCategory by remember { mutableStateOf("All") }

    val filtered = remember(expenses, searchQuery, selectedAccount, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        expenses.filter { exp ->
            val accLabel = ExpenseAccount.fromRaw(exp.accountSource).label
            val accOk = selectedAccount == "All" || accLabel == selectedAccount
            val catOk = selectedCategory == "All" || exp.category == selectedCategory
            val queryOk = q.isEmpty() ||
                exp.category.lowercase().contains(q) ||
                accLabel.lowercase().contains(q) ||
                exp.expenseDate.lowercase().contains(q) ||
                exp.note.orEmpty().lowercase().contains(q)
            accOk && catOk && queryOk
        }
    }
    val totalSpend = filtered.sumOf { it.amountAfn }

    Scaffold(
        topBar = {
            ShopTopBar(
                title = "Expense Ledger",
                subtitle = "${expenses.size} outflows • ${ShopFormatters.formatAfn(totalSpend)}"
            )
        },
        floatingActionButton = {
            if (user?.shopAccess != false) {
                FloatingActionButton(
                    onClick = onAddExpense,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("add_expense_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Log operating expense")
                }
            }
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
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                SectionCard(borderColor = StatusDanger.copy(alpha = 0.35f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(
                                icon = Icons.AutoMirrored.Filled.ReceiptLong,
                                tint = StatusDanger,
                                size = 40.dp,
                                iconSize = 20.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Operating Outflows",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${filtered.size} records • $selectedAccount",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = ShopFormatters.formatAfn(totalSpend),
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            fontWeight = FontWeight.Bold,
                            color = StatusDanger
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AccountSpendPill("Cash Box", summary.expensesFromCashBoxAfn, StatusInfo, Modifier.weight(1f))
                        AccountSpendPill("Shop", summary.expensesFromShopAfn, StatusSuccess, Modifier.weight(1f))
                        AccountSpendPill("Repair", summary.expensesFromRepairAfn, StatusWarning, Modifier.weight(1f))
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search account, category, note, date...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("expenses_search_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (listOf("All") + ExpenseAccount.entries.map { it.label }).forEach { acc ->
                        val tint = expenseAccountColor(acc)
                        FilterChip(
                            selected = selectedAccount == acc,
                            onClick = { selectedAccount = acc },
                            label = { Text(acc) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = tint.copy(alpha = 0.2f),
                                selectedLabelColor = tint
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("expense_filter_account_${acc.lowercase().replace(" ", "_")}")
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (listOf("All") + ExpenseCategory.entries.map { it.label }).forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (filtered.isEmpty()) {
                    item {
                        EmptyStateBanner(
                            icon = Icons.AutoMirrored.Filled.ReceiptLong,
                            title = if (expenses.isEmpty()) "No Expenses Recorded Yet" else "No Matching Outflows",
                            subtitle = "Track every expense directly against Cash Box, Mobile Shop, or Mobile Repairing accounts.",
                            actionLabel = "Record Expense",
                            onAction = onAddExpense
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { exp ->
                        val (catIcon, catTint) = expenseCategoryVisual(exp.category)
                        val account = ExpenseAccount.fromRaw(exp.accountSource)
                        val accTint = expenseAccountColor(account.label)
                        SectionCard(
                            modifier = Modifier
                                .clickable { onOpenExpense(exp.id) }
                                .testTag("expense_card_${exp.id}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconBadge(
                                    icon = catIcon,
                                    tint = catTint,
                                    size = 44.dp,
                                    iconSize = 22.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        StatusPill(
                                            text = exp.category,
                                            containerColor = catTint.copy(alpha = 0.14f),
                                            contentColor = catTint
                                        )
                                        StatusPill(
                                            text = account.label,
                                            containerColor = accTint.copy(alpha = 0.14f),
                                            contentColor = accTint
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Text(
                                        text = exp.note?.ifBlank { exp.category } ?: exp.category,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${exp.expenseDate} • ${exp.partner}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "-${ShopFormatters.formatAfn(exp.amountAfn)}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    fontWeight = FontWeight.Bold,
                                    color = StatusDanger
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
private fun AccountSpendPill(
    label: String,
    amount: Double,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = tint.copy(alpha = 0.10f),
        border = BorderStroke(0.6.dp, tint.copy(alpha = 0.30f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = tint, maxLines = 1)
            Text(
                text = ShopFormatters.formatAfn(amount),
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

internal fun expenseAccountColor(accountLabel: String): Color = when (accountLabel) {
    ExpenseAccount.CASH_BOX.label -> StatusInfo
    ExpenseAccount.MOBILE_SHOP.label -> StatusSuccess
    ExpenseAccount.MOBILE_REPAIRING.label -> StatusWarning
    else -> Color(0xFF94A3B8)
}

internal fun expenseAccountIcon(accountLabel: String): ImageVector = when (accountLabel) {
    ExpenseAccount.CASH_BOX.label -> Icons.Filled.AccountBalanceWallet
    ExpenseAccount.MOBILE_SHOP.label -> Icons.Filled.PointOfSale
    ExpenseAccount.MOBILE_REPAIRING.label -> Icons.Filled.Build
    else -> Icons.Filled.AccountBalanceWallet
}

private fun expenseCategoryVisual(category: String): Pair<ImageVector, Color> = when (category) {
    ExpenseCategory.RENT.label -> Icons.Filled.Home to StatusInfo
    ExpenseCategory.UTILITIES.label -> Icons.Filled.Bolt to StatusWarning
    ExpenseCategory.PARTS_TOOLS.label -> Icons.Filled.Build to StatusSuccess
    ExpenseCategory.STAFF_SALARY.label -> Icons.Filled.People to Color(0xFF8B5CF6)
    ExpenseCategory.MARKETING.label -> Icons.Filled.Category to Color(0xFFEC4899)
    ExpenseCategory.TRANSPORT.label -> Icons.Filled.Category to Color(0xFF0EA5E9)
    else -> Icons.Filled.Category to StatusDanger
}

@Composable
fun ExpenseDetailScreen(
    existingExpense: Expense?,
    defaultPartner: String,
    summary: ShopReportSummary = ShopReportSummary(),
    onSave: (Expense) -> Unit,
    onDelete: ((String) -> Unit)?,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var expenseDate by remember(existingExpense?.id) {
        mutableStateOf(existingExpense?.expenseDate?.ifBlank { ShopFormatters.todayIso() } ?: ShopFormatters.todayIso())
    }
    var amountText by remember(existingExpense?.id) {
        mutableStateOf(existingExpense?.amountAfn?.takeIf { it > 0 }?.toLong()?.toString().orEmpty())
    }
    var category by remember(existingExpense?.id) {
        mutableStateOf(existingExpense?.category ?: ExpenseCategory.PARTS_TOOLS.label)
    }
    var accountSource by remember(existingExpense?.id) {
        mutableStateOf(ExpenseAccount.fromRaw(existingExpense?.accountSource).label)
    }
    var note by remember(existingExpense?.id) { mutableStateOf(existingExpense?.note.orEmpty()) }
    var partner by remember(existingExpense?.id) { mutableStateOf(existingExpense?.partner ?: defaultPartner) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val amountVal = amountText.toDoubleOrNull() ?: -1.0
    val selectedBalance = when (ExpenseAccount.fromRaw(accountSource)) {
        ExpenseAccount.CASH_BOX -> summary.walletBalanceAfn
        ExpenseAccount.MOBILE_SHOP -> summary.availableSalesMoneyAfn
        ExpenseAccount.MOBILE_REPAIRING -> summary.availableRepairMoneyAfn
    }
    val adjustedExisting = if (existingExpense != null && ExpenseAccount.fromRaw(existingExpense.accountSource).label == accountSource) {
        existingExpense.amountAfn
    } else 0.0
    val isLowBalance = amountVal > 0 && amountVal > (selectedBalance + adjustedExisting)

    Scaffold(
        topBar = {
            ShopTopBar(
                title = if (existingExpense == null) "Record Expense" else "Edit Expense",
                subtitle = "Operating Outflow • Account Synced",
                onBack = onBack,
                actions = {
                    if (existingExpense != null && onDelete != null) {
                        IconButton(
                            onClick = { onDelete(existingExpense.id) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("delete_expense_button")
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete expense", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        ResponsiveScreenContainer(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(
                        icon = Icons.AutoMirrored.Filled.ReceiptLong,
                        tint = StatusDanger,
                        size = 38.dp,
                        iconSize = 19.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Account Source & Cost Entry", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "Automatically deducted from the selected account balance",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AccountSpendPill("Cash Box", summary.walletBalanceAfn, StatusInfo, Modifier.weight(1f))
                    AccountSpendPill("Shop", summary.availableSalesMoneyAfn, StatusSuccess, Modifier.weight(1f))
                    AccountSpendPill("Repair", summary.availableRepairMoneyAfn, StatusWarning, Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(12.dp))
                OptionChipSelector(
                    label = "Paid From Account *",
                    options = ExpenseAccount.entries.map { it.label },
                    selected = accountSource,
                    onSelect = { accountSource = it },
                    testTagPrefix = "expense_account"
                )

                if (isLowBalance) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = StatusWarning.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(0.7.dp, StatusWarning.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Warning, contentDescription = null, tint = StatusWarning, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Heads up: ${ShopFormatters.formatAfn(amountVal)} exceeds current $accountSource balance (${ShopFormatters.formatAfn(selectedBalance + adjustedExisting)}). You can still save.",
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusWarning
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = expenseDate,
                    onValueChange = { expenseDate = it },
                    label = { Text("Posting Date *") },
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("expense_date_input")
                )

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount (AFN) *") },
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("expense_amount_input")
                )

                Spacer(modifier = Modifier.height(12.dp))
                OptionChipSelector(
                    label = "Cost Category *",
                    options = ExpenseCategory.entries.map { it.label },
                    selected = category,
                    onSelect = { category = it },
                    testTagPrefix = "expense_category"
                )

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Description / Receipt Note") },
                    shape = RoundedCornerShape(14.dp),
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("expense_note_input")
                )

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = partner,
                    onValueChange = { partner = it },
                    label = { Text("Workspace / Partner *") },
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("expense_partner_input")
                )
            }

            if (!validationError.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(validationError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    val cleanDate = expenseDate.trim()
                    val cleanPartner = partner.trim().ifBlank { defaultPartner }
                    when {
                        cleanDate.isEmpty() -> validationError = "Posting date is required."
                        amountVal < 0.0 -> validationError = "Enter a valid non-negative AFN amount."
                        else -> {
                            validationError = null
                            onSave(
                                (existingExpense ?: Expense()).copy(
                                    partner = cleanPartner,
                                    expenseDate = cleanDate,
                                    amountAfn = amountVal,
                                    category = category,
                                    accountSource = accountSource,
                                    note = note.trim().ifEmpty { null }
                                )
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_expense_button")
            ) {
                Text(if (existingExpense == null) "Post Expense to $accountSource" else "Update Expense")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

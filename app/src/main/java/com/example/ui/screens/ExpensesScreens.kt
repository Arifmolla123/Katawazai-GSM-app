package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.Expense
import com.example.data.ExpenseCategory
import com.example.data.ShopFormatters
import com.example.data.ShopUser
import com.example.ui.components.EmptyStateBanner
import com.example.ui.components.OptionChipSelector
import com.example.ui.components.ResponsiveScreenContainer
import com.example.ui.components.SectionCard
import com.example.ui.components.ShopAccessBlockedCard
import com.example.ui.components.ShopTopBar
import com.example.ui.components.StatusPill
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusDanger

@Composable
fun ExpensesScreen(
    user: ShopUser?,
    expenses: List<Expense>,
    onOpenExpense: (String) -> Unit,
    onAddExpense: () -> Unit,
    onOpenAccountSettings: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    val filtered = remember(expenses, searchQuery, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        expenses.filter { exp ->
            val catOk = selectedCategory == "All" || exp.category == selectedCategory
            val queryOk = q.isEmpty() ||
                exp.category.lowercase().contains(q) ||
                exp.expenseDate.lowercase().contains(q) ||
                exp.note.orEmpty().lowercase().contains(q)
            catOk && queryOk
        }
    }
    val totalSpend = filtered.sumOf { it.amountAfn }

    Scaffold(
        topBar = {
            ShopTopBar(
                title = "Expenses",
                subtitle = "${expenses.size} entries • ${ShopFormatters.formatAfn(totalSpend)}"
            )
        },
        floatingActionButton = {
            if (user?.shopAccess != false) {
                FloatingActionButton(
                    onClick = onAddExpense,
                    modifier = Modifier.testTag("add_expense_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add expense")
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
                SectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Filtered Total Spend", style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = ShopFormatters.formatAfn(totalSpend),
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = StatusDanger
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search note, category, or date...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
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
                    (listOf("All") + ExpenseCategory.entries.map { it.label }).forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (filtered.isEmpty()) {
                    item {
                        EmptyStateBanner(
                            icon = Icons.AutoMirrored.Filled.ReceiptLong,
                            title = if (expenses.isEmpty()) "No Expenses Recorded" else "No Matching Expenses",
                            subtitle = "Track rent, utilities, spare parts, tools, and staff salaries in AFN.",
                            actionLabel = "Log Expense",
                            onAction = onAddExpense
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { exp ->
                        SectionCard(
                            modifier = Modifier
                                .clickable { onOpenExpense(exp.id) }
                                .testTag("expense_card_${exp.id}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    StatusPill(
                                        text = exp.category,
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = exp.note?.ifBlank { "No note" } ?: "No note",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${exp.expenseDate} • ${exp.partner}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = ShopFormatters.formatAfn(exp.amountAfn),
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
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
fun ExpenseDetailScreen(
    existingExpense: Expense?,
    defaultPartner: String,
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
    var note by remember(existingExpense?.id) { mutableStateOf(existingExpense?.note.orEmpty()) }
    var partner by remember(existingExpense?.id) { mutableStateOf(existingExpense?.partner ?: defaultPartner) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val amountVal = amountText.toDoubleOrNull() ?: -1.0

    Scaffold(
        topBar = {
            ShopTopBar(
                title = if (existingExpense == null) "Log Expense" else "Expense Details",
                subtitle = "AFN Outflow",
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
                OutlinedTextField(
                    value = expenseDate,
                    onValueChange = { expenseDate = it },
                    label = { Text("Date *") },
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
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("expense_amount_input")
                )

                Spacer(modifier = Modifier.height(12.dp))
                OptionChipSelector(
                    label = "Expense Category",
                    options = ExpenseCategory.entries.map { it.label },
                    selected = category,
                    onSelect = { category = it },
                    testTagPrefix = "expense_category"
                )

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note") },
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
                    label = { Text("Partner *") },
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
                        cleanDate.isEmpty() -> validationError = "Date is required."
                        amountVal < 0.0 -> validationError = "Enter a valid non-negative AFN amount."
                        else -> {
                            validationError = null
                            onSave(
                                (existingExpense ?: Expense()).copy(
                                    partner = cleanPartner,
                                    expenseDate = cleanDate,
                                    amountAfn = amountVal,
                                    category = category,
                                    note = note.trim().ifEmpty { null }
                                )
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_expense_button")
            ) {
                Text(if (existingExpense == null) "Save Expense" else "Update Expense")
            }
        }
    }
}

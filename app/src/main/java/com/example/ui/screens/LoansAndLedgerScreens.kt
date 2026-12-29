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
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ExpenseAccount
import com.example.data.LedgerItem
import com.example.data.LoanDirection
import com.example.data.LoanRecord
import com.example.data.LoanRepayment
import com.example.data.LoanStatus
import com.example.data.ShopFormatters
import com.example.data.ShopReportSummary
import com.example.data.ShopUser
import com.example.ui.components.EmptyStateBanner
import com.example.ui.components.ExecutiveHeroCard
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
fun LoansScreen(
    user: ShopUser?,
    loans: List<LoanRecord>,
    summary: ShopReportSummary,
    onOpenLoan: (String) -> Unit,
    onAddLoan: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }

    val filtered = remember(loans, searchQuery, selectedFilter) {
        val q = searchQuery.trim().lowercase()
        loans.filter { loan ->
            val dirOk = when (selectedFilter) {
                "Given" -> LoanDirection.fromRaw(loan.direction) == LoanDirection.GIVEN
                "Taken" -> LoanDirection.fromRaw(loan.direction) == LoanDirection.TAKEN
                "Active" -> LoanStatus.fromRaw(loan.status) != LoanStatus.SETTLED
                "Settled" -> LoanStatus.fromRaw(loan.status) == LoanStatus.SETTLED
                else -> true
            }
            val queryOk = q.isEmpty() ||
                loan.personName.lowercase().contains(q) ||
                loan.phoneNumber.orEmpty().lowercase().contains(q) ||
                loan.accountSource.lowercase().contains(q) ||
                loan.note.orEmpty().lowercase().contains(q)
            dirOk && queryOk
        }
    }

    Scaffold(
        topBar = {
            ShopTopBar(
                title = "Udhaar / Qarz Ledger",
                subtitle = "Loans Given, Taken & Repayment Tracking",
                onBack = onBack
            )
        },
        floatingActionButton = {
            if (user?.shopAccess != false) {
                FloatingActionButton(
                    onClick = onAddLoan,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("add_loan_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add loan or udhaar record")
                }
            }
        }
    ) { innerPadding ->
        if (user != null && !user.shopAccess) {
            Box(modifier = Modifier.padding(innerPadding)) {
                ShopAccessBlockedCard(partner = user.partner, onOpenAccountSettings = onBack)
            }
            return@Scaffold
        }

        ResponsiveScreenContainer(modifier = Modifier.padding(innerPadding)) {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    ExecutiveHeroCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Handshake, contentDescription = null, tint = Color(0xFFFCA5A5), modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "NET UDHAAR / QARZ POSITION",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFFECACA)
                                )
                            }
                            StatusPill(
                                text = "${summary.openLoansCount} active",
                                containerColor = Color(0xFFEF4444).copy(alpha = 0.25f),
                                contentColor = Color(0xFFFEE2E2)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = ShopFormatters.formatAfn(summary.netLoanPositionAfn),
                            style = MaterialTheme.typography.displaySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = if (summary.netLoanPositionAfn < 0) Color(0xFFFCA5A5) else Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (summary.netLoanPositionAfn >= 0) "Net Receivable — Money owed to you" else "Net Payable — Money you owe others",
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
                            LoanHeroMini("To Receive (Given)", summary.totalLoanReceivableAfn, Color(0xFF86EFAC))
                            LoanHeroMini("To Pay (Taken)", summary.totalLoanPayableAfn, Color(0xFFFCA5A5))
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search person, phone, account, note...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("loans_search_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("All", "Given", "Taken", "Active", "Settled").forEach { tab ->
                            FilterChip(
                                selected = selectedFilter == tab,
                                onClick = { selectedFilter = tab },
                                label = { Text(tab) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("loans_filter_${tab.lowercase()}")
                            )
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        EmptyStateBanner(
                            icon = Icons.Filled.Handshake,
                            title = if (loans.isEmpty()) "No Udhaar / Loan Records" else "No Matching Loans",
                            subtitle = "Record money lent (Given) or borrowed (Taken) with partial installments and automatic account sync.",
                            actionLabel = "Add Loan Record",
                            onAction = onAddLoan
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { loan ->
                        val isGiven = LoanDirection.fromRaw(loan.direction) == LoanDirection.GIVEN
                        val accent = if (isGiven) StatusSuccess else StatusDanger
                        val accTint = expenseAccountColor(loan.accountSource)
                        val progress = if (loan.amountAfn > 0) (loan.paidAmountAfn / loan.amountAfn).toFloat().coerceIn(0f, 1f) else 0f

                        SectionCard(
                            borderColor = if (LoanStatus.fromRaw(loan.status) == LoanStatus.SETTLED) {
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                            } else accent.copy(alpha = 0.35f),
                            modifier = Modifier
                                .clickable { onOpenLoan(loan.id) }
                                .testTag("loan_card_${loan.id}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconBadge(
                                    icon = if (isGiven) Icons.Filled.ArrowUpward else Icons.Filled.ArrowDownward,
                                    tint = accent,
                                    size = 42.dp,
                                    iconSize = 20.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        StatusPill(
                                            text = if (isGiven) "Given • Receivable" else "Taken • Payable",
                                            containerColor = accent.copy(alpha = 0.14f),
                                            contentColor = accent
                                        )
                                        StatusPill(
                                            text = loan.status,
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = loan.personName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = buildString {
                                            append(loan.loanDate)
                                            append(" • ")
                                            append(loan.accountSource)
                                            if (!loan.dueDate.isNullOrBlank()) append(" • Due ${loan.dueDate}")
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = accTint,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = ShopFormatters.formatAfn(loan.remainingAfn),
                                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        fontWeight = FontWeight.Bold,
                                        color = if (loan.remainingAfn > 0) accent else StatusSuccess
                                    )
                                    Text(
                                        text = "remaining",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(999.dp)),
                                color = accent,
                                trackColor = accent.copy(alpha = 0.14f)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Total: ${ShopFormatters.formatAfn(loan.amountAfn)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Returned: ${ShopFormatters.formatAfn(loan.paidAmountAfn)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = StatusSuccess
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
private fun LoanHeroMini(label: String, amount: Double, color: Color) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
        Text(
            text = ShopFormatters.formatAfn(amount),
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
fun LoanDetailScreen(
    existingLoan: LoanRecord?,
    repayments: List<LoanRepayment>,
    defaultPartner: String,
    summary: ShopReportSummary,
    onSaveLoan: (LoanRecord, (String) -> Unit) -> Unit,
    onDeleteLoan: ((String) -> Unit)?,
    onRecordRepayment: (LoanRecord, Double, String, String, String?, () -> Unit) -> Unit,
    onDeleteRepayment: (LoanRecord, LoanRepayment) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var personName by remember(existingLoan?.id) { mutableStateOf(existingLoan?.personName.orEmpty()) }
    var phoneNumber by remember(existingLoan?.id) { mutableStateOf(existingLoan?.phoneNumber.orEmpty()) }
    var direction by remember(existingLoan?.id) { mutableStateOf(existingLoan?.direction ?: LoanDirection.GIVEN.label) }
    var accountSource by remember(existingLoan?.id) { mutableStateOf(ExpenseAccount.fromRaw(existingLoan?.accountSource).label) }
    var amountText by remember(existingLoan?.id) {
        mutableStateOf(existingLoan?.amountAfn?.takeIf { it > 0 }?.toLong()?.toString().orEmpty())
    }
    var loanDate by remember(existingLoan?.id) {
        mutableStateOf(existingLoan?.loanDate?.ifBlank { ShopFormatters.todayIso() } ?: ShopFormatters.todayIso())
    }
    var dueDate by remember(existingLoan?.id) { mutableStateOf(existingLoan?.dueDate.orEmpty()) }
    var note by remember(existingLoan?.id) { mutableStateOf(existingLoan?.note.orEmpty()) }
    var validationError by remember { mutableStateOf<String?>(null) }

    // Repayment inline state
    var showRepayForm by remember { mutableStateOf(false) }
    var repayAmountText by remember { mutableStateOf("") }
    var repayDate by remember { mutableStateOf(ShopFormatters.todayIso()) }
    var repayAccount by remember(existingLoan?.id) { mutableStateOf(ExpenseAccount.fromRaw(existingLoan?.accountSource).label) }
    var repayNote by remember { mutableStateOf("") }
    var repayError by remember { mutableStateOf<String?>(null) }

    val linkedRepayments = remember(repayments, existingLoan?.id) {
        if (existingLoan == null) emptyList() else repayments.filter { it.loanId == existingLoan.id }
    }

    Scaffold(
        topBar = {
            ShopTopBar(
                title = if (existingLoan == null) "New Udhaar / Loan" else existingLoan.personName,
                subtitle = if (existingLoan == null) "Qarz Account Entry" else "${existingLoan.direction} • ${existingLoan.status}",
                onBack = onBack,
                actions = {
                    if (existingLoan != null && onDeleteLoan != null) {
                        IconButton(
                            onClick = { onDeleteLoan(existingLoan.id) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("delete_loan_button")
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete loan record", tint = MaterialTheme.colorScheme.error)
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
            if (existingLoan != null) {
                val isGiven = LoanDirection.fromRaw(existingLoan.direction) == LoanDirection.GIVEN
                val accent = if (isGiven) StatusSuccess else StatusDanger
                val progress = if (existingLoan.amountAfn > 0) (existingLoan.paidAmountAfn / existingLoan.amountAfn).toFloat().coerceIn(0f, 1f) else 0f

                ExecutiveHeroCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isGiven) "RECEIVABLE BALANCE (OWED TO YOU)" else "PAYABLE BALANCE (YOU OWE)",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFECACA)
                        )
                        StatusPill(
                            text = existingLoan.status,
                            containerColor = Color.White.copy(alpha = 0.16f),
                            contentColor = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = ShopFormatters.formatAfn(existingLoan.remainingAfn),
                        style = MaterialTheme.typography.displaySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = accent,
                        trackColor = Color.White.copy(alpha = 0.2f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        LoanHeroMini("Original", existingLoan.amountAfn, Color(0xFF93C5FD))
                        LoanHeroMini("Returned", existingLoan.paidAmountAfn, Color(0xFF86EFAC))
                        LoanHeroMini("Remaining", existingLoan.remainingAfn, Color(0xFFFDE68A))
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                if (existingLoan.remainingAfn > 0) {
                    Button(
                        onClick = {
                            if (repayAmountText.isBlank()) {
                                repayAmountText = existingLoan.remainingAfn.toLong().toString()
                            }
                            showRepayForm = !showRepayForm
                            repayError = null
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("toggle_repayment_form_button")
                    ) {
                        Icon(Icons.Filled.Payments, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isGiven) "Receive Return Payment" else "Pay Back Installment")
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (showRepayForm) {
                    SectionCard(borderColor = accent.copy(alpha = 0.55f)) {
                        Text(
                            text = if (isGiven) "Record Incoming Return" else "Record Outgoing Repayment",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = repayAmountText,
                                onValueChange = { repayAmountText = it },
                                label = { Text("Amount (AFN) *") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("repayment_amount_input")
                            )
                            OutlinedTextField(
                                value = repayDate,
                                onValueChange = { repayDate = it },
                                label = { Text("Date *") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("repayment_date_input")
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OptionChipSelector(
                            label = if (isGiven) "Receive Into Account *" else "Pay From Account *",
                            options = ExpenseAccount.entries.map { it.label },
                            selected = repayAccount,
                            onSelect = { repayAccount = it },
                            testTagPrefix = "repayment_account"
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = repayNote,
                            onValueChange = { repayNote = it },
                            label = { Text("Note (e.g. Partial installment)") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("repayment_note_input")
                        )
                        if (!repayError.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(repayError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showRepayForm = false; repayError = null },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text("Cancel")
                            }
                            Button(
                                onClick = {
                                    val amt = repayAmountText.toDoubleOrNull() ?: -1.0
                                    when {
                                        amt <= 0.0 -> repayError = "Enter an amount greater than 0."
                                        repayDate.trim().isEmpty() -> repayError = "Date is required."
                                        else -> {
                                            repayError = null
                                            onRecordRepayment(
                                                existingLoan,
                                                amt,
                                                repayAccount,
                                                repayDate.trim(),
                                                repayNote.trim().ifEmpty { null }
                                            ) {
                                                repayAmountText = ""
                                                repayNote = ""
                                                showRepayForm = false
                                            }
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("save_repayment_button")
                            ) {
                                Text("Save Payment")
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(icon = Icons.Filled.Handshake, tint = MaterialTheme.colorScheme.primary, size = 38.dp, iconSize = 19.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Principal & Counterparty Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(12.dp))

                OptionChipSelector(
                    label = "Loan Type *",
                    options = LoanDirection.entries.map { it.label },
                    selected = direction,
                    onSelect = { direction = it },
                    testTagPrefix = "loan_direction"
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (direction == LoanDirection.GIVEN.label) {
                        "Money goes OUT of your account now — person owes you."
                    } else {
                        "Money comes INTO your account now — you owe this person."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))
                OptionChipSelector(
                    label = if (direction == LoanDirection.GIVEN.label) "Given From Account *" else "Received Into Account *",
                    options = ExpenseAccount.entries.map { it.label },
                    selected = accountSource,
                    onSelect = { accountSource = it },
                    testTagPrefix = "loan_account"
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Live Balances — Cash Box: ${ShopFormatters.formatAfn(summary.walletBalanceAfn)} • Shop: ${ShopFormatters.formatAfn(summary.availableSalesMoneyAfn)} • Repair: ${ShopFormatters.formatAfn(summary.availableRepairMoneyAfn)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = personName,
                    onValueChange = { personName = it },
                    label = { Text("Person / Counterparty Name *") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("loan_person_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    label = { Text("Phone Number (optional)") },
                    leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("loan_phone_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Total Principal Amount (AFN) *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("loan_amount_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = loanDate,
                        onValueChange = { loanDate = it },
                        label = { Text("Date *") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).testTag("loan_date_input")
                    )
                    OutlinedTextField(
                        value = dueDate,
                        onValueChange = { dueDate = it },
                        label = { Text("Due Date") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).testTag("loan_due_date_input")
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Agreement / Note") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("loan_note_input")
                )
            }

            if (!validationError.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(validationError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull() ?: -1.0
                    when {
                        personName.trim().isEmpty() -> validationError = "Person name is required."
                        amt <= 0.0 -> validationError = "Enter a valid loan amount greater than 0."
                        loanDate.trim().isEmpty() -> validationError = "Loan date is required."
                        else -> {
                            validationError = null
                            onSaveLoan(
                                (existingLoan ?: LoanRecord()).copy(
                                    partner = defaultPartner,
                                    personName = personName.trim(),
                                    phoneNumber = phoneNumber.trim().ifEmpty { null },
                                    direction = direction,
                                    accountSource = accountSource,
                                    amountAfn = amt,
                                    loanDate = loanDate.trim(),
                                    dueDate = dueDate.trim().ifEmpty { null },
                                    note = note.trim().ifEmpty { null }
                                )
                            ) { onBack() }
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_loan_button")
            ) {
                Text(if (existingLoan == null) "Save Loan Record" else "Update Loan Details")
            }

            if (existingLoan != null) {
                Spacer(modifier = Modifier.height(16.dp))
                SectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Repayment History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        StatusPill(
                            text = "${linkedRepayments.size} entries",
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    if (linkedRepayments.isEmpty()) {
                        Text(
                            text = "No installments recorded yet. Tap the payment button above to record partial or full returns.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        linkedRepayments.forEachIndexed { idx, rep ->
                            if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconBadge(
                                    icon = expenseAccountIcon(rep.accountSource),
                                    tint = expenseAccountColor(rep.accountSource),
                                    size = 36.dp,
                                    iconSize = 18.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = rep.note?.ifBlank { rep.accountSource } ?: rep.accountSource,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${rep.repaymentDate} • ${rep.accountSource}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = ShopFormatters.formatAfn(rep.amountAfn),
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                    fontWeight = FontWeight.Bold,
                                    color = StatusSuccess
                                )
                                IconButton(
                                    onClick = { onDeleteRepayment(existingLoan, rep) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Reverse repayment", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun AccountingLedgerScreen(
    user: ShopUser?,
    summary: ShopReportSummary,
    items: List<LedgerItem>,
    onNavigateRoute: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var searchQuery by remember { mutableStateOf("") }
    var selectedAccount by remember { mutableStateOf("All") }
    var selectedFlow by remember { mutableStateOf("All") }

    val filtered = remember(items, searchQuery, selectedAccount, selectedFlow) {
        val q = searchQuery.trim().lowercase()
        items.filter { entry ->
            val accOk = selectedAccount == "All" || entry.account == selectedAccount
            val flowOk = when (selectedFlow) {
                "Cash In" -> entry.amountAfn >= 0
                "Cash Out" -> entry.amountAfn < 0
                else -> true
            }
            val queryOk = q.isEmpty() ||
                entry.title.lowercase().contains(q) ||
                entry.subtitle.lowercase().contains(q) ||
                entry.account.lowercase().contains(q) ||
                entry.typeLabel.lowercase().contains(q) ||
                entry.date.lowercase().contains(q)
            accOk && flowOk && queryOk
        }
    }

    val totalIn = filtered.filter { it.amountAfn > 0 }.sumOf { it.amountAfn }
    val totalOut = filtered.filter { it.amountAfn < 0 }.sumOf { -it.amountAfn }

    Scaffold(
        topBar = {
            ShopTopBar(
                title = "Complete Cashbook",
                subtitle = "Unified Multi-Account Ledger (AFN)",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        if (user != null && !user.shopAccess) {
            Box(modifier = Modifier.padding(innerPadding)) {
                ShopAccessBlockedCard(partner = user.partner, onOpenAccountSettings = onBack)
            }
            return@Scaffold
        }

        ResponsiveScreenContainer(modifier = Modifier.padding(innerPadding)) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    ExecutiveHeroCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.AccountBalance, contentDescription = null, tint = Color(0xFFFCA5A5), modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("ALL LIQUID CASH", style = MaterialTheme.typography.labelMedium, color = Color(0xFFFECACA))
                            }
                            StatusPill(
                                text = "${filtered.size} txns",
                                containerColor = Color.White.copy(alpha = 0.16f),
                                contentColor = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = ShopFormatters.formatAfn(summary.allLiquidCashAfn),
                            style = MaterialTheme.typography.displaySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.16f))
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            LoanHeroMini("Cash Box", summary.walletBalanceAfn, Color(0xFF93C5FD))
                            LoanHeroMini("Mobile Shop", summary.availableSalesMoneyAfn, Color(0xFF86EFAC))
                            LoanHeroMini("Repair Lab", summary.availableRepairMoneyAfn, Color(0xFFFDE68A))
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = StatusSuccess.copy(alpha = 0.12f),
                            border = BorderStroke(0.8.dp, StatusSuccess.copy(alpha = 0.35f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Filtered Inflow (+)", style = MaterialTheme.typography.labelSmall, color = StatusSuccess)
                                Text(
                                    text = ShopFormatters.formatAfn(totalIn),
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    fontWeight = FontWeight.Bold,
                                    color = StatusSuccess
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = StatusDanger.copy(alpha = 0.12f),
                            border = BorderStroke(0.8.dp, StatusDanger.copy(alpha = 0.35f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Filtered Outflow (-)", style = MaterialTheme.typography.labelSmall, color = StatusDanger)
                                Text(
                                    text = ShopFormatters.formatAfn(totalOut),
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    fontWeight = FontWeight.Bold,
                                    color = StatusDanger
                                )
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search any sale, repair, expense, loan...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ledger_search_input")
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("All", ExpenseAccount.CASH_BOX.label, ExpenseAccount.MOBILE_SHOP.label, ExpenseAccount.MOBILE_REPAIRING.label).forEach { acc ->
                            val tint = expenseAccountColor(acc)
                            FilterChip(
                                selected = selectedAccount == acc,
                                onClick = { selectedAccount = acc },
                                label = { Text(acc) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = tint.copy(alpha = 0.2f),
                                    selectedLabelColor = tint
                                ),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("All", "Cash In", "Cash Out").forEach { flow ->
                            FilterChip(
                                selected = selectedFlow == flow,
                                onClick = { selectedFlow = flow },
                                label = { Text(flow) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            )
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        EmptyStateBanner(
                            icon = Icons.AutoMirrored.Filled.ReceiptLong,
                            title = "No Transactions Found",
                            subtitle = "Every paid sale, repair collection, expense, stock purchase, cash box entry, and udhaar movement appears here automatically."
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { entry ->
                        val isIn = entry.amountAfn >= 0
                        val flowColor = if (isIn) StatusSuccess else StatusDanger
                        val accTint = expenseAccountColor(entry.account)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = entry.targetRoute != null) {
                                    entry.targetRoute?.let(onNavigateRoute)
                                },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconBadge(
                                    icon = if (isIn) Icons.Filled.ArrowDownward else Icons.Filled.ArrowUpward,
                                    tint = flowColor,
                                    size = 38.dp,
                                    iconSize = 18.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        StatusPill(
                                            text = entry.typeLabel,
                                            containerColor = flowColor.copy(alpha = 0.13f),
                                            contentColor = flowColor
                                        )
                                        StatusPill(
                                            text = entry.account,
                                            containerColor = accTint.copy(alpha = 0.13f),
                                            contentColor = accTint
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = entry.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${entry.date.ifBlank { "Recorded" }} • ${entry.subtitle}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${if (isIn) "+" else "-"}${ShopFormatters.formatAfn(kotlin.math.abs(entry.amountAfn))}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                    fontWeight = FontWeight.Bold,
                                    color = flowColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

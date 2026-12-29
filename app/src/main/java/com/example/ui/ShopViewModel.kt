package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ApiConnectorClient
import com.example.data.ApiConnectorResult
import com.example.data.Expense
import com.example.data.ExpenseAccount
import com.example.data.FundingSource
import com.example.data.LedgerItem
import com.example.data.LoanDirection
import com.example.data.LoanRecord
import com.example.data.LoanRepayment
import com.example.data.LoanStatus
import com.example.data.Phone
import com.example.data.RepairJob
import com.example.data.RepairStatus
import com.example.data.Sale
import com.example.data.ShopReportSummary
import com.example.data.ShopRepository
import com.example.data.ShopUser
import com.example.data.StockStatus
import com.example.data.UiState
import com.example.data.WalletEntry
import com.example.data.WalletEntryType
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ShopViewModel(
    private val repository: ShopRepository,
    private val currentUserId: String,
    initialName: String,
    initialEmail: String,
    private val apiConnector: ApiConnectorClient = ApiConnectorClient()
) : ViewModel() {

    val userProfileState: StateFlow<UiState<ShopUser?>> =
        repository.observeUserProfile(currentUserId)
            .toUiState("user profile")

    val phonesState: StateFlow<UiState<List<Phone>>> =
        repository.observePhones(currentUserId)
            .toUiState("phones")

    val salesState: StateFlow<UiState<List<Sale>>> =
        repository.observeSales(currentUserId)
            .toUiState("sales")

    val repairsState: StateFlow<UiState<List<RepairJob>>> =
        repository.observeRepairs(currentUserId)
            .toUiState("repairs")

    val expensesState: StateFlow<UiState<List<Expense>>> =
        repository.observeExpenses(currentUserId)
            .toUiState("expenses")

    val walletEntriesState: StateFlow<UiState<List<WalletEntry>>> =
        repository.observeWalletEntries(currentUserId)
            .toUiState("wallet")

    val loansState: StateFlow<UiState<List<LoanRecord>>> =
        repository.observeLoans(currentUserId)
            .toUiState("loans")

    val loanRepaymentsState: StateFlow<UiState<List<LoanRepayment>>> =
        repository.observeLoanRepayments(currentUserId)
            .toUiState("loan repayments")

    private val coreCollectionsFlow = combine(
        phonesState,
        salesState,
        repairsState,
        expensesState,
        walletEntriesState
    ) { p, s, r, e, w ->
        CoreShopSnapshot(
            phones = (p as? UiState.Success)?.data.orEmpty(),
            sales = (s as? UiState.Success)?.data.orEmpty(),
            repairs = (r as? UiState.Success)?.data.orEmpty(),
            expenses = (e as? UiState.Success)?.data.orEmpty(),
            walletEntries = (w as? UiState.Success)?.data.orEmpty()
        )
    }

    private val loanCollectionsFlow = combine(
        loansState,
        loanRepaymentsState
    ) { l, rep ->
        LoanSnapshot(
            loans = (l as? UiState.Success)?.data.orEmpty(),
            repayments = (rep as? UiState.Success)?.data.orEmpty()
        )
    }

    val reportSummary: StateFlow<ShopReportSummary> =
        combine(coreCollectionsFlow, loanCollectionsFlow) { core, loanData ->
            val phones = core.phones
            val sales = core.sales
            val repairs = core.repairs
            val expenses = core.expenses
            val walletEntries = core.walletEntries
            val loans = loanData.loans
            val repayments = loanData.repayments

            val inStockPhones = phones.filter { it.stockStatus == StockStatus.IN_STOCK.label }
            val salesRevenue = sales.sumOf { it.priceAfn }
            val paidSalesRevenue = sales.filter { it.paymentReceived }.sumOf { it.priceAfn }
            val pendingSalesRevenue = (salesRevenue - paidSalesRevenue).coerceAtLeast(0.0)
            val salesProfit = sales.sumOf { it.profitAfn }

            val repairCollected = repairs.sumOf { it.amountPaidAfn }
            val repairExpected = repairs.sumOf { maxOf(it.actualChargeAfn, it.estimatedChargeAfn) }
            val repairDue = (repairExpected - repairCollected).coerceAtLeast(0.0)
            val activeRepairs = repairs.count {
                it.status != RepairStatus.DELIVERED.label && it.status != RepairStatus.CANCELLED.label
            }

            // Per-account expenses (legacy records without accountSource default to Cash Box)
            val expensesFromCashBox = expenses
                .filter { ExpenseAccount.fromRaw(it.accountSource) == ExpenseAccount.CASH_BOX }
                .sumOf { it.amountAfn }
            val expensesFromShop = expenses
                .filter { ExpenseAccount.fromRaw(it.accountSource) == ExpenseAccount.MOBILE_SHOP }
                .sumOf { it.amountAfn }
            val expensesFromRepair = expenses
                .filter { ExpenseAccount.fromRaw(it.accountSource) == ExpenseAccount.MOBILE_REPAIRING }
                .sumOf { it.amountAfn }
            val expensesTotal = expenses.sumOf { it.amountAfn }

            // Wallet / Main Cash Box inflows & outflows
            val walletDeposits = walletEntries
                .filter { WalletEntryType.fromRaw(it.type) == WalletEntryType.DEPOSIT }
                .sumOf { it.amountAfn }
            val walletWithdrawals = walletEntries
                .filter { WalletEntryType.fromRaw(it.type) == WalletEntryType.WITHDRAWAL }
                .sumOf { it.amountAfn }

            // Stock purchases by funding source
            val phonesFromWallet = phones
                .filter { FundingSource.fromRaw(it.fundingSource) == FundingSource.WALLET }
                .sumOf { it.purchasePriceAfn }
            val phonesFromSales = phones
                .filter { FundingSource.fromRaw(it.fundingSource) == FundingSource.SALES_MONEY }
                .sumOf { it.purchasePriceAfn }
            val phonesFromRepair = phones
                .filter { FundingSource.fromRaw(it.fundingSource) == FundingSource.REPAIR_MONEY }
                .sumOf { it.purchasePriceAfn }

            // Loan & repayment cashflow impact per exact account
            // Given loan = cash OUT (-); Taken loan = cash IN (+)
            // Repayment of Given loan = cash IN (+); Repayment of Taken loan = cash OUT (-)
            fun loanCashImpact(account: ExpenseAccount): Double {
                val principalImpact = loans
                    .filter { ExpenseAccount.fromRaw(it.accountSource) == account }
                    .sumOf { loan ->
                        if (LoanDirection.fromRaw(loan.direction) == LoanDirection.TAKEN) {
                            loan.amountAfn
                        } else {
                            -loan.amountAfn
                        }
                    }
                val repaymentImpact = repayments
                    .filter { ExpenseAccount.fromRaw(it.accountSource) == account }
                    .sumOf { rep ->
                        if (LoanDirection.fromRaw(rep.direction) == LoanDirection.GIVEN) {
                            rep.amountAfn
                        } else {
                            -rep.amountAfn
                        }
                    }
                return principalImpact + repaymentImpact
            }

            val loanNetCashBox = loanCashImpact(ExpenseAccount.CASH_BOX)
            val loanNetShop = loanCashImpact(ExpenseAccount.MOBILE_SHOP)
            val loanNetRepair = loanCashImpact(ExpenseAccount.MOBILE_REPAIRING)

            val totalLoanReceivable = loans
                .filter { LoanDirection.fromRaw(it.direction) == LoanDirection.GIVEN }
                .sumOf { it.remainingAfn }
            val totalLoanPayable = loans
                .filter { LoanDirection.fromRaw(it.direction) == LoanDirection.TAKEN }
                .sumOf { it.remainingAfn }
            val netLoanPosition = totalLoanReceivable - totalLoanPayable
            val openLoansCount = loans.count { LoanStatus.fromRaw(it.status) != LoanStatus.SETTLED }

            // Exact separated account cash balances (no double-subtraction!)
            val cashBoxBalance = walletDeposits - walletWithdrawals - phonesFromWallet - expensesFromCashBox + loanNetCashBox
            val mobileShopBalance = paidSalesRevenue - phonesFromSales - expensesFromShop + loanNetShop
            val repairLabBalance = repairCollected - phonesFromRepair - expensesFromRepair + loanNetRepair

            val totalAllRevenue = salesRevenue + repairCollected
            val allLiquidCash = cashBoxBalance + mobileShopBalance + repairLabBalance
            val inventoryCost = inStockPhones.sumOf { it.purchasePriceAfn }
            val netProfit = salesProfit + repairCollected - expensesTotal
            val trueBusinessValue = allLiquidCash + inventoryCost + totalLoanReceivable - totalLoanPayable

            ShopReportSummary(
                totalPhones = phones.size,
                inStockCount = inStockPhones.size,
                inventoryCostAfn = inventoryCost,
                inventoryAskingAfn = inStockPhones.sumOf { it.askingPriceAfn },
                totalSalesCount = sales.size,
                totalSalesRevenueAfn = salesRevenue,
                paidSalesRevenueAfn = paidSalesRevenue,
                pendingSalesRevenueAfn = pendingSalesRevenue,
                totalSalesProfitAfn = salesProfit,
                totalRepairsCount = repairs.size,
                activeRepairsCount = activeRepairs,
                repairCollectedAfn = repairCollected,
                repairExpectedTotalAfn = repairExpected,
                repairDueAfn = repairDue,
                totalExpensesAfn = expensesTotal,
                expensesFromCashBoxAfn = expensesFromCashBox,
                expensesFromShopAfn = expensesFromShop,
                expensesFromRepairAfn = expensesFromRepair,
                walletDepositsAfn = walletDeposits,
                walletWithdrawalsAfn = walletWithdrawals,
                phonesBoughtFromWalletAfn = phonesFromWallet,
                phonesBoughtFromSalesAfn = phonesFromSales,
                phonesBoughtFromRepairAfn = phonesFromRepair,
                loanCashNetCashBoxAfn = loanNetCashBox,
                loanCashNetShopAfn = loanNetShop,
                loanCashNetRepairAfn = loanNetRepair,
                totalLoanReceivableAfn = totalLoanReceivable,
                totalLoanPayableAfn = totalLoanPayable,
                netLoanPositionAfn = netLoanPosition,
                openLoansCount = openLoansCount,
                walletBalanceAfn = cashBoxBalance,
                availableSalesMoneyAfn = mobileShopBalance,
                availableRepairMoneyAfn = repairLabBalance,
                totalAllRevenueAfn = totalAllRevenue,
                allLiquidCashAfn = allLiquidCash,
                totalBusinessValueAfn = trueBusinessValue,
                netProfitAfn = netProfit,
                stockByStatus = phones.groupingBy { it.stockStatus }.eachCount(),
                repairsByStatus = repairs.groupingBy { it.status }.eachCount(),
                salesByPaymentMethod = sales.groupBy { it.paymentMethod }
                    .mapValues { (_, list) -> list.sumOf { it.priceAfn } },
                expensesByCategory = expenses.groupBy { it.category }
                    .mapValues { (_, list) -> list.sumOf { it.amountAfn } },
                expensesByAccount = mapOf(
                    ExpenseAccount.CASH_BOX.label to expensesFromCashBox,
                    ExpenseAccount.MOBILE_SHOP.label to expensesFromShop,
                    ExpenseAccount.MOBILE_REPAIRING.label to expensesFromRepair
                ),
                phonesByFundingSource = phones.groupBy { FundingSource.fromRaw(it.fundingSource).label }
                    .mapValues { (_, list) -> list.sumOf { it.purchasePriceAfn } }
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = ShopReportSummary()
        )

    val ledgerItems: StateFlow<List<LedgerItem>> =
        combine(coreCollectionsFlow, loanCollectionsFlow) { core, loanData ->
            buildList {
                core.sales.filter { it.paymentReceived && it.priceAfn > 0 }.forEach { s ->
                    add(
                        LedgerItem(
                            id = "sale_${s.id}",
                            date = s.saleDate,
                            title = s.phoneSummary,
                            subtitle = "Sale • ${s.paymentMethod}",
                            account = ExpenseAccount.MOBILE_SHOP.label,
                            typeLabel = "Sale Income",
                            amountAfn = s.priceAfn,
                            sortTimeMs = s.updatedAt?.toDate()?.time ?: s.createdAt?.toDate()?.time ?: 0L,
                            targetRoute = "sale/${s.id}?phoneId="
                        )
                    )
                }
                core.repairs.filter { it.amountPaidAfn > 0 }.forEach { r ->
                    add(
                        LedgerItem(
                            id = "rep_${r.id}",
                            date = r.updatedAt?.toDate()?.let {
                                java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(it)
                            } ?: "",
                            title = "${r.model} — ${r.customer}",
                            subtitle = "Repair • ${r.paymentStatus}",
                            account = ExpenseAccount.MOBILE_REPAIRING.label,
                            typeLabel = "Repair Income",
                            amountAfn = r.amountPaidAfn,
                            sortTimeMs = r.updatedAt?.toDate()?.time ?: r.createdAt?.toDate()?.time ?: 0L,
                            targetRoute = "repair/${r.id}"
                        )
                    )
                }
                core.expenses.filter { it.amountAfn > 0 }.forEach { e ->
                    add(
                        LedgerItem(
                            id = "exp_${e.id}",
                            date = e.expenseDate,
                            title = e.note?.ifBlank { e.category } ?: e.category,
                            subtitle = "Expense • ${e.category}",
                            account = ExpenseAccount.fromRaw(e.accountSource).label,
                            typeLabel = "Expense",
                            amountAfn = -e.amountAfn,
                            sortTimeMs = e.updatedAt?.toDate()?.time ?: e.createdAt?.toDate()?.time ?: 0L,
                            targetRoute = "expense/${e.id}"
                        )
                    )
                }
                core.phones.filter { it.purchasePriceAfn > 0 }.forEach { p ->
                    val fund = FundingSource.fromRaw(p.fundingSource)
                    val acc = when (fund) {
                        FundingSource.WALLET -> ExpenseAccount.CASH_BOX.label
                        FundingSource.SALES_MONEY -> ExpenseAccount.MOBILE_SHOP.label
                        FundingSource.REPAIR_MONEY -> ExpenseAccount.MOBILE_REPAIRING.label
                        FundingSource.EXTERNAL -> FundingSource.EXTERNAL.label
                    }
                    add(
                        LedgerItem(
                            id = "buy_${p.id}",
                            date = p.createdAt?.toDate()?.let {
                                java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(it)
                            } ?: "",
                            title = "${p.brand} ${p.model}",
                            subtitle = "Stock Purchase • IMEI ${p.imei.takeLast(6)}",
                            account = acc,
                            typeLabel = "Stock Buy",
                            amountAfn = -p.purchasePriceAfn,
                            sortTimeMs = p.createdAt?.toDate()?.time ?: 0L,
                            targetRoute = "phone/${p.id}"
                        )
                    )
                }
                core.walletEntries.filter { it.amountAfn > 0 }.forEach { w ->
                    val isDep = WalletEntryType.fromRaw(w.type) == WalletEntryType.DEPOSIT
                    add(
                        LedgerItem(
                            id = "wal_${w.id}",
                            date = w.entryDate,
                            title = w.note?.ifBlank { w.type } ?: w.type,
                            subtitle = "Cash Box • ${w.type}",
                            account = ExpenseAccount.CASH_BOX.label,
                            typeLabel = if (isDep) "Deposit" else "Withdrawal",
                            amountAfn = if (isDep) w.amountAfn else -w.amountAfn,
                            sortTimeMs = w.updatedAt?.toDate()?.time ?: w.createdAt?.toDate()?.time ?: 0L,
                            targetRoute = "wallet"
                        )
                    )
                }
                loanData.loans.filter { it.amountAfn > 0 }.forEach { l ->
                    val isTaken = LoanDirection.fromRaw(l.direction) == LoanDirection.TAKEN
                    add(
                        LedgerItem(
                            id = "loan_${l.id}",
                            date = l.loanDate,
                            title = l.personName,
                            subtitle = if (isTaken) "Udhaar Taken • ${l.status}" else "Udhaar Given • ${l.status}",
                            account = ExpenseAccount.fromRaw(l.accountSource).label,
                            typeLabel = if (isTaken) "Loan Taken" else "Loan Given",
                            amountAfn = if (isTaken) l.amountAfn else -l.amountAfn,
                            sortTimeMs = l.createdAt?.toDate()?.time ?: 0L,
                            targetRoute = "loan/${l.id}"
                        )
                    )
                }
                loanData.repayments.filter { it.amountAfn > 0 }.forEach { rep ->
                    val isGiven = LoanDirection.fromRaw(rep.direction) == LoanDirection.GIVEN
                    add(
                        LedgerItem(
                            id = "lrep_${rep.id}",
                            date = rep.repaymentDate,
                            title = rep.personName,
                            subtitle = if (isGiven) "Udhaar Returned In" else "Udhaar Repaid Out",
                            account = ExpenseAccount.fromRaw(rep.accountSource).label,
                            typeLabel = if (isGiven) "Loan Returned" else "Loan Repaid",
                            amountAfn = if (isGiven) rep.amountAfn else -rep.amountAfn,
                            sortTimeMs = rep.updatedAt?.toDate()?.time ?: rep.createdAt?.toDate()?.time ?: 0L,
                            targetRoute = "loan/${rep.loanId}"
                        )
                    )
                }
            }.sortedByDescending { it.sortTimeMs }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    private val _apiResult = MutableStateFlow(ApiConnectorResult())
    val apiResult: StateFlow<ApiConnectorResult> = _apiResult.asStateFlow()

    private val _scannedCode = MutableStateFlow<String?>(null)
    val scannedCode: StateFlow<String?> = _scannedCode.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isMutating = MutableStateFlow(false)
    val isMutating: StateFlow<Boolean> = _isMutating.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(currentUserId, initialName, initialEmail)
        }
    }

    fun setScannedCode(code: String?) {
        _scannedCode.value = code
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun updateUserProfile(
        name: String,
        email: String,
        partner: String,
        shopAccess: Boolean
    ) {
        viewModelScope.launch {
            _isMutating.value = true
            val res = repository.updateUserProfile(currentUserId, name, email, partner, shopAccess)
            _isMutating.value = false
            _statusMessage.value = res.fold(
                onSuccess = { "Account & shop access updated" },
                onFailure = { it.localizedMessage ?: "Failed to update account" }
            )
        }
    }

    fun savePhone(phone: Phone, onSaved: (String) -> Unit) {
        viewModelScope.launch {
            _isMutating.value = true
            val res = repository.upsertPhone(currentUserId, phone)
            _isMutating.value = false
            res.fold(
                onSuccess = { id ->
                    _statusMessage.value = "Device saved to inventory"
                    onSaved(id)
                },
                onFailure = {
                    _statusMessage.value = it.localizedMessage ?: "Could not save phone"
                }
            )
        }
    }

    fun deletePhone(phoneId: String, onDeleted: () -> Unit) {
        viewModelScope.launch {
            _isMutating.value = true
            val res = repository.deletePhone(currentUserId, phoneId)
            _isMutating.value = false
            res.fold(
                onSuccess = {
                    _statusMessage.value = "Device removed from stock"
                    onDeleted()
                },
                onFailure = {
                    _statusMessage.value = it.localizedMessage ?: "Could not delete phone"
                }
            )
        }
    }

    fun saveSale(sale: Sale, markPhoneSold: Boolean, onSaved: (String) -> Unit) {
        viewModelScope.launch {
            _isMutating.value = true
            val res = repository.upsertSale(currentUserId, sale, markPhoneSold)
            _isMutating.value = false
            res.fold(
                onSuccess = { id ->
                    _statusMessage.value = "Sale posted to Mobile Shop account"
                    onSaved(id)
                },
                onFailure = {
                    _statusMessage.value = it.localizedMessage ?: "Could not record sale"
                }
            )
        }
    }

    fun deleteSale(saleId: String, onDeleted: () -> Unit) {
        viewModelScope.launch {
            _isMutating.value = true
            val res = repository.deleteSale(currentUserId, saleId)
            _isMutating.value = false
            res.fold(
                onSuccess = {
                    _statusMessage.value = "Sale record deleted"
                    onDeleted()
                },
                onFailure = {
                    _statusMessage.value = it.localizedMessage ?: "Could not delete sale"
                }
            )
        }
    }

    fun saveRepair(repair: RepairJob, onSaved: (String) -> Unit) {
        viewModelScope.launch {
            _isMutating.value = true
            val res = repository.upsertRepair(currentUserId, repair)
            _isMutating.value = false
            res.fold(
                onSuccess = { id ->
                    _statusMessage.value = "Repair ticket synced to Repair Lab"
                    onSaved(id)
                },
                onFailure = {
                    _statusMessage.value = it.localizedMessage ?: "Could not save repair job"
                }
            )
        }
    }

    fun deleteRepair(repairId: String, onDeleted: () -> Unit) {
        viewModelScope.launch {
            _isMutating.value = true
            val res = repository.deleteRepair(currentUserId, repairId)
            _isMutating.value = false
            res.fold(
                onSuccess = {
                    _statusMessage.value = "Repair ticket deleted"
                    onDeleted()
                },
                onFailure = {
                    _statusMessage.value = it.localizedMessage ?: "Could not delete repair job"
                }
            )
        }
    }

    fun saveExpense(expense: Expense, onSaved: (String) -> Unit) {
        viewModelScope.launch {
            _isMutating.value = true
            val res = repository.upsertExpense(currentUserId, expense)
            _isMutating.value = false
            res.fold(
                onSuccess = { id ->
                    _statusMessage.value = "Expense deducted from ${ExpenseAccount.fromRaw(expense.accountSource).label}"
                    onSaved(id)
                },
                onFailure = {
                    _statusMessage.value = it.localizedMessage ?: "Could not save expense"
                }
            )
        }
    }

    fun deleteExpense(expenseId: String, onDeleted: () -> Unit) {
        viewModelScope.launch {
            _isMutating.value = true
            val res = repository.deleteExpense(currentUserId, expenseId)
            _isMutating.value = false
            res.fold(
                onSuccess = {
                    _statusMessage.value = "Expense deleted & balance restored"
                    onDeleted()
                },
                onFailure = {
                    _statusMessage.value = it.localizedMessage ?: "Could not delete expense"
                }
            )
        }
    }

    fun saveWalletEntry(entry: WalletEntry, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            _isMutating.value = true
            val res = repository.upsertWalletEntry(currentUserId, entry)
            _isMutating.value = false
            res.fold(
                onSuccess = {
                    _statusMessage.value = if (entry.type == WalletEntryType.DEPOSIT.label) {
                        "Cash deposited to Main Cash Box"
                    } else {
                        "Cash withdrawn from Main Cash Box"
                    }
                    onSaved()
                },
                onFailure = {
                    _statusMessage.value = it.localizedMessage ?: "Could not save cash box entry"
                }
            )
        }
    }

    fun deleteWalletEntry(entryId: String, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            _isMutating.value = true
            val res = repository.deleteWalletEntry(currentUserId, entryId)
            _isMutating.value = false
            res.fold(
                onSuccess = {
                    _statusMessage.value = "Cash Box entry removed"
                    onDeleted()
                },
                onFailure = {
                    _statusMessage.value = it.localizedMessage ?: "Could not delete wallet entry"
                }
            )
        }
    }

    fun saveLoan(loan: LoanRecord, onSaved: (String) -> Unit) {
        viewModelScope.launch {
            _isMutating.value = true
            val res = repository.upsertLoan(currentUserId, loan)
            _isMutating.value = false
            res.fold(
                onSuccess = { id ->
                    val label = if (LoanDirection.fromRaw(loan.direction) == LoanDirection.GIVEN) {
                        "Udhaar given recorded"
                    } else {
                        "Udhaar taken recorded"
                    }
                    _statusMessage.value = label
                    onSaved(id)
                },
                onFailure = {
                    _statusMessage.value = it.localizedMessage ?: "Could not save loan record"
                }
            )
        }
    }

    fun deleteLoan(loanId: String, onDeleted: () -> Unit) {
        viewModelScope.launch {
            _isMutating.value = true
            val res = repository.deleteLoan(currentUserId, loanId)
            _isMutating.value = false
            res.fold(
                onSuccess = {
                    _statusMessage.value = "Loan & linked repayments deleted"
                    onDeleted()
                },
                onFailure = {
                    _statusMessage.value = it.localizedMessage ?: "Could not delete loan"
                }
            )
        }
    }

    fun recordLoanRepayment(
        loan: LoanRecord,
        amountAfn: Double,
        accountSource: String,
        repaymentDate: String,
        note: String?,
        onSaved: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isMutating.value = true
            val res = repository.recordLoanRepayment(
                userId = currentUserId,
                loan = loan,
                amountAfn = amountAfn,
                accountSource = accountSource,
                repaymentDate = repaymentDate,
                note = note
            )
            _isMutating.value = false
            res.fold(
                onSuccess = {
                    _statusMessage.value = "Payment recorded to ${ExpenseAccount.fromRaw(accountSource).label}"
                    onSaved()
                },
                onFailure = {
                    _statusMessage.value = it.localizedMessage ?: "Could not record repayment"
                }
            )
        }
    }

    fun deleteLoanRepayment(loan: LoanRecord, repayment: LoanRepayment, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            _isMutating.value = true
            val res = repository.deleteLoanRepayment(currentUserId, loan, repayment)
            _isMutating.value = false
            res.fold(
                onSuccess = {
                    _statusMessage.value = "Repayment reversed & balance updated"
                    onDeleted()
                },
                onFailure = {
                    _statusMessage.value = it.localizedMessage ?: "Could not delete repayment"
                }
            )
        }
    }

    fun runApiConnectorCall(url: String, method: String, jsonBody: String) {
        viewModelScope.launch {
            _apiResult.value = _apiResult.value.copy(isLoading = true, errorMessage = null)
            _apiResult.value = apiConnector.executeCall(url, method, jsonBody)
        }
    }

    private fun <T> Flow<T>.toUiState(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    private data class CoreShopSnapshot(
        val phones: List<Phone>,
        val sales: List<Sale>,
        val repairs: List<RepairJob>,
        val expenses: List<Expense>,
        val walletEntries: List<WalletEntry>
    )

    private data class LoanSnapshot(
        val loans: List<LoanRecord>,
        val repayments: List<LoanRepayment>
    )

    private companion object {
        const val TAG = "ShopVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}

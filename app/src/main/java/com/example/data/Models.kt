package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class ShopUser(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val shopAccess: Boolean = true,
    val partner: String = "Katawazai GSM",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Phone(
    @DocumentId val id: String = "",
    val userId: String = "",
    val partner: String = "Katawazai GSM",
    val imei: String = "",
    val model: String = "",
    val brand: String = PhoneBrand.SAMSUNG.label,
    val condition: String = PhoneCondition.NEW.label,
    val stockStatus: String = StockStatus.IN_STOCK.label,
    val purchasePriceAfn: Double = 0.0,
    val askingPriceAfn: Double = 0.0,
    val fundingSource: String = FundingSource.WALLET.label,
    val frontPhoto: String? = null,
    val backPhoto: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Sale(
    @DocumentId val id: String = "",
    val userId: String = "",
    val partner: String = "Katawazai GSM",
    val saleDate: String = "",
    val priceAfn: Double = 0.0,
    val purchaseCostAfn: Double = 0.0,
    val profitAfn: Double = 0.0,
    val paymentReceived: Boolean = true,
    val paymentMethod: String = PaymentMethod.CASH.label,
    val phoneId: String = "manual",
    val phoneSummary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RepairJob(
    @DocumentId val id: String = "",
    val userId: String = "",
    val partner: String = "Katawazai GSM",
    val customer: String = "",
    val phoneNumber: String = "",
    val model: String = "",
    val problem: String = "",
    val status: String = RepairStatus.RECEIVED.label,
    val paymentStatus: String = RepairPaymentStatus.UNPAID.label,
    val estimatedChargeAfn: Double = 0.0,
    val actualChargeAfn: Double = 0.0,
    val amountPaidAfn: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Expense(
    @DocumentId val id: String = "",
    val userId: String = "",
    val partner: String = "Katawazai GSM",
    val expenseDate: String = "",
    val amountAfn: Double = 0.0,
    val category: String = ExpenseCategory.OTHER.label,
    val accountSource: String = ExpenseAccount.CASH_BOX.label,
    val note: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WalletEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val partner: String = "Katawazai GSM",
    val entryDate: String = "",
    val type: String = WalletEntryType.DEPOSIT.label,
    val amountAfn: Double = 0.0,
    val note: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LoanRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val partner: String = "Katawazai GSM",
    val personName: String = "",
    val phoneNumber: String? = null,
    val direction: String = LoanDirection.GIVEN.label,
    val accountSource: String = ExpenseAccount.CASH_BOX.label,
    val amountAfn: Double = 0.0,
    val paidAmountAfn: Double = 0.0,
    val loanDate: String = "",
    val dueDate: String? = null,
    val status: String = LoanStatus.OPEN.label,
    val note: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val remainingAfn: Double
        get() = (amountAfn - paidAmountAfn).coerceAtLeast(0.0)
}

@Keep
@IgnoreExtraProperties
data class LoanRepayment(
    @DocumentId val id: String = "",
    val userId: String = "",
    val partner: String = "Katawazai GSM",
    val loanId: String = "",
    val personName: String = "",
    val direction: String = LoanDirection.GIVEN.label,
    val accountSource: String = ExpenseAccount.CASH_BOX.label,
    val amountAfn: Double = 0.0,
    val repaymentDate: String = "",
    val note: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class LedgerItem(
    val id: String,
    val date: String,
    val title: String,
    val subtitle: String,
    val account: String,
    val typeLabel: String,
    val amountAfn: Double,
    val sortTimeMs: Long,
    val targetRoute: String? = null
)

data class ShopReportSummary(
    val totalPhones: Int = 0,
    val inStockCount: Int = 0,
    val inventoryCostAfn: Double = 0.0,
    val inventoryAskingAfn: Double = 0.0,
    val totalSalesCount: Int = 0,
    val totalSalesRevenueAfn: Double = 0.0,
    val paidSalesRevenueAfn: Double = 0.0,
    val pendingSalesRevenueAfn: Double = 0.0,
    val totalSalesProfitAfn: Double = 0.0,
    val totalRepairsCount: Int = 0,
    val activeRepairsCount: Int = 0,
    val repairCollectedAfn: Double = 0.0,
    val repairExpectedTotalAfn: Double = 0.0,
    val repairDueAfn: Double = 0.0,
    val totalExpensesAfn: Double = 0.0,
    val expensesFromCashBoxAfn: Double = 0.0,
    val expensesFromShopAfn: Double = 0.0,
    val expensesFromRepairAfn: Double = 0.0,
    val walletDepositsAfn: Double = 0.0,
    val walletWithdrawalsAfn: Double = 0.0,
    val phonesBoughtFromWalletAfn: Double = 0.0,
    val phonesBoughtFromSalesAfn: Double = 0.0,
    val phonesBoughtFromRepairAfn: Double = 0.0,
    val loanCashNetCashBoxAfn: Double = 0.0,
    val loanCashNetShopAfn: Double = 0.0,
    val loanCashNetRepairAfn: Double = 0.0,
    val totalLoanReceivableAfn: Double = 0.0,
    val totalLoanPayableAfn: Double = 0.0,
    val netLoanPositionAfn: Double = 0.0,
    val openLoansCount: Int = 0,
    val walletBalanceAfn: Double = 0.0,
    val availableSalesMoneyAfn: Double = 0.0,
    val availableRepairMoneyAfn: Double = 0.0,
    val totalAllRevenueAfn: Double = 0.0,
    val allLiquidCashAfn: Double = 0.0,
    val totalBusinessValueAfn: Double = 0.0,
    val netProfitAfn: Double = 0.0,
    val stockByStatus: Map<String, Int> = emptyMap(),
    val repairsByStatus: Map<String, Int> = emptyMap(),
    val salesByPaymentMethod: Map<String, Double> = emptyMap(),
    val expensesByCategory: Map<String, Double> = emptyMap(),
    val expensesByAccount: Map<String, Double> = emptyMap(),
    val phonesByFundingSource: Map<String, Double> = emptyMap()
)

data class ApiConnectorResult(
    val isLoading: Boolean = false,
    val url: String = "",
    val statusCode: Int? = null,
    val latencyMs: Long? = null,
    val responseBody: String = "",
    val errorMessage: String? = null
)

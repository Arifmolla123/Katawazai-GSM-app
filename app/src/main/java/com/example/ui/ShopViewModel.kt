package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ApiConnectorClient
import com.example.data.ApiConnectorResult
import com.example.data.Expense
import com.example.data.Phone
import com.example.data.RepairJob
import com.example.data.RepairStatus
import com.example.data.Sale
import com.example.data.ShopReportSummary
import com.example.data.ShopRepository
import com.example.data.ShopUser
import com.example.data.StockStatus
import com.example.data.UiState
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

    val reportSummary: StateFlow<ShopReportSummary> =
        combine(phonesState, salesState, repairsState, expensesState) { pState, sState, rState, eState ->
            val phones = (pState as? UiState.Success)?.data.orEmpty()
            val sales = (sState as? UiState.Success)?.data.orEmpty()
            val repairs = (rState as? UiState.Success)?.data.orEmpty()
            val expenses = (eState as? UiState.Success)?.data.orEmpty()

            val inStockPhones = phones.filter { it.stockStatus == StockStatus.IN_STOCK.label }
            val salesRevenue = sales.sumOf { it.priceAfn }
            val salesProfit = sales.sumOf { it.profitAfn }
            val repairCollected = repairs.sumOf { it.amountPaidAfn }
            val repairExpected = repairs.sumOf { maxOf(it.actualChargeAfn, it.estimatedChargeAfn) }
            val expensesTotal = expenses.sumOf { it.amountAfn }
            val activeRepairs = repairs.count {
                it.status != RepairStatus.DELIVERED.label && it.status != RepairStatus.CANCELLED.label
            }

            ShopReportSummary(
                totalPhones = phones.size,
                inStockCount = inStockPhones.size,
                inventoryCostAfn = inStockPhones.sumOf { it.purchasePriceAfn },
                inventoryAskingAfn = inStockPhones.sumOf { it.askingPriceAfn },
                totalSalesCount = sales.size,
                totalSalesRevenueAfn = salesRevenue,
                totalSalesProfitAfn = salesProfit,
                totalRepairsCount = repairs.size,
                activeRepairsCount = activeRepairs,
                repairCollectedAfn = repairCollected,
                repairExpectedTotalAfn = repairExpected,
                totalExpensesAfn = expensesTotal,
                netProfitAfn = salesProfit + repairCollected - expensesTotal,
                stockByStatus = phones.groupingBy { it.stockStatus }.eachCount(),
                repairsByStatus = repairs.groupingBy { it.status }.eachCount(),
                salesByPaymentMethod = sales.groupBy { it.paymentMethod }
                    .mapValues { (_, list) -> list.sumOf { it.priceAfn } },
                expensesByCategory = expenses.groupBy { it.category }
                    .mapValues { (_, list) -> list.sumOf { it.amountAfn } }
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = ShopReportSummary()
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
                    _statusMessage.value = "Phone saved to inventory"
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
                    _statusMessage.value = "Phone removed"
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
                    _statusMessage.value = "Sale recorded"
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
                    _statusMessage.value = "Sale deleted"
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
                    _statusMessage.value = "Repair job saved"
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
                    _statusMessage.value = "Repair job deleted"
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
                    _statusMessage.value = "Expense saved"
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
                    _statusMessage.value = "Expense deleted"
                    onDeleted()
                },
                onFailure = {
                    _statusMessage.value = it.localizedMessage ?: "Could not delete expense"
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

    private companion object {
        const val TAG = "ShopVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}

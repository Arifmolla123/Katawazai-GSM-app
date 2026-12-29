package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ShopRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun userDoc(uid: String) = db.collection("users").document(uid)
    private fun phonesCol(uid: String) = userDoc(uid).collection("phones")
    private fun salesCol(uid: String) = userDoc(uid).collection("sales")
    private fun repairsCol(uid: String) = userDoc(uid).collection("repairs")
    private fun expensesCol(uid: String) = userDoc(uid).collection("expenses")
    private fun walletEntriesCol(uid: String) = userDoc(uid).collection("wallet_entries")
    private fun loansCol(uid: String) = userDoc(uid).collection("loans")
    private fun loanRepaymentsCol(uid: String) = userDoc(uid).collection("loan_repayments")

    fun observeUserProfile(userId: String): Flow<ShopUser?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid"
        emitAll(
            userDoc(uid).snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(ShopUser::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> logFlowError(error, OperationType.GET, path, uid); throw error }
        )
    }

    suspend fun ensureUserProfile(userId: String, name: String, email: String): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val snapshot = userDoc(uid).get().await()
            if (!snapshot.exists()) {
                val safeName = name.trim().ifBlank { "Shop Partner" }.take(80)
                val safeEmail = email.trim().ifBlank { "partner@katawazaigsm.app" }.take(120)
                val payload = mapOf(
                    "userId" to uid,
                    "name" to safeName,
                    "email" to safeEmail,
                    "shopAccess" to true,
                    "partner" to "Katawazai GSM",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userDoc(uid).set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(
        userId: String,
        name: String,
        email: String,
        partner: String,
        shopAccess: Boolean
    ): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val safeName = name.trim().take(80)
            val safeEmail = email.trim().take(120)
            val safePartner = partner.trim().take(80)
            require(safeName.isNotEmpty()) { "Name must not be empty" }
            require(safeEmail.length >= 3) { "Email must be at least 3 characters" }
            require(safePartner.isNotEmpty()) { "Partner must not be empty" }
            userDoc(uid).update(
                mapOf(
                    "name" to safeName,
                    "email" to safeEmail,
                    "partner" to safePartner,
                    "shopAccess" to shopAccess,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observePhones(userId: String): Flow<List<Phone>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid/phones"
        emitAll(
            phonesCol(uid).snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Phone::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: it.createdAt }
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid); throw error }
        )
    }

    suspend fun upsertPhone(userId: String, phone: Phone): Result<String> {
        var docPath = "users/$userId/phones"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val imei = phone.imei.trim()
            val model = phone.model.trim()
            val partner = phone.partner.trim().ifBlank { "Katawazai GSM" }.take(80)
            require(imei.length in 5..30) { "IMEI must be between 5 and 30 characters" }
            require(model.length in 1..80) { "Model must be between 1 and 80 characters" }
            require(phone.purchasePriceAfn >= 0.0) { "Purchase price cannot be negative" }
            require(phone.askingPriceAfn >= 0.0) { "Asking price cannot be negative" }
            val brand = PhoneBrand.fromRaw(phone.brand).label
            val condition = PhoneCondition.fromRaw(phone.condition).label
            val stockStatus = StockStatus.fromRaw(phone.stockStatus).label
            val fundingSource = FundingSource.fromRaw(phone.fundingSource).label
            val front = phone.frontPhoto?.takeIf { it.isNotBlank() && it.length <= 250000 }
            val back = phone.backPhoto?.takeIf { it.isNotBlank() && it.length <= 250000 }

            if (phone.id.isBlank()) {
                val docRef = phonesCol(uid).document()
                docPath = docRef.path
                val payload = mapOf(
                    "userId" to uid,
                    "partner" to partner,
                    "imei" to imei,
                    "model" to model,
                    "brand" to brand,
                    "condition" to condition,
                    "stockStatus" to stockStatus,
                    "purchasePriceAfn" to phone.purchasePriceAfn,
                    "askingPriceAfn" to phone.askingPriceAfn,
                    "fundingSource" to fundingSource,
                    "frontPhoto" to front,
                    "backPhoto" to back,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
                Result.success(docRef.id)
            } else {
                val docRef = phonesCol(uid).document(phone.id)
                docPath = docRef.path
                val updates = mutableMapOf<String, Any>(
                    "partner" to partner,
                    "imei" to imei,
                    "model" to model,
                    "brand" to brand,
                    "condition" to condition,
                    "stockStatus" to stockStatus,
                    "purchasePriceAfn" to phone.purchasePriceAfn,
                    "askingPriceAfn" to phone.askingPriceAfn,
                    "fundingSource" to fundingSource,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                updates["frontPhoto"] = front ?: FieldValue.delete()
                updates["backPhoto"] = back ?: FieldValue.delete()
                docRef.update(updates).await()
                Result.success(phone.id)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (phone.id.isBlank()) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePhone(userId: String, phoneId: String): Result<Unit> {
        val docPath = "users/$userId/phones/$phoneId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(phoneId.isNotBlank())
            phonesCol(uid).document(phoneId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeSales(userId: String): Flow<List<Sale>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/sales"
        emitAll(
            salesCol(uid).snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Sale::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: it.createdAt }
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid); throw error }
        )
    }

    suspend fun upsertSale(userId: String, sale: Sale, markPhoneSold: Boolean): Result<String> {
        var docPath = "users/$userId/sales"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val partner = sale.partner.trim().ifBlank { "Katawazai GSM" }.take(80)
            val saleDate = sale.saleDate.trim().take(40)
            val phoneId = sale.phoneId.trim().ifBlank { "manual" }.take(128)
            val phoneSummary = sale.phoneSummary.trim().take(120)
            require(saleDate.isNotEmpty()) { "Sale date is required" }
            require(phoneSummary.isNotEmpty()) { "Phone summary or model is required" }
            require(sale.priceAfn >= 0.0) { "Sale price cannot be negative" }
            require(sale.purchaseCostAfn >= 0.0) { "Purchase cost cannot be negative" }
            val method = PaymentMethod.fromRaw(sale.paymentMethod).label
            val profit = sale.priceAfn - sale.purchaseCostAfn

            val savedId = if (sale.id.isBlank()) {
                val docRef = salesCol(uid).document()
                docPath = docRef.path
                val payload = mapOf(
                    "userId" to uid,
                    "partner" to partner,
                    "saleDate" to saleDate,
                    "priceAfn" to sale.priceAfn,
                    "purchaseCostAfn" to sale.purchaseCostAfn,
                    "profitAfn" to profit,
                    "paymentReceived" to sale.paymentReceived,
                    "paymentMethod" to method,
                    "phoneId" to phoneId,
                    "phoneSummary" to phoneSummary,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                docRef.id
            } else {
                val docRef = salesCol(uid).document(sale.id)
                docPath = docRef.path
                docRef.update(
                    mapOf(
                        "partner" to partner,
                        "saleDate" to saleDate,
                        "priceAfn" to sale.priceAfn,
                        "purchaseCostAfn" to sale.purchaseCostAfn,
                        "profitAfn" to profit,
                        "paymentReceived" to sale.paymentReceived,
                        "paymentMethod" to method,
                        "phoneId" to phoneId,
                        "phoneSummary" to phoneSummary,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                sale.id
            }

            if (markPhoneSold && phoneId != "manual") {
                phonesCol(uid).document(phoneId).update(
                    mapOf(
                        "stockStatus" to StockStatus.SOLD.label,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(savedId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (sale.id.isBlank()) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSale(userId: String, saleId: String): Result<Unit> {
        val docPath = "users/$userId/sales/$saleId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(saleId.isNotBlank())
            salesCol(uid).document(saleId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeRepairs(userId: String): Flow<List<RepairJob>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/repairs"
        emitAll(
            repairsCol(uid).snapshots()
                .map { snapshot ->
                    snapshot.toObjects(RepairJob::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: it.createdAt }
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid); throw error }
        )
    }

    suspend fun upsertRepair(userId: String, repair: RepairJob): Result<String> {
        var docPath = "users/$userId/repairs"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val partner = repair.partner.trim().ifBlank { "Katawazai GSM" }.take(80)
            val customer = repair.customer.trim().take(80)
            val phoneNumber = repair.phoneNumber.trim().take(30)
            val model = repair.model.trim().take(80)
            val problem = repair.problem.trim().take(500)
            require(customer.isNotEmpty()) { "Customer name is required" }
            require(phoneNumber.length >= 3) { "Phone number must be at least 3 characters" }
            require(model.isNotEmpty()) { "Phone model is required" }
            require(problem.isNotEmpty()) { "Problem description is required" }
            require(repair.estimatedChargeAfn >= 0.0) { "Estimated charge cannot be negative" }
            require(repair.actualChargeAfn >= 0.0) { "Actual charge cannot be negative" }
            require(repair.amountPaidAfn >= 0.0) { "Amount paid cannot be negative" }
            val status = RepairStatus.fromRaw(repair.status).label
            val payStatus = RepairPaymentStatus.fromRaw(repair.paymentStatus).label

            if (repair.id.isBlank()) {
                val docRef = repairsCol(uid).document()
                docPath = docRef.path
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "partner" to partner,
                        "customer" to customer,
                        "phoneNumber" to phoneNumber,
                        "model" to model,
                        "problem" to problem,
                        "status" to status,
                        "paymentStatus" to payStatus,
                        "estimatedChargeAfn" to repair.estimatedChargeAfn,
                        "actualChargeAfn" to repair.actualChargeAfn,
                        "amountPaidAfn" to repair.amountPaidAfn,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                Result.success(docRef.id)
            } else {
                val docRef = repairsCol(uid).document(repair.id)
                docPath = docRef.path
                docRef.update(
                    mapOf(
                        "partner" to partner,
                        "customer" to customer,
                        "phoneNumber" to phoneNumber,
                        "model" to model,
                        "problem" to problem,
                        "status" to status,
                        "paymentStatus" to payStatus,
                        "estimatedChargeAfn" to repair.estimatedChargeAfn,
                        "actualChargeAfn" to repair.actualChargeAfn,
                        "amountPaidAfn" to repair.amountPaidAfn,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                Result.success(repair.id)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (repair.id.isBlank()) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteRepair(userId: String, repairId: String): Result<Unit> {
        val docPath = "users/$userId/repairs/$repairId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(repairId.isNotBlank())
            repairsCol(uid).document(repairId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeExpenses(userId: String): Flow<List<Expense>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/expenses"
        emitAll(
            expensesCol(uid).snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Expense::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: it.createdAt }
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid); throw error }
        )
    }

    suspend fun upsertExpense(userId: String, expense: Expense): Result<String> {
        var docPath = "users/$userId/expenses"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val partner = expense.partner.trim().ifBlank { "Katawazai GSM" }.take(80)
            val date = expense.expenseDate.trim().take(40)
            require(date.isNotEmpty()) { "Expense date is required" }
            require(expense.amountAfn >= 0.0) { "Amount cannot be negative" }
            val category = ExpenseCategory.fromRaw(expense.category).label
            val accountSource = ExpenseAccount.fromRaw(expense.accountSource).label
            val note = expense.note?.trim()?.takeIf { it.isNotEmpty() }?.take(500)

            if (expense.id.isBlank()) {
                val docRef = expensesCol(uid).document()
                docPath = docRef.path
                val payload = mapOf(
                    "userId" to uid,
                    "partner" to partner,
                    "expenseDate" to date,
                    "amountAfn" to expense.amountAfn,
                    "category" to category,
                    "accountSource" to accountSource,
                    "note" to note,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
                Result.success(docRef.id)
            } else {
                val docRef = expensesCol(uid).document(expense.id)
                docPath = docRef.path
                val updates = mutableMapOf<String, Any>(
                    "partner" to partner,
                    "expenseDate" to date,
                    "amountAfn" to expense.amountAfn,
                    "category" to category,
                    "accountSource" to accountSource,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                updates["note"] = note ?: FieldValue.delete()
                docRef.update(updates).await()
                Result.success(expense.id)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (expense.id.isBlank()) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteExpense(userId: String, expenseId: String): Result<Unit> {
        val docPath = "users/$userId/expenses/$expenseId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(expenseId.isNotBlank())
            expensesCol(uid).document(expenseId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeWalletEntries(userId: String): Flow<List<WalletEntry>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid/wallet_entries"
        emitAll(
            walletEntriesCol(uid).snapshots()
                .map { snapshot ->
                    snapshot.toObjects(WalletEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: it.createdAt }
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid); throw error }
        )
    }

    suspend fun upsertWalletEntry(userId: String, entry: WalletEntry): Result<String> {
        var docPath = "users/$userId/wallet_entries"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val partner = entry.partner.trim().ifBlank { "Katawazai GSM" }.take(80)
            val date = entry.entryDate.trim().take(40)
            require(date.isNotEmpty()) { "Date is required" }
            require(entry.amountAfn >= 0.0) { "Amount cannot be negative" }
            val type = WalletEntryType.fromRaw(entry.type).label
            val note = entry.note?.trim()?.takeIf { it.isNotEmpty() }?.take(500)

            if (entry.id.isBlank()) {
                val docRef = walletEntriesCol(uid).document()
                docPath = docRef.path
                val payload = mapOf(
                    "userId" to uid,
                    "partner" to partner,
                    "entryDate" to date,
                    "type" to type,
                    "amountAfn" to entry.amountAfn,
                    "note" to note,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
                Result.success(docRef.id)
            } else {
                val docRef = walletEntriesCol(uid).document(entry.id)
                docPath = docRef.path
                val updates = mutableMapOf<String, Any>(
                    "partner" to partner,
                    "entryDate" to date,
                    "type" to type,
                    "amountAfn" to entry.amountAfn,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                updates["note"] = note ?: FieldValue.delete()
                docRef.update(updates).await()
                Result.success(entry.id)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (entry.id.isBlank()) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteWalletEntry(userId: String, entryId: String): Result<Unit> {
        val docPath = "users/$userId/wallet_entries/$entryId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(entryId.isNotBlank())
            walletEntriesCol(uid).document(entryId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeLoans(userId: String): Flow<List<LoanRecord>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid/loans"
        emitAll(
            loansCol(uid).snapshots()
                .map { snapshot ->
                    snapshot.toObjects(LoanRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: it.createdAt }
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid); throw error }
        )
    }

    fun observeLoanRepayments(userId: String): Flow<List<LoanRepayment>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid/loan_repayments"
        emitAll(
            loanRepaymentsCol(uid).snapshots()
                .map { snapshot ->
                    snapshot.toObjects(LoanRepayment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: it.createdAt }
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid); throw error }
        )
    }

    suspend fun upsertLoan(userId: String, loan: LoanRecord): Result<String> {
        var docPath = "users/$userId/loans"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val partner = loan.partner.trim().ifBlank { "Katawazai GSM" }.take(80)
            val personName = loan.personName.trim().take(80)
            val phoneNumber = loan.phoneNumber?.trim()?.takeIf { it.isNotEmpty() }?.take(30)
            val loanDate = loan.loanDate.trim().take(40)
            val dueDate = loan.dueDate?.trim()?.takeIf { it.isNotEmpty() }?.take(40)
            val note = loan.note?.trim()?.takeIf { it.isNotEmpty() }?.take(500)
            require(personName.isNotEmpty()) { "Person name is required" }
            require(loanDate.isNotEmpty()) { "Loan date is required" }
            require(loan.amountAfn > 0.0) { "Loan amount must be greater than 0" }
            val direction = LoanDirection.fromRaw(loan.direction).label
            val accountSource = ExpenseAccount.fromRaw(loan.accountSource).label
            val paid = loan.paidAmountAfn.coerceAtLeast(0.0)
            val status = computeLoanStatus(loan.amountAfn, paid)

            if (loan.id.isBlank()) {
                val docRef = loansCol(uid).document()
                docPath = docRef.path
                val payload = mapOf(
                    "userId" to uid,
                    "partner" to partner,
                    "personName" to personName,
                    "phoneNumber" to phoneNumber,
                    "direction" to direction,
                    "accountSource" to accountSource,
                    "amountAfn" to loan.amountAfn,
                    "paidAmountAfn" to paid,
                    "loanDate" to loanDate,
                    "dueDate" to dueDate,
                    "status" to status,
                    "note" to note,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
                Result.success(docRef.id)
            } else {
                val docRef = loansCol(uid).document(loan.id)
                docPath = docRef.path
                val updates = mutableMapOf<String, Any>(
                    "partner" to partner,
                    "personName" to personName,
                    "direction" to direction,
                    "accountSource" to accountSource,
                    "amountAfn" to loan.amountAfn,
                    "paidAmountAfn" to paid,
                    "loanDate" to loanDate,
                    "status" to status,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                updates["phoneNumber"] = phoneNumber ?: FieldValue.delete()
                updates["dueDate"] = dueDate ?: FieldValue.delete()
                updates["note"] = note ?: FieldValue.delete()
                docRef.update(updates).await()
                Result.success(loan.id)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (loan.id.isBlank()) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteLoan(userId: String, loanId: String): Result<Unit> {
        val docPath = "users/$userId/loans/$loanId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(loanId.isNotBlank())
            val relatedRepayments = loanRepaymentsCol(uid)
                .whereEqualTo("loanId", loanId)
                .get()
                .await()
            val batch = db.batch()
            relatedRepayments.documents.forEach { batch.delete(it.reference) }
            batch.delete(loansCol(uid).document(loanId))
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordLoanRepayment(
        userId: String,
        loan: LoanRecord,
        amountAfn: Double,
        accountSource: String,
        repaymentDate: String,
        note: String?
    ): Result<String> {
        val docPath = "users/$userId/loan_repayments"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(loan.id.isNotBlank()) { "Loan must be saved first" }
            require(amountAfn > 0.0) { "Repayment amount must be greater than 0" }
            val cleanDate = repaymentDate.trim().take(40)
            require(cleanDate.isNotEmpty()) { "Date is required" }
            val safeAccount = ExpenseAccount.fromRaw(accountSource).label
            val safeDirection = LoanDirection.fromRaw(loan.direction).label
            val safePartner = loan.partner.trim().ifBlank { "Katawazai GSM" }.take(80)
            val safePerson = loan.personName.trim().take(80)
            val cleanNote = note?.trim()?.takeIf { it.isNotEmpty() }?.take(500)

            val repRef = loanRepaymentsCol(uid).document()
            val loanRef = loansCol(uid).document(loan.id)
            val newPaid = loan.paidAmountAfn + amountAfn
            val newStatus = computeLoanStatus(loan.amountAfn, newPaid)

            val batch = db.batch()
            val repPayload = mapOf(
                "userId" to uid,
                "partner" to safePartner,
                "loanId" to loan.id,
                "personName" to safePerson,
                "direction" to safeDirection,
                "accountSource" to safeAccount,
                "amountAfn" to amountAfn,
                "repaymentDate" to cleanDate,
                "note" to cleanNote,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            batch.set(repRef, repPayload)
            batch.update(
                loanRef,
                mapOf(
                    "paidAmountAfn" to newPaid,
                    "status" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(repRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteLoanRepayment(
        userId: String,
        loan: LoanRecord,
        repayment: LoanRepayment
    ): Result<Unit> {
        val docPath = "users/$userId/loan_repayments/${repayment.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(repayment.id.isNotBlank() && loan.id.isNotBlank())
            val newPaid = (loan.paidAmountAfn - repayment.amountAfn).coerceAtLeast(0.0)
            val newStatus = computeLoanStatus(loan.amountAfn, newPaid)
            val batch = db.batch()
            batch.delete(loanRepaymentsCol(uid).document(repayment.id))
            batch.update(
                loansCol(uid).document(loan.id),
                mapOf(
                    "paidAmountAfn" to newPaid,
                    "status" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private fun computeLoanStatus(totalAmount: Double, paidAmount: Double): String = when {
        paidAmount >= totalAmount && totalAmount > 0.0 -> LoanStatus.SETTLED.label
        paidAmount > 0.0 -> LoanStatus.PARTIAL.label
        else -> LoanStatus.OPEN.label
    }

    private fun logFlowError(error: Throwable, op: OperationType, path: String, expectedUid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val ex = firestoreError ?: (error as? Exception)
        if (ex != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(ex, op, path)
        }
    }
}

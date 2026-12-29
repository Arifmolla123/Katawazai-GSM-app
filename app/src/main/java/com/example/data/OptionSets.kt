package com.example.data

enum class PaymentMethod(val label: String) {
    CASH("Cash"),
    BANK_TRANSFER("Bank Transfer"),
    MOBILE_MONEY("Mobile Money"),
    CREDIT_INSTALLMENT("Credit / Installment"),
    CARD("Card");

    companion object {
        fun fromRaw(raw: String?): PaymentMethod =
            entries.firstOrNull { it.label == raw || it.name == raw } ?: CASH
    }
}

enum class RepairStatus(val label: String) {
    RECEIVED("Received"),
    DIAGNOSING("Diagnosing"),
    WAITING_PARTS("Waiting Parts"),
    REPAIRING("Repairing"),
    READY("Ready"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled");

    companion object {
        fun fromRaw(raw: String?): RepairStatus =
            entries.firstOrNull { it.label == raw || it.name == raw } ?: RECEIVED
    }
}

enum class RepairPaymentStatus(val label: String) {
    UNPAID("Unpaid"),
    PARTIAL("Partial"),
    PAID("Paid"),
    REFUNDED("Refunded");

    companion object {
        fun fromRaw(raw: String?): RepairPaymentStatus =
            entries.firstOrNull { it.label == raw || it.name == raw } ?: UNPAID
    }
}

enum class StockStatus(val label: String) {
    IN_STOCK("In Stock"),
    RESERVED("Reserved"),
    SOLD("Sold"),
    IN_REPAIR("In Repair");

    companion object {
        fun fromRaw(raw: String?): StockStatus =
            entries.firstOrNull { it.label == raw || it.name == raw } ?: IN_STOCK
    }
}

enum class ExpenseCategory(val label: String) {
    RENT("Rent"),
    UTILITIES("Utilities"),
    PARTS_TOOLS("Parts & Tools"),
    STAFF_SALARY("Staff Salary"),
    MARKETING("Marketing"),
    TRANSPORT("Transport"),
    OTHER("Other");

    companion object {
        fun fromRaw(raw: String?): ExpenseCategory =
            entries.firstOrNull { it.label == raw || it.name == raw } ?: OTHER
    }
}

enum class PhoneBrand(val label: String) {
    APPLE("Apple"),
    SAMSUNG("Samsung"),
    XIAOMI("Xiaomi"),
    OPPO("Oppo"),
    VIVO("Vivo"),
    REALME("Realme"),
    GOOGLE("Google"),
    ONEPLUS("OnePlus"),
    NOKIA("Nokia"),
    HUAWEI("Huawei"),
    OTHER("Other");

    companion object {
        fun fromRaw(raw: String?): PhoneBrand =
            entries.firstOrNull { it.label == raw || it.name == raw } ?: OTHER
    }
}

enum class PhoneCondition(val label: String) {
    NEW("New"),
    LIKE_NEW("Like New"),
    USED_GOOD("Used - Good"),
    USED_FAIR("Used - Fair"),
    REFURBISHED("Refurbished"),
    FOR_PARTS("For Parts");

    companion object {
        fun fromRaw(raw: String?): PhoneCondition =
            entries.firstOrNull { it.label == raw || it.name == raw } ?: NEW
    }
}

enum class FundingSource(val label: String) {
    WALLET("Wallet"),
    SALES_MONEY("Sales Money"),
    REPAIR_MONEY("Repair Money"),
    EXTERNAL("External / Credit");

    companion object {
        fun fromRaw(raw: String?): FundingSource =
            entries.firstOrNull { it.label == raw || it.name == raw } ?: WALLET
    }
}

enum class WalletEntryType(val label: String) {
    DEPOSIT("Deposit"),
    WITHDRAWAL("Withdrawal");

    companion object {
        fun fromRaw(raw: String?): WalletEntryType =
            entries.firstOrNull { it.label == raw || it.name == raw } ?: DEPOSIT
    }
}

enum class ExpenseAccount(val label: String) {
    CASH_BOX("Cash Box"),
    MOBILE_SHOP("Mobile Shop"),
    MOBILE_REPAIRING("Mobile Repairing");

    companion object {
        fun fromRaw(raw: String?): ExpenseAccount = when (raw) {
            CASH_BOX.label, CASH_BOX.name, FundingSource.WALLET.label -> CASH_BOX
            MOBILE_SHOP.label, MOBILE_SHOP.name, FundingSource.SALES_MONEY.label -> MOBILE_SHOP
            MOBILE_REPAIRING.label, MOBILE_REPAIRING.name, FundingSource.REPAIR_MONEY.label -> MOBILE_REPAIRING
            else -> CASH_BOX
        }
    }
}

enum class LoanDirection(val label: String) {
    GIVEN("Given"),
    TAKEN("Taken");

    companion object {
        fun fromRaw(raw: String?): LoanDirection =
            entries.firstOrNull { it.label == raw || it.name == raw } ?: GIVEN
    }
}

enum class LoanStatus(val label: String) {
    OPEN("Open"),
    PARTIAL("Partial"),
    SETTLED("Settled");

    companion object {
        fun fromRaw(raw: String?): LoanStatus =
            entries.firstOrNull { it.label == raw || it.name == raw } ?: OPEN
    }
}

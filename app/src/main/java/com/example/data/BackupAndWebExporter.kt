package com.example.data

import org.json.JSONArray
import org.json.JSONObject

object BackupAndWebExporter {

    fun buildFullBackupJson(
        user: ShopUser?,
        phones: List<Phone>,
        sales: List<Sale>,
        repairs: List<RepairJob>,
        expenses: List<Expense>,
        walletEntries: List<WalletEntry> = emptyList(),
        loans: List<LoanRecord> = emptyList(),
        loanRepayments: List<LoanRepayment> = emptyList()
    ): String {
        val root = JSONObject()
        root.put("app", "Katawazai GSM")
        root.put("exportedAt", ShopFormatters.todayIso())
        root.put("currency", "AFN")
        if (user != null) {
            root.put(
                "user",
                JSONObject().apply {
                    put("name", user.name)
                    put("email", user.email)
                    put("shopAccess", user.shopAccess)
                    put("partner", user.partner)
                }
            )
        }
        root.put(
            "phones",
            JSONArray().apply {
                phones.forEach { p ->
                    put(
                        JSONObject().apply {
                            put("id", p.id)
                            put("partner", p.partner)
                            put("imei", p.imei)
                            put("brand", p.brand)
                            put("model", p.model)
                            put("condition", p.condition)
                            put("stockStatus", p.stockStatus)
                            put("purchasePriceAfn", p.purchasePriceAfn)
                            put("askingPriceAfn", p.askingPriceAfn)
                            put("fundingSource", p.fundingSource)
                            put("hasFrontPhoto", !p.frontPhoto.isNullOrBlank())
                            put("hasBackPhoto", !p.backPhoto.isNullOrBlank())
                        }
                    )
                }
            }
        )
        root.put(
            "sales",
            JSONArray().apply {
                sales.forEach { s ->
                    put(
                        JSONObject().apply {
                            put("id", s.id)
                            put("partner", s.partner)
                            put("saleDate", s.saleDate)
                            put("priceAfn", s.priceAfn)
                            put("purchaseCostAfn", s.purchaseCostAfn)
                            put("profitAfn", s.profitAfn)
                            put("paymentReceived", s.paymentReceived)
                            put("paymentMethod", s.paymentMethod)
                            put("phoneId", s.phoneId)
                            put("phoneSummary", s.phoneSummary)
                        }
                    )
                }
            }
        )
        root.put(
            "repairs",
            JSONArray().apply {
                repairs.forEach { r ->
                    put(
                        JSONObject().apply {
                            put("id", r.id)
                            put("partner", r.partner)
                            put("customer", r.customer)
                            put("phoneNumber", r.phoneNumber)
                            put("model", r.model)
                            put("problem", r.problem)
                            put("status", r.status)
                            put("paymentStatus", r.paymentStatus)
                            put("estimatedChargeAfn", r.estimatedChargeAfn)
                            put("actualChargeAfn", r.actualChargeAfn)
                            put("amountPaidAfn", r.amountPaidAfn)
                        }
                    )
                }
            }
        )
        root.put(
            "expenses",
            JSONArray().apply {
                expenses.forEach { e ->
                    put(
                        JSONObject().apply {
                            put("id", e.id)
                            put("partner", e.partner)
                            put("expenseDate", e.expenseDate)
                            put("amountAfn", e.amountAfn)
                            put("category", e.category)
                            put("accountSource", ExpenseAccount.fromRaw(e.accountSource).label)
                            put("note", e.note.orEmpty())
                        }
                    )
                }
            }
        )
        root.put(
            "walletEntries",
            JSONArray().apply {
                walletEntries.forEach { w ->
                    put(
                        JSONObject().apply {
                            put("id", w.id)
                            put("partner", w.partner)
                            put("entryDate", w.entryDate)
                            put("type", w.type)
                            put("amountAfn", w.amountAfn)
                            put("note", w.note.orEmpty())
                        }
                    )
                }
            }
        )
        root.put(
            "loans",
            JSONArray().apply {
                loans.forEach { l ->
                    put(
                        JSONObject().apply {
                            put("id", l.id)
                            put("partner", l.partner)
                            put("personName", l.personName)
                            put("phoneNumber", l.phoneNumber.orEmpty())
                            put("direction", l.direction)
                            put("accountSource", l.accountSource)
                            put("amountAfn", l.amountAfn)
                            put("paidAmountAfn", l.paidAmountAfn)
                            put("remainingAfn", l.remainingAfn)
                            put("loanDate", l.loanDate)
                            put("dueDate", l.dueDate.orEmpty())
                            put("status", l.status)
                            put("note", l.note.orEmpty())
                        }
                    )
                }
            }
        )
        root.put(
            "loanRepayments",
            JSONArray().apply {
                loanRepayments.forEach { r ->
                    put(
                        JSONObject().apply {
                            put("id", r.id)
                            put("partner", r.partner)
                            put("loanId", r.loanId)
                            put("personName", r.personName)
                            put("direction", r.direction)
                            put("accountSource", r.accountSource)
                            put("amountAfn", r.amountAfn)
                            put("repaymentDate", r.repaymentDate)
                            put("note", r.note.orEmpty())
                        }
                    )
                }
            }
        )
        return root.toString(2)
    }

    fun renderWebPageHtml(
        pageId: String,
        user: ShopUser?,
        summary: ShopReportSummary,
        phones: List<Phone>,
        sales: List<Sale>,
        repairs: List<RepairJob>,
        expenses: List<Expense>
    ): String {
        val bodyContent = when (pageId) {
            "index" -> buildIndexHtml(user, summary)
            "reset_pw" -> buildResetPwHtml(user)
            "backup_export" -> buildBackupExportHtml(user, phones, sales, repairs, expenses, summary)
            else -> build404Html(pageId)
        }
        return """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="utf-8" />
              <meta name="viewport" content="width=device-width, initial-scale=1" />
              <title>Katawazai GSM — $pageId</title>
              <style>
                body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; margin: 0; background: #0B1220; color: #F1F5F9; padding: 20px; }
                .shell { max-width: 720px; margin: 0 auto; }
                .badge { display: inline-block; padding: 4px 10px; border-radius: 999px; background: #0F766E; color: #CCFBF1; font-size: 12px; font-weight: 600; }
                .card { background: #121B2C; border: 1px solid #1E293B; border-radius: 16px; padding: 18px; margin-top: 14px; }
                .grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 12px; margin-top: 12px; }
                .kpi { background: #17233B; border-radius: 12px; padding: 14px; }
                .kpi-label { color: #94A3B8; font-size: 12px; }
                .kpi-val { font-size: 20px; font-weight: 700; color: #2DD4BF; margin-top: 4px; }
                h1, h2 { margin: 8px 0; }
                p { color: #CBD5E1; line-height: 1.5; }
                table { width: 100%; border-collapse: collapse; margin-top: 10px; font-size: 13px; }
                th, td { text-align: left; padding: 8px; border-bottom: 1px solid #1E293B; }
                th { color: #94A3B8; }
                .warn { color: #FBBF24; }
                .mono { font-family: monospace; font-size: 12px; }
                pre { background: #090E1A; padding: 12px; border-radius: 10px; overflow-x: auto; font-size: 11px; color: #94A3B8; max-height: 220px; }
              </style>
            </head>
            <body>
              <div class="shell">
                <span class="badge">Katawazai GSM Web Companion • /$pageId</span>
                $bodyContent
              </div>
            </body>
            </html>
        """.trimIndent()
    }

    private fun buildIndexHtml(user: ShopUser?, summary: ShopReportSummary): String {
        val partner = escapeHtml(user?.partner ?: "Katawazai GSM")
        val access = if (user?.shopAccess == true) "Authorized (Shop Access: Yes)" else "Restricted (Shop Access: No)"
        return """
            <div class="card">
              <h1>Katawazai GSM Portal</h1>
              <p>Partner: <strong>$partner</strong> • Status: <span class="warn">$access</span></p>
              <div class="grid">
                <div class="kpi"><div class="kpi-label">All Revenue (Sales + Repairs)</div><div class="kpi-val">${ShopFormatters.formatAfn(summary.totalAllRevenueAfn)}</div></div>
                <div class="kpi"><div class="kpi-label">Mobile Shop Cash</div><div class="kpi-val">${ShopFormatters.formatAfn(summary.availableSalesMoneyAfn)}</div></div>
                <div class="kpi"><div class="kpi-label">Repair Lab Cash</div><div class="kpi-val">${ShopFormatters.formatAfn(summary.availableRepairMoneyAfn)}</div></div>
                <div class="kpi"><div class="kpi-label">Main Cash Box</div><div class="kpi-val">${ShopFormatters.formatAfn(summary.walletBalanceAfn)}</div></div>
                <div class="kpi"><div class="kpi-label">Loans Receivable (Given)</div><div class="kpi-val">${ShopFormatters.formatAfn(summary.totalLoanReceivableAfn)}</div></div>
                <div class="kpi"><div class="kpi-label">Loans Payable (Taken)</div><div class="kpi-val">${ShopFormatters.formatAfn(summary.totalLoanPayableAfn)}</div></div>
                <div class="kpi"><div class="kpi-label">All Liquid Cash</div><div class="kpi-val">${ShopFormatters.formatAfn(summary.allLiquidCashAfn)}</div></div>
                <div class="kpi"><div class="kpi-label">Net Profit</div><div class="kpi-val">${ShopFormatters.formatAfn(summary.netProfitAfn)}</div></div>
              </div>
            </div>
            <div class="card">
              <h2>Web Routes</h2>
              <p>Available companion web pages: <code>/index</code>, <code>/reset_pw</code>, <code>/backup_export</code>, and fallback <code>/404</code>.</p>
            </div>
        """.trimIndent()
    }

    private fun buildResetPwHtml(user: ShopUser?): String {
        val email = escapeHtml(user?.email ?: "your registered Google email")
        return """
            <div class="card">
              <h1>Password &amp; Account Recovery (/reset_pw)</h1>
              <p>Katawazai GSM uses Google Sign-In for zero-password security. To recover access to <strong>$email</strong>:</p>
              <ol>
                <li>Recover your Google Account at <strong>accounts.google.com/signin/recovery</strong>.</li>
                <li>Verify Shop Access permission with your Katawazai GSM shop partner.</li>
                <li>Return to the mobile app and tap <strong>Sign in with Google</strong>.</li>
              </ol>
            </div>
        """.trimIndent()
    }

    private fun buildBackupExportHtml(
        user: ShopUser?,
        phones: List<Phone>,
        sales: List<Sale>,
        repairs: List<RepairJob>,
        expenses: List<Expense>,
        summary: ShopReportSummary
    ): String {
        val json = escapeHtml(buildFullBackupJson(user, phones, sales, repairs, expenses))
        val phoneRows = phones.take(15).joinToString("") {
            "<tr><td class='mono'>${escapeHtml(it.imei)}</td><td>${escapeHtml(it.brand)} ${escapeHtml(it.model)}</td><td>${escapeHtml(it.stockStatus)}</td><td>${ShopFormatters.formatAfn(it.askingPriceAfn)}</td></tr>"
        }.ifEmpty { "<tr><td colspan='4'>No phones recorded yet.</td></tr>" }

        return """
            <div class="card">
              <h1>Backup &amp; Export Snapshot (/backup_export)</h1>
              <p>Generated on ${ShopFormatters.todayIso()} • ${phones.size} Phones • ${sales.size} Sales • ${repairs.size} Repairs • ${expenses.size} Expenses</p>
              <p>Net Profit: <strong>${ShopFormatters.formatAfn(summary.netProfitAfn)}</strong></p>
              <table>
                <thead><tr><th>IMEI</th><th>Device</th><th>Status</th><th>Asking</th></tr></thead>
                <tbody>$phoneRows</tbody>
              </table>
            </div>
            <div class="card">
              <h2>Raw JSON Backup Preview</h2>
              <pre>$json</pre>
            </div>
        """.trimIndent()
    }

    private fun build404Html(route: String): String {
        return """
            <div class="card">
              <h1>404 — Page Not Found</h1>
              <p>The requested Katawazai GSM web route <code>/${escapeHtml(route)}</code> does not exist.</p>
              <p>Use the navigation tabs above to open <strong>index</strong>, <strong>reset_pw</strong>, or <strong>backup_export</strong>.</p>
            </div>
        """.trimIndent()
    }

    private fun escapeHtml(text: String): String =
        text.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
}

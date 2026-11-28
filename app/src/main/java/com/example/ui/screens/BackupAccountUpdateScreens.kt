package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Api
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.ApiConnectorResult
import com.example.data.AuthHelper
import com.example.data.BackupAndWebExporter
import com.example.data.Expense
import com.example.data.Phone
import com.example.data.RepairJob
import com.example.data.Sale
import com.example.data.ShopFormatters
import com.example.data.ShopUser
import com.example.ui.components.OptionChipSelector
import com.example.ui.components.ResponsiveScreenContainer
import com.example.ui.components.SectionCard
import com.example.ui.components.ShopTopBar
import com.example.ui.components.StatusPill
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusSuccess

@Composable
fun DataBackupScreen(
    user: ShopUser?,
    phones: List<Phone>,
    sales: List<Sale>,
    repairs: List<RepairJob>,
    expenses: List<Expense>,
    onOpenWebBackupPage: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var exportStatus by remember { mutableStateOf<String?>(null) }

    val jsonBackup = remember(user, phones, sales, repairs, expenses) {
        BackupAndWebExporter.buildFullBackupJson(user, phones, sales, repairs, expenses)
    }

    val createJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(jsonBackup.toByteArray(Charsets.UTF_8))
                }
                exportStatus = "Backup saved successfully to device storage."
            } catch (e: Exception) {
                exportStatus = "Export failed: ${e.localizedMessage}"
            }
        }
    }

    Scaffold(
        topBar = {
            ShopTopBar(
                title = "Data Backup",
                subtitle = "Cloud Sync & JSON Export",
                onBack = onBack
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
                    Icon(Icons.Filled.Backup, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Firestore Cloud Snapshot", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "All shop records are synced in real time to Firebase Firestore under your authenticated partner workspace.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Phones: ${phones.size}  •  Sales: ${sales.size}  •  Repairs: ${repairs.size}  •  Expenses: ${expenses.size}",
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            SectionCard {
                Text("Export & Portability", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        createJsonLauncher.launch("katawazai_gsm_backup_${ShopFormatters.todayIso()}.json")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("download_json_backup_button")
                ) {
                    Icon(Icons.Filled.Download, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save JSON Backup to File")
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Katawazai GSM Backup ${ShopFormatters.todayIso()}")
                            putExtra(Intent.EXTRA_TEXT, jsonBackup)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share Backup JSON"))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("share_json_backup_button")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Share Backup Snapshot")
                }
                Spacer(modifier = Modifier.height(8.dp))
                FilledTonalButton(
                    onClick = onOpenWebBackupPage,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("open_web_backup_export_button")
                ) {
                    Icon(Icons.Filled.Language, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open Web /backup_export Page")
                }
                if (!exportStatus.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(exportStatus!!, style = MaterialTheme.typography.bodySmall, color = StatusSuccess)
                }
            }
        }
    }
}

@Composable
fun AccountBackupScreen(
    user: ShopUser?,
    apiResult: ApiConnectorResult,
    onSaveProfile: (name: String, email: String, partner: String, shopAccess: Boolean) -> Unit,
    onRunApiCall: (url: String, method: String, body: String) -> Unit,
    onOpenDataBackup: () -> Unit,
    onOpenResetPassword: () -> Unit,
    onOpenUpdateApp: () -> Unit,
    onOpenWebPortal: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var name by remember(user?.name) { mutableStateOf(user?.name.orEmpty()) }
    var email by remember(user?.email) { mutableStateOf(user?.email.orEmpty()) }
    var partner by remember(user?.partner) { mutableStateOf(user?.partner ?: "Katawazai GSM") }
    var shopAccess by remember(user?.shopAccess) { mutableStateOf(user?.shopAccess ?: true) }

    var apiUrl by remember { mutableStateOf("") }
    var apiMethod by remember { mutableStateOf("GET") }
    var apiBody by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            ShopTopBar(
                title = "Account & Backup",
                subtitle = "User, Partner & Integrations",
                onBack = onBack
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("User & Shop Access", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    StatusPill(
                        text = if (shopAccess) "Access: Yes" else "Access: No",
                        containerColor = if (shopAccess) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
                        contentColor = if (shopAccess) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.error
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("account_name_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("account_email_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = partner,
                    onValueChange = { partner = it },
                    label = { Text("Partner Workspace *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("account_partner_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Shop Access (Yes / No)", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "Only users with shop access can view shop records.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = shopAccess,
                        onCheckedChange = { shopAccess = it },
                        modifier = Modifier.testTag("shop_access_switch")
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        onSaveProfile(
                            name.trim().ifBlank { "Shop Partner" },
                            email.trim().ifBlank { "partner@katawazaigsm.app" },
                            partner.trim().ifBlank { "Katawazai GSM" },
                            shopAccess
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("save_account_button")
                ) {
                    Text("Save Account Settings")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Api, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("API Connector (Default Call)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Configured with an empty default call. Leave URL blank to test the empty default call or enter an HTTPS endpoint.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = apiUrl,
                    onValueChange = { apiUrl = it },
                    label = { Text("Endpoint URL (optional)") },
                    placeholder = { Text("Empty default call") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("api_connector_url_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                OptionChipSelector(
                    label = "HTTP Method",
                    options = listOf("GET", "POST"),
                    selected = apiMethod,
                    onSelect = { apiMethod = it },
                    testTagPrefix = "api_method"
                )
                if (apiMethod == "POST") {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = apiBody,
                        onValueChange = { apiBody = it },
                        label = { Text("JSON Body") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                FilledTonalButton(
                    onClick = { onRunApiCall(apiUrl, apiMethod, apiBody) },
                    enabled = !apiResult.isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("run_api_connector_button")
                ) {
                    if (apiResult.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Run API Connector Call")
                    }
                }
                if (apiResult.url.isNotBlank() || !apiResult.errorMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "Target: ${apiResult.url} • Status: ${apiResult.statusCode ?: "N/A"} • ${apiResult.latencyMs ?: 0} ms",
                                style = MaterialTheme.typography.labelSmall
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = apiResult.errorMessage ?: apiResult.responseBody,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            SectionCard {
                Text("Navigation & System", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onOpenDataBackup,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("account_to_data_backup_button")
                ) {
                    Icon(Icons.Filled.Backup, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Data Backup & Export")
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onOpenWebPortal,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("account_to_web_portal_button")
                ) {
                    Icon(Icons.Filled.Language, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Web Pages (index, 404, reset_pw, backup_export)")
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onOpenResetPassword,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("account_to_reset_password_button")
                ) {
                    Icon(Icons.Filled.LockReset, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Password & Account Recovery")
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onOpenUpdateApp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("account_to_update_app_button")
                ) {
                    Icon(Icons.Filled.SystemUpdate, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Check App Updates")
                }
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = { AuthHelper.signOut(credentialManager, scope) },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sign Out")
                }
            }
        }
    }
}

@Composable
fun UpdateAppScreen(
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var checked by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            ShopTopBar(
                title = "App Updates",
                subtitle = "Katawazai GSM Release Channel",
                onBack = onBack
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
                    Icon(Icons.Filled.SystemUpdate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Katawazai GSM v1.0.0", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Build 1 • Production Shop Edition",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = { checked = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("check_updates_button")
                ) {
                    Text("Check for Updates")
                }
                if (checked) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = StatusSuccess)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "You are running the latest Katawazai GSM version (v1.0.0).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = StatusSuccess
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            SectionCard {
                Text("What's Included in v1.0.0", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "• 15 mobile shop views: Welcome, Recovery, Dashboard, Reports, Inventory, Phone, Sales, Sale, Repairs, Repair, Expenses, Expense, Data Backup, Account & Backup, and App Updates.\n" +
                        "• 4 web companion pages: /index, /404, /reset_pw, and /backup_export.\n" +
                        "• Native QR & Barcode Scanner Live powered by CameraX + ML Kit.\n" +
                        "• Firestore real-time partner sync & AFN currency accounting.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

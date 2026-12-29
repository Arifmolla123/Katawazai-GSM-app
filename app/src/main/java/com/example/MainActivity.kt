package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.AuthHelper
import com.example.data.ShopRepository
import com.example.data.UiState
import com.example.ui.ShopViewModel
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Warning
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.ui.components.IconBadge
import com.example.ui.components.KatawazaiBrandBanner
import com.example.ui.components.ResponsiveScreenContainer
import com.example.ui.components.SectionCard
import com.example.ui.screens.AccountBackupScreen
import com.example.ui.screens.BarcodeScannerScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DataBackupScreen
import com.example.ui.screens.ExpenseDetailScreen
import com.example.ui.screens.ExpensesScreen
import com.example.ui.screens.InventoryScreen
import com.example.ui.screens.PhoneDetailScreen
import com.example.ui.screens.RepairDetailScreen
import com.example.ui.screens.RepairsScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.ResetPasswordScreen
import com.example.ui.screens.SaleDetailScreen
import com.example.ui.screens.SalesScreen
import com.example.ui.screens.AccountingLedgerScreen
import com.example.ui.screens.LoanDetailScreen
import com.example.ui.screens.LoansScreen
import com.example.ui.screens.UpdateAppScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.screens.WebPagesScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.KatawazaiGsmTheme
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

object ShopRoutes {
    const val WELCOME = "welcome"
    const val RESET_PASSWORD = "reset_password"
    const val DASHBOARD = "dashboard"
    const val REPORTS = "reports"
    const val INVENTORY = "inventory"
    const val PHONE_DETAIL = "phone/{phoneId}"
    const val SALES = "sales"
    const val SALE_DETAIL = "sale/{saleId}?phoneId={phoneId}"
    const val REPAIRS = "repairs"
    const val REPAIR_DETAIL = "repair/{repairId}"
    const val EXPENSES = "expenses"
    const val EXPENSE_DETAIL = "expense/{expenseId}"
    const val DATA_BACKUP = "data_backup"
    const val ACCOUNT_BACKUP = "account_backup"
    const val UPDATE_APP = "update_app"
    const val SCANNER = "scanner"
    const val WALLET = "wallet"
    const val LOANS = "loans"
    const val LOAN_DETAIL = "loan/{loanId}"
    const val LEDGER = "ledger"
    const val WEB_PORTAL = "web_portal/{page}"

    fun phone(id: String = "new") = "phone/$id"
    fun sale(id: String = "new", phoneId: String = "") = "sale/$id?phoneId=$phoneId"
    fun repair(id: String = "new") = "repair/$id"
    fun expense(id: String = "new") = "expense/$id"
    fun loan(id: String = "new") = "loan/$id"
    fun webPortal(page: String = "index") = "web_portal/$page"
}

private data class BottomTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val bottomTabs = listOf(
    BottomTab(ShopRoutes.DASHBOARD, "Home", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    BottomTab(ShopRoutes.INVENTORY, "Stock", Icons.Filled.PhoneAndroid, Icons.Outlined.PhoneAndroid),
    BottomTab(ShopRoutes.SALES, "Sales", Icons.Filled.PointOfSale, Icons.Outlined.PointOfSale),
    BottomTab(ShopRoutes.REPAIRS, "Repairs", Icons.Filled.Build, Icons.Outlined.Build),
    BottomTab(ShopRoutes.EXPENSES, "Expenses", Icons.AutoMirrored.Filled.ReceiptLong, Icons.AutoMirrored.Outlined.ReceiptLong)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KatawazaiGsmTheme {
                KatawazaiGsmApp()
            }
        }
    }
}

@Composable
fun KatawazaiGsmApp() {
    val context = LocalContext.current
    val firebaseInitDiagnostic = remember(context) {
        val appCtx = context.applicationContext ?: context
        try {
            val initialized = if (FirebaseApp.getApps(appCtx).isNotEmpty()) {
                true
            } else {
                val defaultApp = FirebaseApp.initializeApp(appCtx)
                if (defaultApp != null) {
                    true
                } else {
                    val options = FirebaseOptions.fromResource(appCtx)
                    options != null && FirebaseApp.initializeApp(appCtx, options) != null
                }
            }
            if (initialized) {
                null
            } else {
                val pkg = appCtx.packageName
                val res = appCtx.resources
                val hasAppId = res.getIdentifier("google_app_id", "string", pkg) != 0
                val hasApiKey = res.getIdentifier("google_api_key", "string", pkg) != 0
                val hasProjectId = res.getIdentifier("project_id", "string", pkg) != 0
                val hasWebClient = res.getIdentifier("default_web_client_id", "string", pkg) != 0
                "Pkg: $pkg | google_app_id: $hasAppId | google_api_key: $hasApiKey | project_id: $hasProjectId | default_web_client_id: $hasWebClient"
            }
        } catch (t: Throwable) {
            "Init error: ${t.javaClass.simpleName}: ${t.message ?: "unknown"}"
        }
    }

    if (firebaseInitDiagnostic != null) {
        FirebaseConfigMissingScreen(diagnostic = firebaseInitDiagnostic)
        return
    }

    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var authSettled by remember { mutableStateOf(Firebase.auth.currentUser != null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (currentUser == null) {
            AuthHelper.attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    currentUser = Firebase.auth.currentUser
                    authSettled = true
                },
                onUnauthenticated = { authSettled = true },
                scope = scope
            )
        }
    }

    val user = currentUser
    if (user == null) {
        var showResetPassword by remember { mutableStateOf(false) }
        if (showResetPassword) {
            ResetPasswordScreen(onBack = { showResetPassword = false })
        } else {
            WelcomeScreen(
                isCheckingSession = !authSettled,
                onAuthSuccess = {
                    currentUser = Firebase.auth.currentUser
                    authSettled = true
                },
                onNavigateResetPassword = { showResetPassword = true }
            )
        }
    } else {
        val uid = user.uid
        androidx.compose.runtime.key(uid) {
            val viewModel: ShopViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val dbId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(dbId)
                        ShopViewModel(
                            repository = ShopRepository(db),
                            currentUserId = uid,
                            initialName = user.displayName.orEmpty(),
                            initialEmail = user.email.orEmpty()
                        )
                    }
                }
            )
            AuthenticatedShopShell(viewModel = viewModel)
        }
    }
}

@Composable
private fun AuthenticatedShopShell(viewModel: ShopViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val userState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val phonesState by viewModel.phonesState.collectAsStateWithLifecycle()
    val salesState by viewModel.salesState.collectAsStateWithLifecycle()
    val repairsState by viewModel.repairsState.collectAsStateWithLifecycle()
    val expensesState by viewModel.expensesState.collectAsStateWithLifecycle()
    val walletEntriesState by viewModel.walletEntriesState.collectAsStateWithLifecycle()
    val loansState by viewModel.loansState.collectAsStateWithLifecycle()
    val loanRepaymentsState by viewModel.loanRepaymentsState.collectAsStateWithLifecycle()
    val ledgerItems by viewModel.ledgerItems.collectAsStateWithLifecycle()
    val summary by viewModel.reportSummary.collectAsStateWithLifecycle()
    val apiResult by viewModel.apiResult.collectAsStateWithLifecycle()
    val scannedCode by viewModel.scannedCode.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    val userProfile = (userState as? UiState.Success)?.data
    val phones = (phonesState as? UiState.Success)?.data.orEmpty()
    val sales = (salesState as? UiState.Success)?.data.orEmpty()
    val repairs = (repairsState as? UiState.Success)?.data.orEmpty()
    val expenses = (expensesState as? UiState.Success)?.data.orEmpty()
    val walletEntries = (walletEntriesState as? UiState.Success)?.data.orEmpty()
    val loans = (loansState as? UiState.Success)?.data.orEmpty()
    val loanRepayments = (loanRepaymentsState as? UiState.Success)?.data.orEmpty()
    val defaultPartner = userProfile?.partner?.ifBlank { "Katawazai GSM" } ?: "Katawazai GSM"

    val showTopLevelNav = currentRoute in bottomTabs.map { it.route }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showTopLevelNav && !useNavRail) {
                    Column {
                        HorizontalDivider(
                            thickness = 0.8.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
                        )
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp
                        ) {
                            bottomTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(tab.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${tab.label.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelNav && useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        bottomTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ShopRoutes.DASHBOARD,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ShopRoutes.DASHBOARD) {
                        DashboardScreen(
                            user = userProfile,
                            summary = summary,
                            recentSales = sales,
                            activeRepairs = repairs.filter {
                                it.status != "Delivered" && it.status != "Cancelled"
                            },
                            onOpenScanner = { navController.navigate(ShopRoutes.SCANNER) },
                            onAddPhone = { navController.navigate(ShopRoutes.phone("new")) },
                            onAddSale = { navController.navigate(ShopRoutes.sale("new")) },
                            onAddRepair = { navController.navigate(ShopRoutes.repair("new")) },
                            onAddExpense = { navController.navigate(ShopRoutes.expense("new")) },
                            onOpenReports = { navController.navigate(ShopRoutes.REPORTS) },
                            onOpenWallet = { navController.navigate(ShopRoutes.WALLET) },
                            onOpenLoans = { navController.navigate(ShopRoutes.LOANS) },
                            onOpenLedger = { navController.navigate(ShopRoutes.LEDGER) },
                            onOpenDataBackup = { navController.navigate(ShopRoutes.DATA_BACKUP) },
                            onOpenAccount = { navController.navigate(ShopRoutes.ACCOUNT_BACKUP) },
                            onOpenUpdateApp = { navController.navigate(ShopRoutes.UPDATE_APP) },
                            onOpenWebPortal = { navController.navigate(ShopRoutes.webPortal("index")) },
                            onOpenSaleDetail = { id -> navController.navigate(ShopRoutes.sale(id)) },
                            onOpenRepairDetail = { id -> navController.navigate(ShopRoutes.repair(id)) }
                        )
                    }

                    composable(ShopRoutes.REPORTS) {
                        ReportsScreen(
                            user = userProfile,
                            summary = summary,
                            onBack = { navController.popBackStack() },
                            onOpenAccountSettings = { navController.navigate(ShopRoutes.ACCOUNT_BACKUP) }
                        )
                    }

                    composable(ShopRoutes.INVENTORY) {
                        InventoryScreen(
                            user = userProfile,
                            phones = phones,
                            scannedCode = scannedCode,
                            onClearScannedCode = { viewModel.setScannedCode(null) },
                            onOpenScanner = { navController.navigate(ShopRoutes.SCANNER) },
                            onOpenPhone = { id -> navController.navigate(ShopRoutes.phone(id)) },
                            onAddPhone = { navController.navigate(ShopRoutes.phone("new")) },
                            onOpenAccountSettings = { navController.navigate(ShopRoutes.ACCOUNT_BACKUP) }
                        )
                    }

                    composable(
                        route = ShopRoutes.PHONE_DETAIL,
                        arguments = listOf(navArgument("phoneId") { type = NavType.StringType })
                    ) { entry ->
                        val phoneId = entry.arguments?.getString("phoneId") ?: "new"
                        val existing = if (phoneId == "new") null else phones.firstOrNull { it.id == phoneId }
                        PhoneDetailScreen(
                            existingPhone = existing,
                            defaultPartner = defaultPartner,
                            summary = summary,
                            scannedCode = scannedCode,
                            onClearScannedCode = { viewModel.setScannedCode(null) },
                            onOpenScanner = { navController.navigate(ShopRoutes.SCANNER) },
                            onSave = { phone ->
                                viewModel.savePhone(phone) { navController.popBackStack() }
                            },
                            onDelete = existing?.let {
                                { id -> viewModel.deletePhone(id) { navController.popBackStack() } }
                            },
                            onSellPhone = existing?.let { p ->
                                { phone -> navController.navigate(ShopRoutes.sale("new", phone.id)) }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(ShopRoutes.SALES) {
                        SalesScreen(
                            user = userProfile,
                            sales = sales,
                            onOpenSale = { id -> navController.navigate(ShopRoutes.sale(id)) },
                            onAddSale = { navController.navigate(ShopRoutes.sale("new")) },
                            onOpenAccountSettings = { navController.navigate(ShopRoutes.ACCOUNT_BACKUP) }
                        )
                    }

                    composable(
                        route = ShopRoutes.SALE_DETAIL,
                        arguments = listOf(
                            navArgument("saleId") { type = NavType.StringType },
                            navArgument("phoneId") { type = NavType.StringType; defaultValue = "" }
                        )
                    ) { entry ->
                        val saleId = entry.arguments?.getString("saleId") ?: "new"
                        val prefillPhoneId = entry.arguments?.getString("phoneId").orEmpty()
                        val existing = if (saleId == "new") null else sales.firstOrNull { it.id == saleId }
                        val prefillPhone = if (prefillPhoneId.isNotBlank()) phones.firstOrNull { it.id == prefillPhoneId } else null
                        SaleDetailScreen(
                            existingSale = existing,
                            prefillPhone = prefillPhone,
                            availablePhones = phones,
                            defaultPartner = defaultPartner,
                            onSave = { sale, markSold ->
                                viewModel.saveSale(sale, markSold) { navController.popBackStack() }
                            },
                            onDelete = existing?.let {
                                { id -> viewModel.deleteSale(id) { navController.popBackStack() } }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(ShopRoutes.REPAIRS) {
                        RepairsScreen(
                            user = userProfile,
                            repairs = repairs,
                            onOpenRepair = { id -> navController.navigate(ShopRoutes.repair(id)) },
                            onAddRepair = { navController.navigate(ShopRoutes.repair("new")) },
                            onOpenAccountSettings = { navController.navigate(ShopRoutes.ACCOUNT_BACKUP) }
                        )
                    }

                    composable(
                        route = ShopRoutes.REPAIR_DETAIL,
                        arguments = listOf(navArgument("repairId") { type = NavType.StringType })
                    ) { entry ->
                        val repairId = entry.arguments?.getString("repairId") ?: "new"
                        val existing = if (repairId == "new") null else repairs.firstOrNull { it.id == repairId }
                        RepairDetailScreen(
                            existingRepair = existing,
                            defaultPartner = defaultPartner,
                            onSave = { repair ->
                                viewModel.saveRepair(repair) { navController.popBackStack() }
                            },
                            onDelete = existing?.let {
                                { id -> viewModel.deleteRepair(id) { navController.popBackStack() } }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(ShopRoutes.EXPENSES) {
                        ExpensesScreen(
                            user = userProfile,
                            expenses = expenses,
                            summary = summary,
                            onOpenExpense = { id -> navController.navigate(ShopRoutes.expense(id)) },
                            onAddExpense = { navController.navigate(ShopRoutes.expense("new")) },
                            onOpenAccountSettings = { navController.navigate(ShopRoutes.ACCOUNT_BACKUP) }
                        )
                    }

                    composable(
                        route = ShopRoutes.EXPENSE_DETAIL,
                        arguments = listOf(navArgument("expenseId") { type = NavType.StringType })
                    ) { entry ->
                        val expenseId = entry.arguments?.getString("expenseId") ?: "new"
                        val existing = if (expenseId == "new") null else expenses.firstOrNull { it.id == expenseId }
                        ExpenseDetailScreen(
                            existingExpense = existing,
                            defaultPartner = defaultPartner,
                            summary = summary,
                            onSave = { expense ->
                                viewModel.saveExpense(expense) { navController.popBackStack() }
                            },
                            onDelete = existing?.let {
                                { id -> viewModel.deleteExpense(id) { navController.popBackStack() } }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(ShopRoutes.DATA_BACKUP) {
                        DataBackupScreen(
                            user = userProfile,
                            phones = phones,
                            sales = sales,
                            repairs = repairs,
                            expenses = expenses,
                            walletEntries = walletEntries,
                            loans = loans,
                            loanRepayments = loanRepayments,
                            onOpenWebBackupPage = { navController.navigate(ShopRoutes.webPortal("backup_export")) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(ShopRoutes.WALLET) {
                        WalletScreen(
                            user = userProfile,
                            summary = summary,
                            entries = walletEntries,
                            phones = phones,
                            defaultPartner = defaultPartner,
                            onSaveEntry = { entry, onDone -> viewModel.saveWalletEntry(entry, onDone) },
                            onDeleteEntry = { id -> viewModel.deleteWalletEntry(id) },
                            onOpenPhone = { id -> navController.navigate(ShopRoutes.phone(id)) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(ShopRoutes.LOANS) {
                        LoansScreen(
                            user = userProfile,
                            loans = loans,
                            summary = summary,
                            onOpenLoan = { id -> navController.navigate(ShopRoutes.loan(id)) },
                            onAddLoan = { navController.navigate(ShopRoutes.loan("new")) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = ShopRoutes.LOAN_DETAIL,
                        arguments = listOf(navArgument("loanId") { type = NavType.StringType })
                    ) { entry ->
                        val loanId = entry.arguments?.getString("loanId") ?: "new"
                        val existing = if (loanId == "new") null else loans.firstOrNull { it.id == loanId }
                        LoanDetailScreen(
                            existingLoan = existing,
                            repayments = loanRepayments,
                            defaultPartner = defaultPartner,
                            summary = summary,
                            onSaveLoan = { loan, onDone -> viewModel.saveLoan(loan, onDone) },
                            onDeleteLoan = existing?.let {
                                { id -> viewModel.deleteLoan(id) { navController.popBackStack() } }
                            },
                            onRecordRepayment = { loan, amt, acc, date, note, onDone ->
                                viewModel.recordLoanRepayment(loan, amt, acc, date, note, onDone)
                            },
                            onDeleteRepayment = { loan, rep ->
                                viewModel.deleteLoanRepayment(loan, rep)
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(ShopRoutes.LEDGER) {
                        AccountingLedgerScreen(
                            user = userProfile,
                            summary = summary,
                            items = ledgerItems,
                            onNavigateRoute = { route -> navController.navigate(route) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(ShopRoutes.ACCOUNT_BACKUP) {
                        AccountBackupScreen(
                            user = userProfile,
                            apiResult = apiResult,
                            onSaveProfile = { name, email, partner, access ->
                                viewModel.updateUserProfile(name, email, partner, access)
                            },
                            onRunApiCall = { url, method, body ->
                                viewModel.runApiConnectorCall(url, method, body)
                            },
                            onOpenDataBackup = { navController.navigate(ShopRoutes.DATA_BACKUP) },
                            onOpenResetPassword = { navController.navigate(ShopRoutes.RESET_PASSWORD) },
                            onOpenUpdateApp = { navController.navigate(ShopRoutes.UPDATE_APP) },
                            onOpenWebPortal = { navController.navigate(ShopRoutes.webPortal("index")) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(ShopRoutes.RESET_PASSWORD) {
                        ResetPasswordScreen(
                            initialEmail = userProfile?.email.orEmpty(),
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(ShopRoutes.UPDATE_APP) {
                        UpdateAppScreen(onBack = { navController.popBackStack() })
                    }

                    composable(ShopRoutes.SCANNER) {
                        BarcodeScannerScreen(
                            onCodeScanned = { code ->
                                viewModel.setScannedCode(code)
                                navController.popBackStack()
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = ShopRoutes.WEB_PORTAL,
                        arguments = listOf(navArgument("page") { type = NavType.StringType })
                    ) { entry ->
                        val page = entry.arguments?.getString("page") ?: "index"
                        WebPagesScreen(
                            initialPage = page,
                            user = userProfile,
                            summary = summary,
                            phones = phones,
                            sales = sales,
                            repairs = repairs,
                            expenses = expenses,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FirebaseConfigMissingScreen(diagnostic: String = "") {
    Scaffold { innerPadding ->
        ResponsiveScreenContainer(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
                .testTag("firebase_config_missing_screen")
        ) {
            KatawazaiBrandBanner(
                subtitle = "Buy • Repair • Upgrade",
                badgeText = "SETUP REQUIRED",
                compact = false
            )
            Spacer(modifier = Modifier.height(16.dp))
            SectionCard(
                borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.55f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconBadge(
                        icon = Icons.Filled.Warning,
                        tint = MaterialTheme.colorScheme.error,
                        contentDescription = stringResource(R.string.firebase_config_missing_title)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.firebase_config_missing_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.firebase_config_missing_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (diagnostic.isNotBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Details: $diagnostic",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}


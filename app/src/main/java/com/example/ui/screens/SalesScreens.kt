package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.PaymentMethod
import com.example.data.Phone
import com.example.data.Sale
import com.example.data.ShopFormatters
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
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning

@Composable
fun SalesScreen(
    user: ShopUser?,
    sales: List<Sale>,
    onOpenSale: (String) -> Unit,
    onAddSale: () -> Unit,
    onOpenAccountSettings: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedMethod by remember { mutableStateOf("All") }

    val filteredSales = remember(sales, searchQuery, selectedMethod) {
        val q = searchQuery.trim().lowercase()
        sales.filter { s ->
            val methodOk = selectedMethod == "All" || s.paymentMethod == selectedMethod
            val queryOk = q.isEmpty() ||
                s.phoneSummary.lowercase().contains(q) ||
                s.saleDate.lowercase().contains(q) ||
                s.partner.lowercase().contains(q)
            methodOk && queryOk
        }
    }

    val totalRevenue = filteredSales.sumOf { it.priceAfn }
    val totalProfit = filteredSales.sumOf { it.profitAfn }
    val paidCount = filteredSales.count { it.paymentReceived }
    val collectionRatio = if (filteredSales.isEmpty()) 1f else (paidCount.toFloat() / filteredSales.size.toFloat())

    Scaffold(
        topBar = {
            ShopTopBar(
                title = "Sales",
                subtitle = "${sales.size} transactions • ${ShopFormatters.formatAfn(totalRevenue)}"
            )
        },
        floatingActionButton = {
            if (user?.shopAccess != false) {
                FloatingActionButton(
                    onClick = onAddSale,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("add_sale_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Record new sale")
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
                ExecutiveHeroCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "FILTERED REVENUE",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFECACA)
                            )
                            Text(
                                text = ShopFormatters.formatAfn(totalRevenue),
                                style = MaterialTheme.typography.headlineSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "NET PROFIT",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFECACA)
                            )
                            Text(
                                text = ShopFormatters.formatAfn(totalProfit),
                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                fontWeight = FontWeight.Bold,
                                color = if (totalProfit >= 0) Color(0xFF86EFAC) else Color(0xFFFCA5A5)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Paid Invoices ($paidCount/${filteredSales.size})",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Text(
                            text = "${(collectionRatio * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = Color(0xFFFCA5A5)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { collectionRatio },
                        color = Color(0xFFEF4444),
                        trackColor = Color.White.copy(alpha = 0.18f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp))
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search phone, date, or partner...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sales_search_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (listOf("All") + PaymentMethod.entries.map { it.label }).forEach { method ->
                        FilterChip(
                            selected = selectedMethod == method,
                            onClick = { selectedMethod = method },
                            label = { Text(method) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (filteredSales.isEmpty()) {
                    item {
                        EmptyStateBanner(
                            icon = Icons.Filled.PointOfSale,
                            title = if (sales.isEmpty()) "No Sales Recorded" else "No Matching Sales",
                            subtitle = "Link a phone from inventory or record a direct sale with AFN profit tracking.",
                            actionLabel = "Record Sale",
                            onAction = onAddSale
                        )
                    }
                } else {
                    items(filteredSales, key = { it.id }) { sale ->
                        val paymentTint = if (sale.paymentReceived) StatusSuccess else StatusWarning
                        SectionCard(
                            modifier = Modifier
                                .clickable { onOpenSale(sale.id) }
                                .testTag("sale_card_${sale.id}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconBadge(
                                    icon = Icons.Filled.PointOfSale,
                                    tint = paymentTint,
                                    size = 44.dp,
                                    iconSize = 22.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = sale.phoneSummary,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${sale.saleDate} • ${sale.paymentMethod}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    StatusPill(
                                        text = if (sale.paymentReceived) "Paid" else "Pending Payment",
                                        containerColor = paymentTint.copy(alpha = 0.16f),
                                        contentColor = paymentTint
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = ShopFormatters.formatAfn(sale.priceAfn),
                                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "${if (sale.profitAfn >= 0) "+" else ""}${ShopFormatters.formatAfn(sale.profitAfn)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (sale.profitAfn >= 0) StatusSuccess else MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SaleDetailScreen(
    existingSale: Sale?,
    prefillPhone: Phone?,
    availablePhones: List<Phone>,
    defaultPartner: String,
    onSave: (Sale, Boolean) -> Unit,
    onDelete: ((String) -> Unit)?,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    var selectedPhoneId by remember(existingSale?.id, prefillPhone?.id) {
        mutableStateOf(existingSale?.phoneId ?: prefillPhone?.id ?: "manual")
    }
    var phoneSummary by remember(existingSale?.id, prefillPhone?.id) {
        mutableStateOf(
            existingSale?.phoneSummary
                ?: prefillPhone?.let { "${it.brand} ${it.model} (${it.imei})" }
                ?: ""
        )
    }
    var saleDate by remember(existingSale?.id) {
        mutableStateOf(existingSale?.saleDate?.ifBlank { ShopFormatters.todayIso() } ?: ShopFormatters.todayIso())
    }
    var priceText by remember(existingSale?.id, prefillPhone?.id) {
        mutableStateOf(
            (existingSale?.priceAfn ?: prefillPhone?.askingPriceAfn ?: 0.0)
                .takeIf { it > 0 }?.toLong()?.toString().orEmpty()
        )
    }
    var costText by remember(existingSale?.id, prefillPhone?.id) {
        mutableStateOf(
            (existingSale?.purchaseCostAfn ?: prefillPhone?.purchasePriceAfn ?: 0.0)
                .takeIf { it > 0 }?.toLong()?.toString().orEmpty()
        )
    }
    var paymentReceived by remember(existingSale?.id) { mutableStateOf(existingSale?.paymentReceived ?: true) }
    var paymentMethod by remember(existingSale?.id) {
        mutableStateOf(existingSale?.paymentMethod ?: PaymentMethod.CASH.label)
    }
    var partner by remember(existingSale?.id) { mutableStateOf(existingSale?.partner ?: defaultPartner) }
    var markPhoneSold by remember(existingSale?.id) { mutableStateOf(existingSale == null) }
    var phoneMenuExpanded by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val priceVal = priceText.toDoubleOrNull() ?: 0.0
    val costVal = costText.toDoubleOrNull() ?: 0.0
    val profitVal = priceVal - costVal

    Scaffold(
        topBar = {
            ShopTopBar(
                title = if (existingSale == null) "Record Sale" else "Sale Details",
                subtitle = "AFN Transaction",
                onBack = onBack,
                actions = {
                    if (existingSale != null) {
                        IconButton(
                            onClick = {
                                val receipt = "Katawazai GSM Sale Receipt\n" +
                                    "Device: $phoneSummary\n" +
                                    "Date: $saleDate\n" +
                                    "Price: ${ShopFormatters.formatAfn(priceVal)}\n" +
                                    "Method: $paymentMethod\n" +
                                    "Partner: $partner"
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, receipt)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share Sale Receipt"))
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = "Share sale receipt")
                        }
                    }
                    if (existingSale != null && onDelete != null) {
                        IconButton(
                            onClick = { onDelete(existingSale.id) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("delete_sale_button")
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete sale", tint = MaterialTheme.colorScheme.error)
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(
                        icon = Icons.Filled.PointOfSale,
                        tint = MaterialTheme.colorScheme.primary,
                        size = 36.dp,
                        iconSize = 18.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Device & Sale Date", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(12.dp))

                ExposedDropdownMenuBox(
                    expanded = phoneMenuExpanded,
                    onExpandedChange = { phoneMenuExpanded = !phoneMenuExpanded }
                ) {
                    OutlinedTextField(
                        value = if (selectedPhoneId == "manual") "Manual / Unlisted Device" else phoneSummary,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Link Phone from Inventory") },
                        shape = RoundedCornerShape(14.dp),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = phoneMenuExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = phoneMenuExpanded,
                        onDismissRequest = { phoneMenuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Manual / Unlisted Device") },
                            onClick = {
                                selectedPhoneId = "manual"
                                phoneMenuExpanded = false
                            }
                        )
                        availablePhones.forEach { phone ->
                            DropdownMenuItem(
                                text = { Text("${phone.brand} ${phone.model} (${phone.stockStatus})") },
                                onClick = {
                                    selectedPhoneId = phone.id
                                    phoneSummary = "${phone.brand} ${phone.model} (${phone.imei})"
                                    if (priceText.isBlank() && phone.askingPriceAfn > 0) {
                                        priceText = phone.askingPriceAfn.toLong().toString()
                                    }
                                    if (costText.isBlank() && phone.purchasePriceAfn > 0) {
                                        costText = phone.purchasePriceAfn.toLong().toString()
                                    }
                                    phoneMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = phoneSummary,
                    onValueChange = { phoneSummary = it },
                    label = { Text("Phone Summary / Model *") },
                    placeholder = { Text("e.g., iPhone 14 Pro 128GB") },
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sale_phone_summary_input")
                )

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = saleDate,
                    onValueChange = { saleDate = it },
                    label = { Text("Sale Date *") },
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sale_date_input")
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(
                        icon = Icons.Filled.MonetizationOn,
                        tint = StatusSuccess,
                        size = 36.dp,
                        iconSize = 18.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("AFN Pricing & Profit", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it },
                        label = { Text("Sale Price (AFN)") },
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sale_price_input")
                    )
                    OutlinedTextField(
                        value = costText,
                        onValueChange = { costText = it },
                        label = { Text("Purchase Cost (AFN)") },
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sale_cost_input")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = (if (profitVal >= 0) StatusSuccess else MaterialTheme.colorScheme.error).copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Calculated Profit",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = ShopFormatters.formatAfn(profitVal),
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            fontWeight = FontWeight.Bold,
                            color = if (profitVal >= 0) StatusSuccess else MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(
                        icon = Icons.Filled.Payments,
                        tint = StatusWarning,
                        size = 36.dp,
                        iconSize = 18.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Payment & Partner", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(12.dp))

                OptionChipSelector(
                    label = "Payment Method",
                    options = PaymentMethod.entries.map { it.label },
                    selected = paymentMethod,
                    onSelect = { paymentMethod = it },
                    testTagPrefix = "payment_method"
                )

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Payment Received", style = MaterialTheme.typography.bodyLarge)
                    Switch(
                        checked = paymentReceived,
                        onCheckedChange = { paymentReceived = it },
                        modifier = Modifier.testTag("sale_payment_received_switch")
                    )
                }

                if (selectedPhoneId != "manual") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Mark linked phone as Sold", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = markPhoneSold,
                            onCheckedChange = { markPhoneSold = it }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = partner,
                    onValueChange = { partner = it },
                    label = { Text("Partner *") },
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sale_partner_input")
                )
            }

            if (!validationError.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(validationError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    val cleanSummary = phoneSummary.trim()
                    val cleanDate = saleDate.trim()
                    val cleanPartner = partner.trim().ifBlank { defaultPartner }
                    when {
                        cleanSummary.isEmpty() -> validationError = "Phone summary is required."
                        cleanDate.isEmpty() -> validationError = "Sale date is required."
                        priceVal < 0 || costVal < 0 -> validationError = "Prices cannot be negative."
                        else -> {
                            validationError = null
                            onSave(
                                (existingSale ?: Sale()).copy(
                                    partner = cleanPartner,
                                    saleDate = cleanDate,
                                    priceAfn = priceVal,
                                    purchaseCostAfn = costVal,
                                    profitAfn = profitVal,
                                    paymentReceived = paymentReceived,
                                    paymentMethod = paymentMethod,
                                    phoneId = selectedPhoneId,
                                    phoneSummary = cleanSummary
                                ),
                                markPhoneSold && selectedPhoneId != "manual"
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_sale_button")
            ) {
                Text(if (existingSale == null) "Save Sale" else "Update Sale")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

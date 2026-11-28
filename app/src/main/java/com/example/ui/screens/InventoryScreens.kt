package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ImageUtils
import com.example.data.Phone
import com.example.data.PhoneBrand
import com.example.data.PhoneCondition
import com.example.data.ShopFormatters
import com.example.data.ShopUser
import com.example.data.StockStatus
import com.example.ui.components.EmptyStateBanner
import com.example.ui.components.IconBadge
import com.example.ui.components.OptionChipSelector
import com.example.ui.components.ResponsiveScreenContainer
import com.example.ui.components.SectionCard
import com.example.ui.components.ShopAccessBlockedCard
import com.example.ui.components.ShopTopBar
import com.example.ui.components.StatusPill
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning

@Composable
fun InventoryScreen(
    user: ShopUser?,
    phones: List<Phone>,
    scannedCode: String?,
    onClearScannedCode: () -> Unit,
    onOpenScanner: () -> Unit,
    onOpenPhone: (String) -> Unit,
    onAddPhone: () -> Unit,
    onOpenAccountSettings: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf("All") }

    LaunchedEffect(scannedCode) {
        if (!scannedCode.isNullOrBlank()) {
            searchQuery = scannedCode
            onClearScannedCode()
        }
    }

    val filteredPhones = remember(phones, searchQuery, selectedStatus) {
        val q = searchQuery.trim().lowercase()
        phones.filter { phone ->
            val statusMatches = selectedStatus == "All" || phone.stockStatus == selectedStatus
            val queryMatches = q.isEmpty() ||
                phone.imei.lowercase().contains(q) ||
                phone.model.lowercase().contains(q) ||
                phone.brand.lowercase().contains(q) ||
                phone.partner.lowercase().contains(q)
            statusMatches && queryMatches
        }
    }

    val activeStockPhones = remember(phones) {
        phones.filter { it.stockStatus == StockStatus.IN_STOCK.label || it.stockStatus == StockStatus.RESERVED.label }
    }
    val stockCostTotal = activeStockPhones.sumOf { it.purchasePriceAfn }
    val stockAskingTotal = activeStockPhones.sumOf { it.askingPriceAfn }
    val stockMarginTotal = stockAskingTotal - stockCostTotal

    Scaffold(
        topBar = {
            ShopTopBar(
                title = "Inventory",
                subtitle = "${activeStockPhones.size} available • ${phones.size} total",
                onScanClick = onOpenScanner
            )
        },
        floatingActionButton = {
            if (user?.shopAccess != false) {
                FloatingActionButton(
                    onClick = onAddPhone,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("add_phone_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add phone to stock")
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
                if (phones.isNotEmpty()) {
                    SectionCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconBadge(
                                    icon = Icons.Filled.Inventory2,
                                    tint = MaterialTheme.colorScheme.primary,
                                    size = 36.dp,
                                    iconSize = 18.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Active Stock Valuation",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${activeStockPhones.size} units ready for sale",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            StatusPill(
                                text = "+${ShopFormatters.formatAfn(stockMarginTotal)}",
                                containerColor = (if (stockMarginTotal >= 0) StatusSuccess else MaterialTheme.colorScheme.error).copy(alpha = 0.14f),
                                contentColor = if (stockMarginTotal >= 0) StatusSuccess else MaterialTheme.colorScheme.error
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Stock Cost",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = ShopFormatters.formatAfn(stockCostTotal),
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Retail Asking",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = ShopFormatters.formatAfn(stockAskingTotal),
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search IMEI, brand, or model...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        Row {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                                }
                            }
                            IconButton(
                                onClick = onOpenScanner,
                                modifier = Modifier.testTag("inventory_scan_button")
                            ) {
                                Icon(Icons.Filled.QrCodeScanner, contentDescription = stringResource(R.string.cd_scan_imei))
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("inventory_search_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (listOf("All") + StockStatus.entries.map { it.label }).forEach { status ->
                        FilterChip(
                            selected = selectedStatus == status,
                            onClick = { selectedStatus = status },
                            label = { Text(status) },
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
                if (filteredPhones.isEmpty()) {
                    item {
                        EmptyStateBanner(
                            icon = Icons.Filled.PhoneAndroid,
                            title = if (phones.isEmpty()) "No Phones in Stock" else "No Matching Phones",
                            subtitle = if (phones.isEmpty()) {
                                "Add your first device with IMEI, condition, AFN pricing, and front/back photos."
                            } else {
                                "Try clearing your search or changing the stock status filter."
                            },
                            actionLabel = "Add Phone",
                            onAction = onAddPhone
                        )
                    }
                } else {
                    items(filteredPhones, key = { it.id }) { phone ->
                        PhoneListCard(
                            phone = phone,
                            onClick = { onOpenPhone(phone.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PhoneListCard(
    phone: Phone,
    onClick: () -> Unit
) {
    val thumb = remember(phone.frontPhoto) { ImageUtils.decodeBase64ToImageBitmap(phone.frontPhoto) }
    val statusColor = when (phone.stockStatus) {
        StockStatus.IN_STOCK.label -> StatusSuccess
        StockStatus.RESERVED.label -> StatusWarning
        StockStatus.IN_REPAIR.label -> StatusInfo
        else -> MaterialTheme.colorScheme.outline
    }
    val margin = phone.askingPriceAfn - phone.purchasePriceAfn

    SectionCard(
        modifier = Modifier
            .clickable(onClick = onClick)
            .testTag("phone_card_${phone.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                if (thumb != null) {
                    Image(
                        bitmap = thumb,
                        contentDescription = stringResource(R.string.cd_phone_front_photo),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.PhoneAndroid,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${phone.brand} ${phone.model}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "IMEI ${phone.imei}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(
                        text = phone.stockStatus,
                        containerColor = statusColor.copy(alpha = 0.16f),
                        contentColor = statusColor
                    )
                    StatusPill(
                        text = phone.condition,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = ShopFormatters.formatAfn(phone.askingPriceAfn),
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Cost ${ShopFormatters.formatAfn(phone.purchasePriceAfn)}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${if (margin >= 0) "+" else ""}${ShopFormatters.formatAfn(margin)}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    fontWeight = FontWeight.SemiBold,
                    color = if (margin >= 0) StatusSuccess else MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun PhoneDetailScreen(
    existingPhone: Phone?,
    defaultPartner: String,
    scannedCode: String?,
    onClearScannedCode: () -> Unit,
    onOpenScanner: () -> Unit,
    onSave: (Phone) -> Unit,
    onDelete: ((String) -> Unit)?,
    onSellPhone: ((Phone) -> Unit)?,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    var imei by remember(existingPhone?.id) { mutableStateOf(existingPhone?.imei.orEmpty()) }
    var model by remember(existingPhone?.id) { mutableStateOf(existingPhone?.model.orEmpty()) }
    var brand by remember(existingPhone?.id) { mutableStateOf(existingPhone?.brand ?: PhoneBrand.SAMSUNG.label) }
    var condition by remember(existingPhone?.id) { mutableStateOf(existingPhone?.condition ?: PhoneCondition.NEW.label) }
    var stockStatus by remember(existingPhone?.id) { mutableStateOf(existingPhone?.stockStatus ?: StockStatus.IN_STOCK.label) }
    var purchaseText by remember(existingPhone?.id) {
        mutableStateOf(existingPhone?.purchasePriceAfn?.takeIf { it > 0 }?.toLong()?.toString().orEmpty())
    }
    var askingText by remember(existingPhone?.id) {
        mutableStateOf(existingPhone?.askingPriceAfn?.takeIf { it > 0 }?.toLong()?.toString().orEmpty())
    }
    var partner by remember(existingPhone?.id) { mutableStateOf(existingPhone?.partner ?: defaultPartner) }
    var frontPhoto by remember(existingPhone?.id) { mutableStateOf(existingPhone?.frontPhoto) }
    var backPhoto by remember(existingPhone?.id) { mutableStateOf(existingPhone?.backPhoto) }
    var validationError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(scannedCode) {
        if (!scannedCode.isNullOrBlank()) {
            imei = scannedCode
            onClearScannedCode()
        }
    }

    val frontPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            frontPhoto = ImageUtils.encodeUriToThumbnailBase64(context, uri)
        }
    }
    val backPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            backPhoto = ImageUtils.encodeUriToThumbnailBase64(context, uri)
        }
    }

    val purchaseVal = purchaseText.toDoubleOrNull() ?: 0.0
    val askingVal = askingText.toDoubleOrNull() ?: 0.0
    val marginVal = askingVal - purchaseVal
    val imeiValid = ShopFormatters.isValidImeiLuhn(imei)

    Scaffold(
        topBar = {
            ShopTopBar(
                title = if (existingPhone == null) "Add Phone" else "Phone Details",
                subtitle = if (existingPhone == null) "New Inventory Unit" else "${existingPhone.brand} ${existingPhone.model}",
                onBack = onBack,
                actions = {
                    if (existingPhone != null && onDelete != null) {
                        IconButton(
                            onClick = { onDelete(existingPhone.id) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("delete_phone_button")
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete phone", tint = MaterialTheme.colorScheme.error)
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
            if (existingPhone != null && existingPhone.stockStatus != StockStatus.SOLD.label && onSellPhone != null) {
                Button(
                    onClick = { onSellPhone(existingPhone) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("sell_this_phone_button")
                ) {
                    Icon(Icons.Filled.PointOfSale, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Record Sale for This Phone")
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            SectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(
                            icon = Icons.Filled.PhoneAndroid,
                            tint = MaterialTheme.colorScheme.primary,
                            size = 36.dp,
                            iconSize = 18.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Device Identity & Specs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    if (imeiValid) {
                        StatusPill(
                            text = "IMEI Valid",
                            containerColor = StatusSuccess.copy(alpha = 0.16f),
                            contentColor = StatusSuccess
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = imei,
                        onValueChange = { imei = it },
                        label = { Text("IMEI / Serial *") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("phone_imei_input")
                    )
                    OutlinedButton(
                        onClick = onOpenScanner,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(56.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("scan_imei_button")
                    ) {
                        Icon(Icons.Filled.QrCodeScanner, contentDescription = stringResource(R.string.cd_scan_imei))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Scan")
                    }
                }
                if (imei.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (imeiValid) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = "Valid IMEI",
                                tint = StatusSuccess,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "15-digit IMEI Luhn checksum valid",
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusSuccess
                            )
                        } else {
                            Text(
                                "Enter 5–30 chars (15-digit Luhn recommended for standard IMEI)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = model,
                    onValueChange = { model = it },
                    label = { Text("Phone Model *") },
                    placeholder = { Text("e.g., Galaxy S24 Ultra 256GB") },
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("phone_model_input")
                )

                Spacer(modifier = Modifier.height(12.dp))
                OptionChipSelector(
                    label = "Brand",
                    options = PhoneBrand.entries.map { it.label },
                    selected = brand,
                    onSelect = { brand = it },
                    testTagPrefix = "brand"
                )

                Spacer(modifier = Modifier.height(12.dp))
                OptionChipSelector(
                    label = "Condition",
                    options = PhoneCondition.entries.map { it.label },
                    selected = condition,
                    onSelect = { condition = it },
                    testTagPrefix = "condition"
                )

                Spacer(modifier = Modifier.height(12.dp))
                OptionChipSelector(
                    label = "Stock Status",
                    options = StockStatus.entries.map { it.label },
                    selected = stockStatus,
                    onSelect = { stockStatus = it },
                    testTagPrefix = "stock_status"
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
                    Text("AFN Pricing & Partner", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = purchaseText,
                        onValueChange = { purchaseText = it },
                        label = { Text("Purchase (AFN)") },
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("phone_purchase_input")
                    )
                    OutlinedTextField(
                        value = askingText,
                        onValueChange = { askingText = it },
                        label = { Text("Asking (AFN)") },
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("phone_asking_input")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = (if (marginVal >= 0) StatusSuccess else MaterialTheme.colorScheme.error).copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Projected Margin",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = ShopFormatters.formatAfn(marginVal),
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            fontWeight = FontWeight.Bold,
                            color = if (marginVal >= 0) StatusSuccess else MaterialTheme.colorScheme.error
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
                        .testTag("phone_partner_input")
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(
                        icon = Icons.Filled.PhotoCamera,
                        tint = StatusInfo,
                        size = 36.dp,
                        iconSize = 18.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Front & Back Photos", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PhotoSlot(
                        label = "Front Photo",
                        base64 = frontPhoto,
                        contentDesc = stringResource(R.string.cd_phone_front_photo),
                        onPick = {
                            frontPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        onClear = { frontPhoto = null },
                        testTag = "pick_front_photo_button",
                        modifier = Modifier.weight(1f)
                    )
                    PhotoSlot(
                        label = "Back Photo",
                        base64 = backPhoto,
                        contentDesc = stringResource(R.string.cd_phone_back_photo),
                        onPick = {
                            backPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        onClear = { backPhoto = null },
                        testTag = "pick_back_photo_button",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (!validationError.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = validationError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    val cleanImei = imei.trim()
                    val cleanModel = model.trim()
                    val cleanPartner = partner.trim().ifBlank { defaultPartner }
                    when {
                        cleanImei.length < 5 -> validationError = "IMEI must be at least 5 characters."
                        cleanModel.isEmpty() -> validationError = "Phone model is required."
                        purchaseVal < 0 || askingVal < 0 -> validationError = "Prices cannot be negative."
                        else -> {
                            validationError = null
                            onSave(
                                (existingPhone ?: Phone()).copy(
                                    imei = cleanImei,
                                    model = cleanModel,
                                    brand = brand,
                                    condition = condition,
                                    stockStatus = stockStatus,
                                    purchasePriceAfn = purchaseVal,
                                    askingPriceAfn = askingVal,
                                    partner = cleanPartner,
                                    frontPhoto = frontPhoto,
                                    backPhoto = backPhoto
                                )
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_phone_button")
            ) {
                Text(if (existingPhone == null) "Save Phone to Stock" else "Update Phone")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PhotoSlot(
    label: String,
    base64: String?,
    contentDesc: String,
    onPick: () -> Unit,
    onClear: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val bmp = remember(base64) { ImageUtils.decodeBase64ToImageBitmap(base64) }
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(126.dp)
                .clickable(onClick = onPick)
                .testTag(testTag),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        ) {
            if (bmp != null) {
                Image(
                    bitmap = bmp,
                    contentDescription = contentDesc,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    IconBadge(
                        icon = Icons.Filled.AddAPhoto,
                        tint = MaterialTheme.colorScheme.primary,
                        size = 40.dp,
                        iconSize = 20.dp,
                        contentDescription = contentDesc
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        if (bmp != null) {
            TextButton(onClick = onClear, modifier = Modifier.minimumInteractiveComponentSize()) {
                Text("Remove", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

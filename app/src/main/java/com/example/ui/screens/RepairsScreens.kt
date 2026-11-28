package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.RepairJob
import com.example.data.RepairPaymentStatus
import com.example.data.RepairStatus
import com.example.data.ShopFormatters
import com.example.data.ShopUser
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
fun RepairsScreen(
    user: ShopUser?,
    repairs: List<RepairJob>,
    onOpenRepair: (String) -> Unit,
    onAddRepair: () -> Unit,
    onOpenAccountSettings: () -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf("All") }

    val filtered = remember(repairs, searchQuery, selectedStatus) {
        val q = searchQuery.trim().lowercase()
        repairs.filter { job ->
            val statusOk = selectedStatus == "All" || job.status == selectedStatus
            val queryOk = q.isEmpty() ||
                job.customer.lowercase().contains(q) ||
                job.phoneNumber.lowercase().contains(q) ||
                job.model.lowercase().contains(q) ||
                job.problem.lowercase().contains(q)
            statusOk && queryOk
        }
    }

    val openTicketsCount = repairs.count {
        it.status != RepairStatus.DELIVERED.label && it.status != RepairStatus.CANCELLED.label
    }
    val readyCount = repairs.count { it.status == RepairStatus.READY.label }
    val totalBalanceDue = repairs.sumOf { job ->
        val target = if (job.actualChargeAfn > 0) job.actualChargeAfn else job.estimatedChargeAfn
        maxOf(0.0, target - job.amountPaidAfn)
    }

    Scaffold(
        topBar = {
            ShopTopBar(
                title = "Repairs",
                subtitle = "$openTicketsCount active • ${repairs.size} total tickets"
            )
        },
        floatingActionButton = {
            if (user?.shopAccess != false) {
                FloatingActionButton(
                    onClick = onAddRepair,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("add_repair_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add repair job")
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
                if (repairs.isNotEmpty()) {
                    SectionCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconBadge(
                                    icon = Icons.Filled.Handyman,
                                    tint = StatusWarning,
                                    size = 36.dp,
                                    iconSize = 18.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Repair Bench Pipeline",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "$openTicketsCount in queue • $readyCount ready for pickup",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Balance Due",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = ShopFormatters.formatAfn(totalBalanceDue),
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    fontWeight = FontWeight.Bold,
                                    color = if (totalBalanceDue > 0) StatusWarning else StatusSuccess
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search customer, phone, model, issue...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("repairs_search_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (listOf("All") + RepairStatus.entries.map { it.label }).forEach { status ->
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
                if (filtered.isEmpty()) {
                    item {
                        EmptyStateBanner(
                            icon = Icons.Filled.Build,
                            title = if (repairs.isEmpty()) "No Repair Jobs Yet" else "No Matching Tickets",
                            subtitle = "Track customer phone repairs, problem diagnostics, AFN charges, and payments.",
                            actionLabel = "Create Repair Job",
                            onAction = onAddRepair
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { job ->
                        val statusColor = when (job.status) {
                            RepairStatus.READY.label, RepairStatus.DELIVERED.label -> StatusSuccess
                            RepairStatus.WAITING_PARTS.label -> StatusWarning
                            else -> StatusInfo
                        }
                        val charge = if (job.actualChargeAfn > 0) job.actualChargeAfn else job.estimatedChargeAfn
                        val balance = maxOf(0.0, charge - job.amountPaidAfn)
                        val paidProgress = if (charge > 0) (job.amountPaidAfn / charge).toFloat().coerceIn(0f, 1f) else 1f

                        SectionCard(
                            modifier = Modifier
                                .clickable { onOpenRepair(job.id) }
                                .testTag("repair_card_${job.id}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                IconBadge(
                                    icon = Icons.Filled.Build,
                                    tint = statusColor,
                                    size = 44.dp,
                                    iconSize = 22.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${job.model} • ${job.customer}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = job.phoneNumber,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = job.problem,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        StatusPill(
                                            text = job.status,
                                            containerColor = statusColor.copy(alpha = 0.16f),
                                            contentColor = statusColor
                                        )
                                        StatusPill(
                                            text = job.paymentStatus,
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = ShopFormatters.formatAfn(charge),
                                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = if (balance > 0) "Due ${ShopFormatters.formatAfn(balance)}" else "Settled",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (balance > 0) StatusWarning else StatusSuccess
                                    )
                                    if (job.phoneNumber.trim().length >= 3) {
                                        IconButton(
                                            onClick = {
                                                val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${job.phoneNumber.trim()}"))
                                                context.startActivity(dialIntent)
                                            },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(
                                                Icons.Filled.Call,
                                                contentDescription = "Call ${job.customer}",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                            if (charge > 0) {
                                Spacer(modifier = Modifier.height(8.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))
                                Spacer(modifier = Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { paidProgress },
                                    color = if (balance > 0) StatusWarning else StatusSuccess,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RepairDetailScreen(
    existingRepair: RepairJob?,
    defaultPartner: String,
    onSave: (RepairJob) -> Unit,
    onDelete: ((String) -> Unit)?,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    var customer by remember(existingRepair?.id) { mutableStateOf(existingRepair?.customer.orEmpty()) }
    var phoneNumber by remember(existingRepair?.id) { mutableStateOf(existingRepair?.phoneNumber.orEmpty()) }
    var model by remember(existingRepair?.id) { mutableStateOf(existingRepair?.model.orEmpty()) }
    var problem by remember(existingRepair?.id) { mutableStateOf(existingRepair?.problem.orEmpty()) }
    var status by remember(existingRepair?.id) { mutableStateOf(existingRepair?.status ?: RepairStatus.RECEIVED.label) }
    var paymentStatus by remember(existingRepair?.id) { mutableStateOf(existingRepair?.paymentStatus ?: RepairPaymentStatus.UNPAID.label) }
    var estimatedText by remember(existingRepair?.id) {
        mutableStateOf(existingRepair?.estimatedChargeAfn?.takeIf { it > 0 }?.toLong()?.toString().orEmpty())
    }
    var actualText by remember(existingRepair?.id) {
        mutableStateOf(existingRepair?.actualChargeAfn?.takeIf { it > 0 }?.toLong()?.toString().orEmpty())
    }
    var paidText by remember(existingRepair?.id) {
        mutableStateOf(existingRepair?.amountPaidAfn?.takeIf { it > 0 }?.toLong()?.toString().orEmpty())
    }
    var partner by remember(existingRepair?.id) { mutableStateOf(existingRepair?.partner ?: defaultPartner) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val estimatedVal = estimatedText.toDoubleOrNull() ?: 0.0
    val actualVal = actualText.toDoubleOrNull() ?: 0.0
    val paidVal = paidText.toDoubleOrNull() ?: 0.0
    val targetCharge = if (actualVal > 0) actualVal else estimatedVal
    val remaining = maxOf(0.0, targetCharge - paidVal)
    val collectionProgress = if (targetCharge > 0) (paidVal / targetCharge).toFloat().coerceIn(0f, 1f) else 1f

    Scaffold(
        topBar = {
            ShopTopBar(
                title = if (existingRepair == null) "New Repair Job" else "Repair Details",
                subtitle = existingRepair?.customer ?: "Bench Ticket",
                onBack = onBack,
                actions = {
                    if (existingRepair != null && onDelete != null) {
                        IconButton(
                            onClick = { onDelete(existingRepair.id) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("delete_repair_button")
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete repair", tint = MaterialTheme.colorScheme.error)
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
                        icon = Icons.Filled.Person,
                        tint = MaterialTheme.colorScheme.primary,
                        size = 36.dp,
                        iconSize = 18.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Customer & Device", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = customer,
                    onValueChange = { customer = it },
                    label = { Text("Customer Name *") },
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("repair_customer_input")
                )

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = { phoneNumber = it },
                        label = { Text("Customer Phone Number *") },
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("repair_phone_input")
                    )
                    if (phoneNumber.trim().length >= 3) {
                        OutlinedButton(
                            onClick = {
                                val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${phoneNumber.trim()}"))
                                context.startActivity(dialIntent)
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(56.dp)
                                .minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = "Dial customer")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = model,
                    onValueChange = { model = it },
                    label = { Text("Device Model *") },
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("repair_model_input")
                )

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = problem,
                    onValueChange = { problem = it },
                    label = { Text("Problem Description *") },
                    shape = RoundedCornerShape(14.dp),
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("repair_problem_input")
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(
                        icon = Icons.Filled.Build,
                        tint = StatusInfo,
                        size = 36.dp,
                        iconSize = 18.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Bench Status & Workflow", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(12.dp))
                OptionChipSelector(
                    label = "Repair Status",
                    options = RepairStatus.entries.map { it.label },
                    selected = status,
                    onSelect = { status = it },
                    testTagPrefix = "repair_status"
                )

                Spacer(modifier = Modifier.height(12.dp))
                OptionChipSelector(
                    label = "Repair Payment Status",
                    options = RepairPaymentStatus.entries.map { it.label },
                    selected = paymentStatus,
                    onSelect = { paymentStatus = it },
                    testTagPrefix = "repair_payment_status"
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(
                        icon = Icons.Filled.Payments,
                        tint = StatusSuccess,
                        size = 36.dp,
                        iconSize = 18.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("AFN Billing & Collection", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = estimatedText,
                        onValueChange = { estimatedText = it },
                        label = { Text("Est. (AFN)") },
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("repair_estimated_input")
                    )
                    OutlinedTextField(
                        value = actualText,
                        onValueChange = { actualText = it },
                        label = { Text("Actual (AFN)") },
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("repair_actual_input")
                    )
                    OutlinedTextField(
                        value = paidText,
                        onValueChange = { paidText = it },
                        label = { Text("Paid (AFN)") },
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("repair_paid_input")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = (if (remaining > 0) StatusWarning else StatusSuccess).copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Remaining Balance", style = MaterialTheme.typography.labelLarge)
                            Text(
                                text = ShopFormatters.formatAfn(remaining),
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                fontWeight = FontWeight.Bold,
                                color = if (remaining > 0) StatusWarning else StatusSuccess
                            )
                        }
                        if (targetCharge > 0) {
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { collectionProgress },
                                color = if (remaining > 0) StatusWarning else StatusSuccess,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(999.dp))
                            )
                        }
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
                        .testTag("repair_partner_input")
                )
            }

            if (!validationError.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(validationError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    val c = customer.trim()
                    val p = phoneNumber.trim()
                    val m = model.trim()
                    val prob = problem.trim()
                    val part = partner.trim().ifBlank { defaultPartner }
                    when {
                        c.isEmpty() -> validationError = "Customer name is required."
                        p.length < 3 -> validationError = "Phone number must be at least 3 characters."
                        m.isEmpty() -> validationError = "Device model is required."
                        prob.isEmpty() -> validationError = "Problem description is required."
                        estimatedVal < 0 || actualVal < 0 || paidVal < 0 -> validationError = "Amounts cannot be negative."
                        else -> {
                            validationError = null
                            onSave(
                                (existingRepair ?: RepairJob()).copy(
                                    partner = part,
                                    customer = c,
                                    phoneNumber = p,
                                    model = m,
                                    problem = prob,
                                    status = status,
                                    paymentStatus = paymentStatus,
                                    estimatedChargeAfn = estimatedVal,
                                    actualChargeAfn = actualVal,
                                    amountPaidAfn = paidVal
                                )
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_repair_button")
            ) {
                Text(if (existingRepair == null) "Save Repair Job" else "Update Repair Job")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

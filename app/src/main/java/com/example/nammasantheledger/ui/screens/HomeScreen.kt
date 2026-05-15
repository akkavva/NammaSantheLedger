package com.example.nammasantheledger.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nammasantheledger.data.Customer
import com.example.nammasantheledger.ui.theme.*
import com.example.nammasantheledger.viewmodel.LedgerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: LedgerViewModel,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToAddTransaction: (Int, String) -> Unit
) {
    val customers by viewModel.customers.collectAsState()
    val customerBalances by viewModel.customerBalances.collectAsState()
    val totalOutstanding by viewModel.totalOutstanding.collectAsState()
    val todaysSales by viewModel.todaysSales.collectAsState()
    val todaysPayments by viewModel.todaysPayments.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    var showAddCustomerDialog by remember { mutableStateOf(false) }
    var showSelectCustomerDialog by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        viewModel.refreshAll()
    }
    val balanceMap = remember(customerBalances) {
        customerBalances.associate { it.customerId to it.balance }
    }

    Scaffold(
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SmallFloatingActionButton(
                    onClick = {
                        if (customers.isEmpty()) showAddCustomerDialog = true
                        else showSelectCustomerDialog = true
                    },
                    containerColor = UdariRed
                ) { Icon(Icons.Default.Add, contentDescription = null, tint = Color.White) }

                FloatingActionButton(
                    onClick = { showAddCustomerDialog = true },
                    containerColor = SaffronOrange
                ) { Icon(Icons.Default.PersonAdd, contentDescription = null, tint = Color.White) }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            item {
                Box(modifier = Modifier.fillMaxWidth().background(SaffronOrange).padding(20.dp)) {
                    Column {
                        Text("🏪 Namma-Santhe Ledger", color = Color.White, fontSize = 16.sp)
                        Spacer(Modifier.height(10.dp))
                        Text("Total Pending Dues", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                        Text("₹%.2f".format(totalOutstanding), color = Color.White, fontSize = 44.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Surface(color = Color.Black.copy(alpha = 0.2f), shape = RoundedCornerShape(6.dp)) {
                            Text(
                                "Today: Sold ₹%.2f  |  Received ₹%.2f".format(todaysSales, todaysPayments),
                                color = Color.White, fontSize = 13.sp, modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    placeholder = { Text("Search customer by name…") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                Icon(Icons.Default.Clear, null)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            }
            item {
                Text("Customers (${customers.size})",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp))
            }
            if (customers.isEmpty()) {
                item {
                    Column(modifier = Modifier.fillMaxWidth().padding(48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🏪", fontSize = 52.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("No customers yet!\nTap ➕ to add your first customer.", color = TextSecondary, textAlign = TextAlign.Center)
                    }
                }
            }
            items(customers, key = { it.id }) { customer ->
                CustomerRow(
                    customer = customer,
                    balance = balanceMap[customer.id] ?: 0.0,
                    onClick = { onNavigateToDetail(customer.id) },
                    onAddClick = { onNavigateToAddTransaction(customer.id, customer.name) },
                    onDeleteClick = { viewModel.deleteCustomer(customer) }
                )
            }
        }
    }

    if (showAddCustomerDialog) {
        AddCustomerDialog(
            onDismiss = { showAddCustomerDialog = false },
            onAdd = { name, phone ->
                viewModel.addCustomer(name, phone) { newId ->
                    showAddCustomerDialog = false
                    onNavigateToAddTransaction(newId.toInt(), name)
                }
            }
        )
    }

    if (showSelectCustomerDialog) {
        AlertDialog(
            onDismissRequest = { showSelectCustomerDialog = false },
            title = { Text("Select Customer") },
            text = {
                LazyColumn {
                    items(customers) { c ->
                        Text(c.name,
                            modifier = Modifier.fillMaxWidth()
                                .clickable { showSelectCustomerDialog = false; onNavigateToAddTransaction(c.id, c.name) }
                                .padding(vertical = 12.dp), fontSize = 16.sp)
                        HorizontalDivider()
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { showSelectCustomerDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun CustomerRow(customer: Customer, balance: Double, onClick: () -> Unit, onAddClick: () -> Unit, onDeleteClick: () -> Unit) {
    var showDelete by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp).clickable { onClick() },
        shape = RoundedCornerShape(10.dp), elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(44.dp).background(SaffronLight.copy(alpha = 0.3f), CircleShape), contentAlignment = Alignment.Center) {
                Text(customer.name.first().uppercase(), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = SaffronOrange)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(customer.name, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                if (customer.phone.isNotBlank()) Text("📞 ${customer.phone}", fontSize = 12.sp, color = TextSecondary)
                Text(
                    if (balance > 0) "Due: ₹%.2f".format(balance) else "✓ Settled",
                    fontSize = 14.sp, fontWeight = FontWeight.Medium,
                    color = if (balance > 0) UdariRed else PaymentGreen
                )
            }
            IconButton(onClick = onAddClick) { Icon(Icons.Default.AddCircleOutline, null, tint = SaffronOrange) }
            IconButton(onClick = { showDelete = true }) { Icon(Icons.Default.DeleteOutline, null, tint = TextSecondary) }
        }
    }
    if (showDelete) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("Delete ${customer.name}?") },
            text = { Text("All their transactions will also be deleted.") },
            confirmButton = { TextButton(onClick = { showDelete = false; onDeleteClick() }) { Text("Delete", color = UdariRed) } },
            dismissButton = { TextButton(onClick = { showDelete = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun AddCustomerDialog(onDismiss: () -> Unit, onAdd: (String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("➕ Add New Customer") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Customer Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone (for WhatsApp)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = { Button(onClick = { if (name.isNotBlank()) onAdd(name, phone) }, enabled = name.isNotBlank()) { Text("Add Customer") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
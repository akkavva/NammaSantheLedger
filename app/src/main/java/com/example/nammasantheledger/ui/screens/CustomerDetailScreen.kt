package com.example.nammasantheledger.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nammasantheledger.data.Transaction
import com.example.nammasantheledger.data.TransactionType
import com.example.nammasantheledger.ui.theme.*
import com.example.nammasantheledger.viewmodel.LedgerViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerDetailScreen(
    customerId: Int,
    viewModel: LedgerViewModel,
    onBack: () -> Unit,
    onAddTransaction: (Int, String) -> Unit
) {
    val context = LocalContext.current
    val customer by viewModel.selectedCustomer.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val balance by viewModel.customerBalance.collectAsState()

    LaunchedEffect(customerId) {
        viewModel.loadCustomerDetail(customerId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(customer?.name ?: "Ledger", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SaffronOrange)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        if (customer?.phone?.isNotBlank() == true) {
                            Text("📞 ${customer?.phone}", fontSize = 13.sp, color = TextSecondary)
                            Spacer(Modifier.height(6.dp))
                        }
                        Text(
                            if (balance > 0) "Total Due (Udari)" else "Balance",
                            fontSize = 13.sp, color = TextSecondary
                        )
                        Text(
                            "₹%.2f".format(balance),
                            fontSize = 38.sp, fontWeight = FontWeight.Bold,
                            color = if (balance > 0) UdariRed else PaymentGreen
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onAddTransaction(customerId, customer?.name ?: "") },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = SaffronOrange)
                            ) { Text("+ Add Entry") }

                            Button(
                                onClick = {
                                    val phone = customer?.phone ?: ""
                                    val name = customer?.name ?: "Customer"
                                    if (balance <= 0) return@Button
                                    val message = "🙏 Namaskara $name avare,\n\nNamma Santhe Ledger reminder:\nನಿಮ್ಮ ಉದಾರಿ (Due): ₹%.2f\n\nPlease pay when convenient.\n- Namma Santhe Ledger".format(balance)
                                    val formatted = phone.replace(" ", "").replace("-", "").let {
                                        if (!it.startsWith("+91") && it.length == 10) "+91$it" else it
                                    }
                                    if (formatted.length >= 10) {
                                        try {
                                            context.startActivity(Intent(Intent.ACTION_VIEW).apply {
                                                data = Uri.parse("https://api.whatsapp.com/send?phone=$formatted&text=${Uri.encode(message)}")
                                                setPackage("com.whatsapp")
                                            })
                                        } catch (e: Exception) {
                                            context.startActivity(Intent(Intent.ACTION_VIEW).apply {
                                                data = Uri.parse("sms:$formatted")
                                                putExtra("sms_body", message)
                                            })
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                                enabled = balance > 0 && customer?.phone?.isNotBlank() == true
                            ) { Text("📲 WhatsApp") }
                        }
                        if (customer?.phone?.isBlank() == true && balance > 0) {
                            Text(
                                "Add phone number to enable WhatsApp reminder",
                                fontSize = 11.sp, color = TextSecondary,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    "Transaction History",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            if (transactions.isEmpty()) {
                item {
                    Text(
                        "No transactions yet.\nTap '+ Add Entry' to add the first one!",
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        color = TextSecondary, textAlign = TextAlign.Center
                    )
                }
            }

            items(transactions, key = { it.id }) { txn ->
                TransactionRow(txn = txn, onDelete = { viewModel.deleteTransaction(txn) })
            }
        }
    }
}

@Composable
fun TransactionRow(txn: Transaction, onDelete: () -> Unit) {
    val isUdari = txn.type == TransactionType.UDARI
    val dateStr = remember(txn.date) {
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(txn.date))
    }
    var showDelete by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 3.dp),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    if (isUdari) "↑ UDARI (Credit Given)" else "↓ PAYMENT (Received)",
                    fontSize = 13.sp, fontWeight = FontWeight.Medium,
                    color = if (isUdari) UdariRed else PaymentGreen
                )
                if (txn.note.isNotBlank()) Text(txn.note, fontSize = 12.sp, color = TextSecondary)
                Text(dateStr, fontSize = 11.sp, color = TextSecondary)
            }
            Text(
                if (isUdari) "-₹%.2f".format(txn.amount) else "+₹%.2f".format(txn.amount),
                fontSize = 18.sp, fontWeight = FontWeight.Bold,
                color = if (isUdari) UdariRed else PaymentGreen
            )
            IconButton(onClick = { showDelete = true }) {
                Icon(Icons.Default.DeleteOutline, null, tint = TextSecondary)
            }
        }
    }

    if (showDelete) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("Delete transaction?") },
            text = { Text("Delete ₹%.2f %s?".format(txn.amount, txn.type)) },
            confirmButton = {
                TextButton(onClick = { showDelete = false; onDelete() }) {
                    Text("Delete", color = UdariRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDelete = false }) { Text("Cancel") }
            }
        )
    }
}
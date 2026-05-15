package com.example.nammasantheledger.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nammasantheledger.ui.theme.*
import com.example.nammasantheledger.viewmodel.LedgerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    customerId: Int,
    customerName: String,
    viewModel: LedgerViewModel,
    onDone: () -> Unit
) {
    val balance by viewModel.customerBalance.collectAsState()
    var amountStr by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }
    var snackMsg by remember { mutableStateOf("") }

    LaunchedEffect(customerId) {
        viewModel.loadCustomerDetail(customerId)
    }

    LaunchedEffect(snackMsg) {
        if (snackMsg.isNotEmpty()) {
            snackbarHostState.showSnackbar(snackMsg)
            snackMsg = ""
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(customerName, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SaffronOrange)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(modifier = Modifier.fillMaxWidth().background(SaffronOrange.copy(alpha = 0.1f))) {
                Text(
                    text = if (balance > 0.0) "Current Due: ₹%.2f".format(balance) else "No pending dues",
                    modifier = Modifier.padding(12.dp),
                    color = if (balance > 0.0) UdariRed else PaymentGreen,
                    fontWeight = FontWeight.Medium
                )
            }

            Text(
                text = if (amountStr.isEmpty()) "₹0" else "₹$amountStr",
                fontSize = 54.sp, fontWeight = FontWeight.Bold,
                color = SaffronOrange, modifier = Modifier.padding(vertical = 16.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf("50", "100", "200", "500").forEach { q ->
                    SuggestionChip(onClick = { amountStr = q }, label = { Text("₹$q") })
                }
            }

            Spacer(Modifier.height(8.dp))

            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf(".", "0", "⌫")
            )

            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    row.forEach { key ->
                        OutlinedButton(
                            onClick = {
                                when (key) {
                                    "⌫" -> { if (amountStr.isNotEmpty()) amountStr = amountStr.dropLast(1) }
                                    "." -> { if (!amountStr.contains(".")) amountStr += "." }
                                    else -> {
                                        if (amountStr == "0") amountStr = key
                                        else {
                                            val dec = amountStr.substringAfter(".", "")
                                            if (!amountStr.contains(".") || dec.length < 2) {
                                                if (amountStr.length < 7) amountStr += key
                                            }
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f).height(60.dp),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, SaffronOrange.copy(alpha = 0.4f))
                        ) {
                            if (key == "⌫") {
                                Icon(Icons.Default.Backspace, null, tint = SaffronOrange)
                            } else {
                                Text(key, fontSize = 22.sp, fontWeight = FontWeight.Medium, color = SaffronOrange, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
            }

            OutlinedTextField(
                value = note, onValueChange = { note = it },
                label = { Text("Note (optional)") }, singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)
            )

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        val amt = amountStr.toDoubleOrNull()
                        if (amt == null || amt <= 0.0) snackMsg = "Enter a valid amount"
                        else { viewModel.addUdari(customerId, amt, note); onDone() }
                    },
                    modifier = Modifier.weight(1f).height(58.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = UdariRed)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("⬆ UDARI", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Give Credit", fontSize = 11.sp)
                    }
                }

                Button(
                    onClick = {
                        val amt = amountStr.toDoubleOrNull()
                        if (amt == null || amt <= 0.0) snackMsg = "Enter a valid amount"
                        else { viewModel.addPayment(customerId, amt, note); onDone() }
                    },
                    modifier = Modifier.weight(1f).height(58.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PaymentGreen)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("⬇ PAYMENT", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Received", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
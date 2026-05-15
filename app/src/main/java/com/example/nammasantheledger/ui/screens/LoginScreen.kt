package com.example.nammasantheledger.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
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
import com.example.nammasantheledger.ui.theme.*

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("santhe_prefs", Context.MODE_PRIVATE)

    // Check if PIN is already set
    val savedPin = prefs.getString("user_pin", null)
    val isFirstTime = savedPin == null

    var enteredPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var isConfirming by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var step by remember { mutableStateOf(if (isFirstTime) "set" else "enter") }

    // step = "set"     → first time, set new PIN
    // step = "confirm" → confirm the new PIN
    // step = "enter"   → returning user, enter PIN

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SaffronOrange),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {

            // App Logo / Title
            Text("🏪", fontSize = 60.sp)
            Spacer(Modifier.height(8.dp))
            Text(
                "Namma-Santhe Ledger",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                "Digital Khata for Vendors",
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.8f)
            )

            Spacer(Modifier.height(40.dp))

            // Instruction text
            Text(
                text = when (step) {
                    "set" -> "Set a 4-digit PIN to secure your ledger"
                    "confirm" -> "Confirm your PIN"
                    else -> "Enter your PIN to continue"
                },
                color = Color.White,
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(24.dp))

            // PIN dots display
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                val currentPin = if (step == "confirm") confirmPin else enteredPin
                repeat(4) { index ->
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .background(
                                color = if (index < currentPin.length) Color.White
                                else Color.White.copy(alpha = 0.3f),
                                shape = CircleShape
                            )
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Error message
            if (errorMessage.isNotEmpty()) {
                Text(
                    text = errorMessage,
                    color = Color.Yellow,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(24.dp))

            // Number Keypad
            val keys = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("", "0", "⌫")
            )

            keys.forEach { row ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(vertical = 6.dp)
                ) {
                    row.forEach { key ->
                        if (key.isEmpty()) {
                            Spacer(Modifier.size(72.dp))
                        } else {
                            OutlinedButton(
                                onClick = {
                                    errorMessage = ""
                                    val currentPin = if (step == "confirm") confirmPin else enteredPin

                                    if (key == "⌫") {
                                        // Backspace
                                        if (step == "confirm") {
                                            if (confirmPin.isNotEmpty())
                                                confirmPin = confirmPin.dropLast(1)
                                        } else {
                                            if (enteredPin.isNotEmpty())
                                                enteredPin = enteredPin.dropLast(1)
                                        }
                                    } else if (currentPin.length < 4) {
                                        // Add digit
                                        if (step == "confirm") {
                                            confirmPin += key
                                            // Auto-check when 4 digits entered
                                            if (confirmPin.length == 4) {
                                                if (confirmPin == enteredPin) {
                                                    // Save PIN and login
                                                    prefs.edit().putString("user_pin", confirmPin).apply()
                                                    onLoginSuccess()
                                                } else {
                                                    errorMessage = "PINs don't match! Try again."
                                                    enteredPin = ""
                                                    confirmPin = ""
                                                    step = "set"
                                                }
                                            }
                                        } else {
                                            enteredPin += key
                                            // Auto-check when 4 digits entered
                                            if (enteredPin.length == 4) {
                                                when (step) {
                                                    "set" -> {
                                                        // Move to confirm step
                                                        step = "confirm"
                                                    }
                                                    "enter" -> {
                                                        // Check PIN
                                                        if (enteredPin == savedPin) {
                                                            onLoginSuccess()
                                                        } else {
                                                            errorMessage = "Wrong PIN! Try again."
                                                            enteredPin = ""
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier.size(72.dp),
                                shape = CircleShape,
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = Color.White
                                ),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.5.dp, Color.White.copy(alpha = 0.6f)
                                )
                            ) {
                                if (key == "⌫") {
                                    Icon(
                                        Icons.Default.Backspace,
                                        contentDescription = "Backspace",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else {
                                    Text(
                                        key,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.White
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
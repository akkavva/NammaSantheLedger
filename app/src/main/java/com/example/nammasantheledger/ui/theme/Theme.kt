package com.example.nammasantheledger.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val SaffronOrange = Color(0xFFE65100)
val SaffronLight  = Color(0xFFFF8A65)
val UdariRed      = Color(0xFFC62828)
val PaymentGreen  = Color(0xFF2E7D32)
val TextSecondary = Color(0xFF757575)
val WhatsAppGreen = Color(0xFF25D366)

private val AppColors = lightColorScheme(
    primary = SaffronOrange,
    onPrimary = Color.White,
    primaryContainer = SaffronLight,
    secondary = PaymentGreen,
    onSecondary = Color.White,
    background = Color(0xFFF5F5F5),
    surface = Color.White,
    onBackground = Color(0xFF212121),
    onSurface = Color(0xFF212121),
    error = UdariRed
)

@Composable
fun NammaSantheLedgerTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = AppColors, content = content)
}
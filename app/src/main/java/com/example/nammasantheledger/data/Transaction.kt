package com.example.nammasantheledger.data

data class Transaction(
    val id: Int = 0,
    val customerId: Int,
    val amount: Double,
    val type: String,
    val note: String = "",
    val date: Long = System.currentTimeMillis()
)

object TransactionType {
    const val UDARI = "UDARI"
    const val PAYMENT = "PAYMENT"
}

data class CustomerBalance(val customerId: Int, val balance: Double)
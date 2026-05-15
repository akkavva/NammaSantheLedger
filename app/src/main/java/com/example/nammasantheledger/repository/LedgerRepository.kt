package com.example.nammasantheledger.repository

import android.content.Context
import com.example.nammasantheledger.data.*
import java.util.Calendar

class LedgerRepository(context: Context) {

    private val db = LedgerDatabase.getInstance(context)

    fun getAllCustomers() = db.getAllCustomers()
    fun searchCustomers(query: String) = db.searchCustomers(query)
    fun getCustomerById(id: Int) = db.getCustomerById(id)
    fun getTotalOutstanding() = db.getTotalOutstanding()
    fun getAllCustomerBalances() = db.getAllCustomerBalances()
    fun getTransactionsForCustomer(id: Int) = db.getTransactionsForCustomer(id)
    fun getBalanceForCustomer(id: Int) = db.getBalanceForCustomer(id)

    private fun startOfToday() = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    fun getTodaysSales() = db.getTodaysSales(startOfToday())
    fun getTodaysPayments() = db.getTodaysPayments(startOfToday())

    fun addCustomer(name: String, phone: String) = db.insertCustomer(name.trim(), phone.trim())
    fun deleteCustomer(id: Int) = db.deleteCustomer(id)
    fun addUdari(customerId: Int, amount: Double, note: String) =
        db.insertTransaction(customerId, amount, TransactionType.UDARI, note)
    fun addPayment(customerId: Int, amount: Double, note: String) =
        db.insertTransaction(customerId, amount, TransactionType.PAYMENT, note)
    fun deleteTransaction(id: Int) = db.deleteTransaction(id)
}
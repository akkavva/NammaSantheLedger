package com.example.nammasantheledger.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.nammasantheledger.data.Customer
import com.example.nammasantheledger.data.CustomerBalance
import com.example.nammasantheledger.data.Transaction
import com.example.nammasantheledger.repository.LedgerRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LedgerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LedgerRepository(application)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _customers = MutableStateFlow<List<Customer>>(emptyList())
    val customers: StateFlow<List<Customer>> = _customers.asStateFlow()

    private val _customerBalances = MutableStateFlow<List<CustomerBalance>>(emptyList())
    val customerBalances: StateFlow<List<CustomerBalance>> = _customerBalances.asStateFlow()

    private val _totalOutstanding = MutableStateFlow(0.0)
    val totalOutstanding: StateFlow<Double> = _totalOutstanding.asStateFlow()

    private val _todaysSales = MutableStateFlow(0.0)
    val todaysSales: StateFlow<Double> = _todaysSales.asStateFlow()

    private val _todaysPayments = MutableStateFlow(0.0)
    val todaysPayments: StateFlow<Double> = _todaysPayments.asStateFlow()

    private val _selectedCustomer = MutableStateFlow<Customer?>(null)
    val selectedCustomer: StateFlow<Customer?> = _selectedCustomer.asStateFlow()

    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions.asStateFlow()

    private val _customerBalance = MutableStateFlow(0.0)
    val customerBalance: StateFlow<Double> = _customerBalance.asStateFlow()

    init {
        refreshAll()
    }

    fun refreshAll() {
        viewModelScope.launch(Dispatchers.IO) {
            val query = _searchQuery.value
            val customers = if (query.isBlank()) repository.getAllCustomers()
            else repository.searchCustomers(query)
            _customers.value = customers
            _customerBalances.value = repository.getAllCustomerBalances()
            _totalOutstanding.value = repository.getTotalOutstanding()
            _todaysSales.value = repository.getTodaysSales()
            _todaysPayments.value = repository.getTodaysPayments()
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        refreshAll()
    }

    fun loadCustomerDetail(customerId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            _selectedCustomer.value = repository.getCustomerById(customerId)
            _transactions.value = repository.getTransactionsForCustomer(customerId)
            _customerBalance.value = repository.getBalanceForCustomer(customerId)
        }
    }

    fun addCustomer(name: String, phone: String, onSuccess: (Long) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val id = repository.addCustomer(name, phone)
            refreshAll()
            withContext(Dispatchers.Main) { onSuccess(id) }
        }
    }

    fun deleteCustomer(customer: Customer) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteCustomer(customer.id)
            refreshAll()
        }
    }

    fun addUdari(customerId: Int, amount: Double, note: String = "") {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addUdari(customerId, amount, note)
            refreshAll()
            loadCustomerDetail(customerId)
        }
    }

    fun addPayment(customerId: Int, amount: Double, note: String = "") {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addPayment(customerId, amount, note)
            refreshAll()
            loadCustomerDetail(customerId)
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteTransaction(transaction.id)
            loadCustomerDetail(transaction.customerId)
            refreshAll()
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(
                modelClass: Class<T>,
                extras: androidx.lifecycle.viewmodel.CreationExtras
            ): T {
                val application = extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!
                return LedgerViewModel(application) as T
            }
        }
    }
}
package com.example.nammasantheledger.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.content.ContentValues
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class LedgerDatabase(context: Context) : SQLiteOpenHelper(context, "namma_santhe_db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE customers (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                phone TEXT DEFAULT '',
                createdAt INTEGER DEFAULT 0
            )
        """)
        db.execSQL("""
            CREATE TABLE transactions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                customerId INTEGER NOT NULL,
                amount REAL NOT NULL,
                type TEXT NOT NULL,
                note TEXT DEFAULT '',
                date INTEGER DEFAULT 0,
                FOREIGN KEY(customerId) REFERENCES customers(id) ON DELETE CASCADE
            )
        """)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS transactions")
        db.execSQL("DROP TABLE IF EXISTS customers")
        onCreate(db)
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    // ── CUSTOMER OPERATIONS ────────────────────────────────────

    fun insertCustomer(name: String, phone: String): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("name", name)
            put("phone", phone)
            put("createdAt", System.currentTimeMillis())
        }
        return db.insert("customers", null, values)
    }

    fun deleteCustomer(id: Int) {
        writableDatabase.delete("customers", "id=?", arrayOf(id.toString()))
    }

    fun getAllCustomers(): List<Customer> {
        val list = mutableListOf<Customer>()
        val cursor = readableDatabase.rawQuery("SELECT * FROM customers ORDER BY name ASC", null)
        while (cursor.moveToNext()) {
            list.add(Customer(
                id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                name = cursor.getString(cursor.getColumnIndexOrThrow("name")),
                phone = cursor.getString(cursor.getColumnIndexOrThrow("phone")),
                createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("createdAt"))
            ))
        }
        cursor.close()
        return list
    }

    fun searchCustomers(query: String): List<Customer> {
        val list = mutableListOf<Customer>()
        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM customers WHERE name LIKE ? ORDER BY name ASC",
            arrayOf("%$query%")
        )
        while (cursor.moveToNext()) {
            list.add(Customer(
                id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                name = cursor.getString(cursor.getColumnIndexOrThrow("name")),
                phone = cursor.getString(cursor.getColumnIndexOrThrow("phone")),
                createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("createdAt"))
            ))
        }
        cursor.close()
        return list
    }

    fun getCustomerById(id: Int): Customer? {
        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM customers WHERE id=?", arrayOf(id.toString())
        )
        val customer = if (cursor.moveToFirst()) Customer(
            id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
            name = cursor.getString(cursor.getColumnIndexOrThrow("name")),
            phone = cursor.getString(cursor.getColumnIndexOrThrow("phone")),
            createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("createdAt"))
        ) else null
        cursor.close()
        return customer
    }

    // ── TRANSACTION OPERATIONS ─────────────────────────────────

    fun insertTransaction(customerId: Int, amount: Double, type: String, note: String): Long {
        val values = ContentValues().apply {
            put("customerId", customerId)
            put("amount", amount)
            put("type", type)
            put("note", note)
            put("date", System.currentTimeMillis())
        }
        return writableDatabase.insert("transactions", null, values)
    }

    fun deleteTransaction(id: Int) {
        writableDatabase.delete("transactions", "id=?", arrayOf(id.toString()))
    }

    fun getTransactionsForCustomer(customerId: Int): List<Transaction> {
        val list = mutableListOf<Transaction>()
        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM transactions WHERE customerId=? ORDER BY date DESC",
            arrayOf(customerId.toString())
        )
        while (cursor.moveToNext()) {
            list.add(Transaction(
                id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                customerId = cursor.getInt(cursor.getColumnIndexOrThrow("customerId")),
                amount = cursor.getDouble(cursor.getColumnIndexOrThrow("amount")),
                type = cursor.getString(cursor.getColumnIndexOrThrow("type")),
                note = cursor.getString(cursor.getColumnIndexOrThrow("note")),
                date = cursor.getLong(cursor.getColumnIndexOrThrow("date"))
            ))
        }
        cursor.close()
        return list
    }

    // ── BALANCE CALCULATIONS ───────────────────────────────────

    fun getBalanceForCustomer(customerId: Int): Double {
        val cursor = readableDatabase.rawQuery("""
            SELECT 
                COALESCE(SUM(CASE WHEN type='UDARI' THEN amount ELSE 0 END), 0) -
                COALESCE(SUM(CASE WHEN type='PAYMENT' THEN amount ELSE 0 END), 0)
            FROM transactions WHERE customerId=?
        """, arrayOf(customerId.toString()))
        val balance = if (cursor.moveToFirst()) cursor.getDouble(0) else 0.0
        cursor.close()
        return balance
    }

    fun getTotalOutstanding(): Double {
        val cursor = readableDatabase.rawQuery("""
            SELECT 
                COALESCE(SUM(CASE WHEN type='UDARI' THEN amount ELSE 0 END), 0) -
                COALESCE(SUM(CASE WHEN type='PAYMENT' THEN amount ELSE 0 END), 0)
            FROM transactions
        """, null)
        val total = if (cursor.moveToFirst()) cursor.getDouble(0) else 0.0
        cursor.close()
        return total
    }

    fun getTodaysSales(startOfDay: Long): Double {
        val cursor = readableDatabase.rawQuery(
            "SELECT COALESCE(SUM(amount),0) FROM transactions WHERE type='UDARI' AND date>=?",
            arrayOf(startOfDay.toString())
        )
        val total = if (cursor.moveToFirst()) cursor.getDouble(0) else 0.0
        cursor.close()
        return total
    }

    fun getTodaysPayments(startOfDay: Long): Double {
        val cursor = readableDatabase.rawQuery(
            "SELECT COALESCE(SUM(amount),0) FROM transactions WHERE type='PAYMENT' AND date>=?",
            arrayOf(startOfDay.toString())
        )
        val total = if (cursor.moveToFirst()) cursor.getDouble(0) else 0.0
        cursor.close()
        return total
    }

    fun getAllCustomerBalances(): List<CustomerBalance> {
        val list = mutableListOf<CustomerBalance>()
        val cursor = readableDatabase.rawQuery("""
            SELECT customerId,
                COALESCE(SUM(CASE WHEN type='UDARI' THEN amount ELSE 0 END),0) -
                COALESCE(SUM(CASE WHEN type='PAYMENT' THEN amount ELSE 0 END),0) AS balance
            FROM transactions GROUP BY customerId
        """, null)
        while (cursor.moveToNext()) {
            list.add(CustomerBalance(
                customerId = cursor.getInt(0),
                balance = cursor.getDouble(1)
            ))
        }
        cursor.close()
        return list
    }

    companion object {
        @Volatile private var INSTANCE: LedgerDatabase? = null
        fun getInstance(context: Context): LedgerDatabase {
            return INSTANCE ?: synchronized(this) {
                LedgerDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
package com.example.projetofinalcardapio.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.projetofinalcardapio.model.Expense
import com.example.projetofinalcardapio.model.Person

class CardapioDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "cardapio.db"
        private const val DATABASE_VERSION = 3

        private const val TABLE_TODAS_AS_PESSOAS = "todasAsPessoas"
        private const val TABLE_PESSOA_PARA_RATEAR = "pessoaParaRatear"
        private const val TABLE_DESPESAS = "Despesas"

        private const val COLUMN_ID = "id"
        private const val COLUMN_NAME = "name"

        private const val COLUMN_EXPENSE_ID = "id"
        private const val COLUMN_EXPENSE_DESC = "description"
        private const val COLUMN_EXPENSE_AMOUNT = "amount"
        private const val COLUMN_EXPENSE_IS_SHARED = "isShared"
        private const val COLUMN_EXPENSE_PAYER = "payerName"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTodasQuery = "CREATE TABLE $TABLE_TODAS_AS_PESSOAS ($COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, $COLUMN_NAME TEXT UNIQUE);"
        val createRatearQuery = "CREATE TABLE $TABLE_PESSOA_PARA_RATEAR ($COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, $COLUMN_NAME TEXT UNIQUE);"
        val createDespesasQuery = "CREATE TABLE $TABLE_DESPESAS ($COLUMN_EXPENSE_ID INTEGER PRIMARY KEY AUTOINCREMENT, $COLUMN_EXPENSE_DESC TEXT, $COLUMN_EXPENSE_AMOUNT REAL, $COLUMN_EXPENSE_IS_SHARED INTEGER, $COLUMN_EXPENSE_PAYER TEXT);"
        
        db.execSQL(createTodasQuery)
        db.execSQL(createRatearQuery)
        db.execSQL(createDespesasQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 3) {
            val migratedTable = "${TABLE_PESSOA_PARA_RATEAR}_migrated"
            db.execSQL("DROP TABLE IF EXISTS $migratedTable")
            db.execSQL("CREATE TABLE $migratedTable ($COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, $COLUMN_NAME TEXT UNIQUE)")
            db.execSQL(
                "INSERT OR IGNORE INTO $migratedTable ($COLUMN_NAME) " +
                    "SELECT $COLUMN_NAME FROM $TABLE_PESSOA_PARA_RATEAR ORDER BY $COLUMN_ID ASC"
            )
            db.execSQL("DROP TABLE $TABLE_PESSOA_PARA_RATEAR")
            db.execSQL("ALTER TABLE $migratedTable RENAME TO $TABLE_PESSOA_PARA_RATEAR")
        }
    }

    fun clearAllData() {
        val db = writableDatabase
        db.delete(TABLE_TODAS_AS_PESSOAS, null, null)
        db.delete(TABLE_PESSOA_PARA_RATEAR, null, null)
        db.delete(TABLE_DESPESAS, null, null)
    }

    fun insertPerson(name: String) {
        val db = writableDatabase
        val valuesTodas = ContentValues().apply { put(COLUMN_NAME, name) }
        db.insertWithOnConflict(TABLE_TODAS_AS_PESSOAS, null, valuesTodas, SQLiteDatabase.CONFLICT_IGNORE)

        val valuesRatear = ContentValues().apply { put(COLUMN_NAME, name) }
        db.insertWithOnConflict(TABLE_PESSOA_PARA_RATEAR, null, valuesRatear, SQLiteDatabase.CONFLICT_IGNORE)
    }

    fun deletePerson(id: String) {
        val db = writableDatabase
        db.delete(TABLE_PESSOA_PARA_RATEAR, "$COLUMN_ID = ?", arrayOf(id))
    }

    fun getAllTodasAsPessoas(): List<String> {
        val list = mutableListOf<String>()
        val db = readableDatabase
        val cursor = db.query(TABLE_TODAS_AS_PESSOAS, arrayOf(COLUMN_NAME), null, null, null, null, "$COLUMN_ID ASC")
        while (cursor.moveToNext()) {
            val name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME))
            list.add(name)
        }
        cursor.close()
        return list
    }

    fun getPessoasParaRatear(): List<Person> {
        val list = mutableListOf<Person>()
        val db = readableDatabase
        val cursor = db.query(TABLE_PESSOA_PARA_RATEAR, arrayOf(COLUMN_ID, COLUMN_NAME), null, null, null, null, "$COLUMN_ID ASC")
        while (cursor.moveToNext()) {
            val id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)).toString()
            val name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME))
            list.add(Person(id = id, name = name))
        }
        cursor.close()
        return list
    }

    fun insertExpense(description: String, amount: Double, isShared: Boolean, payerName: String?) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_EXPENSE_DESC, description)
            put(COLUMN_EXPENSE_AMOUNT, amount)
            put(COLUMN_EXPENSE_IS_SHARED, if (isShared) 1 else 0)
            put(COLUMN_EXPENSE_PAYER, payerName ?: "")
        }
        db.insert(TABLE_DESPESAS, null, values)
    }

    fun deleteExpense(expenseId: String) {
        val db = writableDatabase
        db.delete(TABLE_DESPESAS, "$COLUMN_EXPENSE_ID = ?", arrayOf(expenseId))
    }

    fun getAllExpenses(): List<Expense> {
        val list = mutableListOf<Expense>()
        val db = readableDatabase
        val cursor = db.query(TABLE_DESPESAS, arrayOf(COLUMN_EXPENSE_ID, COLUMN_EXPENSE_DESC, COLUMN_EXPENSE_AMOUNT, COLUMN_EXPENSE_IS_SHARED, COLUMN_EXPENSE_PAYER), null, null, null, null, "$COLUMN_EXPENSE_ID ASC")
        while (cursor.moveToNext()) {
            val id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_ID)).toString()
            val desc = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_DESC))
            val amount = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_AMOUNT))
            val isShared = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_IS_SHARED)) == 1
            val payer = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_PAYER))
            list.add(Expense(id = id, description = desc, amount = amount, isShared = isShared, payerId = if (payer.isBlank()) null else payer))
        }
        cursor.close()
        return list
    }
}

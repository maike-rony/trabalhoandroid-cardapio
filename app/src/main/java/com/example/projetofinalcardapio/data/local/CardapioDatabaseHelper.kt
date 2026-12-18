package com.example.projetofinalcardapio.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.projetofinalcardapio.model.Person

class CardapioDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "cardapio.db"
        private const val DATABASE_VERSION = 1

        private const val TABLE_TODAS_AS_PESSOAS = "todasAsPessoas"
        private const val TABLE_PESSOA_PARA_RATEAR = "pessoaParaRatear"

        private const val COLUMN_ID = "id"
        private const val COLUMN_NAME = "name"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTodasQuery = "CREATE TABLE $TABLE_TODAS_AS_PESSOAS ($COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, $COLUMN_NAME TEXT UNIQUE);"
        val createRatearQuery = "CREATE TABLE $TABLE_PESSOA_PARA_RATEAR ($COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, $COLUMN_NAME TEXT);"
        db.execSQL(createTodasQuery)
        db.execSQL(createRatearQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TODAS_AS_PESSOAS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PESSOA_PARA_RATEAR")
        onCreate(db)
    }

    fun insertPerson(name: String) {
        val db = writableDatabase
        // Insert into todasAsPessoas (ignoring if already exists due to UNIQUE)
        val valuesTodas = ContentValues().apply { put(COLUMN_NAME, name) }
        db.insertWithOnConflict(TABLE_TODAS_AS_PESSOAS, null, valuesTodas, SQLiteDatabase.CONFLICT_IGNORE)

        // Insert into pessoaParaRatear
        val valuesRatear = ContentValues().apply { put(COLUMN_NAME, name) }
        db.insert(TABLE_PESSOA_PARA_RATEAR, null, valuesRatear)
    }

    fun getAllTodasAsPessoas(): List<String> {
        val list = mutableListOf<String>()
        val db = readableDatabase
        val cursor = db.query(TABLE_TODAS_AS_PESSOAS, arrayOf(COLUMN_NAME), null, null, null, null, null)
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
        val cursor = db.query(TABLE_PESSOA_PARA_RATEAR, arrayOf(COLUMN_ID, COLUMN_NAME), null, null, null, null, null)
        while (cursor.moveToNext()) {
            val id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)).toString()
            val name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME))
            list.add(Person(id = id, name = name))
        }
        cursor.close()
        return list
    }
}

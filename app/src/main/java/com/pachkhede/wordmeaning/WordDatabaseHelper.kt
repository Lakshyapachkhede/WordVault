package com.pachkhede.wordmeaning

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class WordDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "words.db"
        const val DATABASE_VERSION = 1
        const val TABLE_NAME = "words"
        const val COLUMN_ID = "id"
        const val COLUMN_WORD = "word"
        const val COLUMN_MEANING = "meaning"
        const val COLUMN_DATE = "date"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTableQuery = """
            CREATE TABLE $TABLE_NAME (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_WORD TEXT NOT NULL,
                $COLUMN_MEANING TEXT NOT NULL,
                $COLUMN_DATE TEXT NOT NULL
            )
        """
        db.execSQL(createTableQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    /** Insert new word **/
    fun insertWord(word: String, meaning: String, date: String): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_WORD, word)
            put(COLUMN_MEANING, meaning)
            put(COLUMN_DATE, date)
        }
        return db.insert(TABLE_NAME, null, values)
    }

    /** Update word meaning or date **/
    fun updateWord(id: Int, word: String, meaning: String, date: String): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_WORD, word)
            put(COLUMN_MEANING, meaning)
            put(COLUMN_DATE, date)
        }
        return db.update(TABLE_NAME, values, "$COLUMN_ID = ?", arrayOf(id.toString()))
    }

    /** Delete word by id **/
    fun deleteWord(id: Int): Int {
        val db = writableDatabase
        return db.delete(TABLE_NAME, "$COLUMN_ID = ?", arrayOf(id.toString()))
    }

    /** Get all words **/
    fun getAllWords(): Cursor {
        val db = readableDatabase
        return db.query(
            TABLE_NAME,
            null, // all columns
            null,
            null,
            null,
            null,
            "$COLUMN_DATE DESC"
        )
    }

    /** Get word by text **/
    fun getWord(word: String): Cursor {
        val db = readableDatabase
        return db.query(
            TABLE_NAME,
            null,
            "$COLUMN_WORD = ?",
            arrayOf(word),
            null,
            null,
            null
        )
    }
}

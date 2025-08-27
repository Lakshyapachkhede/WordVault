package com.pachkhede.wordmeaning

import android.os.Bundle
import androidx.appcompat.view.ActionMode
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.widget.Toolbar



class MainActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var dbHelper: WordDatabaseHelper
    private lateinit var adapter: WordAdapter
    private val wordList = mutableListOf<Word>()
    private lateinit var toolbar : Toolbar
    private var actionMode: ActionMode? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        toolbar = findViewById(R.id.toolBar)
        setSupportActionBar(toolbar)

        recyclerView = findViewById(R.id.recyclerView)
        val addButton = findViewById<Button>(R.id.addButton)



        dbHelper = WordDatabaseHelper(this)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // load words into list
        loadWords()

        adapter = WordAdapter(
            wordList,
            onItemLongClick = { position -> enableActionMode(position) },
            onItemClick = { position ->
                if (actionMode != null) {
                    adapter.toggleSelection(position)
                    updateActionModeTitle()
                }
            }
            )
        recyclerView.adapter = adapter
        // set button click
        addButton.setOnClickListener {
            val addSheet = WordBottomSheet(this, null) { newWord ->
                val id = dbHelper.insertWord(newWord.word, newWord.meaning, newWord.date)
                if (id > 0) {
                    Toast.makeText(this, "Word added", Toast.LENGTH_SHORT).show()
                    loadWords() // refresh RecyclerView
                } else {
                    Toast.makeText(this, "Error adding word", Toast.LENGTH_SHORT).show()
                }
            }
            addSheet.show()
        }
    }

    private fun enableActionMode(position: Int) {
        if (actionMode == null) {
            actionMode = startSupportActionMode(actionModeCallback)
        }
        adapter.toggleSelection(position)
        updateActionModeTitle()
    }

    private fun updateActionModeTitle() {
        actionMode?.title = "${adapter.getSelectedItems().size} selected"
        if (adapter.getSelectedItems().isEmpty()) {
            actionMode?.finish()
        }
    }

    private val actionModeCallback = object : ActionMode.Callback {
        override fun onCreateActionMode(mode: ActionMode?, menu: Menu?): Boolean {
            menuInflater.inflate(R.menu.word_context_menu, menu)
            return true
        }

        override fun onPrepareActionMode(mode: ActionMode?, menu: Menu?) = false

        override fun onActionItemClicked(mode: ActionMode?, item: MenuItem?): Boolean {
            return when (item?.itemId) {
                R.id.action_delete -> {
                    val selectedWords = adapter.getSelectedItems()
                    selectedWords.forEach {
                        dbHelper.deleteWord(it.id)
                    }
                    Toast.makeText(this@MainActivity, "Deleted", Toast.LENGTH_SHORT).show()
                    loadWords()
                    mode?.finish()
                    true
                }
                else -> false
            }
        }

        override fun onDestroyActionMode(mode: ActionMode?) {
            adapter.clearSelection()
            actionMode = null
        }
    }

    private fun loadWords() {
        wordList.clear()
        val cursor = dbHelper.getAllWords()
        while (cursor.moveToNext()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow(WordDatabaseHelper.COLUMN_ID))
            val word = cursor.getString(cursor.getColumnIndexOrThrow(WordDatabaseHelper.COLUMN_WORD))
            val meaning = cursor.getString(cursor.getColumnIndexOrThrow(WordDatabaseHelper.COLUMN_MEANING))
            val date = cursor.getString(cursor.getColumnIndexOrThrow(WordDatabaseHelper.COLUMN_DATE))
            wordList.add(Word(id, word, meaning, date))
        }
        cursor.close()


    }
}

package com.pachkhede.wordmeaning

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import com.google.android.material.bottomsheet.BottomSheetDialog
import java.text.SimpleDateFormat
import java.util.*

class WordBottomSheet(
    context: Context,
    private val word: Word? = null, // pass null for Add, or Word object for Update
    private val onSave: (Word) -> Unit
) : BottomSheetDialog(context) {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val view: View = LayoutInflater.from(context).inflate(R.layout.bottom_sheet_word, null)
        setContentView(view)

        val etWord = view.findViewById<EditText>(R.id.etWord)
        val etMeaning = view.findViewById<EditText>(R.id.etMeaning)
        val etDate = view.findViewById<EditText>(R.id.etDate)
        val btnSave = view.findViewById<Button>(R.id.btnSave)

        // If updating, prefill data
        word?.let {
            etWord.setText(it.word)
            etMeaning.setText(it.meaning)
            etDate.setText(it.date)
            btnSave.text = "Update"
        }

        // Set default date if adding
        if (word == null) {
            val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
            etDate.setText(sdf.format(Date()))
        }

        btnSave.setOnClickListener {
            if(etWord.text.toString().trim().isEmpty() || etMeaning.text.toString().trim().isEmpty() || etDate.text.toString().trim().isEmpty()){
                return@setOnClickListener
            }
            val newWord = Word(
                id = word?.id ?: 0, // if update, keep old id
                word = etWord.text.toString().trim(),
                meaning = etMeaning.text.toString().trim(),
                date = etDate.text.toString().trim()
            )
            onSave(newWord)
            dismiss()
        }
    }
}

package com.pachkhede.wordmeaning

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class WordAdapter(
    private val wordList: List<Word>,
    private val onItemLongClick: (Int) -> Unit,
    private val onItemClick: (Int) -> Unit,

) :
    RecyclerView.Adapter<WordAdapter.WordViewHolder>() {


    class WordViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvWord: TextView = itemView.findViewById(R.id.tvWord)
        val tvMeaning: TextView = itemView.findViewById(R.id.tvMeaning)
        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
    }

    private val selectedItems = mutableSetOf<Int>()

    fun toggleSelection(position: Int) {
        if (selectedItems.contains(position)) {
            selectedItems.remove(position)
        } else {
            selectedItems.add(position)
        }
        notifyItemChanged(position)
    }

    fun clearSelection() {
        selectedItems.clear()
        notifyDataSetChanged()
    }

    fun getSelectedItems(): List<Word> {
        return selectedItems.map { wordList[it] }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WordViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.row_item, parent, false)
        return WordViewHolder(view)
    }

    override fun onBindViewHolder(holder: WordViewHolder, position: Int) {
        val word = wordList[position]
        holder.tvWord.text = word.word
        holder.tvMeaning.text = word.meaning
        holder.tvDate.text = word.date

        holder.itemView.setBackgroundColor(
            if (selectedItems.contains(position))
                Color.LTGRAY
            else
                Color.TRANSPARENT
        )

        holder.itemView.setOnLongClickListener {
            onItemLongClick(position)
            true
        }

        holder.itemView.setOnClickListener {
            onItemClick(position)
        }

    }

    override fun getItemCount(): Int = wordList.size
}

package com.murphi.transcribehub

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.murphi.transcribehub.models.TranscriptionHistory

class HistoryAdapter(
    private val items: List<TranscriptionHistory>,
    private val onItemClick: (TranscriptionHistory) -> Unit,
    private val onDeleteClick: (TranscriptionHistory) -> Unit
) : RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder>() {

    inner class HistoryViewHolder(itemView: android.view.View) : RecyclerView.ViewHolder(itemView) {
        private val tvFileName: TextView = itemView.findViewById(android.R.id.text1)
        private val tvDate: TextView = itemView.findViewById(android.R.id.text2)

        fun bind(item: TranscriptionHistory) {
            tvFileName.text = "📁 ${item.fileName}"
            tvDate.text = "📅 ${item.getFormattedDate()} | 💾 ${item.getFormattedSize()}"

            itemView.setOnClickListener {
                onItemClick(item)
            }

            itemView.setOnLongClickListener {
                onDeleteClick(item)
                true
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(
            android.R.layout.simple_list_item_2,
            parent,
            false
        )
        return HistoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}
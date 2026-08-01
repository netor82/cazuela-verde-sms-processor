package com.example.smssinpeprocessor.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.smssinpeprocessor.data.ProcessedMessage
import com.example.smssinpeprocessor.databinding.ItemHistoryBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryAdapter(private val items: List<ProcessedMessage>) :
    RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    private val dateTimeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

    class ViewHolder(val binding: ItemHistoryBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.binding.textId.text = item.orderId.ifBlank { "(no id)" }
        holder.binding.textAmountReference.text =
            "amount=${item.amount} reference=${item.reference}"
        holder.binding.textResult.text =
            if (item.success) "Success: ${item.resultMessage}" else "Failure: ${item.resultMessage}"
        holder.binding.textTimestamp.text = dateTimeFormat.format(Date(item.timestamp))
    }

    override fun getItemCount(): Int = items.size
}

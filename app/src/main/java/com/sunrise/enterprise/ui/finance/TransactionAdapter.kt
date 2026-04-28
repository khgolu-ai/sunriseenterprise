package com.sunrise.enterprise.ui.finance

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.sunrise.enterprise.R
import com.sunrise.enterprise.data.models.Transaction

class TransactionAdapter(
    private val items: List<Transaction>
) : RecyclerView.Adapter<TransactionAdapter.VH>() {

    inner class VH(v: View) : RecyclerView.ViewHolder(v) {
        val tvLabel:  TextView = v.findViewById(R.id.tvLabel)
        val tvMeta:   TextView = v.findViewById(R.id.tvMeta)
        val tvAmount: TextView = v.findViewById(R.id.tvAmount)
        val tvStatus: TextView = v.findViewById(R.id.tvStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaction, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val t = items[position]

        holder.tvLabel.text  = t.item ?: t.description ?: t.category
        holder.tvMeta.text   = "${t.category} • ${t.date}"
        holder.tvAmount.text = "₹%,.0f".format(t.amount)

        holder.tvAmount.setTextColor(
            if (t.type == "OUT") Color.parseColor("#C62828")
            else Color.parseColor("#2E7D32")
        )

        holder.tvStatus.text = t.status.uppercase()
        when (t.status) {
            "approved" -> {
                holder.tvStatus.setBackgroundColor(Color.parseColor("#C8E6C9"))
                holder.tvStatus.setTextColor(Color.parseColor("#1B5E20"))
            }
            "rejected" -> {
                holder.tvStatus.setBackgroundColor(Color.parseColor("#FFCDD2"))
                holder.tvStatus.setTextColor(Color.parseColor("#B71C1C"))
            }
            else -> {
                holder.tvStatus.setBackgroundColor(Color.parseColor("#FFF9C4"))
                holder.tvStatus.setTextColor(Color.parseColor("#F57F17"))
            }
        }
    }

    override fun getItemCount() = items.size
}
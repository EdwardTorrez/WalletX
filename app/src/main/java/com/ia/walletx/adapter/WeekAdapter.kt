package com.ia.walletx.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.ia.walletx.R
import com.ia.walletx.models.Month
import com.ia.walletx.models.Week

class WeekAdapter(
    private var semanas: List<Week>,
    private val onClick: (Month) -> Unit
) : RecyclerView.Adapter<WeekAdapter.WeekViewHolder>() {

    inner class WeekViewHolder(val view: View) : RecyclerView.ViewHolder(view) {
        val txtSemana = view.findViewById<TextView>(R.id.txtSemana)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WeekViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_semana, parent, false)
        return WeekViewHolder(view)
    }

    override fun onBindViewHolder(holder: WeekViewHolder, position: Int) {
        val semana = semanas[position]
        holder.txtSemana.text = semana.rango
//        holder.view.setOnClickListener { onClick(semana) }
    }

    fun updateData(newWeeks: List<Week>) {
        semanas = newWeeks
        notifyDataSetChanged()
    }

    override fun getItemCount() = semanas.size
}
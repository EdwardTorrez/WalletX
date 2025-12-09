package com.ia.walletx.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ia.walletx.R
import com.ia.walletx.models.Month
import com.bumptech.glide.Glide

class MonthAdapter (
    private val meses: List<Month>,
    private val onSemanaClick: (Month) -> Unit
) : RecyclerView.Adapter<MonthAdapter.MonthViewHolder>() {

    private val sharedPool = RecyclerView.RecycledViewPool()


    inner class MonthViewHolder(val view: View) : RecyclerView.ViewHolder(view) {
        val imgMes = view.findViewById<ImageView>(R.id.imgMes)
        val txtMes = view.findViewById<TextView>(R.id.txtMes)
        val rvSemanas = view.findViewById<RecyclerView>(R.id.rvSemanas).apply {
            layoutManager = LinearLayoutManager(view.context)
            setRecycledViewPool(sharedPool) // 🔥 Usa un pool compartido
        }
        val semanasAdapter = WeekAdapter(emptyList(), onSemanaClick).also {
            rvSemanas.adapter = it
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MonthViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mes, parent, false)
        return MonthViewHolder(view)
    }

    override fun onBindViewHolder(holder: MonthViewHolder, position: Int) {
        val mes = meses[position]
        Glide.with(holder.view.context)
            .load(mes.imagenRes) // puede ser URL o drawable local
            .centerCrop()
            .into(holder.imgMes)
        holder.txtMes.text = mes.nombre

        holder.semanasAdapter.updateData(mes.semanas)
    }



    override fun getItemCount() = meses.size
}
package com.ia.walletx.ui.dashboard

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.ia.walletx.R
import com.ia.walletx.adapter.GuideStep

class GuideAdapter(
    private var steps: List<GuideStep>
) : RecyclerView.Adapter<GuideAdapter.GuideViewHolder>() {

    inner class GuideViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title = itemView.findViewById<TextView>(R.id.txtStepTitle)
        val content = itemView.findViewById<TextView>(R.id.txtStepContent)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GuideViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_guide_step, parent, false)
        return GuideViewHolder(view)
    }

    override fun onBindViewHolder(holder: GuideViewHolder, position: Int) {
        val item = steps[position]
        holder.title.text = item.titulo
        holder.content.text = item.contenido
    }

    override fun getItemCount(): Int = steps.size

    fun updateData(list: List<GuideStep>) {
        steps = list
        notifyDataSetChanged()
    }
}
package com.ia.walletx.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.ia.walletx.R
import com.ia.walletx.data.DataMetas
import com.ia.walletx.database.model.MetaEntity

class GoalAdapter(
    private var metas: List<MetaEntity>,
    private val onClick: ((MetaEntity) -> Unit)? = null
) : RecyclerView.Adapter<GoalAdapter.GoalViewHolder>() {

    inner class GoalViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val icon = itemView.findViewById<ImageView>(R.id.iconGoal)
        val titulo = itemView.findViewById<TextView>(R.id.txtTitle)
        val categoria = itemView.findViewById<TextView>(R.id.txtSubtitle)
        val card = itemView.findViewById<View>(R.id.cardGoal)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GoalViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_meta, parent, false)
        return GoalViewHolder(view)
    }

    override fun onBindViewHolder(holder: GoalViewHolder, position: Int) {
        val item = metas[position]

        val lista = DataMetas.getDataMetas()

        // Aquí podrías elegir icono según categoría más adelante si deseas
        holder.icon.setImageResource(R.drawable.agosto)

        println("uuu ${item.categoria}")
        holder.titulo.text = item.titulo
        holder.categoria.text = item.categoria

        holder.card.setOnClickListener {
            onClick?.invoke(item)
        }
    }

    override fun getItemCount(): Int = metas.size

    fun updateData(newList: List<MetaEntity>) {
        metas = newList
        notifyDataSetChanged()
    }
}
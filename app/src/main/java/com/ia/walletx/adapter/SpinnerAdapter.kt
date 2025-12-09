package com.ia.walletx.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import com.ia.walletx.R
import com.ia.walletx.models.ItemCustom

class SpinnerAdapter(
    private val context: Context,
    private val fruitList: List<ItemCustom>
) : BaseAdapter() {

    override fun getCount(): Int = fruitList.size

    override fun getItem(position: Int): Any = fruitList[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_spinner, parent, false)

        val item = fruitList[position]

        val txtName = view.findViewById<TextView>(R.id.name)
        val image = view.findViewById<ImageView>(R.id.image)

        txtName.text = item.name
        image.setImageResource(item.image)

        return view
    }

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_spinner, parent, false)

        val item = fruitList[position]

        val txtName = view.findViewById<TextView>(R.id.name)
        val image = view.findViewById<ImageView>(R.id.image)

        txtName.text = item.name
        image.setImageResource(item.image)

        return view
    }
}
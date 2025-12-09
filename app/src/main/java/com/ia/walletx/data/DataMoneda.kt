package com.ia.walletx.data

import com.ia.walletx.R
import com.ia.walletx.models.ItemCustom

object DataMoneda {
    fun getData(): List<ItemCustom> {
        return listOf(
            ItemCustom("Cordoba", R.drawable.cordoba),
            ItemCustom("Dolar", R.drawable.dolar),
            ItemCustom("Otro", R.drawable.burbujas)
        )
    }
}
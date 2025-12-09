package com.ia.walletx.data

import com.ia.walletx.R
import com.ia.walletx.models.ItemCustom

object DataMetas {
    fun getDataMetas(): List<ItemCustom> {
        return listOf(
            ItemCustom("Ahorro", R.drawable.ic_ahorro),
            ItemCustom("Prestamo", R.drawable.ic_prestamo)
            )
    }
}
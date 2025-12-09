package com.ia.walletx.data

import com.ia.walletx.R
import com.ia.walletx.models.ItemCustom

object DataIngresos {
    fun getDataIngresos(): List<ItemCustom> {
        return listOf(
            ItemCustom("Salario", R.drawable.dolar),
            ItemCustom("Inversión", R.drawable.inversion),
            ItemCustom("Recompensas", R.drawable.recompensa),
            ItemCustom("Regalos", R.drawable.regalo),
            ItemCustom("Negocio", R.drawable.negocio),
            ItemCustom("Otro", R.drawable.burbujas)
        )
    }
}
package com.ia.walletx.data

import com.ia.walletx.R
import com.ia.walletx.models.ItemCustom

object DataEgresos {
    fun getDataEgresos(): List<ItemCustom> {
        return listOf(
            ItemCustom("Supermercado", R.drawable.supermercado),
            ItemCustom("Ropa", R.drawable.ropa),
            ItemCustom("Casa", R.drawable.casa),
            ItemCustom("Entretenimiento", R.drawable.entretenimiento),
            ItemCustom("Transporte", R.drawable.coche),
            ItemCustom("Regalo", R.drawable.regalo),
            ItemCustom("Educación", R.drawable.educacion),
            ItemCustom("Comida", R.drawable.hamburguesa),
            ItemCustom("Trabajo", R.drawable.negocio),
            ItemCustom("Deporte", R.drawable.deporte),
            ItemCustom("Restaurante", R.drawable.restaurante),
            ItemCustom("Salud", R.drawable.salud),
            ItemCustom("Otro", R.drawable.burbujas),

        )
    }
}
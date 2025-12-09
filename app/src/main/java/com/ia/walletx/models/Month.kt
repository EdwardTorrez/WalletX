package com.ia.walletx.models

import java.time.YearMonth

data class Month(
    val yearMonth: YearMonth,
    val nombre: String,     // ej: "Octubre 2025"
    val imagenRes: Int,     // drawable del mes
    val semanas: List<Week>
)

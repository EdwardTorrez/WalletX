package com.ia.walletx.database.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "metas")
data class MetaEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val categoria: String,
    val titulo: String,
    val montoRequerido: Double,
    val monedaRequerida: String,
    val montoAhorrado: Double,
    val monedaAhorrada: String,
    val fechaInicio: String,
    val fechaFin: String,
    val jsonResponse: String
)
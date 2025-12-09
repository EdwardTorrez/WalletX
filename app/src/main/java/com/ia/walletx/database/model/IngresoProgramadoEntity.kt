package com.ia.walletx.database.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidad de Room para la tabla de ingresos programados (Scheduled Income).
 * Almacena los datos del formulario "Planificar un ingreso".
 */
@Entity(tableName = "ingresos_programados")
data class IngresoProgramadoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String,
    val categoria: String,
    val nombre: String,
    val cantidad: Double,
    val moneda: String,
    val fecha: String,
    val hora: String
)
